import { Injectable } from '@nestjs/common';
import { PrismaService } from '../../prisma/prisma.service';
import {
  QueryUsersDto,
  QueryMerchantsDto,
  QueryOrdersDto,
  UpdateUserStatusDto,
  AuditMerchantDto,
  StatisticsQueryDto,
} from './dto';
import { PaginatedResponseDto } from '../../common/dto';
import { Prisma } from '@prisma/client';

@Injectable()
export class AdminService {
  constructor(private prisma: PrismaService) {}

  // === 控制台数据 ===

  async getDashboard() {
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    const [
      totalUsers,
      todayUsers,
      totalMerchants,
      activeMerchants,
      pendingMerchants,
      totalOrders,
      todayOrders,
      totalRevenue,
      todayRevenue,
    ] = await Promise.all([
      this.prisma.user.count(),
      this.prisma.user.count({ where: { createdAt: { gte: today } } }),
      this.prisma.merchant.count(),
      this.prisma.merchant.count({ where: { status: 'ACTIVE' } }),
      this.prisma.merchant.count({ where: { status: 'PENDING' } }),
      this.prisma.order.count(),
      this.prisma.order.count({ where: { createdAt: { gte: today } } }),
      this.prisma.order.aggregate({
        where: { status: { in: ['PAID', 'CONFIRMED', 'COMPLETED'] } },
        _sum: { payAmount: true },
      }),
      this.prisma.order.aggregate({
        where: {
          status: { in: ['PAID', 'CONFIRMED', 'COMPLETED'] },
          createdAt: { gte: today },
        },
        _sum: { payAmount: true },
      }),
    ]);

    return {
      users: {
        total: totalUsers,
        today: todayUsers,
      },
      merchants: {
        total: totalMerchants,
        active: activeMerchants,
        pending: pendingMerchants,
      },
      orders: {
        total: totalOrders,
        today: todayOrders,
      },
      revenue: {
        total: totalRevenue._sum.payAmount || 0,
        today: todayRevenue._sum.payAmount || 0,
      },
    };
  }

  // === 销售统计 ===

  async getSalesStatistics(dto: StatisticsQueryDto) {
    const { startDate, endDate } = dto;

    const where: Prisma.OrderWhereInput = {
      status: { in: ['PAID', 'CONFIRMED', 'COMPLETED'] },
    };

    if (startDate) {
      where.createdAt = { ...where.createdAt as object, gte: new Date(startDate) };
    }
    if (endDate) {
      where.createdAt = { ...where.createdAt as object, lte: new Date(endDate) };
    }

    // 获取订单数据
    const orders = await this.prisma.order.findMany({
      where,
      select: {
        payAmount: true,
        createdAt: true,
      },
      orderBy: { createdAt: 'asc' },
    });

    // 按日期分组统计
    const dailyStats = new Map<string, { count: number; amount: number }>();
    orders.forEach((order) => {
      const date = order.createdAt.toISOString().slice(0, 10);
      const current = dailyStats.get(date) || { count: 0, amount: 0 };
      dailyStats.set(date, {
        count: current.count + 1,
        amount: current.amount + (order.payAmount || 0),
      });
    });

    const chartData = Array.from(dailyStats.entries()).map(([date, stats]) => ({
      date,
      orderCount: stats.count,
      amount: stats.amount,
    }));

    // 总计
    const totalAmount = orders.reduce((sum, o) => sum + (o.payAmount || 0), 0);

    return {
      total: {
        orderCount: orders.length,
        amount: totalAmount,
      },
      chartData,
    };
  }

  // === 用户统计 ===

