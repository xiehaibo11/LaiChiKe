import { Injectable, Logger } from '@nestjs/common';
import { PrismaService } from '../../prisma/prisma.service';
import { RedisService } from '../../redis/redis.service';

@Injectable()
export class RecommendService {
  private readonly logger = new Logger(RecommendService.name);

  constructor(
    private prisma: PrismaService,
    private redisService: RedisService,
  ) {}

  // 获取个性化推荐商家
  async getRecommendMerchants(userId: string, latitude?: number, longitude?: number) {
    const cacheKey = `recommend:${userId}:${latitude || 0}:${longitude || 0}`;
    const cached = await this.redisService.get(cacheKey);

    if (cached) {
      return JSON.parse(cached);
    }

    // 获取用户行为数据
    const userProfile = await this.getUserProfile(userId);

    // 基于协同过滤推荐
    const collaborativeResults = await this.collaborativeFiltering(userId);

    // 基于内容推荐
    const contentBasedResults = await this.contentBasedRecommendation(userProfile);

    // 基于位置推荐
    const locationBasedResults = latitude && longitude
      ? await this.locationBasedRecommendation(latitude, longitude)
      : [];

    // 混合推荐结果
    const recommendations = await this.mergeRecommendations(
      collaborativeResults,
      contentBasedResults,
      locationBasedResults,
      userProfile
    );

    // 缓存结果30分钟
    await this.redisService.set(cacheKey, JSON.stringify(recommendations), 1800);

    return recommendations;
  }

