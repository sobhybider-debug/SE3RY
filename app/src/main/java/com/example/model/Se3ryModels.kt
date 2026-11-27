package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// --- FIRESTORE PERSISTENT DOCUMENTS (1:1 parity with firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val language: String = "ar",
    val themeMode: String = "system",
    val role: String = "user",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val categoryId: String = "",
    val lowestPriceEgp: Double = 0.0,
    val imageKey: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchlistItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val currentPriceEgp: Double = 0.0,
    val targetPriceEgp: Double = 0.0,
    val notifyOnDrop: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedComparison(
    @DocumentId val id: String = "",
    val title: String = "",
    val categoryId: String = "",
    val productIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SearchHistoryEntry(
    @DocumentId val id: String = "",
    val queryText: String = "",
    val categoryId: String = "all",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminMember(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val role: String = "reviewer",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogProductDoc(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val brand: String = "",
    val categoryId: String = "",
    val subCategory: String? = null,
    val condition: String = "new",
    val currentPriceEgp: Double = 0.0,
    val previousPriceEgp: Double? = null,
    val unitSize: String? = null,
    val unitPriceEgp: Double? = null,
    val rating: Double? = null,
    val reviewCount: Long? = null,
    val viewCount: Long? = null,
    val releaseYear: String? = null,
    val warranty: String? = null,
    val availability: String? = null,
    val priceStatus: String = "updated",
    val priceSource: String = "",
    val publishState: String = "published",
    val featuredDeal: Boolean? = null,
    val worthBuying: Boolean? = null,
    val imageKey: String? = null,
    val imageUrl: String? = null,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TelecomOfferDoc(
    @DocumentId val id: String = "",
    val carrierId: String = "vodafone",
    val offerType: String = "internet_bundle",
    val titleAr: String = "",
    val titleEn: String = "",
    val priceEgp: Double = 0.0,
    val actualBalanceEgp: Double? = null,
    val quotaLabel: String? = null,
    val validityLabel: String? = null,
    val subscriptionCode: String? = null,
    val termsAr: String? = null,
    val publishState: String = "published",
    val priceSource: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProductReview(
    @DocumentId val id: String = "",
    val productId: String = "",
    val userId: String = "",
    val authorName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val prosText: String? = null,
    val consText: String? = null,
    val verifiedPurchase: Boolean = false,
    val moderationState: String = "approved",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reportType: String = "wrong_price",
    val targetId: String = "",
    val targetName: String = "",
    val suggestedPriceEgp: Double? = null,
    val details: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- RICH DOMAIN & UI MODELS ---

enum class PriceStatus(val code: String, val labelAr: String, val labelEn: String) {
    UPDATED("updated", "مُحدّث", "Updated"),
    NEEDS_REVIEW("needs_review", "يحتاج مراجعة", "Needs Review"),
    UNAVAILABLE("unavailable", "غير متاح", "Unavailable"),
    OUTDATED("outdated", "قديم", "Outdated");

    companion object {
        fun fromCode(raw: String?): PriceStatus =
            entries.firstOrNull { it.code == raw } ?: UPDATED
    }
}

enum class ProductCondition(val code: String, val labelAr: String, val labelEn: String) {
    NEW("new", "جديد", "New"),
    USED("used", "مستعمل", "Used");

    companion object {
        fun fromCode(raw: String?): ProductCondition =
            entries.firstOrNull { it.code == raw } ?: NEW
    }
}

enum class StaffRole(val code: String, val labelAr: String, val labelEn: String) {
    USER("user", "مستخدم", "User"),
    REVIEWER("reviewer", "مراجع بيانات", "Data Reviewer"),
    EDITOR("editor", "محرر محتوى", "Content Editor"),
    ADMIN("admin", "مدير النظام", "Admin");

    companion object {
        fun fromCode(raw: String?): StaffRole =
            entries.firstOrNull { it.code == raw } ?: USER
    }
}

data class ProductCategory(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val subCategoriesAr: List<String>,
    val subCategoriesEn: List<String>,
    val imageKey: String,
    val accentHex: Long
)

data class StoreOffer(
    val storeName: String,
    val priceEgp: Double,
    val shippingEgp: Double,
    val availability: String,
    val warranty: String,
    val returnPolicy: String,
    val url: String,
    val governorate: String = "القاهرة والجيزة",
    val updatedLabel: String = "نوفمبر 2026"
)

data class PricePoint(
    val label: String,
    val priceEgp: Double
)

data class SpecEntry(
    val keyAr: String,
    val keyEn: String,
    val valueAr: String,
    val valueEn: String,
    val numericScore: Double? = null // Used to highlight winner in comparison
)

data class Product(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val brand: String,
    val categoryId: String,
    val subCategory: String,
    val condition: ProductCondition,
    val currentPriceEgp: Double,
    val previousPriceEgp: Double? = null,
    val unitSize: String? = null,
    val unitPriceEgp: Double? = null,
    val rating: Double,
    val reviewCount: Int,
    val viewCount: Int,
    val salesRank: Int,
    val releaseYear: String,
    val warranty: String,
    val availability: String,
    val priceStatus: PriceStatus,
    val priceSource: String,
    val lastUpdatedLabel: String,
    val featuredDeal: Boolean = false,
    val worthBuying: Boolean = false,
    val isNewArrival: Boolean = false,
    val imageKey: String,
    val imageUrls: List<String> = emptyList(),
    val isIllustrativeImage: Boolean = true,
    val specs: List<SpecEntry> = emptyList(),
    val prosAr: List<String> = emptyList(),
    val consAr: List<String> = emptyList(),
    val storeOffers: List<StoreOffer> = emptyList(),
    val priceHistory: List<PricePoint> = emptyList(),
    val isCloudSynced: Boolean = false
) {
    fun displayName(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
    val discountPercent: Int
        get() = if (previousPriceEgp != null && previousPriceEgp > currentPriceEgp && previousPriceEgp > 0) {
            (((previousPriceEgp - currentPriceEgp) / previousPriceEgp) * 100).toInt()
        } else 0
}

enum class TelecomCarrier(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val accentHex: Long,
    val officialUrl: String
) {
    VODAFONE("vodafone", "فودافون مصر", "Vodafone Egypt", 0xFFE60000, "https://web.vodafone.com.eg"),
    ORANGE("orange", "أورنج مصر", "Orange Egypt", 0xFFFF7900, "https://www.orange.eg"),
    ETISALAT("etisalat", "إي آند مصر (اتصالات)", "e& Egypt (Etisalat)", 0xFF71B22C, "https://www.etisalat.eg"),
    WE("we", "المصرية للاتصالات WE", "Telecom Egypt WE", 0xFF6E2C91, "https://te.eg");

    companion object {
        fun fromId(id: String): TelecomCarrier = entries.firstOrNull { it.id == id } ?: VODAFONE
    }
}

enum class TelecomOfferType(val code: String, val labelAr: String, val labelEn: String) {
    RECHARGE_CARD("recharge_card", "كروت الشحن", "Recharge Cards"),
    CALL_BUNDLE("call_bundle", "باقات المكالمات", "Call Bundles"),
    INTERNET_BUNDLE("internet_bundle", "باقات الإنترنت", "Mobile Internet"),
    HOME_INTERNET("home_internet", "الإنترنت المنزلي", "Home Internet"),
    SIM_LINE("sim_line", "الخطوط الجديدة", "SIM Lines");

    companion object {
        fun fromCode(code: String): TelecomOfferType = entries.firstOrNull { it.code == code } ?: INTERNET_BUNDLE
    }
}

data class TelecomOffer(
    val id: String,
    val carrier: TelecomCarrier,
    val type: TelecomOfferType,
    val titleAr: String,
    val titleEn: String,
    val priceEgp: Double,
    val actualBalanceEgp: Double? = null,
    val quotaLabel: String = "",
    val costPerGbEgp: Double? = null,
    val validityLabel: String = "",
    val subscriptionCode: String = "",
    val termsAr: String = "",
    val termsEn: String = "",
    val priceSource: String = "",
    val lastUpdatedLabel: String = "نوفمبر 2026"
)

data class BrandEntry(
    val id: String,
    val name: String,
    val country: String,
    val categoriesAr: String,
    val officialWarrantyAr: String
)

data class StoreEntry(
    val id: String,
    val name: String,
    val typeAr: String,
    val shippingInfoAr: String,
    val returnPolicyAr: String,
    val url: String
)

data class GovernoratePriceInfo(
    val nameAr: String,
    val nameEn: String,
    val shippingAvgEgp: Int,
    val deliveryDays: String,
    val priceNoteAr: String
)

data class AiAlternativeRecommendation(
    val categoryLabelAr: String,
    val categoryLabelEn: String,
    val productId: String,
    val productName: String,
    val priceEgp: Double,
    val reasonAr: String,
    val reasonEn: String
)

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Streaming(val text: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
