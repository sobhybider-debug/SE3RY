package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.AdminMember
import com.example.model.CatalogProductDoc
import com.example.model.CommunityReport
import com.example.model.FavoriteItem
import com.example.model.PriceStatus
import com.example.model.Product
import com.example.model.ProductCondition
import com.example.model.ProductReview
import com.example.model.SavedComparison
import com.example.model.SearchHistoryEntry
import com.example.model.StoreOffer
import com.example.model.TelecomCarrier
import com.example.model.TelecomOffer
import com.example.model.TelecomOfferDoc
import com.example.model.TelecomOfferType
import com.example.model.UserProfile
import com.example.model.WatchlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class Se3ryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "id_${System.currentTimeMillis()}" }

    // --- USER PROFILE & SETTINGS ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String?,
        photoUrl: String?,
        defaultLang: String,
        defaultTheme: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.take(80).ifBlank { "SE3RY User" },
                    "email" to email?.take(150),
                    "photoUrl" to photoUrl?.take(500),
                    "language" to defaultLang,
                    "themeMode" to defaultTheme,
                    "role" to "user",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(language: String, themeMode: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "language" to language,
                    "themeMode" to themeMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- FAVORITES ---

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap -> snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleFavorite(product: Product, isCurrentlyFavorite: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = sanitizeId(product.id)
        val path = "users/$uid/favorites/$docId"
        return try {
            val docRef = db.collection("users").document(uid).collection("favorites").document(docId)
            if (isCurrentlyFavorite) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "productId" to docId,
                    "productName" to product.nameAr.take(160),
                    "categoryId" to product.categoryId.take(60),
                    "lowestPriceEgp" to product.currentPriceEgp,
                    "imageKey" to product.imageKey.take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- WATCHLIST (PRICE TRACKING) ---

    fun observeWatchlist(userId: String): Flow<List<WatchlistItem>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/watchlist"
        emitAll(
            db.collection("users").document(userId).collection("watchlist")
                .snapshots()
                .map { snap -> snap.toObjects(WatchlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertWatchlist(product: Product, targetPriceEgp: Double): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = sanitizeId(product.id)
        val path = "users/$uid/watchlist/$docId"
        return try {
            val docRef = db.collection("users").document(uid).collection("watchlist").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "productName" to product.nameAr.take(160),
                        "currentPriceEgp" to product.currentPriceEgp,
                        "targetPriceEgp" to targetPriceEgp.coerceAtLeast(0.0),
                        "notifyOnDrop" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "productId" to docId,
                        "productName" to product.nameAr.take(160),
                        "currentPriceEgp" to product.currentPriceEgp,
                        "targetPriceEgp" to targetPriceEgp.coerceAtLeast(0.0),
                        "notifyOnDrop" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeWatchlist(productId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = sanitizeId(productId)
        val path = "users/$uid/watchlist/$docId"
        return try {
            db.collection("users").document(uid).collection("watchlist").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- SAVED COMPARISONS & SEARCH HISTORY ---

    fun observeSavedComparisons(userId: String): Flow<List<SavedComparison>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/comparisons"
        emitAll(
            db.collection("users").document(userId).collection("comparisons")
                .snapshots()
                .map { snap -> snap.toObjects(SavedComparison::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveComparison(title: String, categoryId: String, productIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (productIds.size < 2 || productIds.size > 5) {
            return Result.failure(IllegalArgumentException("Comparison requires 2 to 5 products."))
        }
        val docId = "cmp_${UUID.randomUUID().toString().take(12)}"
        val path = "users/$uid/comparisons/$docId"
        return try {
            db.collection("users").document(uid).collection("comparisons").document(docId).set(
                mapOf(
                    "title" to title.take(140).ifBlank { "مقارنة سِعري" },
                    "categoryId" to categoryId.take(60).ifBlank { "mixed" },
                    "productIds" to productIds.take(5),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComparison(comparisonId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = sanitizeId(comparisonId)
        return try {
            db.collection("users").document(uid).collection("comparisons").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/comparisons/$docId")
            Result.failure(e)
        }
    }

    fun observeSearchHistory(userId: String): Flow<List<SearchHistoryEntry>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/search_history"
        emitAll(
            db.collection("users").document(userId).collection("search_history")
                .snapshots()
                .map { snap -> snap.toObjects(SearchHistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addSearchHistory(queryText: String, categoryId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val clean = queryText.trim().take(120)
        if (clean.isEmpty()) return Result.success(Unit)
        val docId = "q_${clean.hashCode().toUInt()}"
        val path = "users/$uid/search_history/$docId"
        return try {
            val docRef = db.collection("users").document(uid).collection("search_history").document(docId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "queryText" to clean,
                        "categoryId" to categoryId.take(60).ifBlank { "all" },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "queryText" to clean,
                        "categoryId" to categoryId.take(60).ifBlank { "all" },
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- CLOUD CATALOG PRODUCTS & TELECOM OFFERS (Aligned with publishState == 'published') ---

    fun observeCloudProducts(): Flow<List<Product>> = flow {
        val uid = requireUserId()
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "catalog_products"
        emitAll(
            db.collection(path)
                .whereEqualTo("publishState", "published")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CatalogProductDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { doc -> doc.toDomainProduct() }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w("Se3ryRepo", "Cloud catalog listener error", fsErr ?: error)
                    emit(emptyList())
                }
        )
    }

    fun observeCloudTelecomOffers(): Flow<List<TelecomOffer>> = flow {
        val uid = requireUserId()
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "telecom_offers"
        emitAll(
            db.collection(path)
                .whereEqualTo("publishState", "published")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TelecomOfferDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomainOffer() }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w("Se3ryRepo", "Cloud telecom listener error", fsErr ?: error)
                    emit(emptyList())
                }
        )
    }

    // --- PRODUCT REVIEWS ---

    fun observeProductReviews(productId: String): Flow<List<ProductReview>> = flow {
        val uid = requireUserId()
        if (uid.isBlank() || productId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("reviews")
                .whereEqualTo("productId", sanitizeId(productId))
                .whereEqualTo("moderationState", "approved")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProductReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "reviews")
                    throw error
                }
        )
    }

    suspend fun submitReview(
        productId: String,
        authorName: String,
        rating: Int,
        comment: String,
        prosText: String?,
        consText: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val reviewId = "rev_${UUID.randomUUID().toString().take(12)}"
        val path = "reviews/$reviewId"
        return try {
            val payload = mapOf(
                "productId" to sanitizeId(productId),
                "userId" to uid,
                "authorName" to authorName.trim().take(80).ifBlank { "مستخدم سِعري" },
                "rating" to rating.coerceIn(1, 5),
                "comment" to comment.trim().take(1000),
                "prosText" to prosText?.trim()?.take(400)?.takeIf { it.isNotBlank() },
                "consText" to consText?.trim()?.take(400)?.takeIf { it.isNotBlank() },
                "verifiedPurchase" to false,
                "moderationState" to "approved",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("reviews").document(reviewId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- COMMUNITY REPORTS (Wrong Price, Fake Review, Suggest New Product) ---

    fun observeUserReports(userId: String): Flow<List<CommunityReport>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("community_reports")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap -> snap.toObjects(CommunityReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "community_reports")
                    }
                    throw error
                }
        )
    }

    suspend fun submitReport(
        reportType: String,
        targetId: String,
        targetName: String,
        suggestedPriceEgp: Double?,
        details: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val reportId = "rep_${UUID.randomUUID().toString().take(12)}"
        val path = "community_reports/$reportId"
        return try {
            val payload = mapOf(
                "userId" to uid,
                "reportType" to reportType,
                "targetId" to sanitizeId(targetId),
                "targetName" to targetName.trim().take(180).ifBlank { "منتج" },
                "suggestedPriceEgp" to suggestedPriceEgp?.coerceAtLeast(0.0),
                "details" to details.trim().take(1000),
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("community_reports").document(reportId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN / STAFF OPERATIONS ---

    suspend fun fetchCurrentStaffRole(): String {
        val user = auth.currentUser ?: return "user"
        if (user.email == "sobhybider@gmail.com" && user.isEmailVerified) return "admin"
        return try {
            val snap = db.collection("admins").document(user.uid).get().await()
            if (snap.exists()) snap.getString("role") ?: "user" else "user"
        } catch (_: Exception) {
            "user"
        }
    }

    fun observeAllReportsForStaff(): Flow<List<CommunityReport>> = flow {
        val uid = requireUserId()
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("community_reports")
                .snapshots()
                .map { snap -> snap.toObjects(CommunityReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w("Se3ryRepo", "Staff reports read restricted/failed", fsErr ?: error)
                    emit(emptyList())
                }
        )
    }

    fun observeStaffMembers(): Flow<List<AdminMember>> = flow {
        val uid = requireUserId()
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("admins")
                .snapshots()
                .map { snap -> snap.toObjects(AdminMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        )
    }

    suspend fun adminSaveProduct(
        productId: String?,
        nameAr: String,
        nameEn: String,
        brand: String,
        categoryId: String,
        condition: String,
        currentPriceEgp: Double,
        previousPriceEgp: Double?,
        priceStatus: String,
        priceSource: String,
        warranty: String?,
        imageUrl: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = if (!productId.isNullOrBlank()) sanitizeId(productId) else "prd_${UUID.randomUUID().toString().take(10)}"
        val path = "catalog_products/$docId"
        return try {
            val docRef = db.collection("catalog_products").document(docId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "nameAr" to nameAr.trim().take(180),
                    "nameEn" to nameEn.trim().take(180).ifBlank { nameAr.trim().take(180) },
                    "brand" to brand.trim().take(80),
                    "categoryId" to categoryId.trim().take(60),
                    "condition" to condition,
                    "currentPriceEgp" to currentPriceEgp.coerceAtLeast(0.0),
                    "priceStatus" to priceStatus,
                    "priceSource" to priceSource.trim().take(200).ifBlank { "إدارة سِعري" },
                    "publishState" to "published",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (previousPriceEgp != null) updateMap["previousPriceEgp"] = previousPriceEgp.coerceAtLeast(0.0)
                if (!warranty.isNullOrBlank()) updateMap["warranty"] = warranty.trim().take(120)
                if (!imageUrl.isNullOrBlank()) updateMap["imageUrl"] = imageUrl.trim().take(500)
                docRef.update(updateMap).await()
            } else {
                val payload = mapOf(
                    "nameAr" to nameAr.trim().take(180),
                    "nameEn" to nameEn.trim().take(180).ifBlank { nameAr.trim().take(180) },
                    "brand" to brand.trim().take(80),
                    "categoryId" to categoryId.trim().take(60),
                    "condition" to condition,
                    "currentPriceEgp" to currentPriceEgp.coerceAtLeast(0.0),
                    "previousPriceEgp" to previousPriceEgp?.coerceAtLeast(0.0),
                    "warranty" to warranty?.trim()?.take(120),
                    "priceStatus" to priceStatus,
                    "priceSource" to priceSource.trim().take(200).ifBlank { "إدارة سِعري" },
                    "publishState" to "published",
                    "featuredDeal" to (previousPriceEgp != null && previousPriceEgp > currentPriceEgp),
                    "worthBuying" to true,
                    "imageKey" to when (categoryId) {
                        "cars", "mobility", "tools" -> "cat_cars"
                        "phones", "electronics" -> "cat_tech"
                        else -> "cat_home"
                    },
                    "imageUrl" to imageUrl?.trim()?.take(500)?.takeIf { it.isNotBlank() },
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteProduct(productId: String): Result<Unit> {
        val docId = sanitizeId(productId)
        val path = "catalog_products/$docId"
        return try {
            db.collection("catalog_products").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveTelecomOffer(
        carrierId: String,
        offerType: String,
        titleAr: String,
        titleEn: String,
        priceEgp: Double,
        quotaLabel: String?,
        validityLabel: String?,
        subscriptionCode: String?,
        termsAr: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = "tel_${UUID.randomUUID().toString().take(10)}"
        val path = "telecom_offers/$docId"
        return try {
            val payload = mapOf(
                "carrierId" to carrierId,
                "offerType" to offerType,
                "titleAr" to titleAr.trim().take(160),
                "titleEn" to titleEn.trim().take(160).ifBlank { titleAr.trim().take(160) },
                "priceEgp" to priceEgp.coerceAtLeast(0.0),
                "quotaLabel" to quotaLabel?.trim()?.take(120)?.takeIf { it.isNotBlank() },
                "validityLabel" to validityLabel?.trim()?.take(80)?.takeIf { it.isNotBlank() },
                "subscriptionCode" to subscriptionCode?.trim()?.take(80)?.takeIf { it.isNotBlank() },
                "termsAr" to termsAr?.trim()?.take(400)?.takeIf { it.isNotBlank() },
                "publishState" to "published",
                "priceSource" to "تحديث إدارة سِعري",
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("telecom_offers").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(reportId: String, status: String): Result<Unit> {
        val docId = sanitizeId(reportId)
        val path = "community_reports/$docId"
        return try {
            db.collection("community_reports").document(docId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetStaffMember(uid: String, email: String, role: String): Result<Unit> {
        val targetUid = sanitizeId(uid)
        val path = "admins/$targetUid"
        return try {
            val docRef = db.collection("admins").document(targetUid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "email" to email.trim().take(150),
                        "role" to role,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "uid" to targetUid,
                        "email" to email.trim().take(150),
                        "role" to role,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun CatalogProductDoc.toDomainProduct(): Product {
        return Product(
            id = id,
            nameAr = nameAr,
            nameEn = nameEn.ifBlank { nameAr },
            brand = brand,
            categoryId = categoryId,
            subCategory = subCategory ?: brand,
            condition = ProductCondition.fromCode(condition),
            currentPriceEgp = currentPriceEgp,
            previousPriceEgp = previousPriceEgp,
            unitSize = unitSize,
            unitPriceEgp = unitPriceEgp,
            rating = rating ?: 4.5,
            reviewCount = (reviewCount ?: 0L).toInt(),
            viewCount = (viewCount ?: 100L).toInt(),
            salesRank = 10,
            releaseYear = releaseYear ?: "2026",
            warranty = warranty ?: "ضمان محلي",
            availability = availability ?: "متوفر",
            priceStatus = PriceStatus.fromCode(priceStatus),
            priceSource = priceSource,
            lastUpdatedLabel = "محدث سحابياً",
            featuredDeal = featuredDeal == true,
            worthBuying = worthBuying == true,
            isNewArrival = true,
            imageKey = imageKey ?: "cat_tech",
            imageUrls = listOfNotNull(imageUrl),
            isIllustrativeImage = imageUrl.isNullOrBlank(),
            storeOffers = listOf(
                StoreOffer(
                    storeName = priceSource.ifBlank { "متجر معتمد" },
                    priceEgp = currentPriceEgp,
                    shippingEgp = 0.0,
                    availability = availability ?: "متوفر",
                    warranty = warranty ?: "ضمان محلي",
                    returnPolicy = "14 يوم حسب سياسة المتجر",
                    url = "https://www.amazon.eg"
                )
            ),
            isCloudSynced = true
        )
    }

    private fun TelecomOfferDoc.toDomainOffer(): TelecomOffer {
        return TelecomOffer(
            id = id,
            carrier = TelecomCarrier.fromId(carrierId),
            type = TelecomOfferType.fromCode(offerType),
            titleAr = titleAr,
            titleEn = titleEn.ifBlank { titleAr },
            priceEgp = priceEgp,
            actualBalanceEgp = actualBalanceEgp,
            quotaLabel = quotaLabel ?: "",
            validityLabel = validityLabel ?: "",
            subscriptionCode = subscriptionCode ?: "",
            termsAr = termsAr ?: "",
            termsEn = termsAr ?: "",
            priceSource = priceSource,
            lastUpdatedLabel = "محدث سحابياً"
        )
    }
}
