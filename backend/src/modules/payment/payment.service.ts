import { Injectable, BadRequestException, NotFoundException } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { PrismaService } from '../../prisma/prisma.service';
import { CreatePaymentDto, PaymentCallbackDto, RefundDto } from './dto';
import { PayMethod, OrderStatus } from '@prisma/client';

@Injectable()
export class PaymentService {
  constructor(
    private prisma: PrismaService,
    private configService: ConfigService,
  ) {}

  // 创建支付订单
  async createPayment(userId: string, dto: CreatePaymentDto) {
    const { orderId, payMethod, returnUrl } = dto;

    // 验证订单
    const order = await this.prisma.order.findUnique({
      where: { id: orderId },
      include: { merchant: true },
    });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    if (order.userId !== userId) {
      throw new BadRequestException('无权操作此订单');
    }

    if (order.status !== OrderStatus.PENDING) {
      throw new BadRequestException('订单状态不正确');
    }

    // 根据支付方式创建支付
    switch (payMethod) {
      case PayMethod.WECHAT:
        return this.createWechatPayment(order, returnUrl);
      case PayMethod.ALIPAY:
        return this.createAlipayPayment(order, returnUrl);
      default:
        throw new BadRequestException('不支持的支付方式');
    }
  }

  // 微信支付
  private async createWechatPayment(order: any, returnUrl: string) {
    // TODO: 集成微信支付SDK
    const paymentParams = {
      appid: this.configService.get('WECHAT_APP_ID'),
      mch_id: this.configService.get('WECHAT_MCH_ID'),
      description: `来吃客-${order.merchant.name}`,
      out_trade_no: order.orderNo,
      notify_url: `${this.configService.get('API_BASE_URL')}/payment/wechat/notify`,
      total_fee: Math.round(order.totalAmount * 100), // 分
      trade_type: 'JSAPI',
      //openid: 'user_openid', // 需要从用户表中获取
    };

    // 模拟微信支付返回
    return {
      payMethod: PayMethod.WECHAT,
      paymentId: `wx_${Date.now()}`,
      prepayId: `prepay_${Date.now()}`,
      paySign: 'mock_sign',
      timeStamp: Math.floor(Date.now() / 1000).toString(),
      nonceStr: Math.random().toString(36).substring(2),
      package: 'prepay_id=wx' + paymentParams.out_trade_no,
      signType: 'RSA',
    };
  }

  // 支付宝支付
  private async createAlipayPayment(order: any, returnUrl: string) {
    // TODO: 集成支付宝SDK
    const paymentParams = {
      app_id: this.configService.get('ALIPAY_APP_ID'),
      method: 'alipay.trade.create',
      format: 'JSON',
      charset: 'utf-8',
      sign_type: 'RSA2',
      timestamp: new Date().toISOString(),
      version: '1.0',
      notify_url: `${this.configService.get('API_BASE_URL')}/payment/alipay/notify`,
      return_url: returnUrl,
      biz_content: JSON.stringify({
        out_trade_no: order.orderNo,
        product_code: 'QUICK_MSECURITY_PAY',
        total_amount: order.totalAmount.toString(),
        subject: `来吃客-${order.merchant.name}`,
      }),
    };

    // 模拟支付宝返回
    return {
      payMethod: PayMethod.ALIPAY,
      paymentId: `ali_${Date.now()}`,
      form: '<form>...</form>', // 支付宝表单
    };
  }

  // 微信支付回调
  async wechatNotify(dto: PaymentCallbackDto) {
    // TODO: 验证微信支付签名
    const { out_trade_no, transaction_id, total_fee } = dto;

    const order = await this.prisma.order.findUnique({
      where: { orderNo: out_trade_no },
    });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    if (order.status !== OrderStatus.PENDING) {
      throw new BadRequestException('订单已处理');
    }

    // 验证金额
    if (Math.round(order.totalAmount * 100) !== total_fee) {
      throw new BadRequestException('金额不匹配');
    }

    // 更新订单状态
    const updatedOrder = await this.prisma.order.update({
      where: { id: order.id },
      data: {
        status: OrderStatus.PAID,
        payMethod: PayMethod.WECHAT,
        payAmount: order.totalAmount,
        payTime: new Date(),
      },
    });

    // 记录支付日志
    await this.prisma.paymentLog.create({
      data: {
        orderId: order.id,
        paymentId: transaction_id,
        payMethod: PayMethod.WECHAT,
        amount: order.totalAmount,
        status: 'SUCCESS',
        rawData: JSON.stringify(dto),
      },
    });

    return { code: 'SUCCESS', message: '成功' };
  }

