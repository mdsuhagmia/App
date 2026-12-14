package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PublicOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.BengaliFormatter
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.PortalConstants
import com.example.data.model.ReporterProfile
import com.example.data.model.UiState
import com.example.data.model.UpazilaSection
import com.example.ui.components.SectionHeader
import com.example.ui.components.StateEmptyView
import com.example.ui.components.StateErrorView
import com.example.ui.components.StateLoadingView
import com.example.ui.components.TagChip
import com.example.ui.theme.AmberPending
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonTint
import com.example.ui.theme.EditorialNavy
import com.example.ui.theme.EmeraldApproved
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NavyTint
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PureWhite

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    currentUserEmail: String,
    currentUserName: String,
    allArticlesState: UiState<List<NewsArticle>>,
    reportersState: UiState<List<ReporterProfile>>,
    categories: List<NewsCategory>,
    upazilas: List<UpazilaSection>,
    isBusy: Boolean,
    categoryName: (String) -> String,
    upazilaName: (String) -> String,
    onSwitchGoogleAccount: () -> Unit,
    onSaveArticle: (
        existingId: String?,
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
        onSuccess: () -> Unit
    ) -> Unit,
    onSetArticleStatus: (articleId: String, status: String, reviewNote: String?) -> Unit,
    onToggleBreaking: (articleId: String, breaking: Boolean) -> Unit,
    onToggleFeatured: (articleId: String, featured: Boolean) -> Unit,
    onDeleteArticle: (articleId: String) -> Unit,
    onSetReporterStatus: (reporterUid: String, status: String) -> Unit,
    onSaveCategory: (id: String?, nameBn: String, slug: String, orderIndex: Long, active: Boolean) -> Unit,
    onDeleteCategory: (categoryId: String) -> Unit,
    onSaveUpazila: (id: String?, nameBn: String, slug: String, description: String, orderIndex: Long, active: Boolean) -> Unit,
    onSeedDefaultTaxonomies: () -> Unit,
    onSeedSampleArticles: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isAdmin) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(24.dp)
                .testTag("admin_access_gate"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = PaperSurface,
                border = BorderStroke(1.dp, BorderSlate),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = CrimsonRed,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "সুরক্ষিত অ্যাডমিন প্যানেল",
                        style = MaterialTheme.typography.titleLarge,
                        color = EditorialNavy,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "বর্তমান অ্যাকাউন্ট ($currentUserEmail) অ্যাডমিন হিসেবে অনুমোদিত নয়। অ্যাডমিন ড্যাশবোর্ডে প্রবেশ করতে অনুমোদিত অ্যাডমিন গুগল অ্যাকাউন্ট (${PortalConstants.BOOTSTRAPPED_ADMIN_EMAIL}) দিয়ে সাইন ইন করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onSwitchGoogleAccount,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_switch_account_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("অন্য অ্যাকাউন্ট দিয়ে সাইন ইন করুন")
                    }
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditor by remember { mutableStateOf(false) }
    var editingArticle by remember { mutableStateOf<NewsArticle?>(null) }

    Scaffold(
        containerColor = PureWhite,
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        editingArticle = null
                        showEditor = true
                    },
                    containerColor = CrimsonRed,
                    contentColor = PureWhite,
                    modifier = Modifier.testTag("admin_create_article_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "নতুন সংবাদ লিখুন")
                }
            }
        },
        modifier = modifier.testTag("admin_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PaperSurface,
                contentColor = CrimsonRed
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("ড্যাশবোর্ড") },
                    modifier = Modifier.testTag("admin_tab_stats")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("সংবাদ") },
                    modifier = Modifier.testTag("admin_tab_articles")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("রিপোর্টার") },
                    modifier = Modifier.testTag("admin_tab_reporters")
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("বিভাগ/উপজেলা") },
                    modifier = Modifier.testTag("admin_tab_taxonomy")
                )
            }

            when (selectedTab) {
                0 -> AdminOverviewTab(
                    allArticlesState = allArticlesState,
                    reportersState = reportersState,
                    categories = categories,
                    upazilas = upazilas,
                    isBusy = isBusy,
                    onCreateArticle = {
                        editingArticle = null
                        showEditor = true
                    },
                    onOpenPendingQueue = { selectedTab = 1 },
                    onSeedDefaultTaxonomies = onSeedDefaultTaxonomies,
                    onSeedSampleArticles = onSeedSampleArticles
                )

                1 -> AdminArticlesTab(
                    allArticlesState = allArticlesState,
                    categoryName = categoryName,
                    upazilaName = upazilaName,
                    onEdit = { art ->
                        editingArticle = art
                        showEditor = true
                    },
                    onSetStatus = onSetArticleStatus,
                    onToggleBreaking = onToggleBreaking,
                    onToggleFeatured = onToggleFeatured,
                    onDelete = onDeleteArticle
                )

                2 -> AdminReportersTab(
                    reportersState = reportersState,
                    upazilaName = upazilaName,
                    onSetReporterStatus = onSetReporterStatus
                )

                3 -> AdminTaxonomyTab(
                    categories = categories,
                    upazilas = upazilas,
                    isBusy = isBusy,
                    onSaveCategory = onSaveCategory,
                    onDeleteCategory = onDeleteCategory,
                    onSaveUpazila = onSaveUpazila
                )
            }
        }
    }

    if (showEditor) {
        AdminArticleEditorDialog(
            editingArticle = editingArticle,
            defaultReporterName = currentUserName,
            categories = categories,
            upazilas = upazilas,
            isBusy = isBusy,
            onDismiss = { showEditor = false },
            onSave = { id, rep, src, title, sum, content, cat, upa, img, vid, st, brk, feat, note ->
                onSaveArticle(
                    id, rep, src, title, sum, content, cat, upa, img, vid, st, brk, feat, note
                ) {
                    showEditor = false
                    editingArticle = null
                }
            }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    allArticlesState: UiState<List<NewsArticle>>,
    reportersState: UiState<List<ReporterProfile>>,
    categories: List<NewsCategory>,
    upazilas: List<UpazilaSection>,
    isBusy: Boolean,
    onCreateArticle: () -> Unit,
    onOpenPendingQueue: () -> Unit,
    onSeedDefaultTaxonomies: () -> Unit,
    onSeedSampleArticles: () -> Unit
) {
    val articles = (allArticlesState as? UiState.Success)?.data.orEmpty()
    val reporters = (reportersState as? UiState.Success)?.data.orEmpty()
    val publishedCount = articles.count { it.status == "published" }
    val pendingCount = articles.count { it.status == "pending" }
    val breakingCount = articles.count { it.breaking && it.status == "published" }
    val totalViews = articles.sumOf { it.viewsCount }
    val approvedReporters = reporters.count { it.status == "approved" }
    val pendingReporters = reporters.count { it.status == "pending" }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "ড্যাশবোর্ড পরিসংখ্যান")
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("মোট সংবাদ", BengaliFormatter.toBengaliDigits(articles.size), EditorialNavy, Modifier.weight(1f))
                StatCard("প্রকাশিত", BengaliFormatter.toBengaliDigits(publishedCount), EmeraldApproved, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("অপেক্ষমাণ অনুমোদন", BengaliFormatter.toBengaliDigits(pendingCount), AmberPending, Modifier.weight(1f))
                StatCard("ব্রেকিং নিউজ", BengaliFormatter.toBengaliDigits(breakingCount), CrimsonRed, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("মোট পাঠক ভিউ", BengaliFormatter.toBengaliDigits(totalViews), EditorialNavy, Modifier.weight(1f))
                StatCard(
                    "রিপোর্টার",
                    "${BengaliFormatter.toBengaliDigits(approvedReporters)} অনুমোদিত / ${BengaliFormatter.toBengaliDigits(pendingReporters)} অপেক্ষমাণ",
                    CrimsonRed,
                    Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("সক্রিয় বিভাগ", BengaliFormatter.toBengaliDigits(categories.size), EditorialNavy, Modifier.weight(1f))
                StatCard("উপজেলা", BengaliFormatter.toBengaliDigits(upazilas.size), EditorialNavy, Modifier.weight(1f))
            }
        }

        item {
            SectionHeader(title = "দ্রুত অ্যাডমিন কার্যক্রম")
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onCreateArticle,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_quick_create_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("নতুন সংবাদ প্রকাশ করুন")
                }

                OutlinedButton(
                    onClick = onOpenPendingQueue,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("অপেক্ষমাণ সংবাদ ও ব্রেকিং পরিচালনা করুন (${BengaliFormatter.toBengaliDigits(pendingCount)})")
                }

                OutlinedButton(
                    onClick = onSeedDefaultTaxonomies,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_seed_taxonomies_button")
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("১৩টি বিভাগ ও ৭টি উপজেলা ডাটাবেসে সিঙ্ক করুন")
                }

                OutlinedButton(
                    onClick = onSeedSampleArticles,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_seed_sample_button")
                ) {
                    Text("লেআউট পরীক্ষার জন্য চিহ্নিত নমুনা সংবাদ (Sample) যোগ করুন")
                }
            }
        }

        item {
            Surface(
                color = NavyTint,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "নোট: রিয়েল-টাইম Firestore ও Google Sign-In সক্রিয় রয়েছে। আলাদা Firebase Storage বা ব্যাকগ্রাউন্ড FCM পুশ নোটিফিকেশন যুক্ত করতে চাইলে Firebase Console থেকে ঐ সেবাগুলো সক্রিয় করা যাবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = EditorialNavy,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = PaperSurface,
        border = BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = accent)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminArticlesTab(
    allArticlesState: UiState<List<NewsArticle>>,
    categoryName: (String) -> String,
    upazilaName: (String) -> String,
    onEdit: (NewsArticle) -> Unit,
    onSetStatus: (String, String, String?) -> Unit,
    onToggleBreaking: (String, Boolean) -> Unit,
    onToggleFeatured: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    var statusFilter by remember { mutableStateOf("all") }
    var rejectingArticle by remember { mutableStateOf<NewsArticle?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "all" to "সব",
                "pending" to "অপেক্ষমাণ",
                "published" to "প্রকাশিত",
                "unpublished" to "অপ্রকাশিত",
                "rejected" to "প্রত্যাখ্যাত"
            ).forEach { (key, label) ->
                FilterChip(
                    selected = statusFilter == key,
                    onClick = { statusFilter = key },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonRed,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }

        when (allArticlesState) {
            is UiState.Loading -> StateLoadingView()
            is UiState.Error -> StateErrorView(message = allArticlesState.message)
            is UiState.Success -> {
                val filtered = if (statusFilter == "all") {
                    allArticlesState.data
                } else {
                    allArticlesState.data.filter { it.status == statusFilter }
                }

                if (filtered.isEmpty()) {
                    StateEmptyView(
                        title = "এই তালিকায় কোনো সংবাদ নেই",
                        subtitle = "নতুন সংবাদ তৈরি করতে নিচের + বোতামে ট্যাপ করুন।"
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { art ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, BorderSlate),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val (bg, fg) = when (art.status) {
                                            "published" -> EmeraldTint to EmeraldApproved
                                            "pending" -> AmberTint to AmberPending
                                            "rejected" -> CrimsonTint to CrimsonRed
                                            else -> NavyTint to EditorialNavy
                                        }
                                        TagChip(BengaliFormatter.statusLabelBn(art.status), bg, fg)
                                        TagChip(upazilaName(art.upazilaId), NavyTint, EditorialNavy)
                                        if (art.breaking) TagChip("ব্রেকিং", CrimsonRed, PureWhite)
                                        if (art.featured) TagChip("ফিচার্ড", EditorialNavy, PureWhite)
                                        if (art.sample) TagChip("নমুনা", AmberTint, AmberPending)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = art.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${art.reporterName} • ${categoryName(art.categoryId)} • ${BengaliFormatter.toBengaliDigits(art.viewsCount)} ভিউ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (art.status != "published") {
                                            OutlinedButton(
                                                onClick = { onSetStatus(art.id, "published", null) }
                                            ) {
                                                Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldApproved)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("প্রকাশ")
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = { onSetStatus(art.id, "unpublished", null) }
                                            ) {
                                                Icon(Icons.Default.PublicOff, contentDescription = null, modifier = Modifier.size(16.dp), tint = InkSecondary)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("অপ্রকাশিত")
                                            }
                                        }

                                        if (art.status == "pending") {
                                            OutlinedButton(
                                                onClick = {
                                                    rejectingArticle = art
                                                    rejectReason = ""
                                                }
                                            ) {
                                                Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp), tint = CrimsonRed)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("প্রত্যাখ্যান")
                                            }
                                        }

                                        IconButton(onClick = { onToggleBreaking(art.id, !art.breaking) }) {
                                            Icon(
                                                imageVector = Icons.Default.Campaign,
                                                contentDescription = "ব্রেকিং নিউজ টগল",
                                                tint = if (art.breaking) CrimsonRed else InkMuted
                                            )
                                        }
                                        IconButton(onClick = { onToggleFeatured(art.id, !art.featured) }) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = "ফিচার্ড টগল",
                                                tint = if (art.featured) AmberPending else InkMuted
                                            )
                                        }
                                        IconButton(onClick = { onEdit(art) }) {
                                            Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = EditorialNavy)
                                        }
                                        IconButton(onClick = { onDelete(art.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = CrimsonRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (rejectingArticle != null) {
        AlertDialog(
            onDismissRequest = { rejectingArticle = null },
            title = { Text("সংবাদ প্রত্যাখ্যানের কারণ") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("রিপোর্টারের জন্য নোট") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val art = rejectingArticle!!
                        onSetStatus(art.id, "rejected", rejectReason.ifBlank { "সম্পাদনা প্রয়োজন" })
                        rejectingArticle = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) {
                    Text("প্রত্যাখ্যান করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectingArticle = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
private fun AdminReportersTab(
    reportersState: UiState<List<ReporterProfile>>,
    upazilaName: (String) -> String,
    onSetReporterStatus: (String, String) -> Unit
) {
    when (reportersState) {
        is UiState.Loading -> StateLoadingView()
        is UiState.Error -> StateErrorView(message = reportersState.message)
        is UiState.Success -> {
            val reporters = reportersState.data
            if (reporters.isEmpty()) {
                StateEmptyView(
                    title = "কোনো রিপোর্টার নিবন্ধিত নেই",
                    subtitle = "রিপোর্টার ট্যাব থেকে কেউ আবেদন করলে এখানে দেখা যাবে।"
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(reporters, key = { it.userId }) { rep ->
                        val (bg, fg) = when (rep.status) {
                            "approved" -> EmeraldTint to EmeraldApproved
                            "suspended" -> CrimsonTint to CrimsonRed
                            else -> AmberTint to AmberPending
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, BorderSlate),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(rep.name, style = MaterialTheme.typography.titleMedium, color = EditorialNavy)
                                    TagChip(BengaliFormatter.statusLabelBn(rep.status), bg, fg)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "উপজেলা: ${upazilaName(rep.upazilaId)} • মোবাইল: ${rep.phone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                                Text(
                                    text = rep.email,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted
                                )
                                if (rep.bio.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(rep.bio, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (rep.status != "approved") {
                                        Button(
                                            onClick = { onSetReporterStatus(rep.userId, "approved") },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldApproved)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("অনুমোদন দিন")
                                        }
                                    }
                                    if (rep.status != "suspended") {
                                        OutlinedButton(
                                            onClick = { onSetReporterStatus(rep.userId, "suspended") }
                                        ) {
                                            Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp), tint = CrimsonRed)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("স্থগিত করুন", color = CrimsonRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTaxonomyTab(
    categories: List<NewsCategory>,
    upazilas: List<UpazilaSection>,
    isBusy: Boolean,
    onSaveCategory: (String?, String, String, Long, Boolean) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveUpazila: (String?, String, String, String, Long, Boolean) -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }
    var newCategorySlug by remember { mutableStateOf("") }
    var editingUpazila by remember { mutableStateOf<UpazilaSection?>(null) }
    var upazilaDesc by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "নতুন বিভাগ যুক্ত করুন")
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("বাংলা নাম") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = newCategorySlug,
                    onValueChange = { newCategorySlug = it },
                    label = { Text("Slug (ইংরেজি)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    onSaveCategory(
                        null,
                        newCategoryName,
                        newCategorySlug,
                        (categories.size + 1).toLong(),
                        true
                    )
                    newCategoryName = ""
                    newCategorySlug = ""
                },
                enabled = !isBusy && newCategoryName.isNotBlank() && newCategorySlug.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
            ) {
                Text("বিভাগ সংরক্ষণ")
            }
        }

        item { SectionHeader(title = "সংবাদ বিভাগসমূহ") }
        items(categories, key = { it.slug }) { cat ->
            Surface(
                color = PaperSurface,
                border = BorderStroke(1.dp, BorderSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(cat.nameBn, style = MaterialTheme.typography.titleSmall, color = EditorialNavy)
                        Text(cat.slug, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = cat.active,
                            onCheckedChange = { checked ->
                                onSaveCategory(cat.id.ifBlank { cat.slug }, cat.nameBn, cat.slug, cat.orderIndex, checked)
                            }
                        )
                        IconButton(onClick = { onDeleteCategory(cat.id.ifBlank { cat.slug }) }) {
                            Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = CrimsonRed)
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = "৭টি উপজেলা পরিচালনা") }
        items(upazilas, key = { it.slug }) { up ->
            Surface(
                color = PaperSurface,
                border = BorderStroke(1.dp, BorderSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(up.nameBn, style = MaterialTheme.typography.titleSmall, color = EditorialNavy)
                        Text(up.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            editingUpazila = up
                            upazilaDesc = up.description
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "বিবরণ সম্পাদনা", tint = EditorialNavy)
                        }
                        Switch(
                            checked = up.active,
                            onCheckedChange = { checked ->
                                onSaveUpazila(up.id.ifBlank { up.slug }, up.nameBn, up.slug, up.description, up.orderIndex, checked)
                            }
                        )
                    }
                }
            }
        }
    }

    if (editingUpazila != null) {
        val up = editingUpazila!!
        AlertDialog(
            onDismissRequest = { editingUpazila = null },
            title = { Text("${up.nameBn} পরিচিতি সম্পাদনা") },
            text = {
                OutlinedTextField(
                    value = upazilaDesc,
                    onValueChange = { upazilaDesc = it },
                    label = { Text("উপজেলা বিবরণ") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveUpazila(up.id.ifBlank { up.slug }, up.nameBn, up.slug, upazilaDesc, up.orderIndex, up.active)
                        editingUpazila = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingUpazila = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}
