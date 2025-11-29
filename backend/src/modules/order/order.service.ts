import { Injectable, NotFoundException, BadRequestException, ForbiddenException } from '@nestjs/common';
import { PrismaService } from '../../prisma/prisma.service';
import {
  CreateOrderDto,
  QueryOrderDto,
  PayOrderDto,
  CreateBookingDto,
  QueryBookingDto,
  UpdateBookingDto,
  CreateReviewDto,
} from './dto';
import { PaginatedResponseDto } from '../../common/dto';
import { Prisma } from '@prisma/client';

@Injectable()
export class OrderService {
  constructor(private prisma: PrismaService) {}

  // 生成订单号
  private generateOrderNo(): string {
    const date = new Date();
    const dateStr = date.toISOString().slice(0, 10).replace(/-/g, '');
    const random = Math.random().toString(36).substring(2, 8).toUpperCase();
    return `ORD${dateStr}${random}`;
  }

  // 生成预约号
  private generateBookingNo(): string {
    const date = new Date();
    const dateStr = date.toISOString().slice(0, 10).replace(/-/g, '');
    const random = Math.random().toString(36).substring(2, 8).toUpperCase();
    return `BK${dateStr}${random}`;
  }

  // === 订单相关 ===

  // 创建订单
  async createOrder(userId: string, dto: CreateOrderDto) {
    const { merchantId, items, remark } = dto;

    // 验证商家
    const merchant = await this.prisma.merchant.findUnique({
      where: { id: merchantId },
    });
    if (!merchant || merchant.status !== 'ACTIVE') {
      throw new BadRequestException('商家不存在或已停业');
    }

    // 获取服务信息并计算总价
    const serviceIds = items.map((item) => item.serviceId);
    const services = await this.prisma.service.findMany({
      where: {
        id: { in: serviceIds },
        merchantId,
        status: 'ACTIVE',
      },
    });

    if (services.length !== items.length) {
      throw new BadRequestException('部分服务不存在或已下架');
    }

    const serviceMap = new Map(services.map((s) => [s.id, s]));
    let totalAmount = 0;

    const orderItems = items.map((item) => {
      const service = serviceMap.get(item.serviceId)!;
      const itemTotal = service.price * item.quantity;
      totalAmount += itemTotal;
      return {
        serviceId: item.serviceId,
        serviceName: service.name,
        quantity: item.quantity,
        price: service.price,
      };
    });

    // 创建订单
    const order = await this.prisma.order.create({
      data: {
        orderNo: this.generateOrderNo(),
        userId,
        merchantId,
        totalAmount,
        remark,
        items: {
          create: orderItems,
        },
      },
      include: {
        items: true,
        merchant: {
          select: { id: true, name: true, logo: true, address: true, phone: true },
        },
      },
    });

    return order;
  }

