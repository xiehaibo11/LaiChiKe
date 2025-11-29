import { Controller, Post, Body, Get, Query, UseGuards } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { SmsService } from './sms.service';
import { SendCodeDto, SendSmsDto, SendMarketingSmsDto } from './dto';
import { Public, CurrentUser, Roles } from '../../common/decorators';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';
import { RolesGuard } from '../../common/guards/roles.guard';
import { UserRole } from '@prisma/client';

@ApiTags('sms')
@Controller('sms')
export class SmsController {
  constructor(private readonly smsService: SmsService) {}

  @Public()
  @Post('send-code')
  @ApiOperation({ summary: '发送验证码' })
  async sendCode(@Body() dto: SendCodeDto) {
    return this.smsService.sendCode(dto.phone, dto.type);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.ADMIN, UserRole.MERCHANT)
  @Post('send-notification')
  @ApiBearerAuth()
  @ApiOperation({ summary: '发送通知短信' })
  async sendNotification(@Body() dto: SendSmsDto) {
    switch (dto.type) {
      case 'ORDER':
        return this.smsService.sendOrderNotification(
          dto.phone,
          dto.orderNo,
          dto.merchantName,
        );
      case 'BOOKING':
        return this.smsService.sendBookingReminder(
          dto.phone,
          dto.bookingNo,
          dto.merchantName,
          dto.bookingTime,
        );
      case 'REFUND':
        return this.smsService.sendRefundNotification(
          dto.phone,
          dto.orderNo,
          dto.refundAmount,
        );
      default:
        throw new Error('不支持的通知类型');
    }
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.ADMIN)
  @Post('send-marketing')
  @ApiBearerAuth()
  @ApiOperation({ summary: '发送营销短信' })
  async sendMarketingSms(@Body() dto: SendMarketingSmsDto) {
    return this.smsService.sendMarketingSms(dto.phones, dto.content);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.ADMIN)
  @Get('records')
  @ApiBearerAuth()
  @ApiOperation({ summary: '获取短信记录' })
  async getSmsRecords(
    @Query('phone') phone: string,
    @Query('startDate') startDate?: string,
    @Query('endDate') endDate?: string,
    @Query('page') page?: number,
    @Query('pageSize') pageSize?: number,
  ) {
    return this.smsService.getSmsRecord(
      phone,
      startDate ? new Date(startDate) : undefined,
      endDate ? new Date(endDate) : undefined,
      page,
      pageSize,
    );
  }
}