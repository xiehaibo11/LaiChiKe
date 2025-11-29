package com.lai.chike

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.material3.icons.Icons
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.aspectRatio
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.lai.chike.data.models.Merchant
import com.lai.chike.data.models.Order
import com.lai.chike.data.models.User
import com.lai.chike.ui.screens.HomeScreen
import com.lai.chike.ui.navigation.LaiChikeNavigation
import com.lai.chike.ui.theme.LaiChikeTheme
import com.lai.chike.viewmodel.HomeViewModel
import com.lai.chike.data.network.MerchantRepository
import com.lai.chike.data.network.OrderRepository
import com.lai.chike.data.network.UserRepository

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val configuration = LocalConfiguration.current

    // 计算屏幕宽度
    val screenWidth = configuration.screenWidthDp

    // 状态管理
    val merchants by viewModel.merchants.collectAsStateWithLifecycle()
    val nearbyMerchants by viewModel.nearbyMerchants.collectAsStateWithLifecycle()
    val popularMerchants by viewModel.popularMerchants.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    // 搜索查询
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    // 筛选分类
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    // 搜索状态
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    // 是否有更多数据
    val hasMore by viewModel.hasMoreMerchants.collectAsStateWithLifecycle()
    val hasMoreNearby by viewModel.hasMoreNearbyMerchants.collectAsStateWithLifecycle()
    val hasMorePopular by viewModel.hasMorePopularMerchants.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        content = {
            // 搜索栏
            SearchBar(
                query = searchQuery.value,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )

            // 分类导航
            CategoryTabs(
                categories = categories,
                selectedCategory = selectedCategory.value,
                onCategorySelected = { viewModel.selectCategory(it) },
                modifier = Modifier
                    .padding(bottom = 16.dp)
            )

            // 推荐商家列表
            when (selectedCategory.value === null && !loading.value && nearbyMerchants.isNotEmpty()) {
                RecommendedMerchants(
                    merchants = nearbyMerchants.value,
                    loading = loading.value,
                    navController = navController,
                    modifier = Modifier.fillMaxWidth()
                    .padding(16.dp)
                )
            } else if (selectedCategory.value === null && !loading.value && popularMerchants.isNotEmpty()) {
                PopularMerchants(
                    merchants = popularMerchants.value,
                    loading = loading.value,
                    navController = navController,
                    modifier = Modifier.fillMaxWidth()
                    .padding(16.dp)
                )
            } else {
                // 分类商家列表
                MerchantsGrid(
                    merchants = merchants.value,
                    loading = loading.value,
                    navController = navController,
                    modifier = Modifier.fillMaxWidth()
                    .padding(16.dp)
                )
            }

            // 空状态
            if (loading.value || uiState.errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = "搜索商家、美食、服务",
        modifier = Modifier
            .fillMaxWidth()
            .shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    )
}

@Composable
fun CategoryTabs(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberLazyListState()
    val selectedIndex = remember(selectedCategory) {
        categories.indexOf(selectedCategory ?: "")
    }

    LazyRow(
        state = scrollState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(categories.size) { index ->
            FilterChip(
                text = categories[index],
                selected = index === selectedIndex,
                onClick = { onCategorySelected(categories[index]) }
            )
        }
    }
}

@Composable
fun FilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        onClick = onClick,
        label = { Text(text) },
        selected = selected,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            },
            selectedLabelColor = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            selectedLeadingIconColor = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        shape = RoundedCornerShape(20.dp)
    )
    )
}

@Composable
fun RecommendedMerchants(
    merchants: List<Merchant>,
    loading: Boolean,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    items(merchants) { merchant ->
        MerchantCard(
            merchant = merchant,
            onClick = { navController.navigate("merchant_detail/${merchant.id}") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
fun PopularMerchants(
    merchants: List<Merchant>,
    loading: Boolean,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    items(merchants) { merchant ->
        MerchantCard(
            merchant = merchant,
            onClick = { navController.navigate("merchant_detail/${merchant.id}") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
    }
    }
}

@Composable
fun MerchantsGrid(
    merchants: List<Merchant>,
    loading: Boolean,
    navController: NavController,
    spanCount: Int = 3,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(spanCount),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        items(merchants) { merchant ->
            MerchantCard(
                merchant = merchant,
                onClick = { navController.navigate("merchant_detail/${merchant.id}") },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            )
        }
    }
    }
}

@Composable
fun MerchantCard(
    merchant: Merchant,
    onClick: (Merchant) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                ) {
                    // 商家Logo
                    AsyncImage(
                        model = ImageRequest
                        data = ImageRequest.Builder()
                            .data(merchant.logo)
                            .placeholder(R.drawable.ic_launcher_background)
                            .build(),
                        contentScale = ContentScale.Crop
                        modifier = Modifier
                            .size(80.dp)
                            .height(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    if (!merchant.logo) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .height(80.dp)
                                .background(Color.LightGray),
                                .clip(RoundedCornerShape(8.dp))
                                .contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "暂无Logo",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // 商家名称
                    Text(
                        text = merchant.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 评分
                    RatingBar(
                        rating = merchant.rating,
                        modifier = Modifier.size(16.dp),
                        readOnly = true,
                    stepSize = 0.5,
                        stepColors = RatingBarDefaults.colors(
                            filledColor = Color.Yellow
                        ),
                    )
                    )

                    // 价格区间
                    PriceRangeChip(priceRange = merchant.priceRange)
                    )

                    // 地址
                    Text(
                        text = merchant.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    // 距离距离
                    Text(
                        text = "${merchant.distance ?: 0}km",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    )
                }
            }
        )
    }
    }
}

@Composable
fun RatingBar(
    rating: Float,
    modifier: Modifier = Modifier.size(16.dp),
    readOnly = true,
    stepSize = 0.5,
    stepColors = RatingBarDefaults.colors(
        filledColor = Color.Yellow
    ),
) {
    repeat(5) {
        Icon(
            imageVector = if (rating >= i) Icons.Default.StarFilled else Icons.Default.StarOutline,
            tint = Color.Yellow
        )
    }
    }
}

@Composable
fun PriceRangeChip(priceRange: String) {
    val (backgroundColor, text) = when (priceRange) {
        "LOW" -> Color(0xFFFF6B6B) to MaterialTheme.colorScheme.tertiary to "实惠"
        "MEDIUM" -> Color(0xFFFF9DB0) to MaterialTheme.colorScheme.secondary to "中等"
        "HIGH" -> Color(0xFFFF45B5B) to MaterialTheme.colorScheme.error to "高档"
    } else -> {
        backgroundColor: Color.Gray to MaterialTheme.colorScheme.surface,
        textColor: Color.Black to MaterialTheme.colorScheme.onSurface
    }
    }

    Surface(
        shape = RoundedCornerShape(50.dp),
        color = backgroundColor,
        modifier = Modifier
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
    }
    )
}