import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import {
  IsString,
  IsOptional,
  IsEnum,
  IsNumber,
  IsArray,
  IsNotEmpty,
  IsDateString,
  ValidateNested,
  ArrayMinSize,
  Min,
  Matches,
} from 'class-validator';
import { Type } from 'class-transformer';
import { OrderStatus, BookingStatus, PayMethod } from '@prisma/client';
import { PaginationDto } from '../../../common/dto';

// 订单项
export class OrderItemDto {
  @ApiProperty({ description: '服务ID' })
  @IsNotEmpty()
  @IsString()
  serviceId: string;

  @ApiProperty({ description: '数量', default: 1 })
  @IsNumber()
  @Min(1)
  quantity: number;
}

// 创建订单
export class CreateOrderDto {
  @ApiProperty({ description: '商家ID' })
  @IsNotEmpty()
  @IsString()
  merchantId: string;

  @ApiProperty({ description: '订单项', type: [OrderItemDto] })
  @IsArray()
  @ArrayMinSize(1)
  @ValidateNested({ each: true })
  @Type(() => OrderItemDto)
  items: OrderItemDto[];

  @ApiPropertyOptional({ description: '备注' })
  @IsOptional()
  @IsString()
  remark?: string;
}

// 查询订单
export class QueryOrderDto extends PaginationDto {
  @ApiPropertyOptional({ description: '订单状态', enum: OrderStatus })
  @IsOptional()
  @IsEnum(OrderStatus)
  status?: OrderStatus;
}

// 支付订单
export class PayOrderDto {
  @ApiProperty({ description: '支付方式', enum: PayMethod })
  @IsNotEmpty()
  @IsEnum(PayMethod)
  payMethod: PayMethod;
}

// 创建预约
export class CreateBookingDto {
  @ApiProperty({ description: '商家ID' })
  @IsNotEmpty()
  @IsString()
  merchantId: string;

  @ApiProperty({ description: '预约日期', example: '2024-01-15' })
  @IsNotEmpty()
  @IsDateString()
  bookingDate: string;

  @ApiProperty({ description: '预约时间', example: '14:00' })
  @IsNotEmpty()
  @Matches(/^([01]\d|2[0-3]):([0-5]\d)$/, { message: '时间格式不正确' })
  bookingTime: string;

  @ApiPropertyOptional({ description: '人数', default: 1 })
  @IsOptional()
  @IsNumber()
  @Min(1)
  personCount?: number;

  @ApiProperty({ description: '联系人姓名' })
  @IsNotEmpty()
  @IsString()
  contactName: string;

  @ApiProperty({ description: '联系电话' })
  @IsNotEmpty()
  @Matches(/^1[3-9]\d{9}$/, { message: '手机号格式不正确' })
  contactPhone: string;

  @ApiPropertyOptional({ description: '备注' })
  @IsOptional()
  @IsString()
  remark?: string;
}

// 查询预约
export class QueryBookingDto extends PaginationDto {
  @ApiPropertyOptional({ description: '预约状态', enum: BookingStatus })
  @IsOptional()
  @IsEnum(BookingStatus)
  status?: BookingStatus;
}

// 更新预约
export class UpdateBookingDto {
  @ApiPropertyOptional({ description: '预约日期' })
  @IsOptional()
  @IsDateString()
  bookingDate?: string;

  @ApiPropertyOptional({ description: '预约时间' })
  @IsOptional()
  @Matches(/^([01]\d|2[0-3]):([0-5]\d)$/, { message: '时间格式不正确' })
  bookingTime?: string;

  @ApiPropertyOptional({ description: '人数' })
  @IsOptional()
  @IsNumber()
  @Min(1)
  personCount?: number;

  @ApiPropertyOptional({ description: '联系人姓名' })
  @IsOptional()
  @IsString()
  contactName?: string;

  @ApiPropertyOptional({ description: '联系电话' })
  @IsOptional()
  @Matches(/^1[3-9]\d{9}$/, { message: '手机号格式不正确' })
  contactPhone?: string;

  @ApiPropertyOptional({ description: '备注' })
  @IsOptional()
  @IsString()
  remark?: string;
}

// 创建评价
export class CreateReviewDto {
  @ApiProperty({ description: '商家ID' })
  @IsNotEmpty()
  @IsString()
  merchantId: string;

  @ApiProperty({ description: '评分 1-5' })
  @IsNumber()
  @Min(1)
  rating: number;

  @ApiPropertyOptional({ description: '评价内容' })
  @IsOptional()
  @IsString()
  content?: string;

  @ApiPropertyOptional({ description: '图片列表', type: [String] })
  @IsOptional()
  @IsArray()
  @IsString({ each: true })
  images?: string[];
}
