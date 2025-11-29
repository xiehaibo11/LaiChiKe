package com.lai.chike.data.models

import com.google.gson.annotations.SerializedName

// 通用响应包装
data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?
)

// 分页响应
data class PaginatedResponse<T>(
    val items: List<T>,
    val total: Int,
    val page: Int,
    val pageSize: Int,
    val totalPages: Int
)

// 用户相关
data class User(
    val id: String,
    val phone: String,
    val nickname: String?,
    val avatar: String?,
    val gender: String,
    val role: String
)

data class LoginResponse(
    val user: User,
    val accessToken: String,
    val tokenType: String,
    val expiresIn: String
)

// 验证码响应
data class SendCodeResponse(
    val message: String,
    val code: String? = null // 开发环境返回验证码
)

// 商家分类
data class Category(
    val id: String,
    val name: String,
    val icon: String?,
    val sort: Int,
    val children: List<Category>?
)

// 商家信息
data class Merchant(
    val id: String,
    val name: String,
    val categoryId: String,
    val category: Category?,
    val description: String?,
    val logo: String?,
    val images: List<String>,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val phone: String,
    val openTime: String?,
    val closeTime: String?,
    val workDays: List<Int>,
    val rating: Double,
    val reviewCount: Int,
    val priceRange: String,
    val tags: List<String>,
    val status: String,
    val distance: Double? = null // 附近商家搜索时返回
)

// 商家服务
data class Service(
    val id: String,
    val merchantId: String,
    val name: String,
    val description: String?,
    val price: Double,
    val originalPrice: Double?,
    val duration: Int?,
    val images: List<String>,
    val sort: Int,
    val status: String
)

// 订单
data class Order(
    val id: String,
    val orderNo: String,
    val userId: String,
    val merchantId: String,
    val merchant: Merchant?,
    val totalAmount: Double,
    val payAmount: Double?,
    val status: String,
    val payMethod: String?,
    val payTime: String?,
    val remark: String?,
    val items: List<OrderItem>,
    val createdAt: String,
    val updatedAt: String
)

data class OrderItem(
    val id: String,
    val orderId: String,
    val serviceId: String,
    val serviceName: String,
    val quantity: Int,
    val price: Double
)

// 创建订单请求
data class CreateOrderRequest(
    val merchantId: String,
    val items: List<OrderItemRequest>,
    val remark: String? = null
)

data class OrderItemRequest(
    val serviceId: String,
    val quantity: Int
)

// 预约
data class Booking(
    val id: String,
    val bookingNo: String,
    val userId: String,
    val merchantId: String,
    val merchant: Merchant?,
    val bookingDate: String,
    val bookingTime: String,
    val personCount: Int,
    val contactName: String,
    val contactPhone: String,
    val remark: String?,
    val status: String,
    val createdAt: String
)

data class CreateBookingRequest(
    val merchantId: String,
    val bookingDate: String,
    val bookingTime: String,
    val personCount: Int = 1,
    val contactName: String,
    val contactPhone: String,
    val remark: String? = null
)

// 收藏
data class Favorite(
    val id: String,
    val userId: String,
    val merchantId: String,
    val merchant: Merchant?,
    val createdAt: String
)

// 足迹
data class Footprint(
    val id: String,
    val userId: String,
    val merchantId: String,
    val merchant: Merchant?,
    val createdAt: String
)

// 评价
data class Review(
    val id: String,
    val userId: String,
    val user: User?,
    val merchantId: String,
    val rating: Double,
    val content: String?,
    val images: List<String>,
    val reply: String?,
    val replyAt: String?,
    val createdAt: String
)

data class CreateReviewRequest(
    val merchantId: String,
    val rating: Double,
    val content: String? = null,
    val images: List<String> = emptyList()
)
