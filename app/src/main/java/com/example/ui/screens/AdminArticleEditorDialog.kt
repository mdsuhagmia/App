package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.PortalConstants
import com.example.data.model.UpazilaSection
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EditorialNavy
import com.example.ui.theme.NavyTint
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PureWhite
import com.example.util.ArticleImage
import com.example.util.ImageUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminArticleEditorDialog(
    editingArticle: NewsArticle?,
    defaultReporterName: String,
    categories: List<NewsCategory>,
    upazilas: List<UpazilaSection>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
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
        reviewNote: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val selectableCategories = categories.filter { it.slug != "latest" }.ifEmpty { categories }

    var title by remember(editingArticle) { mutableStateOf(editingArticle?.title ?: "") }
    var summary by remember(editingArticle) { mutableStateOf(editingArticle?.summary ?: "") }
    var content by remember(editingArticle) { mutableStateOf(editingArticle?.content ?: "") }
    var reporterName by remember(editingArticle) {
        mutableStateOf(editingArticle?.reporterName ?: defaultReporterName.ifBlank { "বার্তা ডেস্ক" })
    }
    var source by remember(editingArticle) {
        mutableStateOf(editingArticle?.source ?: PortalConstants.DEFAULT_SOURCE)
    }
    var categoryId by remember(editingArticle) {
        mutableStateOf(editingArticle?.categoryId ?: selectableCategories.firstOrNull()?.slug ?: "jamalpur")
    }
    var upazilaId by remember(editingArticle) {
        mutableStateOf(editingArticle?.upazilaId ?: upazilas.firstOrNull()?.slug ?: "jamalpur_sadar")
    }
    var imageUrl by remember(editingArticle) { mutableStateOf(editingArticle?.imageUrl ?: "") }
    var videoUrl by remember(editingArticle) { mutableStateOf(editingArticle?.videoUrl ?: "") }
    var status by remember(editingArticle) { mutableStateOf(editingArticle?.status ?: "published") }
    var breaking by remember(editingArticle) { mutableStateOf(editingArticle?.breaking ?: false) }
    var featured by remember(editingArticle) { mutableStateOf(editingArticle?.featured ?: false) }
    var reviewNote by remember(editingArticle) { mutableStateOf(editingArticle?.reviewNote ?: "") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val encoded = ImageUtils.encodeUriToCompactDataUri(context, uri)
            if (encoded != null) imageUrl = encoded
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editingArticle == null) "নতুন সংবাদ তৈরি করুন" else "সংবাদ সম্পাদনা করুন",
                style = MaterialTheme.typography.titleLarge,
                color = EditorialNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("শিরোনাম (৫+ অক্ষর) *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_article_title_input")
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("সংক্ষিপ্ত সারমর্ম *") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_article_summary_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("পূর্ণ সংবাদ (১৫+ অক্ষর) *") },
                    minLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_article_content_input")
                )
                OutlinedTextField(
                    value = reporterName,
                    onValueChange = { reporterName = it },
                    label = { Text("প্রতিবেদকের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("সংবাদ সূত্র") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("বিভাগ", style = MaterialTheme.typography.labelLarge, color = EditorialNavy)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    selectableCategories.forEach { cat ->
                        FilterChip(
                            selected = categoryId == cat.slug,
                            onClick = { categoryId = cat.slug },
                            label = { Text(cat.nameBn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonRed,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }

                Text("উপজেলা", style = MaterialTheme.typography.labelLarge, color = EditorialNavy)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    upazilas.forEach { u ->
                        FilterChip(
                            selected = upazilaId == u.slug,
                            onClick = { upazilaId = u.slug },
                            label = { Text(u.nameBn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EditorialNavy,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }

                Text("অবস্থা", style = MaterialTheme.typography.labelLarge, color = EditorialNavy)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "published" to "প্রকাশিত",
                        "pending" to "অপেক্ষমাণ",
                        "unpublished" to "অপ্রকাশিত",
                        "rejected" to "প্রত্যাখ্যাত"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = status == key,
                            onClick = { status = key },
                            label = { Text(label) }
                        )
                    }
                }

                Surface(
                    color = PaperSurface,
                    border = BorderStroke(1.dp, BorderSlate),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ব্রেকিং নিউজ টিকারে দেখান", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = breaking, onCheckedChange = { breaking = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ফিচার্ড স্লাইডারে দেখান", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = featured, onCheckedChange = { featured = it })
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ছবি নির্বাচন")
                    }
                    if (imageUrl.isNotBlank()) {
                        ArticleImage(
                            imageUrl = imageUrl,
                            contentDescription = "নির্বাচিত ছবি",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                }

                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("ভিডিও URL (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = reviewNote,
                    onValueChange = { reviewNote = it },
                    label = { Text("সম্পাদকীয় নোট (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        editingArticle?.id,
                        reporterName,
                        source,
                        title,
                        summary,
                        content,
                        categoryId,
                        upazilaId,
                        imageUrl.ifBlank { null },
                        videoUrl.ifBlank { null },
                        status,
                        breaking,
                        featured,
                        reviewNote.ifBlank { null }
                    )
                },
                enabled = !isBusy && title.trim().length >= 5 && summary.trim().length >= 5 && content.trim().length >= 15,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                modifier = Modifier.testTag("admin_save_article_confirm")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
