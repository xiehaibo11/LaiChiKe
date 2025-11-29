package com.lai.chike.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lai.chike.network.RetrofitClient
import com.lai.chike.viewmodel.AuthViewModel
import com.lai.chike.viewmodel.MerchantViewModel
import com.lai.chike.viewmodel.OrderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 共享的ViewModel
    val authViewModel: AuthViewModel = viewModel()
    val merchantViewModel: MerchantViewModel = viewModel()
    val orderViewModel: OrderViewModel = viewModel()

    val authState by authViewModel.state.collectAsState()

    // 底部导航项
    val bottomNavItems = listOf(
        BottomNavItem("home", "首页", Icons.Filled.Home),
        BottomNavItem("search", "发现", Icons.Filled.Search),
        BottomNavItem("orders", "订单", Icons.Filled.Receipt),
        BottomNavItem("profile", "我的", Icons.Filled.Person)
    )

    // 判断是否显示底部导航
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute != item.route) {
                                    // 订单和个人中心需要登录
                                    if ((item.route == "orders" || item.route == "profile") && !authState.isLoggedIn) {
                                        navController.navigate("login")
                                    } else {
                                        navController.navigate(item.route) {
                                            popUpTo("home") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = "home"
            ) {
                // 首页
                composable("home") {
                    HomeScreen(navController = navController)
                }

                // 发现/搜索页
                composable("search") {
                    SearchScreen(navController = navController)
                }

                // 订单列表
                composable("orders") {
                    OrderListScreen(navController = navController)
                }

                // 个人中心
                composable("profile") {
                    ProfileScreen(navController = navController)
                }

                // 登录页
                composable("login") {
                    LoginScreen(
                        navController = navController,
                        authViewModel = authViewModel
                    )
                }

                // 商家详情
                composable("merchant_detail/{merchantId}") { backStackEntry ->
                    val merchantId = backStackEntry.arguments?.getString("merchantId") ?: ""
                    MerchantDetailScreen(
                        navController = navController,
                        merchantId = merchantId
                    )
                }

                // 下单确认页
                composable("checkout/{merchantId}") { backStackEntry ->
                    val merchantId = backStackEntry.arguments?.getString("merchantId") ?: ""
                    CheckoutScreen(
                        navController = navController,
                        merchantId = merchantId
                    )
                }

                // 支付页面
                composable("payment/{orderId}") { backStackEntry ->
                    val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                    PaymentScreen(
                        navController = navController,
                        orderId = orderId
                    )
                }

                // 订单详情
                composable("order_detail/{orderId}") { backStackEntry ->
                    val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                    OrderDetailScreen(
                        navController = navController,
                        orderId = orderId
                    )
                }

                // 预约页面
                composable("booking/{merchantId}") { backStackEntry ->
                    val merchantId = backStackEntry.arguments?.getString("merchantId") ?: ""
                    BookingScreen(
                        navController = navController,
                        merchantId = merchantId
                    )
                }

                // 收藏列表
                composable("favorites") {
                    FavoritesScreen(navController = navController)
                }

                // 设置页面
                composable("settings") {
                    SettingsScreen(
                        navController = navController,
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
