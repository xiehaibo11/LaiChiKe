package com.lai.chike.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lai.chike.viewmodel.MerchantViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantDetailScreen(
    navController: NavController, 
    merchantId: String?,
    viewModel: MerchantViewModel = viewModel()
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val detailState by viewModel.detailState.collectAsState()
    val orderState by viewModel.orderState.collectAsState()

    LaunchedEffect(merchantId) {
        if (merchantId != null) {
            viewModel.loadMerchantDetail(merchantId)
        }
    }

    LaunchedEffect(orderState) {
        if (orderState.success && orderState.orderId != null) {
            val orderId = orderState.orderId
            viewModel.resetOrderState() // Reset to avoid loop or re-trigger
            navController.navigate("payment/$orderId")
        }
        if (orderState.error != null) {
            Toast.makeText(context, "下单失败: ${orderState.error}", Toast.LENGTH_SHORT).show()
            viewModel.resetOrderState()
        }
    }

    Scaffold(
        bottomBar = {
            BottomAppBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Call, contentDescription = "Call", tint = Color.DarkGray)
                        Text("电话", fontSize = 10.sp)
                    }
                    Button(
                        onClick = { /* Handle Booking */ },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("立即预约 / 下单")
                    }
                }
            }
        }
    ) { innerPadding ->
        if (detailState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (detailState.error != null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Error: ${detailState.error}", color = Color.Red)
            }
        } else if (detailState.merchant != null) {
            val merchant = detailState.merchant!!
            
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(innerPadding)
                        .background(Color(0xFFF5F6F8))
                ) {
                    // Header Image Area
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .background(Color.Gray)
                    ) {
                        // TODO: Load image from merchant.images or merchant.logo
                        // Back Button
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .padding(top = 32.dp, start = 8.dp)
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        ) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }

                    // Info Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-20).dp),
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(merchant.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Column(horizontalAlignment = Alignment.End) {
                                    // Status logic could be improved
                                    Text(if(merchant.status == "active") "营业中" else "休息中", 
                                         color = if(merchant.status == "active") Color(0xFF4CAF50) else Color.Gray, 
                                         fontWeight = FontWeight.Bold)
                                    Text("${merchant.openTime ?: "09:00"}-${merchant.closeTime ?: "22:00"}", fontSize = 12.sp, color = Color.Gray)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFF9800), modifier = Modifier.size(16.dp))
                                Text(" ${merchant.rating} ", fontWeight = FontWeight.Bold)
                                Text("评论 ${merchant.reviewCount}", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(start = 8.dp))
                                Text(merchant.priceRange, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(start = 8.dp))
                            }

                            Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))

                            // Address & Navigation
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(merchant.address, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    // Distance logic requires user location which we don't have here easily yet, so just static or from merchant.distance if passed
                                    Text("距您 ${merchant.distance ?: "-"}m", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                                }
                                
                                // Navigation Button Logic
                                IconButton(
                                    onClick = {
                                        val uri = Uri.parse("geo:${merchant.latitude},${merchant.longitude}?q=${merchant.latitude},${merchant.longitude}(${merchant.name})")
                                        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                        mapIntent.setPackage("com.google.android.apps.maps") // Optional: specific app
                                        // In production, wrap in try-catch to handle no map app
                                        try {
                                            context.startActivity(mapIntent)
                                        } catch (e: Exception) {
                                            // Fallback or generic intent
                                            val genericIntent = Intent(Intent.ACTION_VIEW, uri)
                                            context.startActivity(genericIntent)
                                        }
                                    },
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(24.dp))
                            ) {
                                Icon(Icons.Filled.Navigation, contentDescription = "Navigate", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    // Dynamic Booking/Ordering Section based on Category
                    val categoryName = merchant.category?.name ?: ""
                    
                    when {
                        categoryName.contains("酒店") -> HotelBookingView(detailState.services)
                        categoryName.contains("KTV") -> KTVBookingView(detailState.services)
                        categoryName.contains("美发") || categoryName.contains("洗浴") || categoryName.contains("SPA") -> ServiceBookingView(detailState.services)
                        else -> FoodOrderingView(detailState.services) { items ->
                            viewModel.createOrder(merchant.id, items)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(80.dp)) // Bottom padding for FAB/Bar
                }

                // Loading Overlay for Order
                if (orderState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f))
                            .clickable(enabled = false) {}, // Block clicks
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }
        }
    }
}
