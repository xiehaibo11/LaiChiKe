package com.lai.chike.data.repository

import com.lai.chike.data.models.*
import com.lai.chike.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OrderRepository {
    private val api = RetrofitClient.apiService

    // ==================== 订单相关 ====================

    suspend fun createOrder(request: CreateOrderRequest): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val response = api.createOrder(request)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "创建订单失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getOrders(page: Int = 1, status: String? = null): Result<PaginatedResponse<Order>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getOrders(page, 10, status)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取订单失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getOrderDetail(orderId: String): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val response = api.getOrderDetail(orderId)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取订单详情失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun payOrder(orderId: String, payMethod: String): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val response = api.payOrder(orderId, mapOf("payMethod" to payMethod))
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "支付失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun cancelOrder(orderId: String): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val response = api.cancelOrder(orderId)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "取消订单失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    // ==================== 预约相关 ====================

    suspend fun createBooking(request: CreateBookingRequest): Result<Booking> = withContext(Dispatchers.IO) {
        try {
            val response = api.createBooking(request)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "创建预约失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getBookings(page: Int = 1, status: String? = null): Result<PaginatedResponse<Booking>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getBookings(page, 10, status)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取预约列表失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getBookingDetail(bookingId: String): Result<Booking> = withContext(Dispatchers.IO) {
        try {
            val response = api.getBookingDetail(bookingId)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取预约详情失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun cancelBooking(bookingId: String): Result<Booking> = withContext(Dispatchers.IO) {
        try {
            val response = api.cancelBooking(bookingId)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "取消预约失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    // ==================== 评价相关 ====================

    suspend fun createReview(request: CreateReviewRequest): Result<Review> = withContext(Dispatchers.IO) {
        try {
            val response = api.createReview(request)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "提交评价失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getMyReviews(page: Int = 1): Result<PaginatedResponse<Review>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getMyReviews(page)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取评价失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }
}
