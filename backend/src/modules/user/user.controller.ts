import {
  Controller,
  Get,
  Put,
  Post,
  Delete,
  Body,
  Param,
  Query,
  UseGuards,
} from '@nestjs/common';
import { ApiTags, ApiOperation, ApiBearerAuth } from '@nestjs/swagger';
import { UserService } from './user.service';
import { UpdateProfileDto, ChangePasswordDto, SetPasswordDto } from './dto';
import { PaginationDto } from '../../common/dto';
import { CurrentUser } from '../../common/decorators';
import { JwtAuthGuard } from '../auth/jwt-auth.guard';

@ApiTags('users')
@ApiBearerAuth()
@UseGuards(JwtAuthGuard)
@Controller('users')
export class UserController {
  constructor(private readonly userService: UserService) {}

  @Get('profile')
  @ApiOperation({ summary: '获取用户资料' })
  async getProfile(@CurrentUser('id') userId: string) {
    return this.userService.getProfile(userId);
  }

  @Put('profile')
  @ApiOperation({ summary: '更新用户资料' })
  async updateProfile(
    @CurrentUser('id') userId: string,
    @Body() dto: UpdateProfileDto,
  ) {
    return this.userService.updateProfile(userId, dto);
  }

  @Post('change-password')
  @ApiOperation({ summary: '修改密码' })
  async changePassword(
    @CurrentUser('id') userId: string,
    @Body() dto: ChangePasswordDto,
  ) {
    return this.userService.changePassword(userId, dto);
  }

  @Post('set-password')
  @ApiOperation({ summary: '设置密码（通过验证码）' })
  async setPassword(
    @CurrentUser('id') userId: string,
    @CurrentUser('phone') phone: string,
    @Body() dto: SetPasswordDto,
  ) {
    return this.userService.setPassword(userId, phone, dto);
  }

  @Get('favorites')
  @ApiOperation({ summary: '获取收藏列表' })
  async getFavorites(
    @CurrentUser('id') userId: string,
    @Query() dto: PaginationDto,
  ) {
    return this.userService.getFavorites(userId, dto);
  }

  @Post('favorites/:merchantId')
  @ApiOperation({ summary: '添加收藏' })
  async addFavorite(
    @CurrentUser('id') userId: string,
    @Param('merchantId') merchantId: string,
  ) {
    return this.userService.addFavorite(userId, merchantId);
  }

  @Delete('favorites/:merchantId')
  @ApiOperation({ summary: '取消收藏' })
  async removeFavorite(
    @CurrentUser('id') userId: string,
    @Param('merchantId') merchantId: string,
  ) {
    return this.userService.removeFavorite(userId, merchantId);
  }

  @Get('favorites/:merchantId/check')
  @ApiOperation({ summary: '检查是否已收藏' })
  async checkFavorite(
    @CurrentUser('id') userId: string,
    @Param('merchantId') merchantId: string,
  ) {
    return this.userService.checkFavorite(userId, merchantId);
  }

  @Get('footprints')
  @ApiOperation({ summary: '获取浏览足迹' })
  async getFootprints(
    @CurrentUser('id') userId: string,
    @Query() dto: PaginationDto,
  ) {
    return this.userService.getFootprints(userId, dto);
  }

  @Delete('footprints')
  @ApiOperation({ summary: '清空浏览足迹' })
  async clearFootprints(@CurrentUser('id') userId: string) {
    return this.userService.clearFootprints(userId);
  }
}
