package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.NewsRepository
import com.example.data.model.AdminRecord
import com.example.data.model.Bookmark
import com.example.data.model.DefaultPortalData
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.PortalConstants
import com.example.data.model.ReporterProfile
import com.example.data.model.UiState
import com.example.data.model.UpazilaSection
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NewsPortalViewModel(
    private val repository: NewsRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserName: String,
    val currentUserPhotoUrl: String?,
    val isEmailVerified: Boolean
) : ViewModel() {

    private val isBootstrappedAdmin: Boolean =
        isEmailVerified && currentUserEmail.equals(PortalConstants.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedUpazilaId = MutableStateFlow(DefaultPortalData.defaultUpazilas.first().id)
    val selectedUpazilaId: StateFlow<String> = _selectedUpazilaId.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow(DefaultPortalData.defaultCategories.first().id)
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val adminRecordFlow: StateFlow<AdminRecord?> = repository.observeAdminRecord(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Admin record check failed", firestoreError ?: error)
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val isAdmin: StateFlow<Boolean> = adminRecordFlow
        .map { record -> isBootstrappedAdmin || record != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = isBootstrappedAdmin
        )

    val publishedArticlesState: StateFlow<UiState<List<NewsArticle>>> =
        toUiStateFlow(
            source = repository.observePublishedArticles(currentUserId).map { list ->
                list.sortedByDescending { it.publishedAt ?: it.createdAt ?: Timestamp(0, 0) }
            },
            fallbackError = "সংবাদ লোড করা যায়নি।"
        )

    val categoriesState: StateFlow<List<NewsCategory>> =
        isAdmin.flatMapLatest { admin ->
            repository.observeCategories(isAdmin = admin, expectedUid = currentUserId)
                .map { remote ->
                    if (remote.isEmpty()) DefaultPortalData.defaultCategories
                    else remote.sortedBy { it.orderIndex }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(DefaultPortalData.defaultCategories)
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DefaultPortalData.defaultCategories
        )

    val upazilasState: StateFlow<List<UpazilaSection>> =
        isAdmin.flatMapLatest { admin ->
            repository.observeUpazilas(isAdmin = admin, expectedUid = currentUserId)
                .map { remote ->
                    if (remote.isEmpty()) DefaultPortalData.defaultUpazilas
                    else remote.sortedBy { it.orderIndex }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(DefaultPortalData.defaultUpazilas)
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DefaultPortalData.defaultUpazilas
        )

    val bookmarksState: StateFlow<UiState<List<Bookmark>>> =
        toUiStateFlow(
            source = repository.observeBookmarks(currentUserId).map { list ->
                list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            },
            fallbackError = "সংরক্ষিত সংবাদ লোড করা যায়নি।"
        )

    val myReporterProfileState: StateFlow<UiState<ReporterProfile?>> =
        toUiStateFlow(
            source = repository.observeMyReporterProfile(currentUserId),
            fallbackError = "রিপোর্টার প্রোফাইল লোড করা যায়নি।"
        )

    val mySubmittedArticlesState: StateFlow<UiState<List<NewsArticle>>> =
        toUiStateFlow(
            source = repository.observeMyArticles(currentUserId).map { list ->
                list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            },
            fallbackError = "আপনার প্রেরিত সংবাদ লোড করা যায়নি।"
        )

    val adminAllArticlesState: StateFlow<UiState<List<NewsArticle>>> =
        isAdmin.flatMapLatest { admin ->
            if (!admin) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeAllArticlesAdmin(currentUserId)
                    .map<List<NewsArticle>, UiState<List<NewsArticle>>> { list ->
                        UiState.Success(list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) })
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing admin articles", rootError)
                        emit(UiState.Error(rootError.message ?: "অ্যাডমিন সংবাদ তালিকা লোড করা যায়নি।"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val adminReportersState: StateFlow<UiState<List<ReporterProfile>>> =
        isAdmin.flatMapLatest { admin ->
            if (!admin) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeAllReportersAdmin(currentUserId)
                    .map<List<ReporterProfile>, UiState<List<ReporterProfile>>> { list ->
                        UiState.Success(list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) })
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing reporters", rootError)
                        emit(UiState.Error(rootError.message ?: "রিপোর্টার তালিকা লোড করা যায়নি।"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val bookmarkedArticleIds: StateFlow<Set<String>> = bookmarksState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.map { it.articleId }.toSet()
                else -> emptySet()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val filteredSearchResults: StateFlow<List<NewsArticle>> = combine(
        publishedArticlesState,
        _searchQuery
    ) { state, query ->
        val articles = (state as? UiState.Success)?.data ?: emptyList()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            articles
        } else {
            articles.filter { article ->
                article.title.contains(trimmed, ignoreCase = true) ||
                    article.summary.contains(trimmed, ignoreCase = true) ||
                    article.reporterName.contains(trimmed, ignoreCase = true) ||
                    upazilaName(article.upazilaId).contains(trimmed, ignoreCase = true) ||
                    categoryName(article.categoryId).contains(trimmed, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            Firebase.auth.currentUser?.let { user ->
                repository.ensureUserProfile(user)
            }
        }
    }

    private fun <T> toUiStateFlow(
        source: Flow<T>,
        fallbackError: String
    ): StateFlow<UiState<T>> = source
        .map<T, UiState<T>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, fallbackError, rootError)
            emit(UiState.Error(rootError.localizedMessage ?: fallbackError))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectUpazila(upazilaId: String) {
        _selectedUpazilaId.value = upazilaId
    }

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun categoryName(categoryId: String): String {
        return categoriesState.value.firstOrNull { it.slug == categoryId || it.id == categoryId }?.nameBn
            ?: DefaultPortalData.defaultCategories.firstOrNull { it.id == categoryId }?.nameBn
            ?: categoryId
    }

    fun upazilaName(upazilaId: String): String {
        return upazilasState.value.firstOrNull { it.slug == upazilaId || it.id == upazilaId }?.nameBn
            ?: DefaultPortalData.defaultUpazilas.firstOrNull { it.id == upazilaId }?.nameBn
            ?: upazilaId
    }

    fun findArticleById(articleId: String): NewsArticle? {
        val pub = (publishedArticlesState.value as? UiState.Success)?.data.orEmpty()
        val mine = (mySubmittedArticlesState.value as? UiState.Success)?.data.orEmpty()
        val adminList = (adminAllArticlesState.value as? UiState.Success)?.data.orEmpty()
        return pub.firstOrNull { it.id == articleId }
            ?: mine.firstOrNull { it.id == articleId }
            ?: adminList.firstOrNull { it.id == articleId }
    }

    fun toggleBookmark(article: NewsArticle) {
        val currentlySaved = bookmarkedArticleIds.value.contains(article.id)
        viewModelScope.launch {
            val result = repository.toggleBookmark(currentUserId, article, currentlySaved)
            result.onSuccess {
                _feedbackMessage.value = if (currentlySaved) {
                    "সংরক্ষিত তালিকা থেকে সরানো হয়েছে।"
                } else {
                    "সংবাদটি সংরক্ষণ করা হয়েছে।"
                }
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "বুকমার্ক পরিবর্তন করা যায়নি।"
            }
        }
    }

    fun recordArticleView(article: NewsArticle) {
        if (article.status != "published") return
        viewModelScope.launch {
            repository.incrementArticleViews(article.id)
        }
    }

    fun registerReporter(
        name: String,
        phone: String,
        upazilaId: String,
        bio: String,
        photoUrl: String?
    ) {
        runAction("রিপোর্টার নিবন্ধন আবেদন জমা হয়েছে।") {
            repository.registerOrUpdateReporter(
                name = name,
                email = currentUserEmail,
                phone = phone,
                upazilaId = upazilaId,
                bio = bio,
                photoUrl = photoUrl
            )
        }
    }

    fun submitReporterArticle(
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
        onSuccess: () -> Unit = {}
    ) {
        runAction("সংবাদটি অনুমোদনের জন্য পাঠানো হয়েছে।", onSuccess) {
            repository.submitReporterArticle(
                existingArticleId = existingArticleId,
                reporterName = reporterName,
                source = source,
                title = title,
                summary = summary,
                content = content,
                categoryId = categoryId,
                upazilaId = upazilaId,
                imageUrl = imageUrl,
                videoUrl = videoUrl
            )
        }
    }

    fun deleteArticle(articleId: String) {
        runAction("সংবাদটি মুছে ফেলা হয়েছে।") {
            repository.deleteArticle(articleId)
        }
    }

    fun adminSaveArticle(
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
        reviewNote: String?,
        onSuccess: () -> Unit = {}
    ) {
        runAction("সংবাদ সংরক্ষণ করা হয়েছে।", onSuccess) {
            repository.adminSaveArticle(
                existingArticleId = existingArticleId,
                reporterName = reporterName,
                source = source,
                title = title,
                summary = summary,
                content = content,
                categoryId = categoryId,
                upazilaId = upazilaId,
                imageUrl = imageUrl,
                videoUrl = videoUrl,
                status = status,
                breaking = breaking,
                featured = featured,
                reviewNote = reviewNote
            )
        }
    }

    fun adminSetArticleStatus(articleId: String, newStatus: String, reviewNote: String? = null) {
        val msg = when (newStatus) {
            "published" -> "সংবাদটি প্রকাশ করা হয়েছে।"
            "unpublished" -> "সংবাদটি অপ্রকাশিত করা হয়েছে।"
            "rejected" -> "সংবাদটি প্রত্যাখ্যান করা হয়েছে।"
            else -> "সংবাদের অবস্থা হালনাগাদ হয়েছে।"
        }
        runAction(msg) {
            repository.adminSetArticleStatus(articleId, newStatus, reviewNote)
        }
    }

    fun adminToggleBreaking(articleId: String, breaking: Boolean) {
        runAction(if (breaking) "ব্রেকিং নিউজে যুক্ত হয়েছে।" else "ব্রেকিং নিউজ থেকে সরানো হয়েছে।") {
            repository.adminToggleBreaking(articleId, breaking)
        }
    }

    fun adminToggleFeatured(articleId: String, featured: Boolean) {
        runAction(if (featured) "ফিচার্ড স্লাইডারে যুক্ত হয়েছে।" else "ফিচার্ড স্লাইডার থেকে সরানো হয়েছে।") {
            repository.adminToggleFeatured(articleId, featured)
        }
    }

    fun adminSetReporterStatus(reporterUid: String, status: String) {
        val msg = when (status) {
            "approved" -> "রিপোর্টার অনুমোদিত হয়েছেন।"
            "suspended" -> "রিপোর্টার স্থগিত করা হয়েছে।"
            else -> "রিপোর্টারের অবস্থা পরিবর্তন হয়েছে।"
        }
        runAction(msg) {
            repository.adminSetReporterStatus(reporterUid, status)
        }
    }

    fun adminSaveCategory(id: String?, nameBn: String, slug: String, orderIndex: Long, active: Boolean) {
        runAction("বিভাগ সংরক্ষণ করা হয়েছে।") {
            repository.adminSaveCategory(id, nameBn, slug, orderIndex, active)
        }
    }

    fun adminDeleteCategory(categoryId: String) {
        runAction("বিভাগ মুছে ফেলা হয়েছে।") {
            repository.adminDeleteCategory(categoryId)
        }
    }

    fun adminSaveUpazila(
        id: String?,
        nameBn: String,
        slug: String,
        description: String,
        orderIndex: Long,
        active: Boolean
    ) {
        runAction("উপজেলা তথ্য সংরক্ষণ করা হয়েছে।") {
            repository.adminSaveUpazila(id, nameBn, slug, description, orderIndex, active)
        }
    }

    fun adminSeedDefaultTaxonomies() {
        runAction("সকল বিভাগ ও ৭টি উপজেলা ডাটাবেসে যুক্ত হয়েছে।") {
            repository.adminSeedDefaultTaxonomies()
        }
    }

    fun adminSeedSampleArticles() {
        runAction("চিহ্নিত নমুনা সংবাদ (Sample) যুক্ত করা হয়েছে।") {
            repository.adminSeedSampleArticles()
        }
    }

    private fun runAction(
        successMessage: String,
        onSuccess: () -> Unit = {},
        block: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = successMessage
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "কাজটি সম্পন্ন করা যায়নি।"
            }
        }
    }

    private companion object {
        const val TAG = "NewsPortalVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
