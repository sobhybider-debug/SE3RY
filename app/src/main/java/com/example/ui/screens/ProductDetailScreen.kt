package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.AppStrings
import com.example.model.AiAlternativeRecommendation
import com.example.model.Product
import com.example.model.ProductReview
import com.example.model.UiState
import com.example.ui.components.PriceHistoryChart
import com.example.ui.components.PriceStatusBadge
import com.example.ui.components.Se3ryProductCard
import com.example.ui.components.Se3ryProductImage
import com.example.ui.components.formatEgp
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    allProducts: List<Product>,
    strings: AppStrings,
    isFavorite: Boolean,
    isInCompare: Boolean,
    reviewsState: UiState<List<ProductReview>>,
    alternativesState: UiState<Pair<String, List<AiAlternativeRecommendation>>>,
    onBack: () -> Unit,
    onLoadExtras: () -> Unit,
    onRetryAlternatives: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleCompare: () -> Unit,
    onTrackPrice: (Double) -> Unit,
    onSubmitReview: (Int, String, String, String) -> Unit,
    onSubmitReport: (String, String, String, Double?, String) -> Unit,
    onOpenProduct: (String) -> Unit
) {
    val isArabic = strings.isArabic
    val context = LocalContext.current

    LaunchedEffect(product.id) {
        onLoadExtras()
    }

    var showWatchlistDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    val similarProducts = remember(product.id, allProducts) {
        allProducts.filter { it.categoryId == product.categoryId && it.id != product.id }.take(6)
    }
    val sortedOffers = remember(product.storeOffers) {
        product.storeOffers.sortedBy { it.priceEgp + it.shippingEgp }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(product.brand, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("detail_fav_btn")) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = strings.favorites,
                        tint = if (isFavorite) ErrorRed else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = {
                        val shareText = "${product.displayName(isArabic)} — ${formatEgp(product.currentPriceEgp, isArabic)} | SE3RY سِعري"
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, strings.share))
                    },
                    modifier = Modifier.testTag("detail_share_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = strings.share)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Multi-Image Gallery
            item {
                val galleryCount = product.imageUrls.size.coerceAtLeast(2)
                val pagerState = rememberPagerState(pageCount = { galleryCount })
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(22.dp))
                    ) { page ->
                        val url = product.imageUrls.getOrNull(page)
                        val key = if (page == 0) product.imageKey else if (product.categoryId == "cars") "cat_cars" else "hero"
                        Se3ryProductImage(
                            imageKey = key,
                            imageUrl = url,
                            contentDescription = product.displayName(isArabic),
                            isIllustrative = product.isIllustrativeImage && url.isNullOrBlank(),
                            illustrativeLabel = strings.illustrativeImageNote,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(galleryCount) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(if (pagerState.currentPage == idx) 10.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (pagerState.currentPage == idx) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                        }
                    }
                }
            }

            // 2. Title, Price, Status, Source & Primary Actions
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PriceStatusBadge(product.priceStatus, isArabic)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${product.rating} • ${product.condition.let { if (isArabic) it.labelAr else it.labelEn }}", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Text(
                            text = product.displayName(isArabic),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = formatEgp(product.currentPriceEgp, isArabic),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            if (product.previousPriceEgp != null && product.previousPriceEgp > product.currentPriceEgp) {
                                Text(
                                    text = formatEgp(product.previousPriceEgp, isArabic),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Verified, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${strings.verifiedSource}: ${product.priceSource} (${product.lastUpdatedLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${product.availability} • ${product.warranty}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onToggleCompare,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_compare_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.CompareArrows, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isInCompare) strings.inCompare else strings.addToCompare)
                            }
                            OutlinedButton(
                                onClick = { showWatchlistDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_track_price_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.trackPrice)
                            }
                        }

                        TextButton(
                            onClick = { showReportDialog = true },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Rounded.Flag, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.reportWrongPrice, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // 3. AI Smart Alternatives: "هل يوجد بديل أفضل؟"
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = strings.aiAlternativesTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = onRetryAlternatives) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Alternatives")
                            }
                        }

                        when (alternativesState) {
                            is UiState.Loading, UiState.Idle -> {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Text(strings.aiAlternativesLoading, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            is UiState.Error -> {
                                Text(alternativesState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                OutlinedButton(onClick = onRetryAlternatives) {
                                    Text(if (isArabic) "إعادة المحاولة" else "Retry")
                                }
                            }
                            is UiState.Success -> {
                                val (summary, items) = alternativesState.data
                                if (summary.isNotBlank()) {
                                    Text(summary, style = MaterialTheme.typography.bodyMedium)
                                }
                                items.forEach { alt ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                if (allProducts.any { it.id == alt.productId }) {
                                                    onOpenProduct(alt.productId)
                                                }
                                            }
                                            .testTag("ai_alt_${alt.productId}")
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = if (isArabic) alt.categoryLabelAr else alt.categoryLabelEn,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = formatEgp(alt.priceEgp, isArabic),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(alt.productName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = if (isArabic) alt.reasonAr else alt.reasonEn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // 4. Egyptian Store Offers (Sorted Cheapest First)
            item {
                Text(strings.storeOffers, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (sortedOffers.isEmpty()) {
                    Text(
                        text = if (isArabic) "لا توجد عروض متاجر مؤكدة حالياً لهذا المنتج." else "No verified store offers currently.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        sortedOffers.forEachIndexed { idx, offer ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (idx == 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(offer.storeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            if (idx == 0) {
                                                Surface(color = SuccessGreen, shape = RoundedCornerShape(6.dp)) {
                                                    Text(
                                                        text = if (isArabic) "الأرخص" else "Lowest",
                                                        color = Color.White,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${offer.availability} • ${offer.warranty} • ${offer.returnPolicy}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (offer.shippingEgp == 0.0) (if (isArabic) "شحن مجاني" else "Free shipping")
                                            else (if (isArabic) "الشحن: ${offer.shippingEgp.toInt()} ج.م" else "Shipping: ${offer.shippingEgp.toInt()} EGP"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatEgp(offer.priceEgp, isArabic),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(offer.url)))
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(if (isArabic) "للمتجر" else "Visit", style = MaterialTheme.typography.labelSmall)
                                            Spacer(Modifier.width(4.dp))
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Price History Chart
            if (product.priceHistory.isNotEmpty()) {
                item {
                    val minH = product.priceHistory.minOf { it.priceEgp }
                    val maxH = product.priceHistory.maxOf { it.priceEgp }
                    val verdict = when {
                        product.currentPriceEgp <= minH -> if (isArabic) "السعر الحالي عند أدنى مستوى مسجل — مناسب للشراء" else "At lowest recorded price — Good time to buy"
                        product.currentPriceEgp >= maxH -> if (isArabic) "السعر مرتفع مقارنة بالسابق — يُنصح بتفعيل المراقبة" else "Near peak price — Consider tracking"
                        else -> if (isArabic) "السعر متوسط ومستقر" else "Fair market price"
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(strings.priceHistoryTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(verdict, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${if (isArabic) "أقل سعر" else "Min"}: ${formatEgp(minH, isArabic)}", style = MaterialTheme.typography.labelMedium)
                                Text("${if (isArabic) "أعلى سعر" else "Max"}: ${formatEgp(maxH, isArabic)}", style = MaterialTheme.typography.labelMedium)
                            }
                            PriceHistoryChart(points = product.priceHistory, isArabic = isArabic)
                        }
                    }
                }
            }

            // 6. Full Specifications & Pros/Cons
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.specsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (product.specs.isEmpty()) {
                            Text(
                                text = if (isArabic) "لم تُدرج مواصفات تفصيلية مؤكدة بعد." else "Detailed specs not listed yet.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            product.specs.forEach { spec ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isArabic) spec.keyAr else spec.keyEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(0.42f)
                                    )
                                    Text(
                                        text = if (isArabic) spec.valueAr else spec.valueEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(0.58f)
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                        }

                        if (product.prosAr.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(strings.prosTitle, style = MaterialTheme.typography.titleMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            product.prosAr.forEach { pro ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                    Text(pro, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        if (product.consAr.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(strings.consTitle, style = MaterialTheme.typography.titleMedium, color = ErrorRed, fontWeight = FontWeight.Bold)
                            product.consAr.forEach { con ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Warning, null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                                    Text(con, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            // 7. User Reviews
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.reviewsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = { showReviewDialog = true },
                        modifier = Modifier.testTag("write_review_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.writeReview)
                    }
                }
                Spacer(Modifier.height(8.dp))
                when (reviewsState) {
                    is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    is UiState.Error -> Text(reviewsState.message, color = MaterialTheme.colorScheme.error)
                    is UiState.Success -> {
                        val revs = reviewsState.data
                        if (revs.isEmpty()) {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Text(strings.noReviewsYet, modifier = Modifier.padding(14.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                revs.forEach { rev ->
                                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(rev.authorName, fontWeight = FontWeight.Bold)
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    repeat(rev.rating.toInt()) {
                                                        Icon(Icons.Rounded.Star, null, tint = GoldAccent, modifier = Modifier.size(15.dp))
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            onSubmitReport("fake_review", rev.id, product.nameAr, null, "إبلاغ عن مراجعة غير دقيقة")
                                                        },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.Flag, contentDescription = "Flag review", modifier = Modifier.size(15.dp))
                                                    }
                                                }
                                            }
                                            Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                                            if (!rev.prosText.isNullOrBlank()) {
                                                Text("+ ${rev.prosText}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                                            }
                                            if (!rev.consText.isNullOrBlank()) {
                                                Text("- ${rev.consText}", style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            }

            // 8. Similar Products
            if (similarProducts.isNotEmpty()) {
                item {
                    Text(if (isArabic) "منتجات مشابهة" else "Similar Products", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(similarProducts, key = { "sim_${it.id}" }) { sp ->
                            Se3ryProductCard(
                                product = sp,
                                isArabic = isArabic,
                                isFavorite = false,
                                isInCompare = false,
                                onClick = { onOpenProduct(sp.id) },
                                onToggleFavorite = {},
                                onToggleCompare = {},
                                modifier = Modifier.width(176.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showWatchlistDialog) {
        var targetInput by remember { mutableStateOf((product.currentPriceEgp * 0.9).toInt().toString()) }
        AlertDialog(
            onDismissRequest = { showWatchlistDialog = false },
            title = { Text(strings.trackPrice) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isArabic) "السعر الحالي: ${formatEgp(product.currentPriceEgp, true)}" else "Current: ${formatEgp(product.currentPriceEgp, false)}")
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = it },
                        label = { Text(if (isArabic) "السعر المستهدف للتنبيه (ج.م)" else "Target Alert Price (EGP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val target = targetInput.toDoubleOrNull() ?: (product.currentPriceEgp * 0.9)
                    onTrackPrice(target)
                    showWatchlistDialog = false
                }) {
                    Text(if (isArabic) "حفظ التنبيه" else "Save Alert")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWatchlistDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    if (showReviewDialog) {
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        var pros by remember { mutableStateOf("") }
        var cons by remember { mutableStateOf("") }
        var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            pickedPhotoUri = uri
        }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text(strings.writeReview) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$star",
                                    tint = GoldAccent
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text(if (isArabic) "تجربتك الحقيقية مع المنتج" else "Your real experience") },
                        minLines = 2
                    )
                    OutlinedTextField(
                        value = pros,
                        onValueChange = { pros = it },
                        label = { Text(strings.prosTitle) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cons,
                        onValueChange = { cons = it },
                        label = { Text(strings.consTitle) },
                        singleLine = true
                    )
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (pickedPhotoUri != null) (if (isArabic) "تم اختيار صورة" else "Photo selected") else (if (isArabic) "إرفاق صورة (اختياري)" else "Attach photo"))
                    }
                    if (pickedPhotoUri != null) {
                        AsyncImage(
                            model = pickedPhotoUri,
                            contentDescription = "Selected review photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReview(rating, comment, pros, cons)
                    showReviewDialog = false
                }) {
                    Text(if (isArabic) "نشر التقييم" else "Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    if (showReportDialog) {
        var suggestedPrice by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text(strings.reportWrongPrice) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = suggestedPrice,
                        onValueChange = { suggestedPrice = it },
                        label = { Text(if (isArabic) "السعر الصحيح (ج.م)" else "Correct Price (EGP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text(if (isArabic) "اسم المتجر أو التفاصيل" else "Store & details") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReport("wrong_price", product.id, product.nameAr, suggestedPrice.toDoubleOrNull(), details)
                    showReportDialog = false
                }) {
                    Text(if (isArabic) "إرسال البلاغ" else "Send Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}
