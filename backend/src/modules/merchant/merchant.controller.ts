import {
  Controller,
  Get,
  Post,
  Put,
  Delete,
  Body,
  Param,
  Query,
  UseGuards,
} from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { MerchantService } from './merchant.service';
import { OrderService } from '../order/order.service';
import {
  CreateMerchantDto,
  UpdateMerchantDto,
  QueryMerchantDto,
  NearbyMerchantDto,
  CreateServiceDto,
  UpdateServiceDto,
  CreateCategoryDto,
} from './dto';
import { PaginationDto } from '../../common/dto';
import { QueryOrderDto } from '../order/dto';
import { Public, CurrentUser, Roles } from '../../common/decorators';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';
import { RolesGuard } from '../../common/guards';
import { UserRole } from '@prisma/client';

@ApiTags('merchants')
@Controller('merchants')
export class MerchantController {
  constructor(
    private readonly merchantService: MerchantService,
    private readonly orderService: OrderService,
  ) {}

  @Public()
  @Get()
  @ApiOperation({ summary: '获取商家列表' })
  async findAll(@Query() dto: QueryMerchantDto) {
    return this.merchantService.findAll(dto);
  }

  @Public()
  @Get('nearby')
  @ApiOperation({ summary: '获取附近商家' })
  async findNearby(@Query() dto: NearbyMerchantDto) {
    return this.merchantService.findNearby(dto);
  }

  @Public()
  @Get('search')
  @ApiOperation({ summary: '搜索商家' })
  async search(
    @Query('keyword') keyword: string,
    @Query('page') page?: number,
    @Query('pageSize') pageSize?: number,
  ) {
    return this.merchantService.search(keyword, page, pageSize);
  }

  @Public()
  @Get('categories')
  @ApiOperation({ summary: '获取分类列表' })
  async getCategories() {
    return this.merchantService.getCategories();
  }

  @Public()
  @Get('categories/:id')
  @ApiOperation({ summary: '获取分类详情' })
  async getCategoryById(@Param('id') id: string) {
    return this.merchantService.getCategoryById(id);
  }

  @Public()
  @Get(':id')
  @ApiOperation({ summary: '获取商家详情' })
  async findOne(@Param('id') id: string) {
    return this.merchantService.findOne(id);
  }

  @Public()
  @Get(':id/services')
  @ApiOperation({ summary: '获取商家服务列表' })
  async getServices(@Param('id') merchantId: string) {
    return this.merchantService.getServices(merchantId);
  }

  @Public()
  @Get(':id/reviews')
  @ApiOperation({ summary: '获取商家评价' })
  async getReviews(
    @Param('id') merchantId: string,
    @Query() dto: PaginationDto,
  ) {
    return this.merchantService.getReviews(merchantId, dto.page, dto.pageSize);
  }

  // === 商家管理接口 ===

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.MERCHANT, UserRole.ADMIN)
  @Get(':id/stats')
  @ApiBearerAuth()
  @ApiOperation({ summary: '获取商家经营数据' })
  async getStats(@Param('id') id: string) {
    return this.merchantService.getStats(id);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.MERCHANT, UserRole.ADMIN)
  @Get(':id/orders')
  @ApiBearerAuth()
  @ApiOperation({ summary: '获取商家订单列表' })
  async getMerchantOrders(
    @Param('id') id: string,
    @Query() dto: QueryOrderDto,
  ) {
    return this.orderService.getMerchantOrders(id, dto);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.MERCHANT, UserRole.ADMIN)
  @Put(':id/orders/:orderId/status')
  @ApiBearerAuth()
  @ApiOperation({ summary: '更新商家订单状态' })
  async updateOrderStatus(
    @Param('id') id: string,
    @Param('orderId') orderId: string,
    @Body('status') status: string,
  ) {
    return this.orderService.updateMerchantOrderStatus(id, orderId, status);
  }

  // 需要认证的接口
  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.MERCHANT, UserRole.ADMIN)
  @Post()
  @ApiBearerAuth()
  @ApiOperation({ summary: '创建商家' })
  async create(
    @Body() dto: CreateMerchantDto,
    @CurrentUser('id') userId: string,
  ) {
    return this.merchantService.create(dto, userId);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.MERCHANT, UserRole.ADMIN)
  @Put(':id')
  @ApiBearerAuth()
  @ApiOperation({ summary: '更新商家信息' })
  async update(@Param('id') id: string, @Body() dto: UpdateMerchantDto) {
    return this.merchantService.update(id, dto);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.ADMIN)
  @Delete(':id')
  @ApiBearerAuth()
  @ApiOperation({ summary: '删除商家' })
  async remove(@Param('id') id: string) {
    return this.merchantService.remove(id);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.MERCHANT, UserRole.ADMIN)
  @Post(':id/services')
  @ApiBearerAuth()
  @ApiOperation({ summary: '添加服务项目' })
  async createService(
    @Param('id') merchantId: string,
    @Body() dto: CreateServiceDto,
  ) {
    return this.merchantService.createService(merchantId, dto);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.MERCHANT, UserRole.ADMIN)
  @Put('services/:id')
  @ApiBearerAuth()
  @ApiOperation({ summary: '更新服务项目' })
  async updateService(@Param('id') id: string, @Body() dto: UpdateServiceDto) {
    return this.merchantService.updateService(id, dto);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.MERCHANT, UserRole.ADMIN)
  @Delete('services/:id')
  @ApiBearerAuth()
  @ApiOperation({ summary: '删除服务项目' })
  async removeService(@Param('id') id: string) {
    return this.merchantService.removeService(id);
  }

  @UseGuards(JwtAuthGuard, RolesGuard)
  @Roles(UserRole.ADMIN)
  @Post('categories')
  @ApiBearerAuth()
  @ApiOperation({ summary: '创建分类' })
  async createCategory(@Body() dto: CreateCategoryDto) {
    return this.merchantService.createCategory(dto);
  }
}
