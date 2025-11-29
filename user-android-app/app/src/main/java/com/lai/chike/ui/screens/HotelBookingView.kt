package com.lai.chike.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lai.chike.data.models.Service

@Composable
fun HotelBookingView(services: List<Service>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Date Selector
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("入住", fontSize = 12.sp, color = Color.Gray)
                    Text("11月29日", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text("1晚", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("离店", fontSize = 12.sp, color = Color.Gray)
                    Text("11月30日", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        // Room List
        Text("房型选择", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            services.forEach { room ->
                HotelRoomCard(room)
                Spacer(modifier = Modifier.height(12.dp))
            }
            if (services.isEmpty()) {
                Text("暂无房型信息", color = Color.Gray, modifier = Modifier.padding(vertical = 20.dp))
            }
        }
    }
}

@Composable
fun HotelRoomCard(room: Service) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(100.dp, 120.dp)
                    .background(Color.LightGray, RoundedCornerShape(8.dp))
            )
            
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .height(120.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(room.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(modifier = Modifier.padding(top = 4.dp)) {
                        room.description?.let { desc ->
                            Text(
                                desc,
                                fontSize = 12.sp,
                                color = Color.Gray,
                                maxLines = 2
                            )
                        }
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("¥", fontSize = 12.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        Text(room.price.toString(), fontSize = 20.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        Text(" 起", fontSize = 12.sp, color = Color.Gray)
                        if (room.originalPrice != null && room.originalPrice > room.price) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "¥${room.originalPrice}",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                    Button(
                        onClick = { /* Book */ },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("预订")
                    }
                }
            }
        }
    }
}