  async getUserStatistics(dto: StatisticsQueryDto) {
    const { startDate, endDate } = dto;

    const where: Prisma.UserWhereInput = {};

    if (startDate) {
      where.createdAt = { ...where.createdAt as object, gte: new Date(startDate) };
    }
    if (endDate) {
      where.createdAt = { ...where.createdAt as object, lte: new Date(endDate) };
    }

    const users = await this.prisma.user.findMany({
      where,
      select: { createdAt: true },
      orderBy: { createdAt: 'asc' },
    });

    // 按日期分组
    const dailyStats = new Map<string, number>();
    users.forEach((user) => {
      const date = user.createdAt.toISOString().slice(0, 10);
      dailyStats.set(date, (dailyStats.get(date) || 0) + 1);
    });

    const chartData = Array.from(dailyStats.entries()).map(([date, count]) => ({
      date,
      count,
    }));

    return {
      total: users.length,
      chartData,
    };
  }

  // === 用户管理 ===

  async getUsers(dto: QueryUsersDto) {
    const { page = 1, pageSize = 10, keyword, status } = dto;
    const skip = (page - 1) * pageSize;

    const where: Prisma.UserWhereInput = {};

    if (keyword) {
      where.OR = [
        { phone: { contains: keyword } },
        { nickname: { contains: keyword, mode: 'insensitive' } },
      ];
    }

    if (status) {
      where.status = status;
    }

    const [items, total] = await Promise.all([
      this.prisma.user.findMany({
        where,
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        select: {
          id: true,
          phone: true,
          nickname: true,
          avatar: true,
          gender: true,
          status: true,
          role: true,
          createdAt: true,
        },
      }),
      this.prisma.user.count({ where }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  async updateUserStatus(userId: string, dto: UpdateUserStatusDto) {
    return this.prisma.user.update({
      where: { id: userId },
      data: { status: dto.status },
    });
  }

  // === 商家管理 ===

  async getMerchants(dto: QueryMerchantsDto) {
    const { page = 1, pageSize = 10, keyword, status, categoryId } = dto;
    const skip = (page - 1) * pageSize;

    const where: Prisma.MerchantWhereInput = {};

    if (keyword) {
      where.OR = [
        { name: { contains: keyword, mode: 'insensitive' } },
        { phone: { contains: keyword } },
      ];
    }

    if (status) {
      where.status = status;
    }

    if (categoryId) {
      where.categoryId = categoryId;
    }

    const [items, total] = await Promise.all([
      this.prisma.merchant.findMany({
        where,
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          category: { select: { id: true, name: true } },
        },
      }),
      this.prisma.merchant.count({ where }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  async getPendingMerchants(dto: { page?: number; pageSize?: number }) {
    const { page = 1, pageSize = 10 } = dto;
    const skip = (page - 1) * pageSize;

    const where: Prisma.MerchantWhereInput = { status: 'PENDING' };

    const [items, total] = await Promise.all([
      this.prisma.merchant.findMany({
        where,
        skip,
        take: pageSize,
        orderBy: { createdAt: 'asc' },
        include: {
          category: { select: { id: true, name: true } },
        },
      }),
      this.prisma.merchant.count({ where }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  async auditMerchant(merchantId: string, dto: AuditMerchantDto) {
    return this.prisma.merchant.update({
      where: { id: merchantId },
      data: { status: dto.status },
    });
  }

  // === 订单管理 ===

  async getOrders(dto: QueryOrdersDto) {
    const { page = 1, pageSize = 10, orderNo, status, startDate, endDate } = dto;
    const skip = (page - 1) * pageSize;

    const where: Prisma.OrderWhereInput = {};

    if (orderNo) {
      where.orderNo = { contains: orderNo };
    }

    if (status) {
      where.status = status;
    }

    if (startDate) {
      where.createdAt = { ...where.createdAt as object, gte: new Date(startDate) };
    }
    if (endDate) {
      where.createdAt = { ...where.createdAt as object, lte: new Date(endDate) };
    }

    const [items, total] = await Promise.all([
      this.prisma.order.findMany({
        where,
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          user: { select: { id: true, phone: true, nickname: true } },
          merchant: { select: { id: true, name: true } },
          items: true,
        },
      }),
      this.prisma.order.count({ where }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }
}
