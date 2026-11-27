package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.data.EgyptianMarketDataset
import com.example.model.Product
import com.example.model.SearchHistoryEntry
import com.example.ui.components.Se3ryProductCard
import com.example.ui.viewmodel.SearchFilterState
import com.example.ui.viewmodel.SortOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    strings: AppStrings,
    filter: SearchFilterState,
    results: List<Product>,
    history: List<SearchHistoryEntry>,
    favoriteIds: Set<String>,
    compareIds: Set<String>,
    onBack: () -> Unit,
    onUpdateFilter: ((SearchFilterState) -> SearchFilterState) -> Unit,
    onCommitSearch: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onToggleCompare: (String) -> Unit
) {
    val isArabic = strings.isArabic
    var showFilters by remember { mutableStateOf(false) }
    var minPriceInput by remember { mutableStateOf(filter.minPrice?.toInt()?.toString() ?: "") }
    var maxPriceInput by remember { mutableStateOf(filter.maxPrice?.toInt()?.toString() ?: "") }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(if (isArabic) "البحث الذكي" else "Smart Search", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("search_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(
                    onClick = { showFilters = !showFilters },
                    modifier = Modifier.testTag("search_filters_toggle")
                ) {
                    Icon(Icons.Rounded.FilterList, contentDescription = "Filters")
                }
            }
        )

        OutlinedTextField(
            value = filter.query,
            onValueChange = { q -> onUpdateFilter { it.copy(query = q) } },
            placeholder = { Text(strings.searchPlaceholder) },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = {
                if (filter.query.isNotEmpty()) {
                    IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onCommitSearch(filter.query) }),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("smart_search_input")
        )

        if (history.isNotEmpty() && filter.query.isBlank()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history.take(8), key = { it.id }) { h ->
                    AssistChip(
                        onClick = { onUpdateFilter { it.copy(query = h.queryText) } },
                        leadingIcon = { Icon(Icons.Rounded.History, null, modifier = Modifier.padding(2.dp)) },
                        label = { Text(h.queryText) }
                    )
                }
            }
        }

        // Category Quick Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filter.categoryId == "all",
                    onClick = { onUpdateFilter { it.copy(categoryId = "all") } },
                    label = { Text(if (isArabic) "كل الأقسام" else "All") }
                )
            }
            items(EgyptianMarketDataset.categories) { cat ->
                FilterChip(
                    selected = filter.categoryId == cat.id,
                    onClick = { onUpdateFilter { it.copy(categoryId = cat.id) } },
                    label = { Text(if (isArabic) cat.nameAr else cat.nameEn) }
                )
            }
        }

        // Sort Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SortOption.entries) { sortOpt ->
                FilterChip(
                    selected = filter.sort == sortOpt,
                    onClick = { onUpdateFilter { it.copy(sort = sortOpt) } },
                    label = { Text(if (isArabic) sortOpt.labelAr else sortOpt.labelEn) }
                )
            }
        }

        if (showFilters) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minPriceInput,
                            onValueChange = { txt ->
                                minPriceInput = txt
                                onUpdateFilter { it.copy(minPrice = txt.toDoubleOrNull()) }
                            },
                            label = { Text(if (isArabic) "أقل سعر (ج.م)" else "Min Price") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxPriceInput,
                            onValueChange = { txt ->
                                maxPriceInput = txt
                                onUpdateFilter { it.copy(maxPrice = txt.toDoubleOrNull()) }
                            },
                            label = { Text(if (isArabic) "أعلى سعر (ج.م)" else "Max Price") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("all" to (if (isArabic) "الكل" else "All"), "new" to (if (isArabic) "جديد" else "New"), "used" to (if (isArabic) "مستعمل" else "Used")).forEach { (code, lbl) ->
                            FilterChip(
                                selected = filter.condition == code,
                                onClick = { onUpdateFilter { it.copy(condition = code) } },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = if (isArabic) "${results.size} نتيجة متاحة" else "${results.size} results",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        if (results.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (isArabic) "لم يتم العثور على نتائج مطابقة — جرّب تعديل الفلاتر أو البحث." else "No matching products found.",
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
                items(results, key = { it.id }) { product ->
                    Se3ryProductCard(
                        product = product,
                        isArabic = isArabic,
                        isFavorite = favoriteIds.contains(product.id),
                        isInCompare = compareIds.contains(product.id),
                        onClick = {
                            onCommitSearch(filter.query)
                            onOpenProduct(product.id)
                        },
                        onToggleFavorite = { onToggleFavorite(product) },
                        onToggleCompare = { onToggleCompare(product.id) }
                    )
                }
            }
        }
    }
}
