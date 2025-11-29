import { Injectable, BadRequestException, NotFoundException } from '@nestjs/common';
import * as bcrypt from 'bcryptjs';
import { PrismaService } from '../../prisma/prisma.service';
import { RedisService } from '../../redis/redis.service';
import { UpdateProfileDto, ChangePasswordDto, SetPasswordDto } from './dto';
import { PaginationDto, PaginatedResponseDto } from '../../common/dto';

@Injectable()
export class UserService {
  private readonly CODE_PREFIX = 'sms:code:';

  constructor(
    private prisma: PrismaService,
    private redisService: RedisService,
  ) {}

  // 获取用户资料
  async getProfile(userId: string) {
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
      select: {
        id: true,
        phone: true,
        nickname: true,
        avatar: true,
        gender: true,
        birthday: true,
        createdAt: true,
      },
    });
    if (!user) {
      throw new NotFoundException('用户不存在');
    }
    return user;
  }

  // 更新用户资料
  async updateProfile(userId: string, dto: UpdateProfileDto) {
    const data: any = { ...dto };
    if (dto.birthday) {
      data.birthday = new Date(dto.birthday);
    }

    return this.prisma.user.update({
      where: { id: userId },
      data,
      select: {
        id: true,
        phone: true,
        nickname: true,
        avatar: true,
        gender: true,
        birthday: true,
      },
    });
  }

  // 修改密码
  async changePassword(userId: string, dto: ChangePasswordDto) {
    const user = await this.prisma.user.findUnique({ where: { id: userId } });
    if (!user) {
      throw new NotFoundException('用户不存在');
    }

    if (!user.password) {
      throw new BadRequestException('请先设置密码');
    }

    const isValid = await bcrypt.compare(dto.oldPassword, user.password);
    if (!isValid) {
      throw new BadRequestException('原密码错误');
    }

    const hashedPassword = await bcrypt.hash(dto.newPassword, 10);
    await this.prisma.user.update({
      where: { id: userId },
      data: { password: hashedPassword },
    });

    return { message: '密码修改成功' };
  }

  // 设置密码（通过验证码）
  async setPassword(userId: string, phone: string, dto: SetPasswordDto) {
    // 验证验证码
    const codeKey = `${this.CODE_PREFIX}${phone}`;
    const storedCode = await this.redisService.get(codeKey);
    if (!storedCode || storedCode !== dto.code) {
      throw new BadRequestException('验证码错误或已过期');
    }
    await this.redisService.del(codeKey);

    const hashedPassword = await bcrypt.hash(dto.password, 10);
    await this.prisma.user.update({
      where: { id: userId },
      data: { password: hashedPassword },
    });

    return { message: '密码设置成功' };
  }

  // 获取收藏列表
  async getFavorites(userId: string, dto: PaginationDto) {
    const { page = 1, pageSize = 10 } = dto;
    const skip = (page - 1) * pageSize;

    const [items, total] = await Promise.all([
      this.prisma.favorite.findMany({
        where: { userId },
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          merchant: {
            select: {
              id: true,
              name: true,
              logo: true,
              address: true,
              rating: true,
              category: { select: { name: true } },
            },
          },
        },
      }),
      this.prisma.favorite.count({ where: { userId } }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  // 添加收藏
  async addFavorite(userId: string, merchantId: string) {
    const merchant = await this.prisma.merchant.findUnique({
      where: { id: merchantId },
    });
    if (!merchant) {
      throw new NotFoundException('商家不存在');
    }

    const existing = await this.prisma.favorite.findUnique({
      where: { userId_merchantId: { userId, merchantId } },
    });
    if (existing) {
      throw new BadRequestException('已收藏该商家');
    }

    await this.prisma.favorite.create({
      data: { userId, merchantId },
    });

    return { message: '收藏成功' };
  }

  // 取消收藏
  async removeFavorite(userId: string, merchantId: string) {
    await this.prisma.favorite.deleteMany({
      where: { userId, merchantId },
    });
    return { message: '取消收藏成功' };
  }

  // 检查是否已收藏
  async checkFavorite(userId: string, merchantId: string) {
    const favorite = await this.prisma.favorite.findUnique({
      where: { userId_merchantId: { userId, merchantId } },
    });
    return { isFavorite: !!favorite };
  }

  // 获取浏览足迹
  async getFootprints(userId: string, dto: PaginationDto) {
    const { page = 1, pageSize = 10 } = dto;
    const skip = (page - 1) * pageSize;

    const [items, total] = await Promise.all([
      this.prisma.footprint.findMany({
        where: { userId },
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          merchant: {
            select: {
              id: true,
              name: true,
              logo: true,
              address: true,
              rating: true,
              category: { select: { name: true } },
            },
          },
        },
      }),
      this.prisma.footprint.count({ where: { userId } }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  // 添加浏览足迹
  async addFootprint(userId: string, merchantId: string) {
    // 检查是否最近已有记录，避免重复
    const recent = await this.prisma.footprint.findFirst({
      where: {
        userId,
        merchantId,
        createdAt: { gte: new Date(Date.now() - 5 * 60 * 1000) }, // 5分钟内
      },
    });

    if (!recent) {
      await this.prisma.footprint.create({
        data: { userId, merchantId },
      });
    }
  }

  // 清空浏览足迹
  async clearFootprints(userId: string) {
    await this.prisma.footprint.deleteMany({ where: { userId } });
    return { message: '已清空浏览足迹' };
  }
}
