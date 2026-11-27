package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AppStrings
import com.example.data.EgyptianMarketDataset
import com.example.data.EgyptianTelecomDataset
import com.example.model.Product
import com.example.ui.components.formatEgp
import com.example.ui.viewmodel.AiAssistantMessage

@Composable
fun AiAndToolsScreen(
    strings: AppStrings,
    initialTab: Int = 0,
    messages: List<AiAssistantMessage>,
    isAiLoading: Boolean,
    products: List<Product>,
    onAskAssistant: (String) -> Unit,
    onOpenProduct: (String) -> Unit
) {
    val isArabic = strings.isArabic
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    val tabs = listOf(
        strings.aiAssistantName,
        strings.budgetCalculator,
        strings.installmentCalculator,
        "${strings.governorateComparison} & ${strings.faqAndWarranty}"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(label, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal)
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> AiAssistantChatTab(
                strings = strings,
                messages = messages,
                isLoading = isAiLoading,
                onSend = onAskAssistant
            )
            1 -> BudgetCalculatorTab(
                isArabic = isArabic,
                products = products,
                onOpenProduct = onOpenProduct
            )
            2 -> InstallmentCalculatorTab(isArabic = isArabic)
            3 -> GovernoratesDirectoriesFaqTab(isArabic = isArabic)
        }
    }
}

