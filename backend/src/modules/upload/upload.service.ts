import { Injectable, BadRequestException } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { PrismaService } from '../../prisma/prisma.service';
import * as OSS from 'ali-oss';

@Injectable()
export class UploadService {
  private client: OSS;

  constructor(
    private configService: ConfigService,
    private prisma: PrismaService,
  ) {
    this.client = new OSS({
      region: this.configService.get('OSS_REGION', 'oss-cn-hangzhou'),
      accessKeyId: this.configService.get('OSS_ACCESS_KEY_ID'),
      accessKeySecret: this.configService.get('OSS_ACCESS_KEY_SECRET'),
      bucket: this.configService.get('OSS_BUCKET'),
    });
  }

  // 上传单个文件
  async uploadFile(file: Express.Multer.File, folder = 'uploads') {
    // 验证文件类型
    const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
    if (!allowedTypes.includes(file.mimetype)) {
      throw new BadRequestException('不支持的文件类型');
    }

    // 验证文件大小（5MB）
    const maxSize = 5 * 1024 * 1024;
    if (file.size > maxSize) {
      throw new BadRequestException('文件大小不能超过5MB');
    }

    // 生成文件名
    const ext = file.originalname.split('.').pop();
    const filename = `${folder}/${Date.now()}_${Math.random().toString(36).substring(2)}.${ext}`;

    try {
      // 上传到阿里云OSS
      const result = await this.client.put(filename, file.buffer, {
        headers: {
          'Content-Type': file.mimetype,
        },
      });

      // 返回文件URL
      return {
        url: result.url,
        filename: result.name,
        size: file.size,
        mimetype: file.mimetype,
      };
    } catch (error) {
      throw new BadRequestException('文件上传失败');
    }
  }

  // 上传多个文件
  async uploadFiles(files: Express.Multer.File[], folder = 'uploads') {
    if (!files || files.length === 0) {
      throw new BadRequestException('请选择文件');
    }

    const uploadPromises = files.map(file => this.uploadFile(file, folder));
    const results = await Promise.all(uploadPromises);

    return {
      urls: results.map(r => r.url),
      files: results,
    };
  }

  // 上传商家图片
  async uploadMerchantImages(
    merchantId: string,
    files: Express.Multer.File[],
    type: 'logo' | 'images' = 'images',
  ) {
    // 验证商家是否存在
    const merchant = await this.prisma.merchant.findUnique({
      where: { id: merchantId },
    });

    if (!merchant) {
      throw new BadRequestException('商家不存在');
    }

    const folder = `merchants/${merchantId}/${type}`;
    const result = await this.uploadFiles(files, folder);

    if (type === 'logo' && result.urls.length > 0) {
      // 更新商家logo
      await this.prisma.merchant.update({
        where: { id: merchantId },
        data: { logo: result.urls[0] },
      });
    } else if (type === 'images') {
      // 更新商家图片列表
      await this.prisma.merchant.update({
        where: { id: merchantId },
        data: {
          images: [...(merchant.images || []), ...result.urls],
        },
      });
    }

    return result;
  }

  // 上传服务项目图片
  async uploadServiceImages(
    serviceId: string,
    files: Express.Multer.File[],
  ) {
    // 验证服务是否存在
    const service = await this.prisma.service.findUnique({
      where: { id: serviceId },
    });

    if (!service) {
      throw new BadRequestException('服务不存在');
    }

    const folder = `services/${serviceId}`;
    const result = await this.uploadFiles(files, folder);

    // 更新服务图片
    await this.prisma.service.update({
      where: { id: serviceId },
      data: {
        images: [...(service.images || []), ...result.urls],
      },
    });

    return result;
  }

  // 上传用户头像
  async uploadUserAvatar(userId: string, file: Express.Multer.File) {
    // 验证用户是否存在
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
    });

    if (!user) {
      throw new BadRequestException('用户不存在');
    }

    const folder = `avatars/${userId}`;
    const result = await this.uploadFile(file, folder);

    // 更新用户头像
    await this.prisma.user.update({
      where: { id: userId },
      data: { avatar: result.url },
    });

    return result;
  }

  // 上传评价图片
  async uploadReviewImages(
    reviewId: string,
    files: Express.Multer.File[],
  ) {
    // 验证评价是否存在
    const review = await this.prisma.review.findUnique({
      where: { id: reviewId },
    });

    if (!review) {
      throw new BadRequestException('评价不存在');
    }

    const folder = `reviews/${reviewId}`;
    const result = await this.uploadFiles(files, folder);

    // 更新评价图片
    await this.prisma.review.update({
      where: { id: reviewId },
      data: {
        images: [...(review.images || []), ...result.urls],
      },
    });

    return result;
  }

  // 删除文件
  async deleteFile(filename: string) {
    try {
      await this.client.delete(filename);
      return { message: '删除成功' };
    } catch (error) {
      throw new BadRequestException('文件删除失败');
    }
  }

  // 获取文件签名（用于前端直传）
  async getUploadSignature(dir = 'uploads') {
    const policy = {
      expiration: new Date(Date.now() + 3600 * 1000).toISOString(),
      conditions: [
        ['starts-with', '$key', dir],
        ['content-length-range', 0, 5 * 1024 * 1024], // 5MB
      ],
    };

    const policyBase64 = Buffer.from(JSON.stringify(policy)).toString('base64');
    const signature = this.client.signature(policyBase64);

    return {
      accessKeyId: this.configService.get('OSS_ACCESS_KEY_ID'),
      policy: policyBase64,
      signature,
      bucket: this.configService.get('OSS_BUCKET'),
      region: this.configService.get('OSS_REGION'),
      dir,
      host: `https://${this.configService.get('OSS_BUCKET')}.${this.configService.get('OSS_REGION', 'oss-cn-hangzhou')}.aliyuncs.com`,
      expire: new Date(Date.now() + 3600 * 1000).getTime(),
    };
  }
}