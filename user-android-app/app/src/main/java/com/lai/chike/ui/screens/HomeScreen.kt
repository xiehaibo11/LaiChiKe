package com.lai.chike.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lai.chike.data.models.Category
import com.lai.chike.data.models.Merchant
import com.lai.chike.viewmodel.MerchantViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MerchantViewModel = viewModel()
) {
    val homeState by viewModel.homeState.collectAsState()

    // Helper to get icon for category (temporary mapping until icons are loaded from URL)
    fun getCategoryIcon(name: String): ImageVector {
        return when (name) {
            "美食" -> Icons.Filled.Restaurant
            "酒店" -> Icons.Filled.Hotel
            "洗浴" -> Icons.Filled.Spa
            "旅游" -> Icons.Filled.Landscape
            "KTV" -> Icons.Filled.Mic
            "美发" -> Icons.Filled.ContentCut
            else -> Icons.Filled.Store
        }
    }

    // Helper to get color for category
    fun getCategoryColor(name: String): Color {
        return when (name) {
            "美食" -> Color(0xFFFF6B6B)
            "酒店" -> Color(0xFF4ECDC4)
            "洗浴" -> Color(0xFF45B7D1)
            "旅游" -> Color(0xFF96CEB4)
            "KTV" -> Color(0xFFFFEEAD)
            "美发" -> Color(0xFFD4A5A5)
            else -> Color.Gray
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF5F6F8)
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("当前位置", fontSize = 12.sp, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Text("北京市·朝阳区", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                        Icon(
                            Icons.Filled.Notifications, 
                            contentDescription = "Alerts",
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White, CircleShape)
                                .padding(8.dp)
                        )
                    }
                }

                // Search
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(Color.White, RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp)
                            .clickable { /* Navigate to Search Screen */ },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = Color.LightGray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("搜索 商家 / 景点 / 美食", color = Color.LightGray)
                        }
                    }
                }

                // Banner (Placeholder)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                                )
                            )
                    ) {
                        Text(
                            "周末去哪儿玩?",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }

                // Categories
                item {
                    Text("热门分类", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(vertical = 8.dp))
                    if (homeState.categories.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(homeState.categories) { cat ->
                                CategoryItem(cat, getCategoryIcon(cat.name), getCategoryColor(cat.name))
                            }
                        }
                    } else if (!homeState.isLoading) {
                        Text("暂无分类", color = Color.Gray)
                    }
                }

                // Recommendation List
                item {
                    Text("猜你喜欢", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
                }

                if (homeState.merchants.isNotEmpty()) {
                    items(homeState.merchants) { merchant ->
                        MerchantCard(merchant) {
                            navController.navigate("merchant_detail/${merchant.id}")
                        }
                    }
                } else if (!homeState.isLoading && homeState.error == null) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                            Text("暂无商家", color = Color.Gray)
                        }
                    }
                }
            }

            // Loading Indicator
            if (homeState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // Error State
            homeState.error?.let { error ->
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("出错了: $error", color = Color.Red)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadMerchants(refresh = true); viewModel.loadCategories() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("重试")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryItem(category: Category, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(color.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = category.name, tint = color)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(category.name, fontSize = 12.sp, color = Color.DarkGray)
    }
}

@Composable
fun MerchantCard(merchant: Merchant, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(10.dp)) {
            // Image Placeholder - TODO: Load real image from merchant.logo or merchant.images
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray)
            )
            
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(merchant.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(merchant.rating.toString(), color = Color(0xFFFF9800), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(" 分", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(merchant.priceRange, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Name can be null, handle gracefully
                    Text(
                        merchant.category?.name ?: "商家",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    
                    // Format distance
                    val distStr = merchant.distance?.let { 
                        if (it < 1000) "${it.toInt()}m" else String.format("%.1fkm", it / 1000)
                    } ?: ""
                    
                    Text(distStr, fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}