  // 获取用户画像
  private async getUserProfile(userId: string) {
    // 获取用户基本信息
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
      select: { id: true, phone: true, gender: true, birthday: true },
    });

    if (!user) return null;

    // 获取用户行为数据
    const [
      favorites,
      orders,
      reviews,
      footprints,
    ] = await Promise.all([
      this.prisma.favorite.findMany({
        where: { userId },
        include: { merchant: { include: { category: true } } },
      }),
      this.prisma.order.findMany({
        where: { userId, status: { in: ['PAID', 'CONFIRMED', 'COMPLETED'] } },
        include: { merchant: { include: { category: true } } },
      }),
      this.prisma.review.findMany({
        where: { userId },
        include: { merchant: { include: { category: true } } },
      }),
      this.prisma.footprint.findMany({
        where: { userId },
        include: { merchant: { include: { category: true } } },
        orderBy: { createdAt: 'desc' },
        take: 50,
      }),
    ]);

    // 分析用户偏好
    const categoryPreference = this.calculateCategoryPreference(favorites, orders, reviews, footprints);
    const pricePreference = this.calculatePricePreference(orders);
    const ratingPreference = this.calculateRatingPreference(reviews);

    return {
      user,
      categoryPreference,
      pricePreference,
      ratingPreference,
    };
  }

  // 计算分类偏好
  private calculateCategoryPreference(favorites: any[], orders: any[], reviews: any[], footprints: any[]) {
    const categoryScores = new Map<string, number>();

    // 收藏权重 3
    favorites.forEach(f => {
      const categoryId = f.merchant.categoryId;
      categoryScores.set(categoryId, (categoryScores.get(categoryId) || 0) + 3);
    });

    // 订单权重 5
    orders.forEach(o => {
      const categoryId = o.merchant.categoryId;
      categoryScores.set(categoryId, (categoryScores.get(categoryId) || 0) + 5);
    });

    // 评价权重 2
    reviews.forEach(r => {
      const categoryId = r.merchant.categoryId;
      categoryScores.set(categoryId, (categoryScores.get(categoryId) || 0) + 2);
    });

    // 浏览权重 1
    footprints.forEach(f => {
      const categoryId = f.merchant.categoryId;
      categoryScores.set(categoryId, (categoryScores.get(categoryId) || 0) + 1);
    });

    // 转换为偏好比例
    const total = Array.from(categoryScores.values()).reduce((a, b) => a + b, 0);
    const preference = Array.from(categoryScores.entries()).map(([categoryId, score]) => ({
      categoryId,
      score,
      weight: score / total,
    }));

    return preference.sort((a, b) => b.weight - a.weight);
  }

  // 计算价格偏好
  private calculatePricePreference(orders: any[]) {
    const priceRanges = { LOW: 0, MEDIUM: 0, HIGH: 0 };

    orders.forEach(order => {
      // 假设订单中有商家价格区间信息
      if (order.merchant.priceRange) {
        priceRanges[order.merchant.priceRange]++;
      }
    });

    const total = Object.values(priceRanges).reduce((a, b) => a + b, 0);
    return {
      LOW: total > 0 ? priceRanges.LOW / total : 0.33,
      MEDIUM: total > 0 ? priceRanges.MEDIUM / total : 0.34,
      HIGH: total > 0 ? priceRanges.HIGH / total : 0.33,
    };
  }

  // 计算评分偏好
  private calculateRatingPreference(reviews: any[]) {
    if (reviews.length === 0) return 4.0;

    const totalRating = reviews.reduce((sum, review) => sum + review.rating, 0);
    return totalRating / reviews.length;
  }

  // 协同过滤推荐
  private async collaborativeFiltering(userId: string) {
    // 找到相似用户
    const similarUsers = await this.findSimilarUsers(userId);

    // 获取相似用户喜欢的商家
    const merchantScores = new Map<string, number>();

    for (const { similarUserId, similarity } of similarUsers) {
      const favorites = await this.prisma.favorite.findMany({
        where: { userId: similarUserId },
        include: { merchant: true },
      });

      favorites.forEach(f => {
        const merchantId = f.merchantId;
        const currentScore = merchantScores.get(merchantId) || 0;
        merchantScores.set(merchantId, currentScore + similarity);
      });
    }

    // 排除用户已收藏的商家
    const userFavorites = await this.prisma.favorite.findMany({
      where: { userId },
      select: { merchantId: true },
    });

    const favoriteIds = new Set(userFavorites.map(f => f.merchantId));

    const recommendations = Array.from(merchantScores.entries())
      .filter(([merchantId]) => !favoriteIds.has(merchantId))
      .sort((a, b) => b[1] - a[1])
      .slice(0, 20)
      .map(([merchantId, score]) => ({ merchantId, score, type: 'collaborative' }));

    return recommendations;
  }

  // 查找相似用户
  private async findSimilarUsers(userId: string) {
    // 获取用户的收藏
    const userFavorites = await this.prisma.favorite.findMany({
      where: { userId },
      select: { merchantId: true },
    });

    const userMerchantIds = new Set(userFavorites.map(f => f.merchantId));

    // 获取其他用户的收藏
    const otherUsersFavorites = await this.prisma.$queryRaw`
      SELECT "userId", "merchantId"
      FROM "favorites"
      WHERE "userId" != ${userId}
    ` as any[];

    // 计算相似度（Jaccard相似系数）
    const userSimilarities = new Map<string, number>();

    otherUsersFavorites.forEach(({ userId: otherUserId, merchantId }) => {
      if (!userSimilarities.has(otherUserId)) {
        userSimilarities.set(otherUserId, { intersection: 0, union: new Set() });
      }

      const similarity = userSimilarities.get(otherUserId);
      similarity.union.add(merchantId);

      if (userMerchantIds.has(merchantId)) {
        similarity.intersection++;
      }
    });

    // 计算相似度分数
    const similarUsers = Array.from(userSimilarities.entries())
      .map(([otherUserId, { intersection, union }]) => {
        const jaccard = intersection / union.size;
        return { similarUserId: otherUserId, similarity: jaccard };
      })
      .filter(s => s.similarity > 0.1) // 过滤低相似度
      .sort((a, b) => b.similarity - a.similarity)
      .slice(0, 20);

    return similarUsers;
  }

  // 基于内容的推荐
  private async contentBasedRecommendation(userProfile: any) {
    if (!userProfile) return [];

    const { categoryPreference } = userProfile;

    // 根据用户偏好的分类推荐热门商家
    const recommendations = [];

    for (const { categoryId, weight } of categoryPreference.slice(0, 5)) {
      const merchants = await this.prisma.merchant.findMany({
        where: {
          categoryId,
          status: 'ACTIVE',
          rating: { gte: 4.0 },
        },
        include: { category: true },
        orderBy: { rating: 'desc' },
        take: Math.ceil(10 * weight),
      });

      merchants.forEach(merchant => {
        recommendations.push({
          merchantId: merchant.id,
          score: merchant.rating * weight,
          type: 'content-based',
        });
      });
    }

    return recommendations
      .sort((a, b) => b.score - a.score)
      .slice(0, 20);
  }

  // 基于位置的推荐
  private async locationBasedRecommendation(latitude: number, longitude: number) {
    // 查找5km内的商家
    const radius = 5;
    const latDelta = radius / 111;
    const lngDelta = radius / (111 * Math.cos(latitude * (Math.PI / 180)));

    const merchants = await this.prisma.merchant.findMany({
      where: {
        status: 'ACTIVE',
        latitude: {
          gte: latitude - latDelta,
          lte: latitude + latDelta,
        },
        longitude: {
          gte: longitude - lngDelta,
          lte: longitude + lngDelta,
        },
      },
      include: { category: true },
      orderBy: { rating: 'desc' },
      take: 50,
    });

    // 计算距离并评分
    const recommendations = merchants.map(merchant => {
      const distance = this.calculateDistance(latitude, longitude, merchant.latitude, merchant.longitude);
      // 距离越近分数越高
      const distanceScore = Math.max(0, 5 - distance);

      return {
        merchantId: merchant.id,
        score: merchant.rating * 0.7 + distanceScore * 0.3,
        distance,
        type: 'location-based',
      };
    });

    return recommendations
      .sort((a, b) => b.score - a.score)
      .slice(0, 20);
  }

  // 计算两点距离（km）
  private calculateDistance(lat1: number, lon1: number, lat2: number, lon2: number): number {
    const R = 6371;
    const dLat = this.toRad(lat2 - lat1);
    const dLon = this.toRad(lon2 - lon1);
    const a =
      Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.cos(this.toRad(lat1)) * Math.cos(this.toRad(lat2)) *
      Math.sin(dLon / 2) * Math.sin(dLon / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    return R * c;
  }

  private toRad(deg: number): number {
    return deg * (Math.PI / 180);
  }

  // 合并推荐结果
  private async mergeRecommendations(
    collaborativeResults: any[],
    contentBasedResults: any[],
    locationBasedResults: any[],
    userProfile: any
  ) {
    // 合并所有推荐
    const allRecommendations = [
      ...collaborativeResults.map(r => ({ ...r, weight: 0.4 })),
      ...contentBasedResults.map(r => ({ ...r, weight: 0.3 })),
      ...locationBasedResults.map(r => ({ ...r, weight: 0.3 })),
    ];

    // 按商家分组并计算总分
    const merchantScores = new Map<string, any>();

    allRecommendations.forEach(rec => {
      const merchantId = rec.merchantId;
      const current = merchantScores.get(merchantId) || {
        merchantId,
        score: 0,
        types: [],
        distance: rec.distance || 999
      };

      current.score += rec.score * rec.weight;
      current.types.push(rec.type);
      if (rec.distance) current.distance = Math.min(current.distance, rec.distance);

      merchantScores.set(merchantId, current);
    });

    // 获取推荐商家详情
    const merchantIds = Array.from(merchantScores.keys());
    const merchants = await this.prisma.merchant.findMany({
      where: {
        id: { in: merchantIds },
        status: 'ACTIVE',
      },
      include: {
        category: true,
      },
    });

    // 组装最终结果
    const recommendations = merchants
      .map(merchant => {
        const score = merchantScores.get(merchant.id);
        return {
          ...merchant,
          recommendScore: score.score,
          recommendTypes: [...new Set(score.types)],
          distance: score.distance,
        };
      })
      .sort((a, b) => b.recommendScore - a.recommendScore)
      .slice(0, 20);

    return recommendations;
  }

  // 记录用户行为
  async recordUserAction(userId: string, action: string, data: any) {
    const actionKey = `user:action:${userId}:${Date.now()}`;
    const actionData = {
      action, // 'view', 'favorite', 'order', 'review'
      data,
      timestamp: new Date(),
    };

    // 保存到Redis，用于实时推荐
    await this.redisService.set(actionKey, JSON.stringify(actionData), 86400 * 7); // 7天

    // 可选：异步保存到数据库用于长期分析
    // this.saveActionToDatabase(userId, actionData);
  }

  // 获取相似商家
  async getSimilarMerchants(merchantId: string, limit = 10) {
    // 获取目标商家信息
    const merchant = await this.prisma.merchant.findUnique({
      where: { id: merchantId },
      include: { category: true },
    });

    if (!merchant) return [];

    // 找到同类商家
    const similarMerchants = await this.prisma.merchant.findMany({
      where: {
        id: { not: merchantId },
        categoryId: merchant.categoryId,
        status: 'ACTIVE',
        rating: { gte: merchant.rating - 0.5 },
        rating: { lte: merchant.rating + 0.5 },
      },
      include: { category: true },
      orderBy: { rating: 'desc' },
      take: limit,
    });

    return similarMerchants;
  }

  // 热门推荐
  async getPopularMerchants(categoryId?: string, limit = 10) {
    const where: any = {
      status: 'ACTIVE',
      rating: { gte: 4.0 },
    };

    if (categoryId) {
      where.categoryId = categoryId;
    }

    // 获取最近30天的订单数据
    const thirtyDaysAgo = new Date();
    thirtyDaysAgo.setDate(thirtyDaysAgo.getDate() - 30);

    const merchants = await this.prisma.merchant.findMany({
      where,
      include: {
        category: true,
        orders: {
          where: {
            createdAt: { gte: thirtyDaysAgo },
            status: { in: ['PAID', 'CONFIRMED', 'COMPLETED'] },
          },
          select: { id: true },
        },
      },
      orderBy: { rating: 'desc' },
      take: limit * 2,
    });

    // 计算热度分数（评分 + 订单数）
    const popularMerchants = merchants
      .map(merchant => ({
        ...merchant,
        popularityScore: merchant.rating * 0.7 + merchant.orders.length * 0.3,
        orderCount: merchant.orders.length,
      }))
      .sort((a, b) => b.popularityScore - a.popularityScore)
      .slice(0, limit);

    return popularMerchants;
  }
}