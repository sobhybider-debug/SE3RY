package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.model.Product
import com.example.model.SavedComparison
import com.example.ui.components.Se3ryProductImage
import com.example.ui.components.formatEgp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SuccessGreen

@Composable
fun CompareScreen(
    strings: AppStrings,
    compareProducts: List<Product>,
    allProducts: List<Product>,
    savedComparisons: List<SavedComparison>,
    onToggleCompare: (String) -> Unit,
    onSaveComparison: (String) -> Unit,
    onLoadComparison: (List<String>) -> Unit,
    onOpenProduct: (String) -> Unit
) {
    val isArabic = strings.isArabic
    val context = LocalContext.current
    var showAddPicker by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }

    val bestValueId = remember(compareProducts) {
        compareProducts.maxByOrNull { p ->
            val avgSpec = p.specs.mapNotNull { it.numericScore }.average().takeIf { !it.isNaN() } ?: (p.rating * 1.8)
            avgSpec / (p.currentPriceEgp.coerceAtLeast(1.0) / 10000.0)
        }?.id
    }
    val lowestPriceId = remember(compareProducts) {
        compareProducts.minByOrNull { it.currentPriceEgp }?.id
    }
    val highestRatedId = remember(compareProducts) {
        compareProducts.maxByOrNull { it.rating }?.id
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isArabic) "مقارنة المنتجات (${compareProducts.size}/5)" else "Compare Products (${compareProducts.size}/5)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic) "قارن بين 2 إلى 5 منتجات مع تمييز الفائز في كل معيار" else "Compare 2-5 items with automatic winners",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (compareProducts.size < 5) {
                        Button(
                            onClick = { showAddPicker = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("compare_add_btn")
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isArabic) "إضافة" else "Add")
                        }
                    }
                }
            }
        }

        if (compareProducts.size < 2) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isArabic) "أضف منتجين على الأقل لبدء المقارنة الذكية." else "Add at least 2 products to compare.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { showAddPicker = true }) {
                            Text(if (isArabic) "اختر منتجات من الكتالوج" else "Pick Products")
                        }
                    }
                }
            }
        } else {
            // Action bar: Save & Share
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.weight(1f).testTag("compare_save_btn")
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isArabic) "حفظ المقارنة" else "Save")
                    }
                    OutlinedButton(
                        onClick = {
                            val summary = compareProducts.joinToString("\n") { p ->
                                "• ${p.displayName(isArabic)}: ${formatEgp(p.currentPriceEgp, isArabic)} (★ ${p.rating})"
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, "مقارنة سِعري SE3RY:\n$summary")
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(intent, strings.share))
                        },
                        modifier = Modifier.weight(1f).testTag("compare_share_btn")
                    ) {
                        Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.share)
                    }
                }
            }

            // Side-by-side horizontal scrollable comparison matrix
            item {
                val hScroll = rememberScrollState()
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .horizontalScroll(hScroll)
                            .padding(12.dp)
                    ) {
                        // Header cards row
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Spacer(Modifier.width(108.dp))
                            compareProducts.forEach { p ->
                                Column(
                                    modifier = Modifier
                                        .width(156.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                        .padding(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(84.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onOpenProduct(p.id) }
                                    ) {
                                        Se3ryProductImage(
                                            imageKey = p.imageKey,
                                            imageUrl = p.imageUrls.firstOrNull(),
                                            contentDescription = p.displayName(isArabic),
                                            isIllustrative = false,
                                            illustrativeLabel = "",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = { onToggleCompare(p.id) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(28.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                        ) {
                                            Icon(Icons.Rounded.Close, "Remove", tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(p.displayName(isArabic), style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    if (p.id == bestValueId) {
                                        Spacer(Modifier.height(4.dp))
                                        Surface(color = GoldAccent, shape = RoundedCornerShape(6.dp)) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.EmojiEvents, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = if (isArabic) "أفضل قيمة" else "Best Value",
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(Modifier.padding(vertical = 8.dp))

                        // Price row
                        CompareMetricRow(
                            label = if (isArabic) "السعر" else "Price",
                            values = compareProducts.map { p ->
                                formatEgp(p.currentPriceEgp, isArabic) to (p.id == lowestPriceId)
                            }
                        )
                        // Rating row
                        CompareMetricRow(
                            label = if (isArabic) "التقييم" else "Rating",
                            values = compareProducts.map { p ->
                                "★ ${p.rating}" to (p.id == highestRatedId)
                            }
                        )
                        // Spec rows union
                        val specKeys = compareProducts.flatMap { p -> p.specs.map { it.keyAr to it.keyEn } }.distinctBy { it.first }
                        specKeys.forEach { (kAr, kEn) ->
                            val maxScore = compareProducts.mapNotNull { p ->
                                p.specs.firstOrNull { it.keyAr == kAr }?.numericScore
                            }.maxOrNull()
                            CompareMetricRow(
                                label = if (isArabic) kAr else kEn,
                                values = compareProducts.map { p ->
                                    val sp = p.specs.firstOrNull { it.keyAr == kAr }
                                    val txt = sp?.let { if (isArabic) it.valueAr else it.valueEn } ?: "—"
                                    val isWin = maxScore != null && sp?.numericScore == maxScore
                                    txt to isWin
                                }
                            )
                        }
                        // Pros / Cons summary
                        CompareMetricRow(
                            label = strings.prosTitle,
                            values = compareProducts.map { p -> (p.prosAr.firstOrNull() ?: "—") to false }
                        )
                        CompareMetricRow(
                            label = strings.consTitle,
                            values = compareProducts.map { p -> (p.consAr.firstOrNull() ?: "—") to false }
                        )
                    }
                }
            }
        }

        // Saved Comparisons List
        if (savedComparisons.isNotEmpty()) {
            item {
                Text(
                    text = if (isArabic) "المقارنات المحفوظة" else "Saved Comparisons",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(savedComparisons, key = { it.id }) { cmp ->
                        Card(
                            modifier = Modifier
                                .width(220.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onLoadComparison(cmp.productIds) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(cmp.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (isArabic) "${cmp.productIds.size} منتجات" else "${cmp.productIds.size} products",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddPicker) {
        val remaining = allProducts.filter { p -> compareProducts.none { it.id == p.id } }
        AlertDialog(
            onDismissRequest = { showAddPicker = false },
            title = { Text(if (isArabic) "أضف منتجاً للمقارنة" else "Add to Compare") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(remaining, key = { it.id }) { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onToggleCompare(p.id)
                                    showAddPicker = false
                                }
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.displayName(isArabic), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(formatEgp(p.currentPriceEgp, isArabic), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Icon(Icons.Rounded.Add, null)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddPicker = false }) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            }
        )
    }

    if (showSaveDialog) {
        var title by remember { mutableStateOf(compareProducts.take(2).joinToString(" vs ") { it.brand }) }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(if (isArabic) "حفظ المقارنة" else "Save Comparison") },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isArabic) "اسم المقارنة" else "Comparison title") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveComparison(title)
                    showSaveDialog = false
                }) {
                    Text(if (isArabic) "حفظ" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun CompareMetricRow(
    label: String,
    values: List<Pair<String, Boolean>>
) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(108.dp)
        )
        values.forEach { (text, isWinner) ->
            Surface(
                color = if (isWinner) SuccessGreen.copy(alpha = 0.14f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.width(156.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isWinner) {
                        Icon(Icons.Rounded.EmojiEvents, null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal,
                        color = if (isWinner) SuccessGreen else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
}
