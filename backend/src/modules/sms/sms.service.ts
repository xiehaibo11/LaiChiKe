import { Injectable, Logger } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { RedisService } from '../../redis/redis.service';
import * as dayjs from 'dayjs';

@Injectable()
export class SmsService {
  private readonly logger = new Logger(SmsService.name);

  constructor(
    private configService: ConfigService,
    private redisService: RedisService,
  ) {}

  // 发送验证码
  async sendCode(phone: string, type: 'LOGIN' | 'REGISTER' | 'RESET_PASSWORD' = 'LOGIN') {
    // 生成6位验证码
    const code = Math.random().toString().slice(2, 8);

    // 存储到Redis，有效期5分钟
    const key = `sms:code:${type}:${phone}`;
    await this.redisService.set(key, code, 300);

    // 发送频率限制，1分钟内只能发送一次
    const limitKey = `sms:limit:${phone}`;
    const isLimited = await this.redisService.exists(limitKey);
    if (isLimited) {
      throw new Error('发送过于频繁，请稍后再试');
    }
    await this.redisService.set(limitKey, '1', 60);

    try {
      // 调用阿里云短信服务
      await this.sendSms(phone, code, type);

      return {
        success: true,
        message: '验证码发送成功',
        // 开发环境返回验证码
        ...(this.configService.get('NODE_ENV') === 'development' && { code }),
      };
    } catch (error) {
      this.logger.error('发送短信失败:', error);
      throw new Error('短信发送失败，请稍后重试');
    }
  }

  // 验证验证码
  async verifyCode(
    phone: string,
    code: string,
    type: 'LOGIN' | 'REGISTER' | 'RESET_PASSWORD' = 'LOGIN',
  ) {
    const key = `sms:code:${type}:${phone}`;
    const storedCode = await this.redisService.get(key);

    if (!storedCode) {
      throw new Error('验证码已过期');
    }

    if (storedCode !== code) {
      throw new Error('验证码错误');
    }

    // 验证成功后删除验证码
    await this.redisService.del(key);
    return true;
  }

  // 调用阿里云短信服务
  private async sendSms(phone: string, code: string, type: string) {
    // TODO: 集成阿里云短信SDK
    const accessKeyId = this.configService.get('ALIYUN_SMS_ACCESS_KEY_ID');
    const accessKeySecret = this.configService.get('ALIYUN_SMS_ACCESS_KEY_SECRET');
    const signName = this.configService.get('ALIYUN_SMS_SIGN_NAME');
    const templateCode = this.configService.get('ALIYUN_SMS_TEMPLATE_CODE');

    // 根据类型获取模板参数
    const templateParam = this.getTemplateParam(code, type);

    // 模拟短信发送
    this.logger.log(`发送短信到 ${phone}: ${code}`);

    return {
      Code: 'OK',
      Message: '发送成功',
      BizId: `biz_${Date.now()}`,
    };
  }

  // 获取模板参数
  private getTemplateParam(code: string, type: string) {
    const templates = {
      LOGIN: { code: 'loginCode', name: '登录' },
      REGISTER: { code: 'registerCode', name: '注册' },
      RESET_PASSWORD: { code: 'resetCode', name: '重置密码' },
    };

    const template = templates[type] || templates.LOGIN;
    return JSON.stringify({
      [template.code]: code,
      product: '来吃客',
    });
  }

  // 发送订单通知
  async sendOrderNotification(phone: string, orderNo: string, merchantName: string) {
    const templateCode = this.configService.get('ALIYUN_SMS_ORDER_TEMPLATE');
    const templateParam = JSON.stringify({
      orderNo,
      merchantName,
      product: '来吃客',
    });

    try {
      // TODO: 调用阿里云短信服务
      this.logger.log(`发送订单通知到 ${phone}: 订单${orderNo}`);
    } catch (error) {
      this.logger.error('发送订单通知失败:', error);
    }
  }

  // 发送预约提醒
  async sendBookingReminder(
    phone: string,
    bookingNo: string,
    merchantName: string,
    bookingTime: string,
  ) {
    const templateCode = this.configService.get('ALIYUN_SMS_BOOKING_TEMPLATE');
    const templateParam = JSON.stringify({
      bookingNo,
      merchantName,
      bookingTime,
      product: '来吃客',
    });

    try {
      // TODO: 调用阿里云短信服务
      this.logger.log(`发送预约提醒到 ${phone}: 预约${bookingNo}`);
    } catch (error) {
      this.logger.error('发送预约提醒失败:', error);
    }
  }

  // 发送营销短信
  async sendMarketingSms(phones: string[], content: string) {
    // 验证营销时间（9:00-21:00）
    const now = dayjs();
    const hour = now.hour();
    if (hour < 9 || hour > 21) {
      throw new Error('营销短信只能在9:00-21:00发送');
    }

    // 批量发送
    const batchSize = 100; // 每批最多100个
    for (let i = 0; i < phones.length; i += batchSize) {
      const batch = phones.slice(i, i + batchSize);

      try {
        // TODO: 调用阿里云批量短信接口
        this.logger.log(`发送营销短信到 ${batch.length} 个号码`);
      } catch (error) {
        this.logger.error('发送营销短信失败:', error);
      }
    }

    return {
      success: true,
      total: phones.length,
      message: '营销短信发送成功',
    };
  }

  // 发送退款通知
  async sendRefundNotification(phone: string, orderNo: string, refundAmount: number) {
    const templateCode = this.configService.get('ALIYUN_SMS_REFUND_TEMPLATE');
    const templateParam = JSON.stringify({
      orderNo,
      refundAmount: refundAmount.toString(),
      product: '来吃客',
    });

    try {
      // TODO: 调用阿里云短信服务
      this.logger.log(`发送退款通知到 ${phone}: 订单${orderNo} 退款${refundAmount}元`);
    } catch (error) {
      this.logger.error('发送退款通知失败:', error);
    }
  }

  // 查询短信发送记录
  async getSmsRecord(
    phone: string,
    startDate?: Date,
    endDate?: Date,
    page = 1,
    pageSize = 10,
  ) {
    // TODO: 从数据库查询短信发送记录
    // 这里需要创建 sms_log 表

    return {
      items: [], // 返回查询结果
      total: 0,
      page,
      pageSize,
      totalPages: 0,
    };
  }
}