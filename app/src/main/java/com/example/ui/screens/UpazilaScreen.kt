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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BengaliFormatter
import com.example.data.model.NewsArticle
import com.example.data.model.UiState
import com.example.data.model.UpazilaSection
import com.example.ui.components.NewsArticleCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StateEmptyView
import com.example.ui.components.StateErrorView
import com.example.ui.components.StateLoadingView
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EditorialNavy
import com.example.ui.theme.NavyTint
import com.example.ui.theme.PureWhite

@Composable
fun UpazilaScreen(
    upazilas: List<UpazilaSection>,
    selectedUpazilaId: String,
    articlesState: UiState<List<NewsArticle>>,
    bookmarkedIds: Set<String>,
    categoryName: (String) -> String,
    upazilaName: (String) -> String,
    onSelectUpazila: (String) -> Unit,
    onArticleClick: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeUpazila = upazilas.firstOrNull { it.slug == selectedUpazilaId } ?: upazilas.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("upazila_screen"),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(title = "জামালপুর জেলার ৭টি উপজেলা")
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(upazilas, key = { it.slug }) { upazila ->
                    val selected = upazila.slug == (activeUpazila?.slug ?: selectedUpazilaId)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectUpazila(upazila.slug) },
                        label = { Text(upazila.nameBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonRed,
                            selectedLabelColor = PureWhite,
                            containerColor = NavyTint,
                            labelColor = EditorialNavy
                        ),
                        border = null,
                        modifier = Modifier.testTag("upazila_tab_${upazila.slug}")
                    )
                }
            }
        }

        if (activeUpazila != null) {
            item {
                Surface(
                    color = EditorialNavy,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, EditorialNavy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationCity,
                                contentDescription = null,
                                tint = Color(0xFFFCA5A5)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${activeUpazila.nameBn} উপজেলা সংবাদ",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                        }
                        if (activeUpazila.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = activeUpazila.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }
        }

        when (articlesState) {
            is UiState.Loading -> {
                item { StateLoadingView() }
            }

            is UiState.Error -> {
                item { StateErrorView(message = articlesState.message) }
            }

            is UiState.Success -> {
                val filtered = articlesState.data.filter {
                    it.upazilaId == (activeUpazila?.slug ?: selectedUpazilaId)
                }
                item {
                    SectionHeader(
                        title = "${activeUpazila?.nameBn ?: "উপজেলা"} (${BengaliFormatter.toBengaliDigits(filtered.size)}টি সংবাদ)"
                    )
                }
                if (filtered.isEmpty()) {
                    item {
                        StateEmptyView(
                            title = "${activeUpazila?.nameBn ?: "এই উপজেলায়"} এখনো সংবাদ নেই",
                            subtitle = "এই উপজেলার সর্বশেষ প্রতিবেদন প্রকাশিত হলে এখানে স্বয়ংক্রিয়ভাবে যুক্ত হবে।"
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { article ->
                        NewsArticleCard(
                            article = article,
                            categoryLabel = categoryName(article.categoryId),
                            upazilaLabel = upazilaName(article.upazilaId),
                            isBookmarked = bookmarkedIds.contains(article.id),
                            onBookmarkClick = { onToggleBookmark(article) },
                            onClick = { onArticleClick(article) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}
