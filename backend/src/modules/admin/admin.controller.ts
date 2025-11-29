import { Controller, Get, Put, Body, Param, Query, UseGuards } from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { AdminService } from './admin.service';
import {
  QueryUsersDto,
  QueryMerchantsDto,
  QueryOrdersDto,
  UpdateUserStatusDto,
  AuditMerchantDto,
  StatisticsQueryDto,
} from './dto';
import { PaginationDto } from '../../common/dto';
import { Roles } from '../../common/decorators';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';
import { RolesGuard } from '../../common/guards';
import { UserRole } from '@prisma/client';

@ApiTags('admin')
@ApiBearerAuth()
@UseGuards(JwtAuthGuard, RolesGuard)
@Roles(UserRole.ADMIN)
@Controller('admin')
export class AdminController {
  constructor(private readonly adminService: AdminService) {}

  // === 控制台 ===

  @Get('dashboard')
  @ApiOperation({ summary: '获取控制台数据' })
  async getDashboard() {
    return this.adminService.getDashboard();
  }

  // === 统计 ===

  @Get('statistics/sales')
  @ApiOperation({ summary: '获取销售统计' })
  async getSalesStatistics(@Query() dto: StatisticsQueryDto) {
    return this.adminService.getSalesStatistics(dto);
  }

  @Get('statistics/users')
  @ApiOperation({ summary: '获取用户统计' })
  async getUserStatistics(@Query() dto: StatisticsQueryDto) {
    return this.adminService.getUserStatistics(dto);
  }

  // === 用户管理 ===

  @Get('users')
  @ApiOperation({ summary: '获取用户列表' })
  async getUsers(@Query() dto: QueryUsersDto) {
    return this.adminService.getUsers(dto);
  }

  @Put('users/:id/status')
  @ApiOperation({ summary: '更新用户状态' })
  async updateUserStatus(
    @Param('id') userId: string,
    @Body() dto: UpdateUserStatusDto,
  ) {
    return this.adminService.updateUserStatus(userId, dto);
  }

  // === 商家管理 ===

  @Get('merchants')
  @ApiOperation({ summary: '获取商家列表' })
  async getMerchants(@Query() dto: QueryMerchantsDto) {
    return this.adminService.getMerchants(dto);
  }

  @Get('merchants/audit')
  @ApiOperation({ summary: '获取待审核商家' })
  async getPendingMerchants(@Query() dto: PaginationDto) {
    return this.adminService.getPendingMerchants(dto);
  }

  @Put('merchants/:id/audit')
  @ApiOperation({ summary: '审核商家' })
  async auditMerchant(
    @Param('id') merchantId: string,
    @Body() dto: AuditMerchantDto,
  ) {
    return this.adminService.auditMerchant(merchantId, dto);
  }

  // === 订单管理 ===

  @Get('orders')
  @ApiOperation({ summary: '获取订单列表' })
  async getOrders(@Query() dto: QueryOrdersDto) {
    return this.adminService.getOrders(dto);
  }
}
