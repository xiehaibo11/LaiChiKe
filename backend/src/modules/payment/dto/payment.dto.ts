import { ApiProperty } from '@nestjs/swagger';
import { IsNotEmpty, IsString, IsEnum, IsOptional, IsNumber, Min } from 'class-validator';
import { PayMethod } from '@prisma/client';

export class CreatePaymentDto {
  @ApiProperty({ description: '订单ID' })
  @IsNotEmpty()
  @IsString()
  orderId: string;

  @ApiProperty({ description: '支付方式', enum: PayMethod })
  @IsEnum(PayMethod)
  payMethod: PayMethod;

  @ApiProperty({ description: '回调地址', required: false })
  @IsOptional()
  @IsString()
  returnUrl?: string;
}

export class PaymentCallbackDto {
  @ApiProperty({ description: '商户订单号' })
  @IsString()
  out_trade_no: string;

  @ApiProperty({ description: '交易号' })
  @IsString()
  transaction_id?: string;

  @ApiProperty({ description: '支付金额(分)' })
  @IsNumber()
  total_fee?: number;

  @ApiProperty({ description: '支付金额(元)' })
  @IsString()
  total_amount?: string;

  @ApiProperty({ description: '支付宝交易号' })
  @IsString()
  trade_no?: string;
}

export class RefundDto {
  @ApiProperty({ description: '订单ID' })
  @IsNotEmpty()
  @IsString()
  orderId: string;

  @ApiProperty({ description: '退款原因' })
  @IsNotEmpty()
  @IsString()
  reason: string;
}