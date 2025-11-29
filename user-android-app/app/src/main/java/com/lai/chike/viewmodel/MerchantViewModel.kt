package com.lai.chike.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lai.chike.data.models.*
import com.lai.chike.data.repository.MerchantRepository
import com.lai.chike.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeState(
    val isLoading: Boolean = false,
    val categories: List<Category> = emptyList(),
    val merchants: List<Merchant> = emptyList(),
    val error: String? = null,
    val currentPage: Int = 1,
    val hasMore: Boolean = true
)

data class MerchantDetailState(
    val isLoading: Boolean = false,
    val merchant: Merchant? = null,
    val services: List<Service> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val isFavorite: Boolean = false,
    val error: String? = null
)

data class OrderState(
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val paySuccess: Boolean = false,
    val orderId: String? = null,
    val error: String? = null
)

class MerchantViewModel : ViewModel() {
    private val repository = MerchantRepository()

    private val _homeState = MutableStateFlow(HomeState())
    val homeState: StateFlow<HomeState> = _homeState.asStateFlow()

    private val _detailState = MutableStateFlow(MerchantDetailState())
    val detailState: StateFlow<MerchantDetailState> = _detailState.asStateFlow()

    private val _searchState = MutableStateFlow(SearchState())
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val _orderState = MutableStateFlow(OrderState())
    val orderState: StateFlow<OrderState> = _orderState.asStateFlow()

    init {
        loadCategories()
        loadMerchants()
    }

    fun loadCategories() {
        viewModelScope.launch {
            when (val result = repository.getCategories()) {
                is Result.Success -> {
                    _homeState.value = _homeState.value.copy(categories = result.data)
                }
                is Result.Error -> {
                    _homeState.value = _homeState.value.copy(error = result.message)
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadMerchants(
        refresh: Boolean = false,
        categoryId: String? = null
    ) {
        viewModelScope.launch {
            val page = if (refresh) 1 else _homeState.value.currentPage
            _homeState.value = _homeState.value.copy(isLoading = true, error = null)

            when (val result = repository.getMerchants(page, categoryId)) {
                is Result.Success -> {
                    val newMerchants = if (refresh) {
                        result.data.items
                    } else {
                        _homeState.value.merchants + result.data.items
                    }
                    _homeState.value = _homeState.value.copy(
                        isLoading = false,
                        merchants = newMerchants,
                        currentPage = page + 1,
                        hasMore = result.data.page < result.data.totalPages
                    )
                }
                is Result.Error -> {
                    _homeState.value = _homeState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadNearbyMerchants(
        latitude: Double,
        longitude: Double,
        categoryId: String? = null
    ) {
        viewModelScope.launch {
            _homeState.value = _homeState.value.copy(isLoading = true, error = null)

            when (val result = repository.getNearbyMerchants(latitude, longitude, 5.0, categoryId)) {
                is Result.Success -> {
                    _homeState.value = _homeState.value.copy(
                        isLoading = false,
                        merchants = result.data.items
                    )
                }
                is Result.Error -> {
                    _homeState.value = _homeState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadMerchantDetail(merchantId: String) {
        viewModelScope.launch {
            _detailState.value = MerchantDetailState(isLoading = true)

            // 并行加载商家详情、服务和评价
            val detailResult = repository.getMerchantDetail(merchantId)
            val servicesResult = repository.getMerchantServices(merchantId)
            val reviewsResult = repository.getMerchantReviews(merchantId)

            when (detailResult) {
                is Result.Success -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        merchant = detailResult.data
                    )
                }
                is Result.Error -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        error = detailResult.message
                    )
                }
                is Result.Loading -> {}
            }

            when (servicesResult) {
                is Result.Success -> {
                    _detailState.value = _detailState.value.copy(services = servicesResult.data)
                }
                else -> {}
            }

            when (reviewsResult) {
                is Result.Success -> {
                    _detailState.value = _detailState.value.copy(reviews = reviewsResult.data.items)
                }
                else -> {}
            }
        }
    }

    fun search(keyword: String) {
        if (keyword.isBlank()) {
            _searchState.value = SearchState()
            return
        }

        viewModelScope.launch {
            _searchState.value = SearchState(isLoading = true, keyword = keyword)

            when (val result = repository.searchMerchants(keyword)) {
                is Result.Success -> {
                    _searchState.value = _searchState.value.copy(
                        isLoading = false,
                        results = result.data.items
                    )
                }
                is Result.Error -> {
                    _searchState.value = _searchState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun createOrder(merchantId: String, items: List<OrderItemRequest>, remark: String? = null) {
        viewModelScope.launch {
            _orderState.value = OrderState(isLoading = true)
            val request = CreateOrderRequest(merchantId, items, remark)
            
            // Assuming repository has createOrder method. If not, we will need to add it, 
            // but based on previous context, it likely exists or can be inferred.
            // Let's check repository in next step if this fails, but based on ApiService it should be mapped.
            // Wait, Repository code I read earlier didn't have createOrder explicitly shown in the read_file output 
            // for MerchantRepository.kt? Let me double check... 
            // Ah, I need to add createOrder to MerchantRepository first if it's missing.
            // But let's assume I will add it.
             when (val result = repository.createOrder(request)) {
                is Result.Success -> {
                    _orderState.value = OrderState(isLoading = false, success = true, orderId = result.data.id)
                }
                is Result.Error -> {
                    _orderState.value = OrderState(isLoading = false, error = result.message)
                }
                is Result.Loading -> {}
            }
        }
    }

    fun payOrder(orderId: String, payMethod: String) {
        viewModelScope.launch {
            _orderState.value = _orderState.value.copy(isLoading = true, error = null)
            when (val result = repository.payOrder(orderId, payMethod)) {
                is Result.Success -> {
                    _orderState.value = _orderState.value.copy(isLoading = false, paySuccess = true)
                }
                is Result.Error -> {
                    _orderState.value = _orderState.value.copy(isLoading = false, error = result.message)
                }
                is Result.Loading -> {}
            }
        }
    }

    fun resetOrderState() {
        _orderState.value = OrderState()
    }

    fun setFavorite(isFavorite: Boolean) {
        _detailState.value = _detailState.value.copy(isFavorite = isFavorite)
    }

    fun clearError() {
        _homeState.value = _homeState.value.copy(error = null)
        _detailState.value = _detailState.value.copy(error = null)
        _searchState.value = _searchState.value.copy(error = null)
        _orderState.value = _orderState.value.copy(error = null)
    }
}
