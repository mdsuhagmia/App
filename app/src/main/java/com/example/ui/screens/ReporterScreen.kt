package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.util.ArticleImage
import com.example.util.ImageUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReporterScreen(
    userDisplayName: String,
    userEmail: String,
    reporterProfileState: UiState<ReporterProfile?>,
    myArticlesState: UiState<List<NewsArticle>>,
    categories: List<NewsCategory>,
    upazilas: List<UpazilaSection>,
    isBusy: Boolean,
    categoryName: (String) -> String,
    upazilaName: (String) -> String,
    onRegisterReporter: (name: String, phone: String, upazilaId: String, bio: String, photoUrl: String?) -> Unit,
    onSubmitArticle: (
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
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteArticle: (String) -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingArticle by remember { mutableStateOf<NewsArticle?>(null) }

    val profile = (reporterProfileState as? UiState.Success)?.data
    val isApproved = profile?.status == "approved"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("reporter_screen")
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = PaperSurface,
            contentColor = CrimsonRed
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("সংবাদ পাঠান") },
                modifier = Modifier.testTag("reporter_tab_submit")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("আমার সংবাদ") },
                modifier = Modifier.testTag("reporter_tab_submissions")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("প্রোফাইল") },
                modifier = Modifier.testTag("reporter_tab_profile")
            )
        }

        when (reporterProfileState) {
            is UiState.Loading -> StateLoadingView(message = "রিপোর্টার তথ্য যাচাই হচ্ছে...")
            is UiState.Error -> StateErrorView(message = reporterProfileState.message)
            is UiState.Success -> {
                when (selectedTab) {
                    0 -> {
                        if (!isApproved) {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                item {
                                    ReporterStatusCard(profile = profile)
                                }
                                if (profile == null) {
                                    item {
                                        ReporterRegistrationForm(
                                            initialName = userDisplayName,
                                            userEmail = userEmail,
                                            existingProfile = null,
                                            upazilas = upazilas,
                                            isBusy = isBusy,
                                            onSubmit = onRegisterReporter
                                        )
                                    }
                                }
                            }
                        } else {
                            ReporterArticleForm(
                                reporterProfile = profile!!,
                                editingArticle = editingArticle,
                                categories = categories.filter { it.slug != "latest" },
                                upazilas = upazilas,
                                isBusy = isBusy,
                                onCancelEdit = { editingArticle = null },
                                onSubmit = { title, summary, content, catId, upazilaId, source, imageUrl, videoUrl ->
                                    onSubmitArticle(
                                        editingArticle?.id,
                                        profile.name,
                                        source,
                                        title,
                                        summary,
                                        content,
                                        catId,
                                        upazilaId,
                                        imageUrl,
                                        videoUrl
                                    ) {
                                        editingArticle = null
                                        selectedTab = 1
                                    }
                                },
                                context = context
                            )
                        }
                    }

                    1 -> {
                        ReporterSubmissionsList(
                            myArticlesState = myArticlesState,
                            categoryName = categoryName,
                            upazilaName = upazilaName,
                            onEdit = { art ->
                                editingArticle = art
                                selectedTab = 0
                            },
                            onDelete = onDeleteArticle,
                            onOpen = onOpenArticle
                        )
                    }

                    2 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item { ReporterStatusCard(profile = profile) }
                            item {
                                ReporterRegistrationForm(
                                    initialName = profile?.name ?: userDisplayName,
                                    userEmail = userEmail,
                                    existingProfile = profile,
                                    upazilas = upazilas,
                                    isBusy = isBusy,
                                    onSubmit = onRegisterReporter
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReporterStatusCard(profile: ReporterProfile?) {
    val (bg, tint, icon, title, subtitle) = when (profile?.status) {
        "approved" -> listOf(
            EmeraldTint,
            EmeraldApproved,
            Icons.Default.CheckCircle,
            "অনুমোদিত রিপোর্টার",
            "আপনি এখন সরাসরি সংবাদ ও ছবি জমা দিতে পারবেন। অ্যাডমিন যাচাই করে প্রকাশ করবেন।"
        )
        "suspended" -> listOf(
            CrimsonTint,
            CrimsonRed,
            Icons.Default.Warning,
            "রিপোর্টার অ্যাকাউন্ট স্থগিত",
            "আপনার অ্যাকাউন্ট সাময়িকভাবে স্থগিত করা হয়েছে। অনুগ্রহ করে অ্যাডমিনের সাথে যোগাযোগ করুন।"
        )
        "pending" -> listOf(
            AmberTint,
            AmberPending,
            Icons.Default.HourglassTop,
            "অনুমোদনের অপেক্ষায়",
            "আপনার রিপোর্টার আবেদন জমা হয়েছে। অ্যাডমিন অনুমোদন করলে সংবাদ পাঠাতে পারবেন।"
        )
        else -> listOf(
            NavyTint,
            EditorialNavy,
            Icons.Default.PostAdd,
            "রিপোর্টার হিসেবে নিবন্ধন করুন",
            "জামালপুর নিউজ ২৪-এ স্থানীয় সংবাদদাতা হিসেবে যুক্ত হতে নিচের ফর্মটি পূরণ করুন।"
        )
    }

    Surface(
        color = bg as androidx.compose.ui.graphics.Color,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, (tint as androidx.compose.ui.graphics.Color).copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon as androidx.compose.ui.graphics.vector.ImageVector,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(30.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title as String,
                    style = MaterialTheme.typography.titleMedium,
                    color = tint
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle as String,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReporterRegistrationForm(
    initialName: String,
    userEmail: String,
    existingProfile: ReporterProfile?,
    upazilas: List<UpazilaSection>,
    isBusy: Boolean,
    onSubmit: (String, String, String, String, String?) -> Unit
) {
    val context = LocalContext.current
    var name by remember(existingProfile) { mutableStateOf(existingProfile?.name ?: initialName) }
    var phone by remember(existingProfile) { mutableStateOf(existingProfile?.phone ?: "") }
    var bio by remember(existingProfile) { mutableStateOf(existingProfile?.bio ?: "") }
    var selectedUpazila by remember(existingProfile) {
        mutableStateOf(existingProfile?.upazilaId ?: upazilas.firstOrNull()?.slug ?: "jamalpur_sadar")
    }
    var photoData by remember(existingProfile) { mutableStateOf(existingProfile?.photoUrl) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoData = ImageUtils.encodeUriToCompactDataUri(context, uri)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingProfile == null) "রিপোর্টার নিবন্ধন ফর্ম" else "রিপোর্টার প্রোফাইল হালনাগাদ",
                style = MaterialTheme.typography.titleLarge,
                color = EditorialNavy
            )
            Text(
                text = "ইমেইল: $userEmail",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("পূর্ণ নাম *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reporter_name_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("মোবাইল নম্বর *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reporter_phone_input")
            )

            Text(
                text = "দায়িত্বপ্রাপ্ত উপজেলা নির্বাচন করুন",
                style = MaterialTheme.typography.labelLarge,
                color = EditorialNavy
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                upazilas.forEach { u ->
                    FilterChip(
                        selected = selectedUpazila == u.slug,
                        onClick = { selectedUpazila = u.slug },
                        label = { Text(u.nameBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonRed,
                            selectedLabelColor = PureWhite,
                            containerColor = NavyTint,
                            labelColor = EditorialNavy
                        ),
                        border = null
                    )
                }
            }

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("সাংবাদিকতা পরিচিতি (সংক্ষিপ্ত)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("প্রোফাইল ছবি বাছুন")
                }
                if (!photoData.isNullOrBlank()) {
                    ArticleImage(
                        imageUrl = photoData,
                        contentDescription = "রিপোর্টারের ছবি",
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }

            Button(
                onClick = { onSubmit(name, phone, selectedUpazila, bio, photoData) },
                enabled = !isBusy && name.trim().length >= 2 && phone.trim().length >= 6,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reporter_register_submit")
            ) {
                Text(if (existingProfile == null) "আবেদন জমা দিন" else "প্রোফাইল সংরক্ষণ করুন")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReporterArticleForm(
    reporterProfile: ReporterProfile,
    editingArticle: NewsArticle?,
    categories: List<NewsCategory>,
    upazilas: List<UpazilaSection>,
    isBusy: Boolean,
    onCancelEdit: () -> Unit,
    onSubmit: (
        title: String,
        summary: String,
        content: String,
        categoryId: String,
        upazilaId: String,
        source: String,
        imageUrl: String?,
        videoUrl: String?
    ) -> Unit,
    context: android.content.Context
) {
    var title by remember(editingArticle) { mutableStateOf(editingArticle?.title ?: "") }
    var summary by remember(editingArticle) { mutableStateOf(editingArticle?.summary ?: "") }
    var content by remember(editingArticle) { mutableStateOf(editingArticle?.content ?: "") }
    var source by remember(editingArticle) {
        mutableStateOf(editingArticle?.source ?: PortalConstants.DEFAULT_SOURCE)
    }
    var categoryId by remember(editingArticle) {
        mutableStateOf(editingArticle?.categoryId ?: categories.firstOrNull()?.slug ?: "jamalpur")
    }
    var upazilaId by remember(editingArticle) {
        mutableStateOf(editingArticle?.upazilaId ?: reporterProfile.upazilaId)
    }
    var imageUrl by remember(editingArticle) { mutableStateOf(editingArticle?.imageUrl ?: "") }
    var videoUrl by remember(editingArticle) { mutableStateOf(editingArticle?.videoUrl ?: "") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val encoded = ImageUtils.encodeUriToCompactDataUri(context, uri)
            if (encoded != null) imageUrl = encoded
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (editingArticle == null) "নতুন সংবাদ জমা দিন" else "সংবাদ সম্পাদনা ও পুনরায় জমা",
                actionText = if (editingArticle != null) "বাতিল" else null,
                onActionClick = if (editingArticle != null) onCancelEdit else null
            )
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("সংবাদের শিরোনাম (কমপক্ষে ৫ অক্ষর) *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reporter_article_title")
            )
        }

        item {
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("সংক্ষিপ্ত সারমর্ম *") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reporter_article_summary")
            )
        }

        item {
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("বিস্তারিত প্রতিবেদন (কমপক্ষে ১৫ অক্ষর) *") },
                minLines = 5,
                maxLines = 12,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reporter_article_content")
            )
        }

        item {
            Text("বিভাগ নির্বাচন করুন", style = MaterialTheme.typography.labelLarge, color = EditorialNavy)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = categoryId == cat.slug,
                        onClick = { categoryId = cat.slug },
                        label = { Text(cat.nameBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonRed,
                            selectedLabelColor = PureWhite,
                            containerColor = NavyTint,
                            labelColor = EditorialNavy
                        ),
                        border = null
                    )
                }
            }
        }

        item {
            Text("উপজেলা নির্বাচন করুন", style = MaterialTheme.typography.labelLarge, color = EditorialNavy)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                upazilas.forEach { u ->
                    FilterChip(
                        selected = upazilaId == u.slug,
                        onClick = { upazilaId = u.slug },
                        label = { Text(u.nameBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EditorialNavy,
                            selectedLabelColor = PureWhite,
                            containerColor = PaperSurface,
                            labelColor = EditorialNavy
                        )
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = source,
                onValueChange = { source = it },
                label = { Text("সংবাদ সূত্র") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.testTag("reporter_pick_photo_button")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("সংবাদের ছবি আপলোড")
                }
                if (imageUrl.isNotBlank()) {
                    ArticleImage(
                        imageUrl = imageUrl,
                        contentDescription = "নির্বাচিত ছবি",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = videoUrl,
                onValueChange = { videoUrl = it },
                label = { Text("ভিডিও লিংক (ঐচ্ছিক, যেমন YouTube URL)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    onSubmit(
                        title,
                        summary,
                        content,
                        categoryId,
                        upazilaId,
                        source,
                        imageUrl.ifBlank { null },
                        videoUrl.ifBlank { null }
                    )
                },
                enabled = !isBusy && title.trim().length >= 5 && summary.trim().length >= 5 && content.trim().length >= 15,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("reporter_submit_article_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("অনুমোদনের জন্য পাঠান")
            }
        }
    }
}

@Composable
private fun ReporterSubmissionsList(
    myArticlesState: UiState<List<NewsArticle>>,
    categoryName: (String) -> String,
    upazilaName: (String) -> String,
    onEdit: (NewsArticle) -> Unit,
    onDelete: (String) -> Unit,
    onOpen: (NewsArticle) -> Unit
) {
    when (myArticlesState) {
        is UiState.Loading -> StateLoadingView(message = "আপনার প্রেরিত সংবাদ লোড হচ্ছে...")
        is UiState.Error -> StateErrorView(message = myArticlesState.message)
        is UiState.Success -> {
            val articles = myArticlesState.data
            if (articles.isEmpty()) {
                StateEmptyView(
                    title = "এখনো কোনো সংবাদ পাঠানো হয়নি",
                    subtitle = "আপনার পাঠানো সংবাদগুলোর অনুমোদন অবস্থা এখানে দেখতে পাবেন।"
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(articles, key = { it.id }) { art ->
                        val (statusBg, statusFg) = when (art.status) {
                            "published" -> EmeraldTint to EmeraldApproved
                            "rejected" -> CrimsonTint to CrimsonRed
                            "pending" -> AmberTint to AmberPending
                            else -> NavyTint to EditorialNavy
                        }
                        Card(
                            onClick = { onOpen(art) },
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
                                    TagChip(
                                        text = BengaliFormatter.statusLabelBn(art.status),
                                        background = statusBg,
                                        contentColor = statusFg
                                    )
                                    Text(
                                        text = "${categoryName(art.categoryId)} • ${upazilaName(art.upazilaId)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = art.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                                if (!art.reviewNote.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "সম্পাদকীয় নোট: ${art.reviewNote}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrimsonRed
                                    )
                                }
                                if (art.status != "published") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                        if (art.status == "pending" || art.status == "rejected") {
                                            IconButton(onClick = { onEdit(art) }) {
                                                Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = EditorialNavy)
                                            }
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
}
