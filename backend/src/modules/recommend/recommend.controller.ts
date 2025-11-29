import { Controller, Get, Query, UseGuards, Post, Body } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { RecommendService } from './recommend.service';
import { Public, CurrentUser } from '../../common/decorators';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';
import { RecordActionDto } from './dto';

@ApiTags('recommend')
@Controller('recommend')
export class RecommendController {
  constructor(private readonly recommendService: RecommendService) {}

  @UseGuards(JwtAuthGuard)
  @Get('merchants')
  @ApiBearerAuth()
  @ApiOperation({ summary: '获取个性化推荐商家' })
  async getRecommendMerchants(
    @CurrentUser('id') userId: string,
    @Query('latitude') latitude?: number,
    @Query('longitude') longitude?: number,
  ) {
    return this.recommendService.getRecommendMerchants(userId, latitude, longitude);
  }

  @Public()
  @Get('popular')
  @ApiOperation({ summary: '获取热门商家' })
  async getPopularMerchants(
    @Query('categoryId') categoryId?: string,
    @Query('limit') limit?: number,
  ) {
    return this.recommendService.getPopularMerchants(
      categoryId,
      limit ? parseInt(limit.toString()) : 10,
    );
  }

  @UseGuards(JwtAuthGuard)
  @Get('similar/:merchantId')
  @ApiBearerAuth()
  @ApiOperation({ summary: '获取相似商家' })
  async getSimilarMerchants(
    @Query('merchantId') merchantId: string,
    @Query('limit') limit?: number,
  ) {
    return this.recommendService.getSimilarMerchants(
      merchantId,
      limit ? parseInt(limit.toString()) : 10,
    );
  }

  @UseGuards(JwtAuthGuard)
  @Post('action')
  @ApiBearerAuth()
  @ApiOperation({ summary: '记录用户行为' })
  async recordUserAction(
    @CurrentUser('id') userId: string,
    @Body() dto: RecordActionDto,
  ) {
    return this.recommendService.recordUserAction(userId, dto.action, dto.data);
  }
}