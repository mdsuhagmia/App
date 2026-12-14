package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Source
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BengaliFormatter
import com.example.data.model.NewsArticle
import com.example.ui.components.NewsArticleCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StateEmptyView
import com.example.ui.components.TagChip
import com.example.ui.theme.AmberPending
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonTint
import com.example.ui.theme.EditorialNavy
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NavyTint
import com.example.ui.theme.NotoSerifBengaliFamily
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PureWhite
import com.example.util.ArticleImage

@Composable
fun ArticleDetailScreen(
    article: NewsArticle?,
    relatedArticles: List<NewsArticle>,
    isBookmarked: Boolean,
    bookmarkedIds: Set<String>,
    categoryName: (String) -> String,
    upazilaName: (String) -> String,
    onBack: () -> Unit,
    onRecordView: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
    onArticleClick: (NewsArticle) -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(article?.id) {
        if (article != null && article.status == "published") {
            onRecordView(article)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .navigationBarsPadding()
            .testTag("article_detail_screen")
    ) {
        Surface(
            color = EditorialNavy,
            contentColor = PureWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = PureWhite
                        )
                    }
                    Text(
                        text = "বিস্তারিত সংবাদ",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                }

                if (article != null) {
                    Row {
                        IconButton(
                            onClick = { onToggleBookmark(article) },
                            modifier = Modifier.testTag("detail_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isBookmarked) "সংরক্ষণ সরান" else "সংরক্ষণ করুন",
                                tint = PureWhite
                            )
                        }
                        IconButton(
                            onClick = {
                                val shareText = "${article.title}\n\n${article.summary}\n\nসূত্র: ${article.source} (জামালপুর নিউজ ২৪)"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, article.title)
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(intent, "সংবাদ শেয়ার করুন"))
                            },
                            modifier = Modifier.testTag("detail_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "শেয়ার করুন",
                                tint = PureWhite
                            )
                        }
                    }
                }
            }
        }

        if (article == null) {
            StateEmptyView(
                title = "সংবাদটি খুঁজে পাওয়া যায়নি",
                subtitle = "সম্ভবত সংবাদটি মুছে ফেলা হয়েছে বা এখনো প্রকাশিত হয়নি।",
                actionLabel = "প্রচ্ছদে ফিরে যান",
                onAction = onBack
            )
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (article.sample) {
                item {
                    Surface(
                        color = AmberTint,
                        border = BorderStroke(1.dp, AmberPending),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "সতর্কতা: এটি অ্যাডমিন কর্তৃক চিহ্নিত একটি নমুনা কনটেন্ট (Sample Content), প্রকৃত সংবাদ নয়।",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberPending,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TagChip(
                            text = categoryName(article.categoryId),
                            background = CrimsonTint,
                            contentColor = CrimsonRed
                        )
                        TagChip(
                            text = upazilaName(article.upazilaId),
                            background = NavyTint,
                            contentColor = EditorialNavy
                        )
                        if (article.breaking) {
                            TagChip(text = "ব্রেকিং", background = CrimsonRed, contentColor = PureWhite)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = PaperSurface,
                        border = BorderStroke(1.dp, BorderSlate),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "প্রতিবেদক: ${article.reporterName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EditorialNavy
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Source, contentDescription = null, tint = EditorialNavy, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "সূত্র: ${article.source}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = InkMuted, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = BengaliFormatter.formatDateTime(article.publishedAt ?: article.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, tint = InkMuted, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${BengaliFormatter.toBengaliDigits(article.viewsCount)} বার পঠিত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                ArticleImage(
                    imageUrl = article.imageUrl,
                    contentDescription = article.title,
                    fallbackDrawableRes = R.drawable.img_jamalpur_hero_1797273749897,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }

            if (!article.videoUrl.isNullOrBlank()) {
                item {
                    Button(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.videoUrl))
                                context.startActivity(intent)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("detail_watch_video_button")
                    ) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ভিডিও প্রতিবেদন দেখুন")
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Surface(
                        color = NavyTint,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = article.summary,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = EditorialNavy,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = article.content,
                        style = TextStyle(
                            fontFamily = NotoSerifBengaliFamily,
                            fontSize = 17.sp,
                            lineHeight = 29.sp,
                            color = InkPrimary
                        )
                    )
                }
            }

            if (relatedArticles.isNotEmpty()) {
                item {
                    HorizontalDivider(
                        color = BorderSlate,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    SectionHeader(title = "সম্পর্কিত সংবাদ")
                }

                items(relatedArticles, key = { "rel_${it.id}" }) { rel ->
                    NewsArticleCard(
                        article = rel,
                        categoryLabel = categoryName(rel.categoryId),
                        upazilaLabel = upazilaName(rel.upazilaId),
                        isBookmarked = bookmarkedIds.contains(rel.id),
                        onBookmarkClick = { onToggleBookmark(rel) },
                        onClick = { onArticleClick(rel) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}
