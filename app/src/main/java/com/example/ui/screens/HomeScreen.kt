package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppStrings
import com.example.data.EgyptianMarketDataset
import com.example.model.Product
import com.example.ui.components.Se3ryProductCard
import com.example.ui.components.drawableForKey
import com.example.ui.components.formatEgp
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldBright
import com.example.ui.theme.MidnightNavy

@Composable
fun HomeScreen(
    strings: AppStrings,
    products: List<Product>,
    favoriteIds: Set<String>,
    compareIds: Set<String>,
    isDarkTheme: Boolean,
    isStaff: Boolean,
    onOpenSearch: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenTelecom: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onToggleCompare: (String) -> Unit,
    onLaunchComparisonPair: (List<String>) -> Unit,
    onOpenTools: () -> Unit,
    onOpenAdmin: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val isArabic = strings.isArabic
    val deals = products.filter { it.featuredDeal || it.discountPercent > 0 }
    val priceDrops = products.filter { it.discountPercent > 0 }.sortedByDescending { it.discountPercent }
    val mostViewed = products.sortedByDescending { it.viewCount }.take(8)
    val topRated = products.sortedByDescending { it.rating }.take(8)
    val worthBuying = products.filter { it.worthBuying }
    val newArrivals = products.filter { it.isNewArrival || it.releaseYear >= "2025" }.ifEmpty { products.take(6) }
    val bestSellers = products.sortedBy { it.salesRank }.take(8)
    val personalized = products.filter { it.categoryId in listOf("phones", "electronics", "supermarket") }.take(6)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Top Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_se3ry_logo),
                        contentDescription = "SE3RY Logo",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column {
                        Text(
                            text = "SE3RY • سِعري",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.tagline,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isStaff) {
                        IconButton(
                            onClick = onOpenAdmin,
                            modifier = Modifier.testTag("home_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = strings.adminDashboard,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("home_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = strings.themeLabel
                        )
                    }
                    IconButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier.testTag("home_lang_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = strings.languageLabel
                        )
                    }
                }
            }
        }

        // 2. Large Smart Search Bar
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenSearch)
                    .testTag("home_search_bar"),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 2.dp,
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = strings.searchPlaceholder,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.searchPlaceholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(18.dp)
                        )
                    }
                }
            }
        }

        // 3. Hero Banner with Telecom & Budget Calculator CTAs
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "SE3RY Egypt Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MidnightNavy.copy(alpha = 0.88f),
                                    DeepSlate.copy(alpha = 0.65f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Surface(
                            color = EmeraldBright.copy(alpha = 0.22f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = if (isArabic) "السوق المصري • جنيه مصري EGP" else "Egyptian Market • EGP",
                                color = EmeraldBright,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isArabic) "اعرف السعر الحقيقي والبديل الأذكى" else "True Prices & Smarter Alternatives",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenTelecom,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldBright,
                                contentColor = MidnightNavy
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("hero_telecom_btn")
                        ) {
                            Icon(Icons.Rounded.SimCard, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.telecomHubTitle, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onOpenTools,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = MidnightNavy
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("hero_budget_btn")
                        ) {
                            Icon(Icons.Rounded.Calculate, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.budgetCalculator, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. Visual Categories Carousel
        item {
            SectionTitle(title = strings.categoriesTitle, isArabic = isArabic)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CategoryVisualTile(
                        title = strings.telecomHubTitle,
                        imageRes = R.drawable.img_hero_banner,
                        accent = Color(0xFFE60000),
                        onClick = onOpenTelecom,
                        tag = "cat_tile_telecom"
                    )
                }
                items(EgyptianMarketDataset.categories, key = { it.id }) { cat ->
                    CategoryVisualTile(
                        title = if (isArabic) cat.nameAr else cat.nameEn,
                        imageRes = drawableForKey(cat.imageKey),
                        accent = Color(cat.accentHex),
                        onClick = { onOpenCategory(cat.id) },
                        tag = "cat_tile_${cat.id}"
                    )
                }
            }
        }

        // 5. Popular Comparisons Card Strip
        item {
            SectionTitle(title = strings.popularComparisons, isArabic = isArabic)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val pairs = listOf(
                    Triple(
                        if (isArabic) "Galaxy A55 ضد Redmi Note 13 Pro" else "Galaxy A55 vs Redmi Note 13 Pro",
                        listOf("phone_samsung_a55", "phone_xiaomi_redmi_note_13_pro"),
                        if (isArabic) "فئة 14 - 19 ألف" else "14k - 19k EGP"
                    ),
                    Triple(
                        if (isArabic) "نيسان صني 2025 ضد إم جي 5" else "Nissan Sunny vs MG 5 2025",
                        listOf("car_nissan_sunny_2025", "car_mg5_2025"),
                        if (isArabic) "مقارنة سيارات اقتصادية" else "Economy Sedans"
                    ),
                    Triple(
                        if (isArabic) "Lenovo IdeaPad ضد MacBook Air M3" else "Lenovo IdeaPad vs MacBook Air",
                        listOf("elec_lenovo_ideapad_slim3", "elec_macbook_air_m3"),
                        if (isArabic) "لابتوبات الدراسة والعمل" else "Study & Work Laptops"
                    )
                )
                items(pairs) { (title, ids, badge) ->
                    Card(
                        modifier = Modifier
                            .width(260.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onLaunchComparisonPair(ids) }
                            .testTag("popular_cmp_${ids.first()}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CompareArrows, null, tint = MaterialTheme.colorScheme.primary)
                                Text(badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.compareNow,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 6. Best Deals Today
        if (deals.isNotEmpty()) {
            item {
                ProductHorizontalSection(
                    title = strings.bestDealsToday,
                    products = deals,
                    isArabic = isArabic,
                    favoriteIds = favoriteIds,
                    compareIds = compareIds,
                    onOpenProduct = onOpenProduct,
                    onToggleFavorite = onToggleFavorite,
                    onToggleCompare = onToggleCompare
                )
            }
        }

        // 7. Price Drops
        if (priceDrops.isNotEmpty()) {
            item {
                SectionTitle(
                    title = strings.priceDrops,
                    isArabic = isArabic,
                    trailingIcon = {
                        Icon(Icons.Rounded.TrendingDown, null, tint = MaterialTheme.colorScheme.primary)
                    }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(priceDrops, key = { "drop_${it.id}" }) { p ->
                        Card(
                            modifier = Modifier
                                .width(220.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenProduct(p.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("-${p.discountPercent}%", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text(p.displayName(isArabic), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                                Text(formatEgp(p.currentPriceEgp, isArabic), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 8. Most Viewed
        item {
            ProductHorizontalSection(
                title = strings.mostViewed,
                products = mostViewed,
                isArabic = isArabic,
                favoriteIds = favoriteIds,
                compareIds = compareIds,
                onOpenProduct = onOpenProduct,
                onToggleFavorite = onToggleFavorite,
                onToggleCompare = onToggleCompare
            )
        }

        // 9. Top Rated & Worth Buying
        item {
            ProductHorizontalSection(
                title = "${strings.topRated} • ${strings.worthBuying}",
                products = (worthBuying + topRated).distinctBy { it.id }.take(8),
                isArabic = isArabic,
                favoriteIds = favoriteIds,
                compareIds = compareIds,
                onOpenProduct = onOpenProduct,
                onToggleFavorite = onToggleFavorite,
                onToggleCompare = onToggleCompare
            )
        }

        // 10. New Arrivals & Best Sellers & Personalized
        item {
            ProductHorizontalSection(
                title = "${strings.newProducts} • ${strings.bestSelling}",
                products = (newArrivals + bestSellers + personalized).distinctBy { it.id }.take(10),
                isArabic = isArabic,
                favoriteIds = favoriteIds,
                compareIds = compareIds,
                onOpenProduct = onOpenProduct,
                onToggleFavorite = onToggleFavorite,
                onToggleCompare = onToggleCompare
            )
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    isArabic: Boolean,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        trailingIcon?.invoke()
    }
}

@Composable
private fun CategoryVisualTile(
    title: String,
    imageRes: Int,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(106.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(accent.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.78f))
                        )
                    )
            )
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            )
        }
    }
}

@Composable
private fun ProductHorizontalSection(
    title: String,
    products: List<Product>,
    isArabic: Boolean,
    favoriteIds: Set<String>,
    compareIds: Set<String>,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onToggleCompare: (String) -> Unit
) {
    Column {
        SectionTitle(title = title, isArabic = isArabic)
        Spacer(Modifier.height(6.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { it.id }) { product ->
                Se3ryProductCard(
                    product = product,
                    isArabic = isArabic,
                    isFavorite = favoriteIds.contains(product.id),
                    isInCompare = compareIds.contains(product.id),
                    onClick = { onOpenProduct(product.id) },
                    onToggleFavorite = { onToggleFavorite(product) },
                    onToggleCompare = { onToggleCompare(product.id) },
                    modifier = Modifier.width(188.dp)
                )
            }
        }
    }
}
