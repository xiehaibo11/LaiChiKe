package com.lai.chike.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lai.chike.viewmodel.MerchantViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navController: NavController,
    orderId: String,
    viewModel: MerchantViewModel = viewModel()
) {
    val context = LocalContext.current
    val orderState by viewModel.orderState.collectAsState()
    
    // In a real app, we would load order details here to show the amount.
    // For simplicity, we assume amount is passed or just show a placeholder, 
    // or we could fetch order detail via another ViewModel call.
    // Let's keep it simple: "支付订单: {orderId}"
    
    LaunchedEffect(orderState.paySuccess) {
        if (orderState.paySuccess) {
            Toast.makeText(context, "支付成功！", Toast.LENGTH_LONG).show()
            viewModel.resetOrderState()
            // Navigate to home or order list, clearing stack back to home
            navController.navigate("home") {
                popUpTo("home") { inclusive = true }
            }
        }
    }

    LaunchedEffect(orderState.error) {
        if (orderState.error != null) {
            Toast.makeText(context, "支付失败: ${orderState.error}", Toast.LENGTH_SHORT).show()
            // Don't reset immediately, let user retry
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("收银台") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5F6F8))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Order Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("订单编号", fontSize = 12.sp, color = Color.Gray)
                    Text(orderId, fontSize = 14.sp, modifier = Modifier.padding(bottom = 16.dp))
                    
                    Text("支付金额", fontSize = 14.sp, color = Color.Gray)
                    Text("¥ ???", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Black) // Placeholder amount
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("选择支付方式", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(8.dp))

            // Payment Methods
            PaymentMethodItem("微信支付", Color(0xFF09BB07)) {
                viewModel.payOrder(orderId, "WECHAT")
            }
            Spacer(modifier = Modifier.height(12.dp))
            PaymentMethodItem("支付宝", Color(0xFF108EE9)) {
                viewModel.payOrder(orderId, "ALIPAY")
            }
            
            if (orderState.isLoading) {
                Spacer(modifier = Modifier.height(24.dp))
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun PaymentMethodItem(name: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(Icons.Filled.CreditCard, contentDescription = null, tint = color)
            Spacer(modifier = Modifier.width(16.dp))
            Text(name, color = Color.Black, fontSize = 16.sp)
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.LightGray)
        }
    }
}
