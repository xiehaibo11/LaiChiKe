import {
  Controller,
  Get,
  Post,
  Put,
  Delete,
  Body,
  Param,
  Query,
  UseGuards,
} from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { OrderService } from './order.service';
import {
  CreateOrderDto,
  QueryOrderDto,
  PayOrderDto,
  CreateBookingDto,
  QueryBookingDto,
  UpdateBookingDto,
  CreateReviewDto,
} from './dto';
import { PaginationDto } from '../../common/dto';
import { CurrentUser } from '../../common/decorators';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';

@ApiTags('orders')
@ApiBearerAuth()
@UseGuards(JwtAuthGuard)
@Controller()
export class OrderController {
  constructor(private readonly orderService: OrderService) {}

  // === 订单相关 ===

  @Post('orders')
  @ApiOperation({ summary: '创建订单' })
  async createOrder(
    @CurrentUser('id') userId: string,
    @Body() dto: CreateOrderDto,
  ) {
    return this.orderService.createOrder(userId, dto);
  }

  @Get('orders')
  @ApiOperation({ summary: '获取订单列表' })
  async getUserOrders(
    @CurrentUser('id') userId: string,
    @Query() dto: QueryOrderDto,
  ) {
    return this.orderService.getUserOrders(userId, dto);
  }

  @Get('orders/:id')
  @ApiOperation({ summary: '获取订单详情' })
  async getOrderDetail(
    @CurrentUser('id') userId: string,
    @Param('id') orderId: string,
  ) {
    return this.orderService.getOrderDetail(userId, orderId);
  }

  @Post('orders/:id/pay')
  @ApiOperation({ summary: '支付订单' })
  async payOrder(
    @CurrentUser('id') userId: string,
    @Param('id') orderId: string,
    @Body() dto: PayOrderDto,
  ) {
    return this.orderService.payOrder(userId, orderId, dto);
  }

  @Post('orders/:id/cancel')
  @ApiOperation({ summary: '取消订单' })
  async cancelOrder(
    @CurrentUser('id') userId: string,
    @Param('id') orderId: string,
  ) {
    return this.orderService.cancelOrder(userId, orderId);
  }

  // === 预约相关 ===

  @Post('bookings')
  @ApiOperation({ summary: '创建预约' })
  async createBooking(
    @CurrentUser('id') userId: string,
    @Body() dto: CreateBookingDto,
  ) {
    return this.orderService.createBooking(userId, dto);
  }

  @Get('bookings')
  @ApiOperation({ summary: '获取预约列表' })
  async getUserBookings(
    @CurrentUser('id') userId: string,
    @Query() dto: QueryBookingDto,
  ) {
    return this.orderService.getUserBookings(userId, dto);
  }

  @Get('bookings/:id')
  @ApiOperation({ summary: '获取预约详情' })
  async getBookingDetail(
    @CurrentUser('id') userId: string,
    @Param('id') bookingId: string,
  ) {
    return this.orderService.getBookingDetail(userId, bookingId);
  }

  @Put('bookings/:id')
  @ApiOperation({ summary: '更新预约' })
  async updateBooking(
    @CurrentUser('id') userId: string,
    @Param('id') bookingId: string,
    @Body() dto: UpdateBookingDto,
  ) {
    return this.orderService.updateBooking(userId, bookingId, dto);
  }

  @Post('bookings/:id/cancel')
  @ApiOperation({ summary: '取消预约' })
  async cancelBooking(
    @CurrentUser('id') userId: string,
    @Param('id') bookingId: string,
  ) {
    return this.orderService.cancelBooking(userId, bookingId);
  }

  // === 评价相关 ===

  @Post('reviews')
  @ApiOperation({ summary: '创建评价' })
  async createReview(
    @CurrentUser('id') userId: string,
    @Body() dto: CreateReviewDto,
  ) {
    return this.orderService.createReview(userId, dto);
  }

  @Get('reviews')
  @ApiOperation({ summary: '获取我的评价' })
  async getUserReviews(
    @CurrentUser('id') userId: string,
    @Query() dto: PaginationDto,
  ) {
    return this.orderService.getUserReviews(userId, dto.page, dto.pageSize);
  }
}
