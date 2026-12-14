package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AdminRecord
import com.example.data.model.Bookmark
import com.example.data.model.DefaultPortalData
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.PortalConstants
import com.example.data.model.ReporterProfile
import com.example.data.model.UpazilaSection
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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

class NewsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Firebase-এ প্রবেশ করতে প্রথমে Google দিয়ে সাইন ইন করুন।")
    }

    private fun <T> wrapStreamErrors(
        source: Flow<T>,
        path: String,
        operationType: OperationType,
        expectedUid: String
    ): Flow<T> = source.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- Real-time Observers ---

    fun observePublishedArticles(expectedUid: String): Flow<List<NewsArticle>> = flow {
        val uid = requireUserId()
        val path = "articles"
        emitAll(
            wrapStreamErrors(
                db.collection(path)
                    .whereEqualTo("status", "published")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            NewsArticle::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    },
                path = path,
                operationType = OperationType.LIST,
                expectedUid = expectedUid.ifBlank { uid }
            )
        )
    }

    fun observeAllArticlesAdmin(expectedUid: String): Flow<List<NewsArticle>> = flow {
        val uid = requireUserId()
        val path = "articles"
        emitAll(
            wrapStreamErrors(
                db.collection(path)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            NewsArticle::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    },
                path = path,
                operationType = OperationType.LIST,
                expectedUid = expectedUid.ifBlank { uid }
            )
        )
    }

    fun observeMyArticles(userId: String): Flow<List<NewsArticle>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "অননুমোদিত ব্যবহারকারীর লেখা দেখা যাবে না।" }
        val path = "articles"
        emitAll(
            wrapStreamErrors(
                db.collection(path)
                    .whereEqualTo("authorId", userId)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            NewsArticle::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    },
                path = path,
                operationType = OperationType.LIST,
                expectedUid = userId
            )
        )
    }

    fun observeCategories(isAdmin: Boolean, expectedUid: String): Flow<List<NewsCategory>> = flow {
        val uid = requireUserId()
        val path = "categories"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("active", true)
        }
        emitAll(
            wrapStreamErrors(
                query.snapshots().map { snapshot ->
                    snapshot.toObjects(
                        NewsCategory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                },
                path = path,
                operationType = OperationType.LIST,
                expectedUid = expectedUid.ifBlank { uid }
            )
        )
    }

    fun observeUpazilas(isAdmin: Boolean, expectedUid: String): Flow<List<UpazilaSection>> = flow {
        val uid = requireUserId()
        val path = "upazilas"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("active", true)
        }
        emitAll(
            wrapStreamErrors(
                query.snapshots().map { snapshot ->
                    snapshot.toObjects(
                        UpazilaSection::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                },
                path = path,
                operationType = OperationType.LIST,
                expectedUid = expectedUid.ifBlank { uid }
            )
        )
    }

    fun observeBookmarks(userId: String): Flow<List<Bookmark>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "অন্য ব্যবহারকারীর বুকমার্ক পড়া যাবে না।" }
        val path = "users/$userId/bookmarks"
        emitAll(
            wrapStreamErrors(
                db.collection("users").document(userId).collection("bookmarks")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            Bookmark::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    },
                path = path,
                operationType = OperationType.LIST,
                expectedUid = userId
            )
        )
    }

    fun observeMyReporterProfile(userId: String): Flow<ReporterProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "অন্য রিপোর্টারের প্রোফাইল পড়া যাবে না।" }
        val path = "reporters/$userId"
        emitAll(
            wrapStreamErrors(
                db.collection("reporters").document(userId)
                    .snapshots()
                    .map { snapshot ->
                        if (snapshot.exists()) {
                            snapshot.toObject(
                                ReporterProfile::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        } else {
                            null
                        }
                    },
                path = path,
                operationType = OperationType.GET,
                expectedUid = userId
            )
        )
    }

    fun observeAllReportersAdmin(expectedUid: String): Flow<List<ReporterProfile>> = flow {
        val uid = requireUserId()
        val path = "reporters"
        emitAll(
            wrapStreamErrors(
                db.collection(path)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            ReporterProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    },
                path = path,
                operationType = OperationType.LIST,
                expectedUid = expectedUid.ifBlank { uid }
            )
        )
    }

    fun observeAdminRecord(userId: String): Flow<AdminRecord?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "admins/$userId"
        emitAll(
            wrapStreamErrors(
                db.collection("admins").document(userId)
                    .snapshots()
                    .map { snapshot ->
                        if (snapshot.exists()) {
                            snapshot.toObject(
                                AdminRecord::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        } else {
                            null
                        }
                    },
                path = path,
                operationType = OperationType.GET,
                expectedUid = userId
            )
        )
    }

    // --- User Profile & Bookmarks ---

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val docPath = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val displayName = (user.displayName ?: "পাঠক").trim().take(100).ifBlank { "পাঠক" }
            val email = (user.email ?: "user@example.com").trim().take(150)
            val photoUrl = user.photoUrl?.toString()?.take(500)?.takeIf { it.isNotBlank() }

            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to email,
                    "photoUrl" to photoUrl,
                    "role" to "reader",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to displayName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (photoUrl != null) {
                    updates["photoUrl"] = photoUrl
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(
        userId: String,
        article: NewsArticle,
        currentlyBookmarked: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId/bookmarks/${article.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(article.id.isNotBlank()) { "সংবাদ আইডি সঠিক নয়।" }
            val docRef = db.collection("users").document(uid)
                .collection("bookmarks").document(article.id)
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "articleId" to article.id,
                    "title" to article.title.take(250),
                    "categoryId" to article.categoryId.take(60),
                    "upazilaId" to article.upazilaId.take(60),
                    "imageUrl" to article.imageUrl?.take(250000)?.takeIf { it.isNotBlank() },
                    "publishedLabel" to com.example.data.model.BengaliFormatter.formatShortDate(
                        article.publishedAt ?: article.createdAt
                    ).take(80),
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlyBookmarked) OperationType.DELETE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun incrementArticleViews(articleId: String): Result<Unit> {
        val docPath = "articles/$articleId"
        return try {
            requireUserId()
            require(articleId.isNotBlank())
            db.collection("articles").document(articleId)
                .update("viewsCount", FieldValue.increment(1L))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Reporter System ---

    suspend fun registerOrUpdateReporter(
        name: String,
        email: String,
        phone: String,
        upazilaId: String,
        bio: String,
        photoUrl: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "reporters/$uid"
        return try {
            val currentUid = requireUserId()
            val cleanName = name.trim()
            val cleanPhone = phone.trim()
            val cleanBio = bio.trim().take(500)
            require(cleanName.length in 2..100) { "নাম কমপক্ষে ২ অক্ষরের হতে হবে।" }
            require(cleanPhone.length in 6..30) { "সঠিক মোবাইল নম্বর দিন (৬-৩০ অক্ষর)।" }
            require(upazilaId.isNotBlank()) { "উপজেলা নির্বাচন করুন।" }

            val docRef = db.collection("reporters").document(currentUid)
            val existing = docRef.get().await()
            val cleanPhoto = photoUrl?.take(250000)?.takeIf { it.isNotBlank() }

            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to currentUid,
                    "name" to cleanName,
                    "email" to email.trim().take(150).ifBlank { "reporter@example.com" },
                    "phone" to cleanPhone,
                    "upazilaId" to upazilaId,
                    "bio" to cleanBio,
                    "photoUrl" to cleanPhoto,
                    "status" to "pending",
                    "articleCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "name" to cleanName,
                    "phone" to cleanPhone,
                    "upazilaId" to upazilaId,
                    "bio" to cleanBio,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanPhoto != null) {
                    updates["photoUrl"] = cleanPhoto
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitReporterArticle(
        existingArticleId: String?,
        reporterName: String,
        source: String,
        title: String,
        summary: String,
        content: String,
        categoryId: String,
        upazilaId: String,
        imageUrl: String?,
        videoUrl: String?
    ): Result<Unit> {
        val docRef = if (existingArticleId.isNullOrBlank()) {
            db.collection("articles").document()
        } else {
            db.collection("articles").document(existingArticleId)
        }
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanSummary = summary.trim()
            val cleanContent = content.trim()
            val cleanReporter = reporterName.trim()
            val cleanSource = source.trim().ifBlank { PortalConstants.DEFAULT_SOURCE }

            require(cleanReporter.length in 2..100) { "রিপোর্টারের নাম ২ থেকে ১০০ অক্ষরের মধ্যে হতে হবে।" }
            require(cleanTitle.length in 5..250) { "শিরোনাম কমপক্ষে ৫ অক্ষরের হতে হবে।" }
            require(cleanSummary.length in 5..600) { "সংক্ষিপ্ত বিবরণ কমপক্ষে ৫ অক্ষরের হতে হবে।" }
            require(cleanContent.length in 15..25000) { "পূর্ণ সংবাদ কমপক্ষে ১৫ অক্ষরের হতে হবে।" }

            val cleanImage = imageUrl?.trim()?.take(250000)?.takeIf { it.isNotBlank() }
            val cleanVideo = videoUrl?.trim()?.take(500)?.takeIf { it.isNotBlank() }

            if (existingArticleId.isNullOrBlank()) {
                val payload = mapOf(
                    "authorId" to uid,
                    "reporterName" to cleanReporter,
                    "source" to cleanSource.take(100),
                    "title" to cleanTitle,
                    "summary" to cleanSummary,
                    "content" to cleanContent,
                    "categoryId" to categoryId,
                    "upazilaId" to upazilaId,
                    "imageUrl" to cleanImage,
                    "videoUrl" to cleanVideo,
                    "status" to "pending",
                    "breaking" to false,
                    "featured" to false,
                    "sample" to false,
                    "viewsCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "reporterName" to cleanReporter,
                    "source" to cleanSource.take(100),
                    "title" to cleanTitle,
                    "summary" to cleanSummary,
                    "content" to cleanContent,
                    "categoryId" to categoryId,
                    "upazilaId" to upazilaId,
                    "status" to "pending",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanImage != null) updates["imageUrl"] = cleanImage
                if (cleanVideo != null) updates["videoUrl"] = cleanVideo
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteArticle(articleId: String): Result<Unit> {
        val docPath = "articles/$articleId"
        return try {
            requireUserId()
            require(articleId.isNotBlank())
            db.collection("articles").document(articleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Admin Operations ---

    suspend fun adminSaveArticle(
        existingArticleId: String?,
        reporterName: String,
        source: String,
        title: String,
        summary: String,
        content: String,
        categoryId: String,
        upazilaId: String,
        imageUrl: String?,
        videoUrl: String?,
        status: String,
        breaking: Boolean,
        featured: Boolean,
        reviewNote: String?
    ): Result<Unit> {
        val docRef = if (existingArticleId.isNullOrBlank()) {
            db.collection("articles").document()
        } else {
            db.collection("articles").document(existingArticleId)
        }
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanSummary = summary.trim()
            val cleanContent = content.trim()
            val cleanReporter = reporterName.trim().ifBlank { "বার্তা ডেস্ক" }
            val cleanSource = source.trim().ifBlank { PortalConstants.DEFAULT_SOURCE }

            require(cleanTitle.length in 5..250) { "শিরোনাম কমপক্ষে ৫ অক্ষরের হতে হবে।" }
            require(cleanSummary.length in 5..600) { "সংক্ষিপ্ত বিবরণ কমপক্ষে ৫ অক্ষরের হতে হবে।" }
            require(cleanContent.length in 15..25000) { "পূর্ণ সংবাদ কমপক্ষে ১৫ অক্ষরের হতে হবে।" }
            require(status in listOf("pending", "published", "unpublished", "rejected")) { "অবৈধ স্ট্যাটাস।" }

            val cleanImage = imageUrl?.trim()?.take(250000)?.takeIf { it.isNotBlank() }
            val cleanVideo = videoUrl?.trim()?.take(500)?.takeIf { it.isNotBlank() }
            val cleanNote = reviewNote?.trim()?.take(400)?.takeIf { it.isNotBlank() }

            if (existingArticleId.isNullOrBlank()) {
                val payload = mapOf(
                    "authorId" to uid,
                    "reporterName" to cleanReporter.take(100),
                    "source" to cleanSource.take(100),
                    "title" to cleanTitle,
                    "summary" to cleanSummary,
                    "content" to cleanContent,
                    "categoryId" to categoryId,
                    "upazilaId" to upazilaId,
                    "imageUrl" to cleanImage,
                    "videoUrl" to cleanVideo,
                    "status" to status,
                    "breaking" to breaking,
                    "featured" to featured,
                    "sample" to false,
                    "viewsCount" to 0L,
                    "reviewNote" to cleanNote,
                    "publishedAt" to if (status == "published") FieldValue.serverTimestamp() else null,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "reporterName" to cleanReporter.take(100),
                    "source" to cleanSource.take(100),
                    "title" to cleanTitle,
                    "summary" to cleanSummary,
                    "content" to cleanContent,
                    "categoryId" to categoryId,
                    "upazilaId" to upazilaId,
                    "status" to status,
                    "breaking" to breaking,
                    "featured" to featured,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanImage != null) updates["imageUrl"] = cleanImage
                if (cleanVideo != null) updates["videoUrl"] = cleanVideo
                if (cleanNote != null) updates["reviewNote"] = cleanNote
                if (status == "published") updates["publishedAt"] = FieldValue.serverTimestamp()
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminSetArticleStatus(
        articleId: String,
        newStatus: String,
        reviewNote: String? = null
    ): Result<Unit> {
        val docPath = "articles/$articleId"
        return try {
            requireUserId()
            require(articleId.isNotBlank())
            require(newStatus in listOf("pending", "published", "unpublished", "rejected"))
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newStatus == "published") {
                updates["publishedAt"] = FieldValue.serverTimestamp()
            }
            val cleanNote = reviewNote?.trim()?.take(400)?.takeIf { it.isNotBlank() }
            if (cleanNote != null) {
                updates["reviewNote"] = cleanNote
            }
            db.collection("articles").document(articleId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminToggleBreaking(articleId: String, breaking: Boolean): Result<Unit> {
        val docPath = "articles/$articleId"
        return try {
            requireUserId()
            db.collection("articles").document(articleId)
                .update(
                    mapOf(
                        "breaking" to breaking,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminToggleFeatured(articleId: String, featured: Boolean): Result<Unit> {
        val docPath = "articles/$articleId"
        return try {
            requireUserId()
            db.collection("articles").document(articleId)
                .update(
                    mapOf(
                        "featured" to featured,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminSetReporterStatus(reporterUid: String, status: String): Result<Unit> {
        val docPath = "reporters/$reporterUid"
        return try {
            requireUserId()
            require(status in listOf("pending", "approved", "suspended"))
            db.collection("reporters").document(reporterUid)
                .update(
                    mapOf(
                        "status" to status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminSaveCategory(
        id: String?,
        nameBn: String,
        slug: String,
        orderIndex: Long,
        active: Boolean
    ): Result<Unit> {
        val cleanSlug = slug.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
            .ifBlank { "cat_${System.currentTimeMillis()}" }
        val docId = id?.takeIf { it.isNotBlank() } ?: cleanSlug
        val docRef = db.collection("categories").document(docId)
        return try {
            requireUserId()
            val cleanName = nameBn.trim()
            require(cleanName.length in 1..80) { "বিভাগের নাম দিন।" }
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "nameBn" to cleanName,
                    "slug" to cleanSlug.take(60),
                    "orderIndex" to orderIndex.coerceIn(0L, 500L),
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "nameBn" to cleanName,
                        "slug" to cleanSlug.take(60),
                        "orderIndex" to orderIndex.coerceIn(0L, 500L),
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteCategory(categoryId: String): Result<Unit> {
        val docPath = "categories/$categoryId"
        return try {
            requireUserId()
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminSaveUpazila(
        id: String?,
        nameBn: String,
        slug: String,
        description: String,
        orderIndex: Long,
        active: Boolean
    ): Result<Unit> {
        val cleanSlug = slug.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
            .ifBlank { "upazila_${System.currentTimeMillis()}" }
        val docId = id?.takeIf { it.isNotBlank() } ?: cleanSlug
        val docRef = db.collection("upazilas").document(docId)
        return try {
            requireUserId()
            val cleanName = nameBn.trim()
            require(cleanName.length in 1..80) { "উপজেলার নাম দিন।" }
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "nameBn" to cleanName,
                    "slug" to cleanSlug.take(60),
                    "description" to description.trim().take(400),
                    "orderIndex" to orderIndex.coerceIn(0L, 100L),
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "nameBn" to cleanName,
                        "slug" to cleanSlug.take(60),
                        "description" to description.trim().take(400),
                        "orderIndex" to orderIndex.coerceIn(0L, 100L),
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminSeedDefaultTaxonomies(): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            DefaultPortalData.defaultCategories.forEach { cat ->
                val ref = db.collection("categories").document(cat.id)
                batch.set(
                    ref,
                    mapOf(
                        "nameBn" to cat.nameBn,
                        "slug" to cat.slug,
                        "orderIndex" to cat.orderIndex,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DefaultPortalData.defaultUpazilas.forEach { upazila ->
                val ref = db.collection("upazilas").document(upazila.id)
                batch.set(
                    ref,
                    mapOf(
                        "nameBn" to upazila.nameBn,
                        "slug" to upazila.slug,
                        "description" to upazila.description,
                        "orderIndex" to upazila.orderIndex,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "categories|upazilas")
            Result.failure(e)
        }
    }

    suspend fun adminSeedSampleArticles(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val samples = DefaultPortalData.buildAdminSampleArticles(uid)
            val batch = db.batch()
            samples.forEach { art ->
                val ref = db.collection("articles").document(art.id)
                val payload = mapOf(
                    "authorId" to uid,
                    "reporterName" to art.reporterName,
                    "source" to art.source,
                    "title" to art.title,
                    "summary" to art.summary,
                    "content" to art.content,
                    "categoryId" to art.categoryId,
                    "upazilaId" to art.upazilaId,
                    "videoUrl" to art.videoUrl,
                    "status" to "published",
                    "breaking" to art.breaking,
                    "featured" to art.featured,
                    "sample" to true,
                    "viewsCount" to art.viewsCount,
                    "publishedAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(ref, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "articles")
            Result.failure(e)
        }
    }
}
