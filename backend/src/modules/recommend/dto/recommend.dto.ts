import { ApiProperty } from '@nestjs/swagger';
import { IsNotEmpty, IsString, IsOptional, IsObject } from 'class-validator';

export class RecordActionDto {
  @ApiProperty({ description: '行为类型', enum: ['view', 'favorite', 'order', 'review', 'search'] })
  @IsNotEmpty()
  @IsString()
  action: 'view' | 'favorite' | 'order' | 'review' | 'search';

  @ApiProperty({ description: '行为数据' })
  @IsNotEmpty()
  @IsObject()
  data: any;
}