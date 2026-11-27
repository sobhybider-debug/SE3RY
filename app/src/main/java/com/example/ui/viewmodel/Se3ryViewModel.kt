package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.Se3ryAiService
import com.example.core.AppLanguage
import com.example.core.AppThemeMode
import com.example.core.SettingsDataStore
import com.example.data.EgyptianMarketDataset
import com.example.data.EgyptianTelecomDataset
import com.example.data.Se3ryRepository
import com.example.model.AdminMember
import com.example.model.AiAlternativeRecommendation
import com.example.model.CommunityReport
import com.example.model.FavoriteItem
import com.example.model.PriceStatus
import com.example.model.Product
import com.example.model.ProductCondition
import com.example.model.ProductReview
import com.example.model.SavedComparison
import com.example.model.SearchHistoryEntry
import com.example.model.TelecomOffer
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WatchlistItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOption(val labelAr: String, val labelEn: String) {
    BEST("الأفضل قيمة وتقييماً", "Best Overall"),
    PRICE_LOW("الأقل سعراً", "Lowest Price"),
    PRICE_HIGH("الأعلى سعراً", "Highest Price"),
    RATING("الأعلى تقييماً", "Top Rated"),
    VIEWS("الأكثر مشاهدة", "Most Viewed")
}

data class SearchFilterState(
    val query: String = "",
    val categoryId: String = "all",
    val brand: String = "all",
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val minRating: Double = 0.0,
    val condition: String = "all",
    val sort: SortOption = SortOption.BEST
)

data class AiAssistantMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

