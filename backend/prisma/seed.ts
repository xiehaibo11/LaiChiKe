import { PrismaClient } from '@prisma/client';
import * as bcrypt from 'bcryptjs';

const prisma = new PrismaClient();

async function main() {
  console.log('开始初始化数据...');

  // 创建管理员用户
  const adminPassword = await bcrypt.hash('admin123', 10);
  const admin = await prisma.user.upsert({
    where: { phone: '13800000000' },
    update: {},
    create: {
      phone: '13800000000',
      password: adminPassword,
      nickname: '系统管理员',
      role: 'ADMIN',
      status: 'ACTIVE',
    },
  });
  console.log('管理员账号已创建:', admin.phone);

  // 创建商家分类
  const categories = [
    { name: '美食', icon: 'food' },
    { name: '酒店', icon: 'hotel' },
    { name: '美发', icon: 'hair' },
    { name: '洗浴', icon: 'bath' },
    { name: '旅游景区', icon: 'scenic' },
    { name: 'KTV', icon: 'ktv' },
    { name: '休闲娱乐', icon: 'entertainment' },
    { name: '生活服务', icon: 'service' },
  ];

  for (let i = 0; i < categories.length; i++) {
    await prisma.category.upsert({
      where: { name: categories[i].name },
      update: {},
      create: {
        name: categories[i].name,
        icon: categories[i].icon,
        sort: i + 1,
      },
    });
  }
  console.log('商家分类已创建');

  // 创建示例商家
  const foodCategory = await prisma.category.findUnique({
    where: { name: '美食' },
  });

  if (foodCategory) {
    const merchant = await prisma.merchant.upsert({
      where: { id: 'demo-merchant-1' },
      update: {},
      create: {
        id: 'demo-merchant-1',
        name: '来吃客示例餐厅',
        categoryId: foodCategory.id,
        description: '这是一家示例餐厅，提供各种美食',
        address: '北京市朝阳区xxx路xxx号',
        latitude: 39.9042,
        longitude: 116.4074,
        phone: '010-12345678',
        openTime: '09:00',
        closeTime: '22:00',
        workDays: [1, 2, 3, 4, 5, 6, 7],
        priceRange: 'MEDIUM',
        tags: ['中餐', '川菜', '推荐'],
        status: 'ACTIVE',
      },
    });

    // 创建示例服务
    await prisma.service.upsert({
      where: { id: 'demo-service-1' },
      update: {},
      create: {
        id: 'demo-service-1',
        merchantId: merchant.id,
        name: '招牌菜套餐',
        description: '包含招牌菜品的超值套餐',
        price: 99,
        originalPrice: 128,
        duration: 60,
      },
    });

    await prisma.service.upsert({
      where: { id: 'demo-service-2' },
      update: {},
      create: {
        id: 'demo-service-2',
        merchantId: merchant.id,
        name: '双人套餐',
        description: '适合两人用餐的实惠套餐',
        price: 168,
        originalPrice: 198,
        duration: 90,
      },
    });

    console.log('示例商家和服务已创建');
  }

  console.log('数据初始化完成！');
}

main()
  .catch((e) => {
    console.error(e);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