  // 获取用户订单列表
  async getUserOrders(userId: string, dto: QueryOrderDto) {
    const { page = 1, pageSize = 10, status } = dto;
    const skip = (page - 1) * pageSize;

    const where: Prisma.OrderWhereInput = { userId };
    if (status) {
      where.status = status;
    }

    const [items, total] = await Promise.all([
      this.prisma.order.findMany({
        where,
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          items: true,
          merchant: {
            select: { id: true, name: true, logo: true },
          },
        },
      }),
      this.prisma.order.count({ where }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  // 获取商家订单列表
  async getMerchantOrders(merchantId: string, dto: QueryOrderDto) {
    const { page = 1, pageSize = 10, status } = dto;
    const skip = (page - 1) * pageSize;

    const where: Prisma.OrderWhereInput = { merchantId };
    if (status) {
      where.status = status;
    }

    const [items, total] = await Promise.all([
      this.prisma.order.findMany({
        where,
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          items: true,
          user: {
            select: { id: true, nickname: true, phone: true, avatar: true },
          },
        },
      }),
      this.prisma.order.count({ where }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  // 更新商家订单状态
  async updateMerchantOrderStatus(merchantId: string, orderId: string, status: string) {
    const order = await this.prisma.order.findUnique({ where: { id: orderId } });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    if (order.merchantId !== merchantId) {
      throw new ForbiddenException('无权操作此订单');
    }

    return this.prisma.order.update({
      where: { id: orderId },
      data: { status: status as any },
    });
  }

  // 获取订单详情
  async getOrderDetail(userId: string, orderId: string) {
    const order = await this.prisma.order.findUnique({
      where: { id: orderId },
      include: {
        items: true,
        merchant: {
          select: { id: true, name: true, logo: true, address: true, phone: true },
        },
      },
    });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    if (order.userId !== userId) {
      throw new ForbiddenException('无权查看此订单');
    }

    return order;
  }

  // 支付订单
  async payOrder(userId: string, orderId: string, dto: PayOrderDto) {
    const order = await this.prisma.order.findUnique({ where: { id: orderId } });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    if (order.userId !== userId) {
      throw new ForbiddenException('无权操作此订单');
    }

    if (order.status !== 'PENDING') {
      throw new BadRequestException('订单状态不正确');
    }

    // TODO: 调用支付接口
    // 这里模拟支付成功
    const updatedOrder = await this.prisma.order.update({
      where: { id: orderId },
      data: {
        status: 'PAID',
        payMethod: dto.payMethod,
        payAmount: order.totalAmount,
        payTime: new Date(),
      },
    });

    return updatedOrder;
  }

  // 取消订单
  async cancelOrder(userId: string, orderId: string) {
    const order = await this.prisma.order.findUnique({ where: { id: orderId } });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    if (order.userId !== userId) {
      throw new ForbiddenException('无权操作此订单');
    }

    if (!['PENDING', 'PAID'].includes(order.status)) {
      throw new BadRequestException('当前状态无法取消');
    }

    const updatedOrder = await this.prisma.order.update({
      where: { id: orderId },
      data: { status: 'CANCELLED' },
    });

    // TODO: 如果已支付，触发退款流程

    return updatedOrder;
  }

  // 更新订单状态（商家/管理员）
  async updateOrderStatus(orderId: string, status: string) {
    const order = await this.prisma.order.findUnique({ where: { id: orderId } });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    return this.prisma.order.update({
      where: { id: orderId },
      data: { status: status as any },
    });
  }

  // === 预约相关 ===

  // 创建预约
  async createBooking(userId: string, dto: CreateBookingDto) {
    const { merchantId, bookingDate, ...rest } = dto;

    // 验证商家
    const merchant = await this.prisma.merchant.findUnique({
      where: { id: merchantId },
    });
    if (!merchant || merchant.status !== 'ACTIVE') {
      throw new BadRequestException('商家不存在或已停业');
    }

    const booking = await this.prisma.booking.create({
      data: {
        bookingNo: this.generateBookingNo(),
        userId,
        merchantId,
        bookingDate: new Date(bookingDate),
        ...rest,
      },
      include: {
        merchant: {
          select: { id: true, name: true, logo: true, address: true, phone: true },
        },
      },
    });

    return booking;
  }

  // 获取用户预约列表
  async getUserBookings(userId: string, dto: QueryBookingDto) {
    const { page = 1, pageSize = 10, status } = dto;
    const skip = (page - 1) * pageSize;

    const where: Prisma.BookingWhereInput = { userId };
    if (status) {
      where.status = status;
    }

    const [items, total] = await Promise.all([
      this.prisma.booking.findMany({
        where,
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          merchant: {
            select: { id: true, name: true, logo: true, address: true },
          },
        },
      }),
      this.prisma.booking.count({ where }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }

  // 获取预约详情
  async getBookingDetail(userId: string, bookingId: string) {
    const booking = await this.prisma.booking.findUnique({
      where: { id: bookingId },
      include: {
        merchant: {
          select: { id: true, name: true, logo: true, address: true, phone: true },
        },
      },
    });

    if (!booking) {
      throw new NotFoundException('预约不存在');
    }

    if (booking.userId !== userId) {
      throw new ForbiddenException('无权查看此预约');
    }

    return booking;
  }

  // 更新预约
  async updateBooking(userId: string, bookingId: string, dto: UpdateBookingDto) {
    const booking = await this.prisma.booking.findUnique({ where: { id: bookingId } });

    if (!booking) {
      throw new NotFoundException('预约不存在');
    }

    if (booking.userId !== userId) {
      throw new ForbiddenException('无权操作此预约');
    }

    if (booking.status !== 'PENDING') {
      throw new BadRequestException('当前状态无法修改');
    }

    const data: any = { ...dto };
    if (dto.bookingDate) {
      data.bookingDate = new Date(dto.bookingDate);
    }

    return this.prisma.booking.update({
      where: { id: bookingId },
      data,
    });
  }

  // 取消预约
  async cancelBooking(userId: string, bookingId: string) {
    const booking = await this.prisma.booking.findUnique({ where: { id: bookingId } });

    if (!booking) {
      throw new NotFoundException('预约不存在');
    }

    if (booking.userId !== userId) {
      throw new ForbiddenException('无权操作此预约');
    }

    if (!['PENDING', 'CONFIRMED'].includes(booking.status)) {
      throw new BadRequestException('当前状态无法取消');
    }

    return this.prisma.booking.update({
      where: { id: bookingId },
      data: { status: 'CANCELLED' },
    });
  }

  // === 评价相关 ===

  // 创建评价
  async createReview(userId: string, dto: CreateReviewDto) {
    const { merchantId, rating, content, images } = dto;

    // 验证商家
    const merchant = await this.prisma.merchant.findUnique({
      where: { id: merchantId },
    });
    if (!merchant) {
      throw new NotFoundException('商家不存在');
    }

    // 创建评价
    const review = await this.prisma.review.create({
      data: {
        userId,
        merchantId,
        rating,
        content,
        images,
      },
    });

    // 更新商家评分
    const stats = await this.prisma.review.aggregate({
      where: { merchantId },
      _avg: { rating: true },
      _count: true,
    });

    await this.prisma.merchant.update({
      where: { id: merchantId },
      data: {
        rating: stats._avg.rating || 5,
        reviewCount: stats._count,
      },
    });

    return review;
  }

  // 获取用户评价列表
  async getUserReviews(userId: string, page = 1, pageSize = 10) {
    const skip = (page - 1) * pageSize;

    const [items, total] = await Promise.all([
      this.prisma.review.findMany({
        where: { userId },
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          merchant: {
            select: { id: true, name: true, logo: true },
          },
        },
      }),
      this.prisma.review.count({ where: { userId } }),
    ]);

    return new PaginatedResponseDto(items, total, page, pageSize);
  }
}
