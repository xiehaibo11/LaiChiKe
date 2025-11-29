import { ApiProperty } from '@nestjs/swagger';
import { IsNotEmpty, IsString, IsArray, IsEnum, IsOptional, IsNumber } from 'class-validator';
import { CodeType } from '@prisma/client';

export class SendCodeDto {
  @ApiProperty({ description: '手机号码' })
  @IsNotEmpty()
  @Matches(/^1[3-9]\d{9}$/, { message: '手机号格式不正确' })
  phone: string;

  @ApiProperty({ description: '验证码类型', enum: CodeType, required: false })
  @IsOptional()
  @IsEnum(CodeType)
  type?: CodeType = CodeType.LOGIN;
}

export class SendSmsDto {
  @ApiProperty({ description: '手机号码' })
  @IsNotEmpty()
  @IsString()
  phone: string;

  @ApiProperty({ description: '短信类型', enum: ['ORDER', 'BOOKING', 'REFUND'] })
  @IsEnum(['ORDER', 'BOOKING', 'REFUND'])
  type: string;

  @ApiProperty({ description: '订单号', required: false })
  @IsOptional()
  @IsString()
  orderNo?: string;

  @ApiProperty({ description: '预约号', required: false })
  @IsOptional()
  @IsString()
  bookingNo?: string;

  @ApiProperty({ description: '商家名称', required: false })
  @IsOptional()
  @IsString()
  merchantName?: string;

  @ApiProperty({ description: '预约时间', required: false })
  @IsOptional()
  @IsString()
  bookingTime?: string;

  @ApiProperty({ description: '退款金额', required: false })
  @IsOptional()
  @IsNumber()
  refundAmount?: number;
}

export class SendMarketingSmsDto {
  @ApiProperty({ description: '手机号列表', type: [String] })
  @IsNotEmpty()
  @IsArray()
  @IsString({ each: true })
  phones: string[];

  @ApiProperty({ description: '短信内容' })
  @IsNotEmpty()
  @IsString()
  content: string;
}