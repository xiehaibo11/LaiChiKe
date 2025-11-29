package com.lai.chike.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lai.chike.data.models.Service

// ================= KTV 预订界面 =================
@Composable
fun KTVBookingView(services: List<Service>) {
    val times = listOf("18:00", "19:00", "20:00", "21:00", "22:00", "23:00")
    var selectedTime by remember { mutableStateOf("") }
    
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("选择预订时段 (今日)", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(120.dp)
        ) {
            items(times) { time ->
                Box(
                    modifier = Modifier
                        .height(45.dp)
                        .border(1.dp, if(selectedTime == time) MaterialTheme.colorScheme.primary else Color.LightGray, RoundedCornerShape(8.dp))
                        .background(if(selectedTime == time) MaterialTheme.colorScheme.primaryContainer else Color.White, RoundedCornerShape(8.dp))
                        .clickable { selectedTime = time },
                    contentAlignment = Alignment.Center
                ) {
                    Text(time, color = if(selectedTime == time) MaterialTheme.colorScheme.primary else Color.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("选择包厢类型", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))
        
        services.forEach { service ->
            KTVRoomItem(service)
        }
        if (services.isEmpty()) {
            Text("暂无包厢信息", color = Color.Gray)
        }
    }
}

@Composable
fun KTVRoomItem(service: Service) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(service.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                service.description?.let {
                    Text(it, color = Color.Gray, fontSize = 12.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("¥${service.price}", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("/小时", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Button(onClick = { /* Book */ }, modifier = Modifier.height(36.dp)) {
                    Text("预订")
                }
            }
        }
    }
}

// ================= 美发/洗浴/SPA 预约界面 =================
@Composable
fun ServiceBookingView(services: List<Service>) {
    val staff = listOf("Tony老师", "Kevin总监", "Allen首席", "Mary店长")
    var selectedStaff by remember { mutableStateOf(0) }
    
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("选择技师/发型师", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))
        
        // 横向滚动选择技师
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            staff.forEachIndexed { index, name ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { selectedStaff = index }) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(if(selectedStaff == index) MaterialTheme.colorScheme.primary else Color.LightGray)
                            .border(2.dp, if(selectedStaff == index) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(name.first().toString(), color = Color.White, fontSize = 24.sp)
                    }
                    Text(
                        name, 
                        fontSize = 12.sp, 
                        modifier = Modifier.padding(top = 4.dp),
                        fontWeight = if(selectedStaff == index) FontWeight.Bold else FontWeight.Normal,
                        color = if(selectedStaff == index) MaterialTheme.colorScheme.primary else Color.Black
                    )
                }
            }
        }

        Text("选择服务项目", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))
        services.forEach { service ->
            ServiceItem(service)
        }
        if (services.isEmpty()) {
            Text("暂无服务项目", color = Color.Gray)
        }
    }
}

@Composable
fun ServiceItem(service: Service) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(60.dp).background(Color(0xFFEEEEEE), RoundedCornerShape(8.dp)))
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(service.name, fontWeight = FontWeight.Bold)
            service.description?.let {
                Text(it, color = Color.Gray, fontSize = 12.sp)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("¥${service.price}", color = Color.Red, fontWeight = FontWeight.Bold)
            Button(
                onClick = { },
                modifier = Modifier.height(30.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
            ) {
                Text("预约", fontSize = 12.sp)
            }
        }
    }
}
