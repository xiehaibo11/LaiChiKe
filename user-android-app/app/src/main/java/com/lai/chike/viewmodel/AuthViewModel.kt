package com.lai.chike.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lai.chike.data.models.LoginResponse
import com.lai.chike.data.models.User
import com.lai.chike.data.repository.Result
import com.lai.chike.data.repository.UserRepository
import com.lai.chike.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val codeSent: Boolean = false,
    val codeMessage: String? = null
)

class AuthViewModel : ViewModel() {
    private val repository = UserRepository()

    private val _state = MutableStateFlow(AuthState(isLoggedIn = RetrofitClient.isLoggedIn()))
    val state: StateFlow<AuthState> = _state.asStateFlow()

    init {
        if (RetrofitClient.isLoggedIn()) {
            loadCurrentUser()
        }
    }

    fun sendCode(phone: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, codeSent = false)
            when (val result = repository.sendCode(phone)) {
                is Result.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        codeSent = true,
                        codeMessage = result.data.code ?: "验证码已发送"
                    )
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loginByPhone(phone: String, code: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            when (val result = repository.loginByPhone(phone, code)) {
                is Result.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        user = result.data.user
                    )
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loginByPassword(phone: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            when (val result = repository.loginByPassword(phone, password)) {
                is Result.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        user = result.data.user
                    )
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun register(phone: String, code: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            when (val result = repository.register(phone, code, password)) {
                is Result.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        user = result.data.user
                    )
                }
                is Result.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            when (val result = repository.getCurrentUser()) {
                is Result.Success -> {
                    _state.value = _state.value.copy(
                        isLoggedIn = true,
                        user = result.data
                    )
                }
                is Result.Error -> {
                    // Token可能过期，清除登录状态
                    repository.logout()
                    _state.value = _state.value.copy(isLoggedIn = false, user = null)
                }
                is Result.Loading -> {}
            }
        }
    }

    fun logout() {
        repository.logout()
        _state.value = AuthState(isLoggedIn = false)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
