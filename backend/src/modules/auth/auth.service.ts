import { Injectable, UnauthorizedException, BadRequestException } from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import { ConfigService } from '@nestjs/config';
import * as bcrypt from 'bcryptjs';
import { PrismaService } from '../../prisma/prisma.service';
import { RedisService } from '../../redis/redis.service';
import { SendCodeDto, LoginByPhoneDto, LoginByPasswordDto, RegisterDto } from './dto';

@Injectable()
export class AuthService {
  private readonly CODE_PREFIX = 'sms:code:';
  private readonly CODE_TTL = 300; // 5分钟
  private readonly CODE_LIMIT_PREFIX = 'sms:limit:';
  private readonly CODE_LIMIT_TTL = 60; // 1分钟限制

  constructor(
    private prisma: PrismaService,
    private jwtService: JwtService,
    private configService: ConfigService,
    private redisService: RedisService,
  ) {}

  // 发送验证码
  async sendCode(dto: SendCodeDto) {
    const { phone } = dto;

    // 检查是否在限制时间内
    const limitKey = `${this.CODE_LIMIT_PREFIX}${phone}`;
    const isLimited = await this.redisService.exists(limitKey);
    if (isLimited) {
      const ttl = await this.redisService.ttl(limitKey);
      throw new BadRequestException(`请${ttl}秒后再试`);
    }

    // 生成6位验证码
    const code = Math.random().toString().slice(2, 8);

    // 存储验证码到Redis
    const codeKey = `${this.CODE_PREFIX}${phone}`;
    await this.redisService.set(codeKey, code, this.CODE_TTL);

    // 设置发送限制
    await this.redisService.set(limitKey, '1', this.CODE_LIMIT_TTL);

    // TODO: 调用阿里云SMS发送验证码
    // await this.sendSms(phone, code);

    // 开发环境返回验证码
    if (this.configService.get('NODE_ENV') === 'development') {
      return { message: '验证码发送成功', code };
    }

    return { message: '验证码发送成功' };
  }

  // 手机验证码登录
  async loginByPhone(dto: LoginByPhoneDto) {
    const { phone, code } = dto;

    // 验证验证码
    await this.verifyCode(phone, code);

    // 查找或创建用户
    let user = await this.prisma.user.findUnique({ where: { phone } });
    if (!user) {
      user = await this.prisma.user.create({
        data: {
          phone,
          nickname: `用户${phone.slice(-4)}`,
        },
      });
    }

    // 检查用户状态
    if (user.status !== 'ACTIVE') {
      throw new UnauthorizedException('账号已被禁用');
    }

    // 生成token
    const token = await this.generateToken(user.id);

    return {
      user: this.formatUser(user),
      ...token,
    };
  }

  // 账号密码登录
  async loginByPassword(dto: LoginByPasswordDto) {
    const { phone, password } = dto;

    const user = await this.prisma.user.findUnique({ where: { phone } });
    if (!user) {
      throw new UnauthorizedException('账号或密码错误');
    }

    if (!user.password) {
      throw new UnauthorizedException('该账号未设置密码，请使用验证码登录');
    }

    const isPasswordValid = await bcrypt.compare(password, user.password);
    if (!isPasswordValid) {
      throw new UnauthorizedException('账号或密码错误');
    }

    if (user.status !== 'ACTIVE') {
      throw new UnauthorizedException('账号已被禁用');
    }

    const token = await this.generateToken(user.id);

    return {
      user: this.formatUser(user),
      ...token,
    };
  }

  // 用户注册
  async register(dto: RegisterDto) {
    const { phone, code, password } = dto;

    // 验证验证码
    await this.verifyCode(phone, code);

    // 检查手机号是否已注册
    const existingUser = await this.prisma.user.findUnique({ where: { phone } });
    if (existingUser) {
      throw new BadRequestException('该手机号已注册');
    }

    // 密码加密
    const hashedPassword = await bcrypt.hash(password, 10);

    // 创建用户
    const user = await this.prisma.user.create({
      data: {
        phone,
        password: hashedPassword,
        nickname: `用户${phone.slice(-4)}`,
      },
    });

    const token = await this.generateToken(user.id);

    return {
      user: this.formatUser(user),
      ...token,
    };
  }

  // 刷新token
  async refreshToken(userId: string) {
    const user = await this.prisma.user.findUnique({ where: { id: userId } });
    if (!user || user.status !== 'ACTIVE') {
      throw new UnauthorizedException('用户不存在或已被禁用');
    }

    return this.generateToken(userId);
  }

  // 验证验证码
  private async verifyCode(phone: string, code: string) {
    const codeKey = `${this.CODE_PREFIX}${phone}`;
    const storedCode = await this.redisService.get(codeKey);

    if (!storedCode || storedCode !== code) {
      throw new BadRequestException('验证码错误或已过期');
    }

    // 验证成功后删除验证码
    await this.redisService.del(codeKey);
  }

  // 生成JWT token
  private async generateToken(userId: string) {
    const payload = { sub: userId };
    const accessToken = this.jwtService.sign(payload);
    const expiresIn = this.configService.get('JWT_EXPIRES_IN', '7d');

    return {
      accessToken,
      tokenType: 'Bearer',
      expiresIn,
    };
  }

  // 格式化用户信息
  private formatUser(user: any) {
    return {
      id: user.id,
      phone: user.phone,
      nickname: user.nickname,
      avatar: user.avatar,
      gender: user.gender,
      role: user.role,
    };
  }

  // 验证用户
  async validateUser(userId: string) {
    const user = await this.prisma.user.findUnique({ where: { id: userId } });
    if (!user || user.status !== 'ACTIVE') {
      return null;
    }
    return user;
  }
}
