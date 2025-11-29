package com.lai.chike.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lai.chike.data.models.Service
import com.lai.chike.data.models.OrderItemRequest

@Composable
fun FoodOrderingView(
    services: List<Service>,
    onCheckout: (List<OrderItemRequest>) -> Unit
) {
    // In a real app, we would group services by some category field.
    // For now, we put everything under "全部".
    val categories = listOf("全部")
    var selectedCategory by remember { mutableStateOf(0) }
    var cart by remember { mutableStateOf(mapOf<String, Int>()) } // id -> count

    Column(modifier = Modifier.fillMaxSize()) {
        Text("在线点餐", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(16.dp))
        
        Row(modifier = Modifier.weight(1f)) {
            // Left: Categories
            LazyColumn(
                modifier = Modifier
                    .width(100.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFF0F0F0))
            ) {
                items(categories.size) { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(if (selectedCategory == index) Color.White else Color.Transparent)
                            .clickable { selectedCategory = index },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            categories[index],
                            fontWeight = if (selectedCategory == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedCategory == index) MaterialTheme.colorScheme.primary else Color.Black
                        )
                    }
                }
            }
            
            // Right: Items
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp)
            ) {
                // Show all services since we only have one category for now
                items(services) { item ->
                    FoodItemRow(item, cart[item.id] ?: 0) { delta ->
                        val current = cart[item.id] ?: 0
                        val newCount = current + delta
                        if (newCount >= 0) {
                            cart = cart.toMutableMap().apply { put(item.id, newCount) }
                        }
                    }
                    Divider(color = Color.LightGray.copy(alpha = 0.3f))
                }
            }
        }
        
        // Bottom Cart Bar
        if (cart.isNotEmpty()) {
            val total = cart.entries.sumOf { (id, count) -> (services.find { it.id == id }?.price ?: 0.0) * count }
            Surface(
                color = Color(0xFF333333),
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth().height(60.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("合计: ¥$total", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("已选 ${cart.values.sum()} 件", fontSize = 12.sp, color = Color.Gray)
                    }
                    Button(
                        onClick = { 
                            val items = cart.map { (id, qty) -> OrderItemRequest(id, qty) }
                            onCheckout(items)
                        }, 
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) {
                        Text("去结算")
                    }
                }
            }
        }
    }
}

@Composable
fun FoodItemRow(item: Service, count: Int, onCountChange: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(60.dp).background(Color.LightGray, androidx.compose.foundation.shape.RoundedCornerShape(8.dp)))
        Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(item.name, fontWeight = FontWeight.Bold)
            Text("¥${item.price}", color = Color.Red, fontSize = 14.sp)
        }
        
        if (count > 0) {
            IconButton(onClick = { onCountChange(-1) }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Remove, null, tint = MaterialTheme.colorScheme.primary)
            }
            Text(count.toString(), modifier = Modifier.padding(horizontal = 8.dp))
        }
        IconButton(onClick = { onCountChange(1) }, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Filled.Add, null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
