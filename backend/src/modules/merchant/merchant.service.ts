import { Injectable, NotFoundException, BadRequestException } from '@nestjs/common';
import { PrismaService } from '../../prisma/prisma.service';
import {
  CreateMerchantDto,
  UpdateMerchantDto,
  QueryMerchantDto,
  NearbyMerchantDto,
  CreateServiceDto,
  UpdateServiceDto,
  CreateCategoryDto,
} from './dto';
import { PaginatedResponseDto } from '../../common/dto';
import { Prisma } from '@prisma/client';

@Injectable()
export class MerchantService {
  constructor(private prisma: PrismaService) {}

  // 创建商家
  async create(dto: CreateMerchantDto, ownerId?: string) {
    const category = await this.prisma.category.findUnique({
      where: { id: dto.categoryId },
    });
    if (!category) {
      throw new BadRequestException('分类不存在');
    }

    return this.prisma.merchant.create({
      data: {
        ...dto,
        ownerId,
      },
      include: {
        category: true,
      },
    });
  }

  // 获取商家列表
  async findAll(dto: QueryMerchantDto) {
    const { page = 1, pageSize = 10, categoryId, keyword, priceRange, status, sortBy, sortOrder } = dto;
    const skip = (page - 1) * pageSize;

    const where: Prisma.MerchantWhereInput = {
      status: status || 'ACTIVE',
    };

    if (categoryId) {
      where.categoryId = categoryId;
    }

    if (keyword) {
      where.OR = [
        { name: { contains: keyword, mode: 'insensitive' } },
        { description: { contains: keyword, mode: 'insensitive' } },
        { tags: { has: keyword } },
      ];
    }

    if (priceRange) {
      where.priceRange = priceRange;
    }

    const orderBy: Prisma.MerchantOrderByWithRelationInput = {};
    if (sortBy) {
      orderBy[sortBy as keyof Prisma.MerchantOrderByWithRelationInput] = sortOrder || 'desc';
    } else {
      orderBy.createdAt = 'desc';
    }

    const [items, total] = await Promise.all([
      this.prisma.merchant.findMany({
        where,
        skip,
        take: pageSize,
        orderBy,
        include: {
          category: { select: { id: true, name: true, icon: true } },
        },
      }),
      this.prisma.merchant.count({ where }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  // 获取附近商家
  async findNearby(dto: NearbyMerchantDto) {
    const { latitude, longitude, radius = 5, categoryId, page = 1, pageSize = 10 } = dto;
    const skip = (page - 1) * pageSize;

    // 使用 Haversine 公式计算距离
    // 1度纬度约等于111km
    const latDelta = radius / 111;
    const lngDelta = radius / (111 * Math.cos(latitude * (Math.PI / 180)));

    const where: Prisma.MerchantWhereInput = {
      status: 'ACTIVE',
      latitude: {
        gte: latitude - latDelta,
        lte: latitude + latDelta,
      },
      longitude: {
        gte: longitude - lngDelta,
        lte: longitude + lngDelta,
      },
    };

    if (categoryId) {
      where.categoryId = categoryId;
    }

    const merchants = await this.prisma.merchant.findMany({
      where,
      include: {
        category: { select: { id: true, name: true, icon: true } },
      },
    });

    // 计算精确距离并排序
    const withDistance = merchants.map((merchant) => ({
      ...merchant,
      distance: this.calculateDistance(latitude, longitude, merchant.latitude, merchant.longitude),
    }));

    // 过滤超出半径的商家
    const filtered = withDistance.filter((m) => m.distance <= radius);
    filtered.sort((a, b) => a.distance - b.distance);

    const total = filtered.length;
    const items = filtered.slice(skip, skip + pageSize);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  // Haversine公式计算两点距离(km)
  private calculateDistance(lat1: number, lon1: number, lat2: number, lon2: number): number {
    const R = 6371; // 地球半径(km)
    const dLat = this.toRad(lat2 - lat1);
    const dLon = this.toRad(lon2 - lon1);
    const a =
      Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.cos(this.toRad(lat1)) * Math.cos(this.toRad(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    return Math.round(R * c * 100) / 100;
  }

  private toRad(deg: number): number {
    return deg * (Math.PI / 180);
  }

  // 获取商家详情
  async findOne(id: string) {
    const merchant = await this.prisma.merchant.findUnique({
      where: { id },
      include: {
        category: true,
        services: {
          where: { status: 'ACTIVE' },
          orderBy: { sort: 'asc' },
        },
      },
    });

    if (!merchant) {
      throw new NotFoundException('商家不存在');
    }

    return merchant;
  }

  // 获取商家统计数据
  async getStats(merchantId: string) {
    const now = new Date();
    const startOfDay = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    const endOfDay = new Date(now.getFullYear(), now.getMonth(), now.getDate() + 1);

    // 今日订单数
    const todayOrders = await this.prisma.order.count({
      where: {
        merchantId,
        createdAt: {
          gte: startOfDay,
          lt: endOfDay,
        },
      },
    });

    // 今日营收
    const revenueResult = await this.prisma.order.aggregate({
      where: {
        merchantId,
        createdAt: {
          gte: startOfDay,
          lt: endOfDay,
        },
        status: {
          notIn: ['PENDING', 'CANCELLED'], // 只统计有效订单
        },
      },
      _sum: {
        totalAmount: true,
      },
    });
    const todayRevenue = revenueResult._sum.totalAmount || 0;

    // 待处理订单
    const pendingOrders = await this.prisma.order.count({
      where: {
        merchantId,
        status: 'PENDING',
      },
    });

    return {
      todayOrders,
      todayRevenue,
      pendingOrders,
    };
  }

  // 更新商家
  async update(id: string, dto: UpdateMerchantDto) {
    const merchant = await this.prisma.merchant.findUnique({ where: { id } });
    if (!merchant) {
      throw new NotFoundException('商家不存在');
    }

    if (dto.categoryId) {
      const category = await this.prisma.category.findUnique({
        where: { id: dto.categoryId },
      });
      if (!category) {
        throw new BadRequestException('分类不存在');
      }
    }

    return this.prisma.merchant.update({
      where: { id },
      data: dto,
      include: { category: true },
    });
  }

  // 删除商家
  async remove(id: string) {
    const merchant = await this.prisma.merchant.findUnique({ where: { id } });
    if (!merchant) {
      throw new NotFoundException('商家不存在');
    }

    await this.prisma.merchant.delete({ where: { id } });
    return { message: '删除成功' };
  }

  // 搜索商家
  async search(keyword: string, page = 1, pageSize = 10) {
    const skip = (page - 1) * pageSize;

    const where: Prisma.MerchantWhereInput = {
      status: 'ACTIVE',
      OR: [
        { name: { contains: keyword, mode: 'insensitive' } },
        { description: { contains: keyword, mode: 'insensitive' } },
        { tags: { has: keyword } },
        { address: { contains: keyword, mode: 'insensitive' } },
      ],
    };

    const [items, total] = await Promise.all([
      this.prisma.merchant.findMany({
        where,
        skip,
        take: pageSize,
        include: {
          category: { select: { id: true, name: true, icon: true } },
        },
      }),
      this.prisma.merchant.count({ where }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  // === 服务项目相关 ===

  // 获取商家服务列表
  async getServices(merchantId: string) {
    return this.prisma.service.findMany({
      where: { merchantId },
      orderBy: { sort: 'asc' },
    });
  }

  // 创建服务
  async createService(merchantId: string, dto: CreateServiceDto) {
    const merchant = await this.prisma.merchant.findUnique({ where: { id: merchantId } });
    if (!merchant) {
      throw new NotFoundException('商家不存在');
    }

    return this.prisma.service.create({
      data: {
        ...dto,
        merchantId,
      },
    });
  }

  // 更新服务
  async updateService(id: string, dto: UpdateServiceDto) {
    const service = await this.prisma.service.findUnique({ where: { id } });
    if (!service) {
      throw new NotFoundException('服务不存在');
    }

    return this.prisma.service.update({
      where: { id },
      data: dto,
    });
  }

  // 删除服务
  async removeService(id: string) {
    const service = await this.prisma.service.findUnique({ where: { id } });
    if (!service) {
      throw new NotFoundException('服务不存在');
    }

    await this.prisma.service.delete({ where: { id } });
    return { message: '删除成功' };
  }

  // === 分类相关 ===

  // 获取所有分类
  async getCategories() {
    return this.prisma.category.findMany({
      where: { parentId: null },
      orderBy: { sort: 'asc' },
      include: {
        children: {
          orderBy: { sort: 'asc' },
        },
      },
    });
  }

  // 创建分类
  async createCategory(dto: CreateCategoryDto) {
    const existing = await this.prisma.category.findUnique({
      where: { name: dto.name },
    });
    if (existing) {
      throw new BadRequestException('分类名称已存在');
    }

    return this.prisma.category.create({ data: dto });
  }

  // 获取分类详情
  async getCategoryById(id: string) {
    const category = await this.prisma.category.findUnique({
      where: { id },
      include: { children: true },
    });
    if (!category) {
      throw new NotFoundException('分类不存在');
    }
    return category;
  }

  // 获取商家评价
  async getReviews(merchantId: string, page = 1, pageSize = 10) {
    const skip = (page - 1) * pageSize;

    const [items, total] = await Promise.all([
      this.prisma.review.findMany({
        where: { merchantId },
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          user: {
            select: { id: true, nickname: true, avatar: true },
          },
        },
      }),
      this.prisma.review.count({ where: { merchantId } }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }
}
