import {
  Controller,
  Post,
  UseInterceptors,
  UploadedFile,
  UploadedFiles,
  Body,
  Get,
  Query,
  UseGuards,
  Delete,
  Param
} from '@nestjs/common';
import { FileInterceptor, FilesInterceptor } from '@nestjs/platform-express';
import { ApiTags, ApiOperation, ApiBearerAuth, ApiConsumes } from '@nestjs/swagger';
import { UploadService } from './upload.service';
import { Public, CurrentUser } from '../../common/decorators';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';

@ApiTags('upload')
@Controller('upload')
export class UploadController {
  constructor(private readonly uploadService: UploadService) {}

  @Public()
  @Post('single')
  @UseInterceptors(FileInterceptor('file'))
  @ApiConsumes('multipart/form-data')
  @ApiOperation({ summary: '上传单个文件' })
  async uploadSingleFile(
    @UploadedFile() file: Express.Multer.File,
    @Query('folder') folder?: string,
  ) {
    return this.uploadService.uploadFile(file, folder);
  }

  @Public()
  @Post('multiple')
  @UseInterceptors(FilesInterceptor('files', 10))
  @ApiConsumes('multipart/form-data')
  @ApiOperation({ summary: '上传多个文件' })
  async uploadMultipleFiles(
    @UploadedFiles() files: Express.Multer.File[],
    @Query('folder') folder?: string,
  ) {
    return this.uploadService.uploadFiles(files, folder);
  }

  @UseGuards(JwtAuthGuard)
  @Post('merchant/logo')
  @UseInterceptors(FileInterceptor('file'))
  @ApiBearerAuth()
  @ApiConsumes('multipart/form-data')
  @ApiOperation({ summary: '上传商家logo' })
  async uploadMerchantLogo(
    @CurrentUser('id') userId: string,
    @UploadedFile() file: Express.Multer.File,
    @Body('merchantId') merchantId: string,
  ) {
    return this.uploadService.uploadMerchantImages(merchantId, [file], 'logo');
  }

  @UseGuards(JwtAuthGuard)
  @Post('merchant/images')
  @UseInterceptors(FilesInterceptor('files', 10))
  @ApiBearerAuth()
  @ApiConsumes('multipart/form-data')
  @ApiOperation({ summary: '上传商家图片' })
  async uploadMerchantImages(
    @CurrentUser('id') userId: string,
    @UploadedFiles() files: Express.Multer.File[],
    @Body('merchantId') merchantId: string,
  ) {
    return this.uploadService.uploadMerchantImages(merchantId, files, 'images');
  }

  @UseGuards(JwtAuthGuard)
  @Post('service/images')
  @UseInterceptors(FilesInterceptor('files', 10))
  @ApiBearerAuth()
  @ApiConsumes('multipart/form-data')
  @ApiOperation({ summary: '上传服务项目图片' })
  async uploadServiceImages(
    @CurrentUser('id') userId: string,
    @UploadedFiles() files: Express.Multer.File[],
    @Body('serviceId') serviceId: string,
  ) {
    return this.uploadService.uploadServiceImages(serviceId, files);
  }

  @UseGuards(JwtAuthGuard)
  @Post('avatar')
  @UseInterceptors(FileInterceptor('file'))
  @ApiBearerAuth()
  @ApiConsumes('multipart/form-data')
  @ApiOperation({ summary: '上传用户头像' })
  async uploadUserAvatar(
    @CurrentUser('id') userId: string,
    @UploadedFile() file: Express.Multer.File,
  ) {
    return this.uploadService.uploadUserAvatar(userId, file);
  }

  @UseGuards(JwtAuthGuard)
  @Post('review/images')
  @UseInterceptors(FilesInterceptor('files', 9))
  @ApiBearerAuth()
  @ApiConsumes('multipart/form-data')
  @ApiOperation({ summary: '上传评价图片' })
  async uploadReviewImages(
    @CurrentUser('id') userId: string,
    @UploadedFiles() files: Express.Multer.File[],
    @Body('reviewId') reviewId: string,
  ) {
    return this.uploadService.uploadReviewImages(reviewId, files);
  }

  @Public()
  @Get('signature')
  @ApiOperation({ summary: '获取上传签名' })
  async getUploadSignature(@Query('dir') dir?: string) {
    return this.uploadService.getUploadSignature(dir);
  }

  @UseGuards(JwtAuthGuard)
  @Delete(':filename')
  @ApiBearerAuth()
  @ApiOperation({ summary: '删除文件' })
  async deleteFile(@Param('filename') filename: string) {
    return this.uploadService.deleteFile(filename);
  }
}