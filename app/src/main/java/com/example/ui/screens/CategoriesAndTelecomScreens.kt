package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.data.EgyptianMarketDataset
import com.example.model.Product
import com.example.model.TelecomCarrier
import com.example.model.TelecomOffer
import com.example.model.TelecomOfferType
import com.example.ui.components.Se3ryProductCard
import com.example.ui.components.drawableForKey
import com.example.ui.components.formatEgp
import com.example.ui.theme.MidnightNavy

@Composable
fun CategoriesHubScreen(
    strings: AppStrings,
    products: List<Product>,
    onOpenCategory: (String) -> Unit,
    onOpenTelecom: () -> Unit
) {
    val isArabic = strings.isArabic

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.categoriesTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Prominent Dedicated Telecom & Recharge Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenTelecom)
                    .testTag("open_telecom_hub_card"),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CellTower, null, tint = Color(0xFF10B981))
                            Text(
                                text = strings.telecomHubTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.telecomHubSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.SimCard,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        items(EgyptianMarketDataset.categories, key = { it.id }) { cat ->
            val count = products.count { it.categoryId == cat.id }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenCategory(cat.id) }
                    .testTag("category_row_${cat.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = drawableForKey(cat.imageKey)),
                        contentDescription = if (isArabic) cat.nameAr else cat.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) cat.nameAr else cat.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = Color(cat.accentHex).copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "$count",
                                    color = Color(cat.accentHex),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        val subs = if (isArabic) cat.subCategoriesAr else cat.subCategoriesEn
                        Text(
                            text = subs.take(5).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryProductsScreen(
    categoryId: String,
    strings: AppStrings,
    products: List<Product>,
    favoriteIds: Set<String>,
    compareIds: Set<String>,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onToggleCompare: (String) -> Unit
) {
    val isArabic = strings.isArabic
    val category = EgyptianMarketDataset.categories.firstOrNull { it.id == categoryId }
    val catProducts = remember(products, categoryId) { products.filter { it.categoryId == categoryId } }
    var selectedSub by remember { mutableStateOf("all") }
    var sortByLowPrice by remember { mutableStateOf(false) }

    val filtered = remember(catProducts, selectedSub, sortByLowPrice) {
        val base = if (selectedSub == "all") catProducts else {
            catProducts.filter {
                it.subCategory.equals(selectedSub, ignoreCase = true) ||
                    it.brand.equals(selectedSub, ignoreCase = true) ||
                    (selectedSub == "سيارات مستعملة" && it.condition.code == "used") ||
                    (selectedSub == "سيارات جديدة" && it.condition.code == "new")
            }
        }
        if (sortByLowPrice) base.sortedBy { it.currentPriceEgp } else base
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = category?.let { if (isArabic) it.nameAr else it.nameEn } ?: categoryId,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("category_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        if (category != null) {
            val subs = if (isArabic) category.subCategoriesAr else category.subCategoriesEn
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedSub == "all",
                        onClick = { selectedSub = "all" },
                        label = { Text(if (isArabic) "الكل" else "All") }
                    )
                }
                items(subs) { sub ->
                    FilterChip(
                        selected = selectedSub == sub,
                        onClick = { selectedSub = sub },
                        label = { Text(sub) }
                    )
                }
                item {
                    FilterChip(
                        selected = sortByLowPrice,
                        onClick = { sortByLowPrice = !sortByLowPrice },
                        label = { Text(if (isArabic) "الأرخص أولاً" else "Lowest Price") }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (isArabic) "لا توجد منتجات مؤكدة في هذا القسم الفرعي حالياً." else "No verified items in this sub-category yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 168.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { product ->
                    Se3ryProductCard(
                        product = product,
                        isArabic = isArabic,
                        isFavorite = favoriteIds.contains(product.id),
                        isInCompare = compareIds.contains(product.id),
                        onClick = { onOpenProduct(product.id) },
                        onToggleFavorite = { onToggleFavorite(product) },
                        onToggleCompare = { onToggleCompare(product.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TelecomHubScreen(
    strings: AppStrings,
    offers: List<TelecomOffer>,
    onBack: () -> Unit
) {
    val isArabic = strings.isArabic
    val context = LocalContext.current
    var selectedCarrier by remember { mutableStateOf(TelecomCarrier.VODAFONE) }
    var selectedType by remember { mutableStateOf(TelecomOfferType.RECHARGE_CARD) }

    val carrierOffers = remember(offers, selectedCarrier, selectedType) {
        offers.filter { it.carrier == selectedCarrier && it.type == selectedType }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.telecomHubTitle, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("telecom_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        // 4 Carriers Selector
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(TelecomCarrier.entries) { carrier ->
                val isSelected = carrier == selectedCarrier
                val accent = Color(carrier.accentHex)
                Surface(
                    color = if (isSelected) accent else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedCarrier = carrier }
                        .testTag("carrier_tab_${carrier.id}")
                ) {
                    Text(
                        text = if (isArabic) carrier.nameAr else carrier.nameEn,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // 5 Sub-Sections Tabs
        val tabIndex = TelecomOfferType.entries.indexOf(selectedType)
        ScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 16.dp) {
            TelecomOfferType.entries.forEach { t ->
                Tab(
                    selected = t == selectedType,
                    onClick = { selectedType = t },
                    text = {
                        Text(
                            text = if (isArabic) t.labelAr else t.labelEn,
                            fontWeight = if (t == selectedType) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Carrier summary header with official portal link
            item {
                val accent = Color(selectedCarrier.accentHex)
                Card(
                    colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) selectedCarrier.nameAr else selectedCarrier.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) "بيانات سارية ومراجعة حسب الموقع الرسمي للشركة" else "Active plans per official carrier portal",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(selectedCarrier.officialUrl))
                                context.startActivity(intent)
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isArabic) "الموقع الرسمي" else "Official")
                        }
                    }
                }
            }

            if (carrierOffers.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (isArabic) "لا توجد عروض مضافة في هذا التبويب حالياً." else "No offers listed in this tab yet.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(carrierOffers, key = { it.id }) { offer ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = if (isArabic) offer.titleAr else offer.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatEgp(offer.priceEgp, isArabic),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (offer.quotaLabel.isNotBlank()) {
                                Text(
                                    text = offer.quotaLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (offer.actualBalanceEgp != null) {
                                    TelecomBadge(
                                        if (isArabic) "صافي الرصيد: ${offer.actualBalanceEgp.toInt()} ج.م"
                                        else "Net Balance: ${offer.actualBalanceEgp.toInt()} EGP"
                                    )
                                }
                                if (offer.costPerGbEgp != null) {
                                    TelecomBadge(
                                        if (isArabic) "تكلفة الجيجا: ${String.format("%.2f", offer.costPerGbEgp)} ج.م"
                                        else "Per GB: ${String.format("%.2f", offer.costPerGbEgp)} EGP"
                                    )
                                }
                                if (offer.validityLabel.isNotBlank()) {
                                    TelecomBadge(offer.validityLabel)
                                }
                                if (offer.subscriptionCode.isNotBlank()) {
                                    TelecomBadge(
                                        if (isArabic) "الكود: ${offer.subscriptionCode}" else "Code: ${offer.subscriptionCode}"
                                    )
                                }
                            }

                            if (offer.termsAr.isNotBlank()) {
                                Text(
                                    text = if (isArabic) offer.termsAr else offer.termsEn.ifBlank { offer.termsAr },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${strings.verifiedSource}: ${offer.priceSource} • ${offer.lastUpdatedLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelecomBadge(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
