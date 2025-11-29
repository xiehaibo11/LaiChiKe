package com.lai.chike.network

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 修改为你的后端服务器地址
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"  // Android模拟器访问本机
    // private const val BASE_URL = "http://192.168.x.x:3000/api/v1/"  // 真机调试时使用局域网IP

    private var token: String? = null
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences("laichike_prefs", Context.MODE_PRIVATE)
        token = prefs.getString("access_token", null)
    }

    fun setToken(newToken: String?) {
        token = newToken
        prefs.edit().putString("access_token", newToken).apply()
    }

    fun getToken(): String? = token

    fun clearToken() {
        token = null
        prefs.edit().remove("access_token").apply()
    }

    fun isLoggedIn(): Boolean = !token.isNullOrEmpty()

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val requestBuilder = original.newBuilder()
            .header("Content-Type", "application/json")

        token?.let {
            requestBuilder.header("Authorization", "Bearer $it")
        }

        chain.proceed(requestBuilder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)
}