class Se3ryViewModel(
    private val repository: Se3ryRepository,
    private val aiService: Se3ryAiService,
    private val settingsStore: SettingsDataStore,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String?,
    private val userPhotoUrl: String?
) : ViewModel() {

    private companion object {
        const val TAG = "Se3ryVM"
        const val STOP_TIMEOUT = 5000L
    }

    val settingsFlow = settingsStore.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT),
        initialValue = com.example.core.UserSettings()
    )

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "Profile stream error", fsErr ?: error)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    private val _staffRole = MutableStateFlow("user")
    val staffRole: StateFlow<String> = _staffRole.asStateFlow()

    val favorites: StateFlow<List<FavoriteItem>> = repository.observeFavorites(currentUserId)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val watchlist: StateFlow<List<WatchlistItem>> = repository.observeWatchlist(currentUserId)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val savedComparisons: StateFlow<List<SavedComparison>> = repository.observeSavedComparisons(currentUserId)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntry>> = repository.observeSearchHistory(currentUserId)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val userReports: StateFlow<List<CommunityReport>> = repository.observeUserReports(currentUserId)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val staffReports: StateFlow<List<CommunityReport>> = repository.observeAllReportsForStaff()
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val staffMembers: StateFlow<List<AdminMember>> = repository.observeStaffMembers()
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    // Merge baseline Egyptian dataset with real-time Firestore admin-managed products
    val allProducts: StateFlow<List<Product>> = repository.observeCloudProducts()
        .map { cloudProducts ->
            val map = LinkedHashMap<String, Product>()
            EgyptianMarketDataset.baselineProducts.forEach { map[it.id] = it }
            cloudProducts.forEach { cp ->
                val base = map[cp.id]
                map[cp.id] = if (base != null) {
                    base.copy(
                        nameAr = cp.nameAr,
                        nameEn = cp.nameEn,
                        brand = cp.brand,
                        categoryId = cp.categoryId,
                        condition = cp.condition,
                        currentPriceEgp = cp.currentPriceEgp,
                        previousPriceEgp = cp.previousPriceEgp ?: base.previousPriceEgp,
                        priceStatus = cp.priceStatus,
                        priceSource = cp.priceSource,
                        warranty = cp.warranty,
                        imageUrls = cp.imageUrls.ifEmpty { base.imageUrls },
                        isCloudSynced = true
                    )
                } else cp
            }
            map.values.toList()
        }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(EgyptianMarketDataset.baselineProducts)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT),
            EgyptianMarketDataset.baselineProducts
        )

    val allTelecomOffers: StateFlow<List<TelecomOffer>> = repository.observeCloudTelecomOffers()
        .map { cloud ->
            val map = LinkedHashMap<String, TelecomOffer>()
            EgyptianTelecomDataset.baselineTelecomOffers.forEach { map[it.id] = it }
            cloud.forEach { map[it.id] = it }
            map.values.toList()
        }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(EgyptianTelecomDataset.baselineTelecomOffers)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT),
            EgyptianTelecomDataset.baselineTelecomOffers
        )

    // Compare Tray (2 to 5 products)
    private val _compareProductIds = MutableStateFlow(listOf("phone_samsung_a55", "phone_xiaomi_redmi_note_13_pro"))
    val compareProductIds: StateFlow<List<String>> = _compareProductIds.asStateFlow()

    val compareProducts: StateFlow<List<Product>> = combine(allProducts, _compareProductIds) { products, ids ->
        ids.mapNotNull { id -> products.firstOrNull { it.id == id } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    // Smart Search & Filter State
    private val _searchFilter = MutableStateFlow(SearchFilterState())
    val searchFilter: StateFlow<SearchFilterState> = _searchFilter.asStateFlow()

    val filteredSearchResults: StateFlow<List<Product>> = combine(allProducts, _searchFilter) { products, filter ->
        applySmartFilter(products, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), EgyptianMarketDataset.baselineProducts)

    // Product Detail Reviews & AI Alternatives
    private val _selectedProductReviews = MutableStateFlow<UiState<List<ProductReview>>>(UiState.Loading)
    val selectedProductReviews: StateFlow<UiState<List<ProductReview>>> = _selectedProductReviews.asStateFlow()

    private val _aiAlternativesState = MutableStateFlow<UiState<Pair<String, List<AiAlternativeRecommendation>>>>(UiState.Idle)
    val aiAlternativesState: StateFlow<UiState<Pair<String, List<AiAlternativeRecommendation>>>> = _aiAlternativesState.asStateFlow()
    private var lastAlternativesProductId: String? = null

    // AI Assistant Chat
    private val _assistantMessages = MutableStateFlow(
        listOf(
            AiAssistantMessage(
                id = "welcome",
                isUser = false,
                text = "أهلاً بك في مساعد سِعري الذكي! اسألني عن أفضل موبايل أو سيارة أو باقة إنترنت في مصر بناءً على الأسعار الحقيقية في المنصة."
            )
        )
    )
    val assistantMessages: StateFlow<List<AiAssistantMessage>> = _assistantMessages.asStateFlow()

    private val _assistantLoading = MutableStateFlow(false)
    val assistantLoading: StateFlow<Boolean> = _assistantLoading.asStateFlow()

    // Global snackbar / feedback message
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            val s = settingsStore.settingsFlow.stateIn(viewModelScope).value
            repository.ensureUserProfile(
                displayName = userDisplayName,
                email = userEmail,
                photoUrl = userPhotoUrl,
                defaultLang = s.language.code,
                defaultTheme = s.themeMode.code
            )
            _staffRole.value = repository.fetchCurrentStaffRole()
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsStore.setLanguage(language)
            val theme = settingsFlow.value.themeMode.code
            repository.updateUserPreferences(language.code, theme)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsStore.setThemeMode(mode)
            val lang = settingsFlow.value.language.code
            repository.updateUserPreferences(lang, mode.code)
        }
    }

    fun updateSearchFilter(transform: (SearchFilterState) -> SearchFilterState) {
        _searchFilter.value = transform(_searchFilter.value)
    }

    fun commitSearchHistory(query: String, categoryId: String = "all") {
        if (query.trim().length < 2) return
        viewModelScope.launch {
            repository.addSearchHistory(query, categoryId)
        }
    }

    fun toggleFavorite(product: Product) {
        val isFav = favorites.value.any { it.productId == product.id }
        viewModelScope.launch {
            val res = repository.toggleFavorite(product, isFav)
            _feedbackMessage.value = if (res.isSuccess) {
                if (isFav) "تمت الإزالة من المفضلة" else "تمت الإضافة إلى المفضلة"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تحديث المفضلة"
            }
        }
    }

    fun trackProductPrice(product: Product, targetPriceEgp: Double) {
        viewModelScope.launch {
            val res = repository.upsertWatchlist(product, targetPriceEgp)
            _feedbackMessage.value = if (res.isSuccess) {
                "تم تفعيل تنبيه السعر عند ${targetPriceEgp.toInt()} ج.م"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ التنبيه"
            }
        }
    }

    fun removeWatchlist(productId: String) {
        viewModelScope.launch {
            repository.removeWatchlist(productId)
            _feedbackMessage.value = "تمت إزالة المنتج من المراقبة"
        }
    }

    fun toggleCompareProduct(productId: String) {
        val current = _compareProductIds.value.toMutableList()
        if (current.contains(productId)) {
            current.remove(productId)
            _compareProductIds.value = current
            _feedbackMessage.value = "تمت الإزالة من المقارنة"
        } else if (current.size >= 5) {
            _feedbackMessage.value = "الحد الأقصى للمقارنة 5 منتجات"
        } else {
            current.add(productId)
            _compareProductIds.value = current
            _feedbackMessage.value = "تمت الإضافة إلى المقارنة (${current.size}/5)"
        }
    }

    fun setComparePair(productIds: List<String>) {
        _compareProductIds.value = productIds.distinct().take(5)
    }

    fun saveCurrentComparison(title: String) {
        val ids = _compareProductIds.value
        if (ids.size < 2) {
            _feedbackMessage.value = "اختر منتجين على الأقل لحفظ المقارنة"
            return
        }
        val cat = compareProducts.value.firstOrNull()?.categoryId ?: "mixed"
        viewModelScope.launch {
            val res = repository.saveComparison(title, cat, ids)
            _feedbackMessage.value = if (res.isSuccess) "تم حفظ المقارنة في حسابك" else "تعذر حفظ المقارنة"
        }
    }

    fun deleteSavedComparison(comparisonId: String) {
        viewModelScope.launch {
            repository.deleteComparison(comparisonId)
        }
    }

    fun loadProductDetailExtras(product: Product) {
        viewModelScope.launch {
            _selectedProductReviews.value = UiState.Loading
            repository.observeProductReviews(product.id)
                .map<List<ProductReview>, UiState<List<ProductReview>>> { UiState.Success(it) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(UiState.Error((fsErr ?: error).message ?: "Failed to load reviews"))
                }
                .collect { _selectedProductReviews.value = it }
        }
        if (lastAlternativesProductId != product.id || _aiAlternativesState.value is UiState.Error) {
            fetchSmartAlternatives(product)
        }
    }

    fun fetchSmartAlternatives(product: Product) {
        lastAlternativesProductId = product.id
        viewModelScope.launch {
            _aiAlternativesState.value = UiState.Loading
            try {
                val result = aiService.generateSmartAlternatives(product, allProducts.value)
                _aiAlternativesState.value = UiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Alternatives timed out", e)
                _aiAlternativesState.value = UiState.Error("انتهى وقت تحليل البدائل الذكية، حاول مجدداً.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Alternatives error", e)
                _aiAlternativesState.value = UiState.Error(e.localizedMessage ?: "تعذر تحميل البدائل الذكية حالياً.")
            }
        }
    }

    fun submitReview(productId: String, rating: Int, comment: String, pros: String, cons: String) {
        if (comment.trim().length < 3) {
            _feedbackMessage.value = "اكتب تعليقاً لا يقل عن 3 أحرف"
            return
        }
        viewModelScope.launch {
            val res = repository.submitReview(productId, userDisplayName, rating, comment, pros, cons)
            _feedbackMessage.value = if (res.isSuccess) "تم نشر مراجعتك بنجاح" else "تعذر إرسال التقييم"
        }
    }

    fun submitReport(
        reportType: String,
        targetId: String,
        targetName: String,
        suggestedPrice: Double?,
        details: String
    ) {
        if (details.trim().length < 3) {
            _feedbackMessage.value = "أدخل تفاصيل البلاغ أو الاقتراح"
            return
        }
        viewModelScope.launch {
            val res = repository.submitReport(reportType, targetId, targetName, suggestedPrice, details)
            _feedbackMessage.value = if (res.isSuccess) "تم استلام رسالتك للمراجعة" else "تعذر إرسال البلاغ"
        }
    }

    fun askAiAssistant(question: String) {
        val clean = question.trim()
        if (clean.isEmpty() || _assistantLoading.value) return
        val userMsg = AiAssistantMessage("u_${System.currentTimeMillis()}", true, clean)
        val botId = "a_${System.currentTimeMillis() + 1}"
        _assistantMessages.value = _assistantMessages.value + userMsg + AiAssistantMessage(botId, false, "", isStreaming = true)
        _assistantLoading.value = true

        viewModelScope.launch {
            try {
                val isArabic = settingsFlow.value.language == AppLanguage.AR
                aiService.askAssistantStream(clean, allProducts.value, allTelecomOffers.value, isArabic)
                    .collect { partial ->
                        _assistantMessages.value = _assistantMessages.value.map {
                            if (it.id == botId) it.copy(text = partial, isStreaming = true) else it
                        }
                    }
                _assistantMessages.value = _assistantMessages.value.map {
                    if (it.id == botId) it.copy(isStreaming = false) else it
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Assistant timeout", e)
                _assistantMessages.value = _assistantMessages.value.map {
                    if (it.id == botId) it.copy(text = "انتهى وقت الاتصال بمساعد سِعري. حاول مجدداً.", isStreaming = false) else it
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Assistant error", e)
                _assistantMessages.value = _assistantMessages.value.map {
                    if (it.id == botId) it.copy(text = "تعذر الحصول على رد المساعد: ${e.localizedMessage ?: "خطأ غير متوقع"}", isStreaming = false) else it
                }
            } finally {
                _assistantLoading.value = false
            }
        }
    }

    // --- ADMIN OPERATIONS ---

    fun adminSaveProduct(
        productId: String?,
        nameAr: String,
        nameEn: String,
        brand: String,
        categoryId: String,
        condition: String,
        priceEgp: Double,
        previousPriceEgp: Double?,
        priceStatus: String,
        priceSource: String,
        warranty: String?,
        imageUrl: String?
    ) {
        viewModelScope.launch {
            val res = repository.adminSaveProduct(
                productId, nameAr, nameEn, brand, categoryId, condition,
                priceEgp, previousPriceEgp, priceStatus, priceSource, warranty, imageUrl
            )
            _feedbackMessage.value = if (res.isSuccess) "تم حفظ المنتج في قاعدة البيانات" else (res.exceptionOrNull()?.localizedMessage ?: "خطأ في الصلاحيات أو البيانات")
        }
    }

    fun adminDeleteProduct(productId: String) {
        viewModelScope.launch {
            val res = repository.adminDeleteProduct(productId)
            _feedbackMessage.value = if (res.isSuccess) "تم حذف المنتج السحابي" else "فشل الحذف (صلاحيات مدير مطلوبة)"
        }
    }

    fun adminSaveTelecomOffer(
        carrierId: String,
        offerType: String,
        titleAr: String,
        priceEgp: Double,
        quotaLabel: String,
        validityLabel: String,
        code: String,
        termsAr: String
    ) {
        viewModelScope.launch {
            val res = repository.adminSaveTelecomOffer(
                carrierId, offerType, titleAr, titleAr, priceEgp, quotaLabel, validityLabel, code, termsAr
            )
            _feedbackMessage.value = if (res.isSuccess) "تمت إضافة عرض الاتصالات" else "تعذر الحفظ"
        }
    }

    fun adminResolveReport(reportId: String, status: String) {
        viewModelScope.launch {
            val res = repository.adminResolveReport(reportId, status)
            _feedbackMessage.value = if (res.isSuccess) "تم تحديث حالة البلاغ" else "تعذر التحديث"
        }
    }

    fun adminAssignStaff(uid: String, email: String, role: String) {
        viewModelScope.launch {
            val res = repository.adminSetStaffMember(uid, email, role)
            _feedbackMessage.value = if (res.isSuccess) "تم تحديث صلاحية العضو" else "تعذر تحديث الصلاحية"
        }
    }

    // --- SMART TYPO-TOLERANT ARABIC/ENGLISH SEARCH ---

    private fun normalizeArabicAndTypos(input: String): String {
        var s = input.lowercase().trim()
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace("ؤ", "و")
            .replace("ئ", "ي")
        // Common Egyptian Arabic/English spelling aliases
        val aliases = mapOf(
            "ايفون" to "iphone",
            "آيفون" to "iphone",
            "سامسونج" to "samsung",
            "سماسونج" to "samsung",
            "شومي" to "xiaomi",
            "شاومي" to "xiaomi",
            "ريدمي" to "redmi",
            "ريلمي" to "realme",
            "اوبو" to "oppo",
            "انفينكس" to "infinix",
            "تكنو" to "tecno",
            "هونر" to "honor",
            "هواوي" to "huawei",
            "نيسان" to "nissan",
            "ام جي" to "mg",
            "النترا" to "elantra",
            "لابتوب" to "laptop",
            "تلفزيون" to "tv",
            "شاشه" to "tv",
            "زيت" to "oil",
            "ارز" to "rice",
            "رز" to "rice",
            "samsng" to "samsung",
            "xiomi" to "xiaomi",
            "iphon" to "iphone"
        )
        aliases.forEach { (k, v) ->
            if (s.contains(k)) s = "$s $v"
        }
        return s
    }

    private fun applySmartFilter(products: List<Product>, filter: SearchFilterState): List<Product> {
        val normQuery = normalizeArabicAndTypos(filter.query)
        val tokens = normQuery.split(Regex("\\s+")).filter { it.isNotBlank() }

        val filtered = products.filter { p ->
            val catOk = filter.categoryId == "all" || p.categoryId == filter.categoryId
            val brandOk = filter.brand == "all" || p.brand.equals(filter.brand, ignoreCase = true)
            val condOk = filter.condition == "all" || p.condition.code == filter.condition
            val minOk = filter.minPrice == null || p.currentPriceEgp >= filter.minPrice
            val maxOk = filter.maxPrice == null || p.currentPriceEgp <= filter.maxPrice
            val rateOk = p.rating >= filter.minRating

            val queryOk = if (tokens.isEmpty()) true else {
                val haystack = normalizeArabicAndTypos(
                    "${p.nameAr} ${p.nameEn} ${p.brand} ${p.categoryId} ${p.subCategory} ${p.specs.joinToString { "${it.keyAr} ${it.valueAr} ${it.valueEn}" }}"
                )
                tokens.any { token ->
                    haystack.contains(token) || (token.toDoubleOrNull()?.let { p.currentPriceEgp <= it * 1.15 } == true)
                }
            }
            catOk && brandOk && condOk && minOk && maxOk && rateOk && queryOk
        }

        return when (filter.sort) {
            SortOption.BEST -> filtered.sortedByDescending { (it.rating * 20) + (if (it.worthBuying) 15 else 0) + it.discountPercent }
            SortOption.PRICE_LOW -> filtered.sortedBy { it.currentPriceEgp }
            SortOption.PRICE_HIGH -> filtered.sortedByDescending { it.currentPriceEgp }
            SortOption.RATING -> filtered.sortedByDescending { it.rating }
            SortOption.VIEWS -> filtered.sortedByDescending { it.viewCount }
        }
    }
}
