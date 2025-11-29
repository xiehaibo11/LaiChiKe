package com.lai.chike.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lai.chike.viewmodel.MerchantViewModel
import com.lai.chike.viewmodel.OrderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    navController: NavController,
    merchantId: String,
    merchantViewModel: MerchantViewModel = viewModel(),
    orderViewModel: OrderViewModel = viewModel()
) {
    val detailState by merchantViewModel.detailState.collectAsState()
    val listState by orderViewModel.listState.collectAsState()
    val createResult by orderViewModel.createBookingResult.collectAsState()

    var bookingDate by remember { mutableStateOf("") }
    var bookingTime by remember { mutableStateOf("") }
    var personCount by remember { mutableStateOf("1") }
    var contactName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var remark by remember { mutableStateOf("") }

    // 加载商家信息
    LaunchedEffect(merchantId) {
        merchantViewModel.loadMerchantDetail(merchantId)
    }

    // 预约成功后跳转
    LaunchedEffect(createResult) {
        createResult?.let {
            orderViewModel.clearResults()
            navController.navigate("orders") {
                popUpTo("booking/$merchantId") { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("预约服务") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F6F8))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 商家信息
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = detailState.merchant?.name ?: "加载中...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = detailState.merchant?.address ?: "",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // 预约表单
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "预约信息",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = bookingDate,
                        onValueChange = { bookingDate = it },
                        label = { Text("预约日期") },
                        placeholder = { Text("如：2024-01-15") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bookingTime,
                        onValueChange = { bookingTime = it },
                        label = { Text("预约时间") },
                        placeholder = { Text("如：14:00") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = personCount,
                        onValueChange = { personCount = it.filter { c -> c.isDigit() } },
                        label = { Text("预约人数") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = contactName,
                        onValueChange = { contactName = it },
                        label = { Text("联系人姓名") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = contactPhone,
                        onValueChange = { contactPhone = it },
                        label = { Text("联系电话") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = remark,
                        onValueChange = { remark = it },
                        label = { Text("备注（选填）") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 提交按钮
            Button(
                onClick = {
                    orderViewModel.createBooking(
                        merchantId = merchantId,
                        bookingDate = bookingDate,
                        bookingTime = bookingTime,
                        personCount = personCount.toIntOrNull() ?: 1,
                        contactName = contactName,
                        contactPhone = contactPhone,
                        remark = remark.ifBlank { null }
                    )
                },
                enabled = bookingDate.isNotBlank() && bookingTime.isNotBlank() &&
                        contactName.isNotBlank() && contactPhone.isNotBlank() &&
                        !listState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF667EEA)
                )
            ) {
                if (listState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White
                    )
                } else {
                    Text("提交预约", fontSize = 16.sp)
                }
            }
        }

        // 错误提示
        listState.error?.let { error ->
            Snackbar(
                modifier = Modifier.padding(16.dp),
                action = {
                    TextButton(onClick = { orderViewModel.clearError() }) {
                        Text("关闭")
                    }
                }
            ) {
                Text(error)
            }
        }
    }
}
