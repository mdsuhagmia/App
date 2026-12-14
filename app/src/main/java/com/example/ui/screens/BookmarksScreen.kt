package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BengaliFormatter
import com.example.data.model.Bookmark
import com.example.data.model.NewsArticle
import com.example.data.model.UiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StateEmptyView
import com.example.ui.components.StateErrorView
import com.example.ui.components.StateLoadingView
import com.example.ui.components.TagChip
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonTint
import com.example.ui.theme.EditorialNavy
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.NavyTint
import com.example.ui.theme.PureWhite
import com.example.util.ArticleImage

@Composable
fun BookmarksScreen(
    bookmarksState: UiState<List<Bookmark>>,
    categoryName: (String) -> String,
    upazilaName: (String) -> String,
    onOpenArticle: (String) -> Unit,
    onRemoveBookmark: (Bookmark) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("bookmarks_screen"),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "সংরক্ষিত সংবাদ")
        }

        when (bookmarksState) {
            is UiState.Loading -> {
                item { StateLoadingView(message = "সংরক্ষিত সংবাদ লোড হচ্ছে...") }
            }

            is UiState.Error -> {
                item { StateErrorView(message = bookmarksState.message) }
            }

            is UiState.Success -> {
                val bookmarks = bookmarksState.data
                if (bookmarks.isEmpty()) {
                    item {
                        StateEmptyView(
                            title = "কোনো সংবাদ সংরক্ষিত নেই",
                            subtitle = "পড়ার সময় বুকমার্ক আইকনে ট্যাপ করলে সংবাদগুলো এখানে সংরক্ষিত থাকবে।"
                        )
                    }
                } else {
                    items(bookmarks, key = { it.articleId }) { bookmark ->
                        Card(
                            onClick = { onOpenArticle(bookmark.articleId) },
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, BorderSlate),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("bookmark_item_${bookmark.articleId}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ArticleImage(
                                    imageUrl = bookmark.imageUrl,
                                    contentDescription = bookmark.title,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TagChip(
                                            text = categoryName(bookmark.categoryId),
                                            background = CrimsonTint,
                                            contentColor = CrimsonRed
                                        )
                                        TagChip(
                                            text = upazilaName(bookmark.upazilaId),
                                            background = NavyTint,
                                            contentColor = EditorialNavy
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = bookmark.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = bookmark.publishedLabel
                                            ?: BengaliFormatter.formatShortDate(bookmark.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }

                                IconButton(
                                    onClick = { onRemoveBookmark(bookmark) },
                                    modifier = Modifier.testTag("remove_bookmark_${bookmark.articleId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.BookmarkRemove,
                                        contentDescription = "সংরক্ষণ সরান",
                                        tint = CrimsonRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
