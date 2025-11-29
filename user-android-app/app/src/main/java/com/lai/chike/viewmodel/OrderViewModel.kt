package com.lai.chike.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lai.chike.data.models.*
import com.lai.chike.data.repository.OrderRepository
import com.lai.chike.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OrderListState(
    val isLoading: Boolean = false,
    val orders: List<Order> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val currentTab: Int = 0, // 0: 订单, 1: 预约
    val statusFilter: String? = null,
    val error: String? = null,
    val hasMore: Boolean = true,
    val currentPage: Int = 1
)

data class OrderDetailState(
    val isLoading: Boolean = false,
    val order: Order? = null,
    val booking: Booking? = null,
    val error: String? = null
)

// 购物车项
data class CartItem(
    val service: Service,
    var quantity: Int = 1
)

data class CartState(
    val merchantId: String? = null,
    val merchantName: String? = null,
    val items: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0
)

class OrderViewModel : ViewModel() {
    private val repository = OrderRepository()

    private val _listState = MutableStateFlow(OrderListState())
    val listState: StateFlow<OrderListState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(OrderDetailState())
    val detailState: StateFlow<OrderDetailState> = _detailState.asStateFlow()

    private val _cartState = MutableStateFlow(CartState())
    val cartState: StateFlow<CartState> = _cartState.asStateFlow()

    private val _createOrderResult = MutableStateFlow<Order?>(null)
    val createOrderResult: StateFlow<Order?> = _createOrderResult.asStateFlow()

    private val _createBookingResult = MutableStateFlow<Booking?>(null)
    val createBookingResult: StateFlow<Booking?> = _createBookingResult.asStateFlow()

    // ==================== 购物车操作 ====================

    fun initCart(merchantId: String, merchantName: String) {
        if (_cartState.value.merchantId != merchantId) {
            _cartState.value = CartState(merchantId = merchantId, merchantName = merchantName)
        }
    }

    fun addToCart(service: Service) {
        val currentItems = _cartState.value.items.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.service.id == service.id }

        if (existingIndex >= 0) {
            currentItems[existingIndex] = currentItems[existingIndex].copy(
                quantity = currentItems[existingIndex].quantity + 1
            )
        } else {
            currentItems.add(CartItem(service, 1))
        }

        updateCart(currentItems)
    }

    fun removeFromCart(serviceId: String) {
        val currentItems = _cartState.value.items.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.service.id == serviceId }

        if (existingIndex >= 0) {
            val item = currentItems[existingIndex]
            if (item.quantity > 1) {
                currentItems[existingIndex] = item.copy(quantity = item.quantity - 1)
            } else {
                currentItems.removeAt(existingIndex)
            }
        }

        updateCart(currentItems)
    }

    fun clearCart() {
        _cartState.value = CartState()
    }

    private fun updateCart(items: List<CartItem>) {
        val total = items.sumOf { it.service.price * it.quantity }
        _cartState.value = _cartState.value.copy(items = items, totalAmount = total)
    }

    fun getCartItemCount(): Int = _cartState.value.items.sumOf { it.quantity }

    // ==================== 订单操作 ====================

    fun createOrder(remark: String? = null) {
        val cart = _cartState.value
        if (cart.merchantId == null || cart.items.isEmpty()) return

        viewModelScope.launch {
            _listState.value = _listState.value.copy(isLoading = true, error = null)

            val request = CreateOrderRequest(
                merchantId = cart.merchantId,
                items = cart.items.map { OrderItemRequest(it.service.id, it.quantity) },
                remark = remark
            )

            when (val result = repository.createOrder(request)) {
                is Result.Success -> {
                    _createOrderResult.value = result.data
                    clearCart()
                    _listState.value = _listState.value.copy(isLoading = false)
                }
                is Result.Error -> {
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadOrders(refresh: Boolean = false, status: String? = null) {
        viewModelScope.launch {
            val page = if (refresh) 1 else _listState.value.currentPage
            _listState.value = _listState.value.copy(isLoading = true, error = null, statusFilter = status)

            when (val result = repository.getOrders(page, status)) {
                is Result.Success -> {
                    val newOrders = if (refresh) {
                        result.data.items
                    } else {
                        _listState.value.orders + result.data.items
                    }
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        orders = newOrders,
                        currentPage = page + 1,
                        hasMore = result.data.page < result.data.totalPages
                    )
                }
                is Result.Error -> {
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadOrderDetail(orderId: String) {
        viewModelScope.launch {
            _detailState.value = OrderDetailState(isLoading = true)

            when (val result = repository.getOrderDetail(orderId)) {
                is Result.Success -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        order = result.data
                    )
                }
                is Result.Error -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun payOrder(orderId: String, payMethod: String = "WECHAT") {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isLoading = true, error = null)

            when (val result = repository.payOrder(orderId, payMethod)) {
                is Result.Success -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        order = result.data
                    )
                    // 刷新订单列表
                    loadOrders(refresh = true)
                }
                is Result.Error -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isLoading = true, error = null)

            when (val result = repository.cancelOrder(orderId)) {
                is Result.Success -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        order = result.data
                    )
                    loadOrders(refresh = true)
                }
                is Result.Error -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    // ==================== 预约操作 ====================

    fun createBooking(
        merchantId: String,
        bookingDate: String,
        bookingTime: String,
        personCount: Int,
        contactName: String,
        contactPhone: String,
        remark: String? = null
    ) {
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isLoading = true, error = null)

            val request = CreateBookingRequest(
                merchantId = merchantId,
                bookingDate = bookingDate,
                bookingTime = bookingTime,
                personCount = personCount,
                contactName = contactName,
                contactPhone = contactPhone,
                remark = remark
            )

            when (val result = repository.createBooking(request)) {
                is Result.Success -> {
                    _createBookingResult.value = result.data
                    _listState.value = _listState.value.copy(isLoading = false)
                }
                is Result.Error -> {
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun loadBookings(refresh: Boolean = false, status: String? = null) {
        viewModelScope.launch {
            val page = if (refresh) 1 else _listState.value.currentPage
            _listState.value = _listState.value.copy(isLoading = true, error = null)

            when (val result = repository.getBookings(page, status)) {
                is Result.Success -> {
                    val newBookings = if (refresh) {
                        result.data.items
                    } else {
                        _listState.value.bookings + result.data.items
                    }
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        bookings = newBookings,
                        currentPage = page + 1,
                        hasMore = result.data.page < result.data.totalPages
                    )
                }
                is Result.Error -> {
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isLoading = true, error = null)

            when (val result = repository.cancelBooking(bookingId)) {
                is Result.Success -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        booking = result.data
                    )
                    loadBookings(refresh = true)
                }
                is Result.Error -> {
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun setCurrentTab(tab: Int) {
        _listState.value = _listState.value.copy(currentTab = tab)
        if (tab == 0) {
            loadOrders(refresh = true)
        } else {
            loadBookings(refresh = true)
        }
    }

    fun clearError() {
        _listState.value = _listState.value.copy(error = null)
        _detailState.value = _detailState.value.copy(error = null)
    }

    fun clearResults() {
        _createOrderResult.value = null
        _createBookingResult.value = null
    }
}
