import { Controller, Post, Body, Get, Query, UseGuards } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { PaymentService } from './payment.service';
import { CreatePaymentDto, RefundDto } from './dto';
import { Public, CurrentUser } from '../../common/decorators';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';

@ApiTags('payment')
@Controller('payment')
export class PaymentController {
  constructor(private readonly paymentService: PaymentService) {}

  @UseGuards(JwtAuthGuard)
  @Post('create')
  @ApiBearerAuth()
  @ApiOperation({ summary: '创建支付' })
  async createPayment(
    @CurrentUser('id') userId: string,
    @Body() dto: CreatePaymentDto,
  ) {
    return this.paymentService.createPayment(userId, dto);
  }

  @Public()
  @Post('wechat/notify')
  @ApiOperation({ summary: '微信支付回调' })
  async wechatNotify(@Body() dto: any) {
    return this.paymentService.wechatNotify(dto);
  }

  @Public()
  @Post('alipay/notify')
  @ApiOperation({ summary: '支付宝回调' })
  async alipayNotify(@Body() dto: any) {
    return this.paymentService.alipayNotify(dto);
  }

  @UseGuards(JwtAuthGuard)
  @Get('query')
  @ApiBearerAuth()
  @ApiOperation({ summary: '查询支付状态' })
  async queryPayment(@Query('orderId') orderId: string) {
    return this.paymentService.queryPayment(orderId);
  }

  @UseGuards(JwtAuthGuard)
  @Post('refund')
  @ApiBearerAuth()
  @ApiOperation({ summary: '申请退款' })
  async refund(
    @CurrentUser('id') userId: string,
    @Body() dto: RefundDto,
  ) {
    return this.paymentService.refund(userId, dto);
  }

  @Public()
  @Post('refund/notify')
  @ApiOperation({ summary: '退款回调' })
  async refundNotify(@Body() dto: any) {
    return this.paymentService.refundNotify(dto);
  }

  @UseGuards(JwtAuthGuard)
  @Get('refunds')
  @ApiBearerAuth()
  @ApiOperation({ summary: '获取退款列表' })
  async getRefunds(
    @CurrentUser('id') userId: string,
    @Query('page') page?: number,
    @Query('pageSize') pageSize?: number,
  ) {
    return this.paymentService.getRefunds(userId, page, pageSize);
  }
}