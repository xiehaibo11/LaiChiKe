package com.lai.chike.data.repository

import com.lai.chike.data.models.*
import com.lai.chike.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int = -1) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

class UserRepository {
    private val api = RetrofitClient.apiService

    suspend fun sendCode(phone: String): Result<SendCodeResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.sendCode(mapOf("phone" to phone))
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "发送验证码失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun loginByPhone(phone: String, code: String): Result<LoginResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.loginByPhone(mapOf("phone" to phone, "code" to code))
            if (response.isSuccessful && response.body()?.code == 200) {
                val data = response.body()!!.data!!
                RetrofitClient.setToken(data.accessToken)
                Result.Success(data)
            } else {
                Result.Error(response.body()?.message ?: "登录失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun loginByPassword(phone: String, password: String): Result<LoginResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.loginByPassword(mapOf("phone" to phone, "password" to password))
            if (response.isSuccessful && response.body()?.code == 200) {
                val data = response.body()!!.data!!
                RetrofitClient.setToken(data.accessToken)
                Result.Success(data)
            } else {
                Result.Error(response.body()?.message ?: "登录失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun register(phone: String, code: String, password: String): Result<LoginResponse> = withContext(Dispatchers.IO) {
        try {
            val response = api.register(mapOf("phone" to phone, "code" to code, "password" to password))
            if (response.isSuccessful && response.body()?.code == 200) {
                val data = response.body()!!.data!!
                RetrofitClient.setToken(data.accessToken)
                Result.Success(data)
            } else {
                Result.Error(response.body()?.message ?: "注册失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getCurrentUser(): Result<User> = withContext(Dispatchers.IO) {
        try {
            val response = api.getCurrentUser()
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取用户信息失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun updateProfile(nickname: String?, avatar: String?, gender: String?): Result<User> = withContext(Dispatchers.IO) {
        try {
            val body = mutableMapOf<String, Any?>()
            nickname?.let { body["nickname"] = it }
            avatar?.let { body["avatar"] = it }
            gender?.let { body["gender"] = it }

            val response = api.updateProfile(body)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "更新失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getFavorites(page: Int = 1): Result<PaginatedResponse<Favorite>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getFavorites(page)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取收藏失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun addFavorite(merchantId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.addFavorite(merchantId)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(true)
            } else {
                Result.Error(response.body()?.message ?: "收藏失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun removeFavorite(merchantId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.removeFavorite(merchantId)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(true)
            } else {
                Result.Error(response.body()?.message ?: "取消收藏失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun checkFavorite(merchantId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = api.checkFavorite(merchantId)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data?.get("isFavorite") ?: false)
            } else {
                Result.Error(response.body()?.message ?: "检查收藏状态失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    suspend fun getFootprints(page: Int = 1): Result<PaginatedResponse<Footprint>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getFootprints(page)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.Success(response.body()!!.data!!)
            } else {
                Result.Error(response.body()?.message ?: "获取足迹失败")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "网络错误")
        }
    }

    fun logout() {
        RetrofitClient.clearToken()
    }
}
