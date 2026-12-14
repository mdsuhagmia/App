package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BengaliFormatter
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.UiState
import com.example.data.model.UpazilaSection
import com.example.ui.components.BreakingNewsTicker
import com.example.ui.components.FeaturedNewsSlider
import com.example.ui.components.NewsArticleCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StateEmptyView
import com.example.ui.components.StateErrorView
import com.example.ui.components.StateLoadingView
import com.example.ui.components.VideoNewsCard
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonTint
import com.example.ui.theme.EditorialNavy
import com.example.ui.theme.InkMuted
import com.example.ui.theme.NavyTint
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.PureWhite

@Composable
fun HomeScreen(
    articlesState: UiState<List<NewsArticle>>,
    categories: List<NewsCategory>,
    upazilas: List<UpazilaSection>,
    bookmarkedIds: Set<String>,
    searchQuery: String,
    isSearchOpen: Boolean,
    isAdmin: Boolean,
    categoryName: (String) -> String,
    upazilaName: (String) -> String,
    onSearchQueryChange: (String) -> Unit,
    onArticleClick: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
    onSelectUpazilaNavigate: (String) -> Unit,
    onSelectCategoryNavigate: (String) -> Unit,
    onOpenReporter: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedHomeCategory by remember { mutableStateOf("latest") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AnimatedVisibility(visible = isSearchOpen || searchQuery.isNotBlank()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("সংবাদ, উপজেলা বা বিভাগ খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EditorialNavy) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "অনুসন্ধান মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonRed,
                        unfocusedBorderColor = BorderSlate,
                        focusedContainerColor = PaperSurface,
                        unfocusedContainerColor = PaperSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("home_search_input")
                )
            }
        }

        when (articlesState) {
            is UiState.Loading -> {
                item {
                    StateLoadingView(message = "জামালপুর নিউজ ২৪-এর সর্বশেষ সংবাদ লোড হচ্ছে...")
                }
            }

            is UiState.Error -> {
                item {
                    StateErrorView(message = articlesState.message)
                }
            }

            is UiState.Success -> {
                val articles = articlesState.data
                if (articles.isEmpty()) {
                    item {
                        StateEmptyView(
                            title = "এখনো কোনো প্রকাশিত সংবাদ নেই",
                            subtitle = "বাস্তব সংবাদ প্রকাশিত হলে এখানে ব্রেকিং নিউজ, ফিচার্ড স্লাইডার ও উপজেলা ভিত্তিক খবর প্রদর্শিত হবে। রিপোর্টার হিসেবে সংবাদ পাঠান অথবা অ্যাডমিন প্যানেল থেকে প্রকাশ করুন।",
                            actionLabel = if (isAdmin) "অ্যাডমিন প্যানেল খুলুন" else "রিপোর্টার পোর্টালে যান",
                            onAction = if (isAdmin) onOpenAdmin else onOpenReporter
                        )
                    }
                } else if (searchQuery.isNotBlank()) {
                    val trimmed = searchQuery.trim()
                    val matched = articles.filter { art ->
                        art.title.contains(trimmed, ignoreCase = true) ||
                            art.summary.contains(trimmed, ignoreCase = true) ||
                            art.reporterName.contains(trimmed, ignoreCase = true) ||
                            upazilaName(art.upazilaId).contains(trimmed, ignoreCase = true) ||
                            categoryName(art.categoryId).contains(trimmed, ignoreCase = true)
                    }
                    item {
                        SectionHeader(
                            title = "অনুসন্ধানের ফলাফল (${BengaliFormatter.toBengaliDigits(matched.size)})"
                        )
                    }
                    if (matched.isEmpty()) {
                        item {
                            StateEmptyView(
                                title = "কোনো সংবাদ পাওয়া যায়নি",
                                subtitle = "“$trimmed” সম্পর্কিত কোনো প্রকাশিত সংবাদ খুঁজে পাওয়া যায়নি। অন্য শব্দ দিয়ে চেষ্টা করুন।"
                            )
                        }
                    } else {
                        items(matched, key = { it.id }) { article ->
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
                } else {
                    val breakingNews = articles.filter { it.breaking }
                    val featuredNews = articles.filter { it.featured }.ifEmpty { articles.take(3) }
                    val videoNews = articles.filter { !it.videoUrl.isNullOrBlank() }
                    val popularNews = articles.sortedByDescending { it.viewsCount }.take(5)
                    val districtNews = articles.filter { it.categoryId == "jamalpur" }.ifEmpty { articles.take(4) }

                    // 1. Breaking News Ticker
                    if (breakingNews.isNotEmpty()) {
                        item {
                            BreakingNewsTicker(
                                breakingArticles = breakingNews,
                                onArticleClick = onArticleClick,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // 2. Featured News Slider
                    item {
                        SectionHeader(title = "ফিচার্ড সংবাদ")
                        Spacer(modifier = Modifier.height(10.dp))
                        FeaturedNewsSlider(
                            featuredArticles = featuredNews,
                            categoryName = categoryName,
                            upazilaName = upazilaName,
                            onArticleClick = onArticleClick
                        )
                    }

                    // 3. Upazila-wise quick navigation strip
                    item {
                        SectionHeader(
                            title = "উপজেলা ভিত্তিক সংবাদ",
                            actionText = "সব দেখুন",
                            onActionClick = { onSelectUpazilaNavigate(upazilas.firstOrNull()?.slug ?: "jamalpur_sadar") }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(upazilas, key = { it.slug }) { upazila ->
                                val count = articles.count { it.upazilaId == upazila.slug }
                                Surface(
                                    color = PaperSurface,
                                    border = BorderStroke(1.dp, BorderSlate),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .clickable { onSelectUpazilaNavigate(upazila.slug) }
                                        .testTag("home_upazila_chip_${upazila.slug}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = CrimsonRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text(
                                                text = upazila.nameBn,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = EditorialNavy
                                            )
                                            Text(
                                                text = "${BengaliFormatter.toBengaliDigits(count)}টি সংবাদ",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Category-wise news chips + filtered preview
                    item {
                        SectionHeader(
                            title = "বিভাগীয় সংবাদ",
                            actionText = "সব বিভাগ",
                            onActionClick = { onSelectCategoryNavigate(selectedHomeCategory) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(categories, key = { it.slug }) { cat ->
                                val isSelected = selectedHomeCategory == cat.slug
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedHomeCategory = cat.slug },
                                    label = { Text(cat.nameBn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CrimsonRed,
                                        selectedLabelColor = PureWhite,
                                        containerColor = NavyTint,
                                        labelColor = EditorialNavy
                                    ),
                                    border = null,
                                    modifier = Modifier.testTag("home_cat_chip_${cat.slug}")
                                )
                            }
                        }
                    }

                    val categoryFiltered = if (selectedHomeCategory == "latest") {
                        articles.take(6)
                    } else {
                        articles.filter { it.categoryId == selectedHomeCategory }.take(6)
                    }

                    if (categoryFiltered.isEmpty()) {
                        item {
                            StateEmptyView(
                                title = "এই বিভাগে এখনো সংবাদ নেই",
                                subtitle = "“${categoryName(selectedHomeCategory)}” বিভাগে এখনো কোনো সংবাদ প্রকাশিত হয়নি।"
                            )
                        }
                    } else {
                        items(categoryFiltered, key = { "cat_${it.id}" }) { article ->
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

                    // 5. Featured Video News
                    if (videoNews.isNotEmpty()) {
                        item {
                            SectionHeader(title = "ফিচার্ড ভিডিও সংবাদ")
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(videoNews, key = { "vid_${it.id}" }) { article ->
                                    VideoNewsCard(
                                        article = article,
                                        upazilaLabel = upazilaName(article.upazilaId),
                                        onClick = { onArticleClick(article) }
                                    )
                                }
                            }
                        }
                    }

                    // 6. Popular News
                    item {
                        SectionHeader(title = "জনপ্রিয় সংবাদ")
                    }
                    items(popularNews, key = { "pop_${it.id}" }) { article ->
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

                    // 7. District News
                    item {
                        SectionHeader(
                            title = "জামালপুর জেলা সংবাদ",
                            actionText = "আরও",
                            onActionClick = { onSelectCategoryNavigate("jamalpur") }
                        )
                    }
                    items(districtNews, key = { "dist_${it.id}" }) { article ->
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
