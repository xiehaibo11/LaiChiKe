import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { IsString, IsOptional, IsEnum, IsDateString, Length } from 'class-validator';
import { Gender } from '@prisma/client';

export class UpdateProfileDto {
  @ApiPropertyOptional({ description: '昵称' })
  @IsOptional()
  @IsString()
  @Length(1, 20)
  nickname?: string;

  @ApiPropertyOptional({ description: '头像URL' })
  @IsOptional()
  @IsString()
  avatar?: string;

  @ApiPropertyOptional({ description: '性别', enum: Gender })
  @IsOptional()
  @IsEnum(Gender)
  gender?: Gender;

  @ApiPropertyOptional({ description: '生日', example: '1990-01-01' })
  @IsOptional()
  @IsDateString()
  birthday?: string;
}

export class ChangePasswordDto {
  @ApiProperty({ description: '旧密码' })
  @IsString()
  @Length(6, 20)
  oldPassword: string;

  @ApiProperty({ description: '新密码' })
  @IsString()
  @Length(6, 20)
  newPassword: string;
}

export class SetPasswordDto {
  @ApiProperty({ description: '验证码' })
  @IsString()
  @Length(6, 6)
  code: string;

  @ApiProperty({ description: '新密码' })
  @IsString()
  @Length(6, 20)
  password: string;
}