  // 支付宝回调
  async alipayNotify(dto: PaymentCallbackDto) {
    // TODO: 验证支付宝签名
    const { out_trade_no, trade_no, total_amount } = dto;

    const order = await this.prisma.order.findUnique({
      where: { orderNo: out_trade_no },
    });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    if (order.status !== OrderStatus.PENDING) {
      throw new BadRequestException('订单已处理');
    }

    // 验证金额
    if (parseFloat(total_amount) !== order.totalAmount) {
      throw new BadRequestException('金额不匹配');
    }

    // 更新订单状态
    const updatedOrder = await this.prisma.order.update({
      where: { id: order.id },
      data: {
        status: OrderStatus.PAID,
        payMethod: PayMethod.ALIPAY,
        payAmount: order.totalAmount,
        payTime: new Date(),
      },
    });

    // 记录支付日志
    await this.prisma.paymentLog.create({
      data: {
        orderId: order.id,
        paymentId: trade_no,
        payMethod: PayMethod.ALIPAY,
        amount: order.totalAmount,
        status: 'SUCCESS',
        rawData: JSON.stringify(dto),
      },
    });

    return { code: 'SUCCESS', message: '成功' };
  }

  // 查询支付状态
  async queryPayment(orderId: string) {
    const order = await this.prisma.order.findUnique({
      where: { id: orderId },
      select: {
        id: true,
        orderNo: true,
        status: true,
        payMethod: true,
        payAmount: true,
        payTime: true,
      },
    });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    // 如果订单还在待支付，查询第三方支付状态
    if (order.status === OrderStatus.PENDING) {
      // TODO: 调用微信/支付宝查询接口
    }

    return order;
  }

  // 申请退款
  async refund(userId: string, dto: RefundDto) {
    const { orderId, reason } = dto;

    const order = await this.prisma.order.findUnique({
      where: { id: orderId },
    });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    if (order.userId !== userId) {
      throw new BadRequestException('无权操作此订单');
    }

    if (!['PAID', 'CONFIRMED'].includes(order.status)) {
      throw new BadRequestException('订单状态不支持退款');
    }

    // 检查是否已有退款申请
    const existingRefund = await this.prisma.refund.findFirst({
      where: { orderId },
    });

    if (existingRefund) {
      throw new BadRequestException('已有退款申请');
    }

    // 创建退款申请
    const refund = await this.prisma.refund.create({
      data: {
        orderId,
        reason,
        amount: order.payAmount || order.totalAmount,
        status: 'PENDING',
      },
    });

    // TODO: 调用微信/支付宝退款接口

    // 更新订单状态
    await this.prisma.order.update({
      where: { id: orderId },
      data: { status: OrderStatus.REFUNDED },
    });

    return refund;
  }

  // 退款回调
  async refundNotify(dto: any) {
    const { out_trade_no, refund_id, refund_fee } = dto;

    const order = await this.prisma.order.findUnique({
      where: { orderNo: out_trade_no },
    });

    if (!order) {
      throw new NotFoundException('订单不存在');
    }

    // 更新退款状态
    await this.prisma.refund.updateMany({
      where: { orderId: order.id },
      data: {
        status: 'SUCCESS',
        refundId: refund_id,
        refundAmount: parseFloat(refund_fee) / 100,
        refundTime: new Date(),
      },
    });

    return { code: 'SUCCESS', message: '成功' };
  }

  // 获取退款列表
  async getRefunds(userId: string, page = 1, pageSize = 10) {
    const skip = (page - 1) * pageSize;

    const [items, total] = await Promise.all([
      this.prisma.refund.findMany({
        where: { order: { userId } },
        skip,
        take: pageSize,
        orderBy: { createdAt: 'desc' },
        include: {
          order: {
            select: {
              orderNo: true,
              merchant: { select: { name: true } },
            },
          },
        },
      }),
      this.prisma.refund.count({
        where: { order: { userId } },
      }),
    ]);

    return {
      items,
      total,
      page,
      pageSize,
      totalPages: Math.ceil(total / pageSize),
    };
  }
}