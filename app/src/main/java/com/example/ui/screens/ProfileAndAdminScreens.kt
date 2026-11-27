package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.core.AppLanguage
import com.example.core.AppStrings
import com.example.core.AppThemeMode
import com.example.data.EgyptianMarketDataset
import com.example.model.AdminMember
import com.example.model.CommunityReport
import com.example.model.FavoriteItem
import com.example.model.PriceStatus
import com.example.model.Product
import com.example.model.StaffRole
import com.example.model.TelecomCarrier
import com.example.model.TelecomOffer
import com.example.model.TelecomOfferType
import com.example.model.WatchlistItem
import com.example.ui.auth.signOutUser
import com.example.ui.components.PriceStatusBadge
import com.example.ui.components.formatEgp
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun ProfileScreen(
    strings: AppStrings,
    userName: String,
    userEmail: String?,
    staffRole: String,
    currentLanguage: AppLanguage,
    currentThemeMode: AppThemeMode,
    favorites: List<FavoriteItem>,
    watchlist: List<WatchlistItem>,
    userReports: List<CommunityReport>,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeTheme: (AppThemeMode) -> Unit,
    onOpenProduct: (String) -> Unit,
    onRemoveWatchlist: (String) -> Unit,
    onSuggestProduct: (String, Double?, String) -> Unit,
    onOpenAdmin: () -> Unit
) {
    val isArabic = strings.isArabic
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var showSuggestDialog by remember { mutableStateOf(false) }

    val roleEnum = StaffRole.fromCode(staffRole)
    val isStaff = roleEnum != StaffRole.USER

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // User Profile Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Column {
                            Text(userName.ifBlank { "SE3RY User" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (!userEmail.isNullOrBlank()) {
                                Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = if (isArabic) roleEnum.labelAr else roleEnum.labelEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { signOutUser(credentialManager, scope) },
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = strings.signOut, tint = ErrorRed)
                    }
                }
            }
        }

        // Admin Dashboard Entry
        if (isStaff) {
            item {
                Button(
                    onClick = onOpenAdmin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_admin_dashboard_btn"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.adminDashboard, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Language & Theme Settings
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Language, null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.languageLabel, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = currentLanguage == AppLanguage.AR,
                            onClick = { onChangeLanguage(AppLanguage.AR) },
                            label = { Text("العربية (RTL)") }
                        )
                        FilterChip(
                            selected = currentLanguage == AppLanguage.EN,
                            onClick = { onChangeLanguage(AppLanguage.EN) },
                            label = { Text("English (LTR)") }
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.DarkMode, null, tint = MaterialTheme.colorScheme.secondary)
                        Text(strings.themeLabel, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = currentThemeMode == mode,
                                onClick = { onChangeTheme(mode) },
                                label = {
                                    Text(
                                        when (mode) {
                                            AppThemeMode.SYSTEM -> if (isArabic) "تلقائي" else "System"
                                            AppThemeMode.LIGHT -> if (isArabic) "نهاري" else "Light"
                                            AppThemeMode.DARK -> if (isArabic) "ليلي" else "Dark"
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // Watchlist Price Alerts
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary)
                Text("${strings.watchlist} (${watchlist.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        if (watchlist.isEmpty()) {
            item {
                Text(
                    text = if (isArabic) "لم تضف منتجات للمراقبة بعد." else "No tracked products yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(watchlist, key = { it.id }) { item ->
                val priceHit = item.currentPriceEgp <= item.targetPriceEgp
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenProduct(item.productId) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.productName, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${if (isArabic) "المستهدف" else "Target"}: ${formatEgp(item.targetPriceEgp, isArabic)} • ${if (isArabic) "الحالي" else "Current"}: ${formatEgp(item.currentPriceEgp, isArabic)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (priceHit) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onRemoveWatchlist(item.productId) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove Alert")
                        }
                    }
                }
            }
        }

        // Favorites
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Favorite, null, tint = ErrorRed)
                Text("${strings.favorites} (${favorites.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        if (favorites.isEmpty()) {
            item {
                Text(
                    text = if (isArabic) "قائمة المفضلة فارغة حالياً." else "Favorites list is empty.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(favorites, key = { it.id }) { fav ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenProduct(fav.productId) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(fav.productName, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(formatEgp(fav.lowestPriceEgp, isArabic), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Suggest New Product & User Reports
        item {
            OutlinedButton(
                onClick = { showSuggestDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("suggest_product_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Lightbulb, null)
                Spacer(Modifier.width(8.dp))
                Text(strings.suggestProduct)
            }
            if (userReports.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isArabic) "بلاغاتك واقتراحاتك (${userReports.size})" else "Your Reports (${userReports.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        items(userReports.take(5), key = { it.id }) { rep ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(rep.targetName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text(rep.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    if (showSuggestDialog) {
        var name by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSuggestDialog = false },
            title = { Text(strings.suggestProduct) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(if (isArabic) "اسم المنتج" else "Product Name") }, singleLine = true)
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text(if (isArabic) "السعر المتوقع (ج.م)" else "Expected Price (EGP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text(if (isArabic) "المتجر أو الرابط" else "Store or details") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSuggestProduct(name, price.toDoubleOrNull(), details)
                    showSuggestDialog = false
                }) {
                    Text(if (isArabic) "إرسال الاقتراح" else "Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSuggestDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    strings: AppStrings,
    staffRole: String,
    products: List<Product>,
    telecomOffers: List<TelecomOffer>,
    reports: List<CommunityReport>,
    staffMembers: List<AdminMember>,
    onBack: () -> Unit,
    onSaveProduct: (String?, String, String, String, String, String, Double, Double?, String, String, String?, String?) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveTelecom: (String, String, String, Double, String, String, String, String) -> Unit,
    onResolveReport: (String, String) -> Unit,
    onAssignStaff: (String, String, String) -> Unit
) {
    val isArabic = strings.isArabic
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showAddTelecomDialog by remember { mutableStateOf(false) }

    val outdatedCount = products.count { it.priceStatus != PriceStatus.UPDATED }
    val pendingReports = reports.count { it.status == "pending" }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("${strings.adminDashboard} ($staffRole)", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        // Analytics KPI Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminStatCard(if (isArabic) "المنتجات" else "Products", "${products.size}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            AdminStatCard(if (isArabic) "تحتاج مراجعة" else "Outdated", "$outdatedCount", WarningAmber, Modifier.weight(1f))
            AdminStatCard(if (isArabic) "بلاغات" else "Reports", "$pendingReports", ErrorRed, Modifier.weight(1f))
            AdminStatCard(if (isArabic) "الاتصالات" else "Telecom", "${telecomOffers.size}", SuccessGreen, Modifier.weight(1f))
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(if (isArabic) "المنتجات" else "Products") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(if (isArabic) "الاتصالات" else "Telecom") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(if (isArabic) "البلاغات" else "Reports") })
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text(if (isArabic) "الصلاحيات" else "Roles") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                editingProduct = null
                                showAddProductDialog = true
                            },
                            modifier = Modifier.fillMaxWidth().testTag("admin_add_product_btn")
                        ) {
                            Icon(Icons.Rounded.Add, null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "إضافة منتج جديد للقاعدة السحابية" else "Add Cloud Product")
                        }
                    }
                    items(products, key = { it.id }) { p ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.displayName(isArabic), fontWeight = FontWeight.Bold)
                                    Text("${formatEgp(p.currentPriceEgp, isArabic)} • ${p.priceSource}", style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(4.dp))
                                    PriceStatusBadge(p.priceStatus, isArabic)
                                }
                                Row {
                                    TextButton(onClick = {
                                        editingProduct = p
                                        showAddProductDialog = true
                                    }) {
                                        Text(if (isArabic) "تعديل" else "Edit")
                                    }
                                    if (p.isCloudSynced && staffRole == "admin") {
                                        IconButton(onClick = { onDeleteProduct(p.id) }) {
                                            Icon(Icons.Rounded.Delete, "Delete", tint = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = { showAddTelecomDialog = true },
                            modifier = Modifier.fillMaxWidth().testTag("admin_add_telecom_btn")
                        ) {
                            Icon(Icons.Rounded.Add, null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isArabic) "إضافة باقة أو كارت اتصالات" else "Add Telecom Offer")
                        }
                    }
                    items(telecomOffers, key = { it.id }) { offer ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("[${offer.carrier.nameEn}] ${offer.titleAr}", fontWeight = FontWeight.Bold)
                                Text("${formatEgp(offer.priceEgp, isArabic)} • ${offer.quotaLabel}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (reports.isEmpty()) {
                        item {
                            Text(if (isArabic) "لا توجد بلاغات معلقة حالياً." else "No pending community reports.")
                        }
                    } else {
                        items(reports, key = { it.id }) { rep ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${rep.reportType} • ${rep.targetName}", fontWeight = FontWeight.Bold)
                                        Text(rep.status, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    }
                                    Text(rep.details, style = MaterialTheme.typography.bodySmall)
                                    if (rep.suggestedPriceEgp != null) {
                                        Text("السعر المقترح: ${formatEgp(rep.suggestedPriceEgp, isArabic)}", style = MaterialTheme.typography.labelMedium)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onResolveReport(rep.id, "reviewed") }) {
                                            Text(if (isArabic) "قيد المراجعة" else "Mark Reviewed")
                                        }
                                        Button(onClick = { onResolveReport(rep.id, "resolved") }) {
                                            Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isArabic) "تم الحل" else "Resolve")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                var targetUid by remember { mutableStateOf("") }
                var targetEmail by remember { mutableStateOf("") }
                var selectedRole by remember { mutableStateOf("editor") }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isArabic) "إدارة صلاحيات الفريق (مدير / محرر / مراجع)" else "Manage Staff Roles", fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = targetUid, onValueChange = { targetUid = it }, label = { Text("User UID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = targetEmail, onValueChange = { targetEmail = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("admin", "editor", "reviewer").forEach { r ->
                                        FilterChip(selected = selectedRole == r, onClick = { selectedRole = r }, label = { Text(r) })
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (targetUid.isNotBlank() && targetEmail.isNotBlank()) {
                                            onAssignStaff(targetUid, targetEmail, selectedRole)
                                            targetUid = ""
                                            targetEmail = ""
                                        }
                                    },
                                    enabled = staffRole == "admin"
                                ) {
                                    Text(if (isArabic) "حفظ الصلاحية" else "Save Role")
                                }
                            }
                        }
                    }
                    items(staffMembers, key = { it.id }) { m ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(m.email, fontWeight = FontWeight.Bold)
                                    Text(m.uid, style = MaterialTheme.typography.labelSmall)
                                }
                                Text(m.role, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddProductDialog) {
        val ep = editingProduct
        var nameAr by remember { mutableStateOf(ep?.nameAr ?: "") }
        var nameEn by remember { mutableStateOf(ep?.nameEn ?: "") }
        var brand by remember { mutableStateOf(ep?.brand ?: "") }
        var catId by remember { mutableStateOf(ep?.categoryId ?: "phones") }
        var priceStr by remember { mutableStateOf(ep?.currentPriceEgp?.toInt()?.toString() ?: "") }
        var prevPriceStr by remember { mutableStateOf(ep?.previousPriceEgp?.toInt()?.toString() ?: "") }
        var status by remember { mutableStateOf(ep?.priceStatus?.code ?: "updated") }
        var source by remember { mutableStateOf(ep?.priceSource ?: "إدارة سِعري") }
        var imageUrl by remember { mutableStateOf(ep?.imageUrls?.firstOrNull() ?: "") }

        AlertDialog(
            onDismissRequest = { showAddProductDialog = false },
            title = { Text(if (ep == null) (if (isArabic) "إضافة منتج" else "Add Product") else (if (isArabic) "تعديل السعر والبيانات" else "Edit Product")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nameAr, onValueChange = { nameAr = it }, label = { Text("الاسم بالعربية") }, singleLine = true)
                    OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("English Name") }, singleLine = true)
                    OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("الماركة / Brand") }, singleLine = true)
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("السعر الحالي (EGP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = prevPriceStr,
                        onValueChange = { prevPriceStr = it },
                        label = { Text("السعر السابق (اختياري)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("مصدر السعر") }, singleLine = true)
                    OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("رابط صورة (اختياري)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("phones", "cars", "electronics", "home").forEach { c ->
                            FilterChip(selected = catId == c, onClick = { catId = c }, label = { Text(c) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PriceStatus.entries.forEach { st ->
                            FilterChip(selected = status == st.code, onClick = { status = st.code }, label = { Text(st.labelAr) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val pr = priceStr.toDoubleOrNull() ?: return@Button
                    if (nameAr.isBlank() || brand.isBlank()) return@Button
                    onSaveProduct(
                        ep?.id, nameAr, nameEn, brand, catId, "new",
                        pr, prevPriceStr.toDoubleOrNull(), status, source, ep?.warranty, imageUrl
                    )
                    showAddProductDialog = false
                }) {
                    Text(if (isArabic) "حفظ" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProductDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    if (showAddTelecomDialog) {
        var carrierId by remember { mutableStateOf("vodafone") }
        var offerType by remember { mutableStateOf("internet_bundle") }
        var titleAr by remember { mutableStateOf("") }
        var priceStr by remember { mutableStateOf("") }
        var quota by remember { mutableStateOf("") }
        var validity by remember { mutableStateOf("28 يوم") }
        var code by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddTelecomDialog = false },
            title = { Text(if (isArabic) "إضافة باقة اتصالات" else "Add Telecom Plan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TelecomCarrier.entries.forEach { c ->
                            FilterChip(selected = carrierId == c.id, onClick = { carrierId = c.id }, label = { Text(c.id) })
                        }
                    }
                    OutlinedTextField(value = titleAr, onValueChange = { titleAr = it }, label = { Text("اسم الباقة أو الكارت") }, singleLine = true)
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("السعر (EGP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(value = quota, onValueChange = { quota = it }, label = { Text("الوحدات / الجيجابايت") }, singleLine = true)
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("كود الاشتراك") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val pr = priceStr.toDoubleOrNull() ?: return@Button
                    if (titleAr.isBlank()) return@Button
                    onSaveTelecom(carrierId, offerType, titleAr, pr, quota, validity, code, "تحديث إدارة سِعري")
                    showAddTelecomDialog = false
                }) {
                    Text(if (isArabic) "حفظ" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTelecomDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