@Composable
private fun AiAssistantChatTab(
    strings: AppStrings,
    messages: List<AiAssistantMessage>,
    isLoading: Boolean,
    onSend: (String) -> Unit
) {
    val isArabic = strings.isArabic
    var input by remember { mutableStateOf("") }

    val quickQuestions = if (isArabic) {
        listOf(
            "ما أفضل موبايل بـ 8 آلاف جنيه؟",
            "ما أفضل سيارة اقتصادية في مصر؟",
            "ما أرخص باقة إنترنت موبايل؟",
            "ما أفضل لابتوب للدراسة؟"
        )
    } else {
        listOf(
            "Best phone around 8,000 EGP?",
            "Best economy car in Egypt?",
            "Cheapest mobile internet bundle?",
            "Best laptop for university study?"
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickQuestions) { q ->
                AssistChip(
                    onClick = { onSend(q) },
                    leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp)) },
                    label = { Text(q) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(0.86f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!msg.isUser) {
                                Text(
                                    text = strings.aiAssistantName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            if (msg.text.isBlank() && msg.isStreaming) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Text(
                                    text = msg.text,
                                    color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(strings.aiAssistantSubtitle) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
                shape = RoundedCornerShape(16.dp),
                maxLines = 3
            )
            IconButton(
                onClick = {
                    val q = input
                    input = ""
                    onSend(q)
                },
                enabled = input.isNotBlank() && !isLoading,
                modifier = Modifier
                    .size(50.dp)
                    .testTag("ai_chat_send_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun BudgetCalculatorTab(
    isArabic: Boolean,
    products: List<Product>,
    onOpenProduct: (String) -> Unit
) {
    var budgetInput by remember { mutableStateOf("20000") }
    var selectedCat by remember { mutableStateOf("all") }
    val budget = budgetInput.toDoubleOrNull() ?: 0.0

    val matched = remember(products, budget, selectedCat) {
        products.filter { p ->
            p.currentPriceEgp <= budget && (selectedCat == "all" || p.categoryId == selectedCat)
        }.sortedByDescending { it.currentPriceEgp }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = budgetInput,
                onValueChange = { budgetInput = it },
                label = { Text(if (isArabic) "ميزانيتك المتاحة (جنيه مصري)" else "Your Budget (EGP)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Icon(Icons.Rounded.Calculate, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("budget_input")
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCat == "all",
                        onClick = { selectedCat = "all" },
                        label = { Text(if (isArabic) "الكل" else "All") }
                    )
                }
                items(EgyptianMarketDataset.categories) { cat ->
                    FilterChip(
                        selected = selectedCat == cat.id,
                        onClick = { selectedCat = cat.id },
                        label = { Text(if (isArabic) cat.nameAr else cat.nameEn) }
                    )
                }
            }
        }
        item {
            Text(
                text = if (isArabic) "أفضل اختيارات في حدود ميزانيتك (${matched.size}):" else "Best matches within your budget (${matched.size}):",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(matched, key = { it.id }) { p ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenProduct(p.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.displayName(isArabic), fontWeight = FontWeight.Bold)
                        Text("${p.brand} • ★ ${p.rating}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatEgp(p.currentPriceEgp, isArabic), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isArabic) "المتبقي: ${formatEgp(budget - p.currentPriceEgp, true)}" else "Remaining: ${formatEgp(budget - p.currentPriceEgp, false)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InstallmentCalculatorTab(isArabic: Boolean) {
    var priceStr by remember { mutableStateOf("25000") }
    var downStr by remember { mutableStateOf("5000") }
    var months by remember { mutableIntStateOf(12) }
    var annualRateStr by remember { mutableStateOf("18") }

    val price = (priceStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val down = (downStr.toDoubleOrNull() ?: 0.0).coerceIn(0.0, price)
    val rate = (annualRateStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)

    val financed = (price - down).coerceAtLeast(0.0)
    val totalInterest = financed * (rate / 100.0) * (months / 12.0)
    val totalInstallments = financed + totalInterest
    val monthly = if (months > 0) totalInstallments / months else 0.0
    val finalTotalCost = down + totalInstallments

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = priceStr,
                onValueChange = { priceStr = it },
                label = { Text(if (isArabic) "سعر المنتج الكاش (ج.م)" else "Cash Price (EGP)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = downStr,
                onValueChange = { downStr = it },
                label = { Text(if (isArabic) "المقدم المدفوع (ج.م)" else "Down Payment (EGP)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = annualRateStr,
                onValueChange = { annualRateStr = it },
                label = { Text(if (isArabic) "نسبة الفائدة السنوية (%)" else "Annual Interest Rate (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Text(if (isArabic) "مدة التقسيط (شهور):" else "Installment Period (Months):", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(6, 12, 18, 24, 36)) { m ->
                    FilterChip(
                        selected = months == m,
                        onClick = { months = m },
                        label = { Text(if (isArabic) "$m شهر" else "$m mo") }
                    )
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isArabic) "القسط الشهري التقديري" else "Estimated Monthly Payment",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = formatEgp(monthly, isArabic),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text("${if (isArabic) "إجمالي الفائدة والمصاريف" else "Total Interest"}: ${formatEgp(totalInterest, isArabic)}")
                    Text("${if (isArabic) "التكلفة النهائية الإجمالية" else "Final Total Cost"}: ${formatEgp(finalTotalCost, isArabic)}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GovernoratesDirectoriesFaqTab(isArabic: Boolean) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isArabic) "مقارنة الأسعار والشحن بين المحافظات" else "Egyptian Governorates Pricing & Shipping",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        items(EgyptianTelecomDataset.governorates) { gov ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isArabic) gov.nameAr else gov.nameEn, fontWeight = FontWeight.Bold)
                        Text(gov.priceNoteAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (gov.shippingAvgEgp == 0) (if (isArabic) "مجاني غالباً" else "Often Free") else "~${gov.shippingAvgEgp} ج.م",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(gov.deliveryDays, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isArabic) "دليل المتاجر الرسمية في مصر" else "Verified Egyptian Stores Directory",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        items(EgyptianTelecomDataset.storesDirectory) { st ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Storefront, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            Text(st.name, fontWeight = FontWeight.Bold)
                        }
                        Text("${st.typeAr} • ${st.shippingInfoAr}", style = MaterialTheme.typography.bodySmall)
                        Text(st.returnPolicyAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(st.url)))
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open Store")
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isArabic) "دليل الضمان والاسترجاع والأسئلة الشائعة" else "Warranty, Return Rights & FAQ",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isArabic) "• حق الاستبدال والاسترجاع: وفق قانون حماية المستهلك المصري يحق لك استرجاع أو استبدال السلع خلال 14 يوماً (أو 30 يوماً حال وجود عيب صناعة) مع الاحتفاظ بالفاتورة والعبوة."
                        else "• Return Rights: Under Egyptian Consumer Protection Law, eligible purchases can be returned within 14 days (30 days for manufacturing defects) with invoice.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = if (isArabic) "• هل الأسعار في سِعري حقيقية؟ نعم، كل سعر مرتبط بمصدر واضح وتاريخ تحديث وحالة السعر (مُحدّث / يحتاج مراجعة / قديم)."
                        else "• Are prices real? Every price displays its source, timestamp, and status badge.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = if (isArabic) "• كيف يعمل نظام البدائل الذكية؟ يحلل مواصفات المنتج وسعره الفعلي بالجنيه ليقترح بدائل أرخص أو أقوى من الكتالوج الحقيقي."
                        else "• How do AI Alternatives work? It compares real specs and EGP prices across the verified catalog.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
