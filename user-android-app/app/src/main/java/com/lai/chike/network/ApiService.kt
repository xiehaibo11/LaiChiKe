package com.lai.chike.network

import com.lai.chike.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==================== 认证接口 ====================

    @POST("auth/send-code")
    suspend fun sendCode(@Body body: Map<String, String>): Response<ApiResponse<SendCodeResponse>>

    @POST("auth/login-by-phone")
    suspend fun loginByPhone(@Body body: Map<String, String>): Response<ApiResponse<LoginResponse>>

    @POST("auth/login-by-password")
    suspend fun loginByPassword(@Body body: Map<String, String>): Response<ApiResponse<LoginResponse>>

    @POST("auth/register")
    suspend fun register(@Body body: Map<String, String>): Response<ApiResponse<LoginResponse>>

    @POST("auth/refresh-token")
    suspend fun refreshToken(): Response<ApiResponse<LoginResponse>>

    @GET("auth/me")
    suspend fun getCurrentUser(): Response<ApiResponse<User>>

    // ==================== 用户接口 ====================

    @GET("users/profile")
    suspend fun getProfile(): Response<ApiResponse<User>>

    @PUT("users/profile")
    suspend fun updateProfile(@Body body: Map<String, Any?>): Response<ApiResponse<User>>

    @GET("users/favorites")
    suspend fun getFavorites(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): Response<ApiResponse<PaginatedResponse<Favorite>>>

    @POST("users/favorites/{merchantId}")
    suspend fun addFavorite(@Path("merchantId") merchantId: String): Response<ApiResponse<Any>>

    @DELETE("users/favorites/{merchantId}")
    suspend fun removeFavorite(@Path("merchantId") merchantId: String): Response<ApiResponse<Any>>

    @GET("users/favorites/{merchantId}/check")
    suspend fun checkFavorite(@Path("merchantId") merchantId: String): Response<ApiResponse<Map<String, Boolean>>>

    @GET("users/footprints")
    suspend fun getFootprints(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): Response<ApiResponse<PaginatedResponse<Footprint>>>

    @DELETE("users/footprints")
    suspend fun clearFootprints(): Response<ApiResponse<Any>>

    // ==================== 商家接口 ====================

    @GET("merchants")
    suspend fun getMerchants(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10,
        @Query("categoryId") categoryId: String? = null,
        @Query("keyword") keyword: String? = null,
        @Query("priceRange") priceRange: String? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortOrder") sortOrder: String? = null
    ): Response<ApiResponse<PaginatedResponse<Merchant>>>

    @GET("merchants/nearby")
    suspend fun getNearbyMerchants(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius") radius: Double = 5.0,
        @Query("categoryId") categoryId: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): Response<ApiResponse<PaginatedResponse<Merchant>>>

    @GET("merchants/search")
    suspend fun searchMerchants(
        @Query("keyword") keyword: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): Response<ApiResponse<PaginatedResponse<Merchant>>>

    @GET("merchants/categories")
    suspend fun getCategories(): Response<ApiResponse<List<Category>>>

    @GET("merchants/{id}")
    suspend fun getMerchantDetail(@Path("id") id: String): Response<ApiResponse<Merchant>>

    @GET("merchants/{id}/services")
    suspend fun getMerchantServices(@Path("id") merchantId: String): Response<ApiResponse<List<Service>>>

    @GET("merchants/{id}/reviews")
    suspend fun getMerchantReviews(
        @Path("id") merchantId: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): Response<ApiResponse<PaginatedResponse<Review>>>

    // ==================== 订单接口 ====================

    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<ApiResponse<Order>>

    @GET("orders")
    suspend fun getOrders(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10,
        @Query("status") status: String? = null
    ): Response<ApiResponse<PaginatedResponse<Order>>>

    @GET("orders/{id}")
    suspend fun getOrderDetail(@Path("id") orderId: String): Response<ApiResponse<Order>>

    @POST("orders/{id}/pay")
    suspend fun payOrder(
        @Path("id") orderId: String,
        @Body body: Map<String, String>
    ): Response<ApiResponse<Order>>

    @POST("orders/{id}/cancel")
    suspend fun cancelOrder(@Path("id") orderId: String): Response<ApiResponse<Order>>

    // ==================== 预约接口 ====================

    @POST("bookings")
    suspend fun createBooking(@Body request: CreateBookingRequest): Response<ApiResponse<Booking>>

    @GET("bookings")
    suspend fun getBookings(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10,
        @Query("status") status: String? = null
    ): Response<ApiResponse<PaginatedResponse<Booking>>>

    @GET("bookings/{id}")
    suspend fun getBookingDetail(@Path("id") bookingId: String): Response<ApiResponse<Booking>>

    @PUT("bookings/{id}")
    suspend fun updateBooking(
        @Path("id") bookingId: String,
        @Body body: Map<String, Any?>
    ): Response<ApiResponse<Booking>>

    @POST("bookings/{id}/cancel")
    suspend fun cancelBooking(@Path("id") bookingId: String): Response<ApiResponse<Booking>>

    // ==================== 评价接口 ====================

    @POST("reviews")
    suspend fun createReview(@Body request: CreateReviewRequest): Response<ApiResponse<Review>>

    @GET("reviews")
    suspend fun getMyReviews(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): Response<ApiResponse<PaginatedResponse<Review>>>
}
