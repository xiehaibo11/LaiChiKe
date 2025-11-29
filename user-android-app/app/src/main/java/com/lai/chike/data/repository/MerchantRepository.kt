package com.lai.chike.data.repository

import com.lai.chike.data.models.*
import com.lai.chike.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MerchantRepository {
    private val api = RetrofitClient.apiService

    suspend fun getCategories(): Result<List<Category>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getCategories()
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取分类失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getMerchants(
        page: Int = 1,
        categoryId: String? = null,
        keyword: String? = null,
        priceRange: String? = null,
        sortBy: String? = null,
        sortOrder: String? = null
    ): Result<PaginatedResponse<Merchant>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getMerchants(page, 10, categoryId, keyword, priceRange, sortBy, sortOrder)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取商家列表失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getNearbyMerchants(
        latitude: Double,
        longitude: Double,
        radius: Double = 5.0,
        categoryId: String? = null,
        page: Int = 1
    ): Result<PaginatedResponse<Merchant>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getNearbyMerchants(latitude, longitude, radius, categoryId, page)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取附近商家失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun searchMerchants(keyword: String, page: Int = 1): Result<PaginatedResponse<Merchant>> = withContext(Dispatchers.IO) {
        try {
            val response = api.searchMerchants(keyword, page)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "搜索失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getMerchantDetail(id: String): Result<Merchant> = withContext(Dispatchers.IO) {
        try {
            val response = api.getMerchantDetail(id)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取商家详情失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getMerchantServices(merchantId: String): Result<List<Service>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getMerchantServices(merchantId)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取服务列表失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getMerchantReviews(merchantId: String, page: Int = 1): Result<PaginatedResponse<Review>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getMerchantReviews(merchantId, page)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取评价失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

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
}
