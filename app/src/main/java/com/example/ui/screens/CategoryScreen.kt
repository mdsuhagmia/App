package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BengaliFormatter
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.UiState
import com.example.ui.components.NewsArticleCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StateEmptyView
import com.example.ui.components.StateErrorView
import com.example.ui.components.StateLoadingView
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EditorialNavy
import com.example.ui.theme.NavyTint
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryScreen(
    categories: List<NewsCategory>,
    selectedCategoryId: String,
    articlesState: UiState<List<NewsArticle>>,
    bookmarkedIds: Set<String>,
    categoryName: (String) -> String,
    upazilaName: (String) -> String,
    onSelectCategory: (String) -> Unit,
    onArticleClick: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
    modifier: Modifier = Modifier
) {
    val articles = (articlesState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("category_screen"),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(title = "সকল সংবাদ বিভাগ")
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val count = if (cat.slug == "latest") articles.size else articles.count { it.categoryId == cat.slug }
                    val selected = selectedCategoryId == cat.slug
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat.slug) },
                        label = {
                            Text("${cat.nameBn} (${BengaliFormatter.toBengaliDigits(count)})")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonRed,
                            selectedLabelColor = PureWhite,
                            containerColor = NavyTint,
                            labelColor = EditorialNavy
                        ),
                        border = null,
                        modifier = Modifier.testTag("category_chip_${cat.slug}")
                    )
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
                val filtered = if (selectedCategoryId == "latest") {
                    articlesState.data
                } else {
                    articlesState.data.filter { it.categoryId == selectedCategoryId }
                }
                item {
                    SectionHeader(
                        title = "${categoryName(selectedCategoryId)} (${BengaliFormatter.toBengaliDigits(filtered.size)})"
                    )
                }
                if (filtered.isEmpty()) {
                    item {
                        StateEmptyView(
                            title = "এই বিভাগে কোনো সংবাদ নেই",
                            subtitle = "“${categoryName(selectedCategoryId)}” বিভাগে এখনো কোনো সংবাদ প্রকাশিত হয়নি।"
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
