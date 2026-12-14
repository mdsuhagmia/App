package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.NewsRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOut
import com.example.data.model.NewsArticle
import com.example.data.model.UiState
import com.example.ui.components.NewsMastheadTopBar
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.CategoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReporterScreen
import com.example.ui.screens.UpazilaScreen
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonTint
import com.example.ui.theme.EditorialNavy
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JamalpurNewsTheme
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.NewsPortalViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object PortalRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_UPAZILA = "upazila"
    const val ROUTE_CATEGORY = "category"
    const val ROUTE_BOOKMARKS = "bookmarks"
    const val ROUTE_REPORTER = "reporter"
    const val ROUTE_ADMIN = "admin"
    const val ROUTE_DETAIL = "detail/{articleId}"

    fun detailRoute(articleId: String): String = "detail/${Uri.encode(articleId)}"
}

private data class PortalNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JamalpurNewsTheme {
                JamalpurNewsAppRoot()
            }
        }
    }
}

@Composable
fun JamalpurNewsAppRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { })
    } else {
        key(user.uid) {
            AuthenticatedPortalShell(user = user)
        }
    }
}

@Composable
private fun AuthenticatedPortalShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: NewsPortalViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                NewsPortalViewModel(
                    repository = NewsRepository(db = db, auth = Firebase.auth),
                    currentUserId = user.uid,
                    currentUserEmail = user.email ?: "",
                    currentUserName = user.displayName ?: "পাঠক",
                    currentUserPhotoUrl = user.photoUrl?.toString(),
                    isEmailVerified = user.isEmailVerified
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: PortalRoutes.ROUTE_HOME

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val publishedState by viewModel.publishedArticlesState.collectAsStateWithLifecycle()
    val categories by viewModel.categoriesState.collectAsStateWithLifecycle()
    val upazilas by viewModel.upazilasState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedArticleIds.collectAsStateWithLifecycle()
    val myReporterProfileState by viewModel.myReporterProfileState.collectAsStateWithLifecycle()
    val mySubmittedArticlesState by viewModel.mySubmittedArticlesState.collectAsStateWithLifecycle()
    val adminAllArticlesState by viewModel.adminAllArticlesState.collectAsStateWithLifecycle()
    val adminReportersState by viewModel.adminReportersState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedUpazilaId by viewModel.selectedUpazilaId.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var isSearchOpen by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val mobileTabs = remember {
        listOf(
            PortalNavItem(PortalRoutes.ROUTE_HOME, "প্রচ্ছদ", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            PortalNavItem(PortalRoutes.ROUTE_UPAZILA, "উপজেলা", Icons.Filled.LocationCity, Icons.Outlined.LocationCity, "nav_upazila"),
            PortalNavItem(PortalRoutes.ROUTE_CATEGORY, "বিভাগ", Icons.Filled.Category, Icons.Outlined.Category, "nav_category"),
            PortalNavItem(PortalRoutes.ROUTE_BOOKMARKS, "সংরক্ষিত", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_bookmarks"),
            PortalNavItem(PortalRoutes.ROUTE_REPORTER, "রিপোর্টার", Icons.Filled.EditNote, Icons.Outlined.EditNote, "nav_reporter")
        )
    }

    val railTabs = remember(mobileTabs) {
        mobileTabs + PortalNavItem(
            PortalRoutes.ROUTE_ADMIN,
            "অ্যাডমিন",
            Icons.Filled.Shield,
            Icons.Outlined.Shield,
            "nav_admin"
        )
    }

    val isDetailRoute = currentRoute.startsWith("detail/")

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = PureWhite,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (!isDetailRoute) {
                    NewsMastheadTopBar(
                        userDisplayName = viewModel.currentUserName,
                        userEmail = viewModel.currentUserEmail,
                        isAdmin = isAdmin,
                        isSearchOpen = isSearchOpen,
                        onToggleSearch = {
                            isSearchOpen = !isSearchOpen
                            if (!isSearchOpen) viewModel.setSearchQuery("")
                            if (currentRoute != PortalRoutes.ROUTE_HOME) {
                                navigateTopLevel(PortalRoutes.ROUTE_HOME)
                            }
                        },
                        onOpenAdmin = { navigateTopLevel(PortalRoutes.ROUTE_ADMIN) },
                        onSignOut = {
                            signOut(credentialManager = credentialManager, scope = scope)
                        }
                    )
                }
            },
            bottomBar = {
                if (!useRail && !isDetailRoute) {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        mobileTabs.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrimsonRed,
                                    selectedTextColor = CrimsonRed,
                                    indicatorColor = CrimsonTint,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isDetailRoute) {
                    NavigationRail(
                        containerColor = PureWhite,
                        contentColor = EditorialNavy
                    ) {
                        railTabs.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CrimsonRed,
                                    selectedTextColor = CrimsonRed,
                                    indicatorColor = CrimsonTint,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = PortalRoutes.ROUTE_HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(PortalRoutes.ROUTE_HOME) {
                            HomeScreen(
                                articlesState = publishedState,
                                categories = categories,
                                upazilas = upazilas,
                                bookmarkedIds = bookmarkedIds,
                                searchQuery = searchQuery,
                                isSearchOpen = isSearchOpen,
                                isAdmin = isAdmin,
                                categoryName = viewModel::categoryName,
                                upazilaName = viewModel::upazilaName,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                onArticleClick = { art ->
                                    navController.navigate(PortalRoutes.detailRoute(art.id))
                                },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onSelectUpazilaNavigate = { upId ->
                                    viewModel.selectUpazila(upId)
                                    navigateTopLevel(PortalRoutes.ROUTE_UPAZILA)
                                },
                                onSelectCategoryNavigate = { catId ->
                                    viewModel.selectCategory(catId)
                                    navigateTopLevel(PortalRoutes.ROUTE_CATEGORY)
                                },
                                onOpenReporter = { navigateTopLevel(PortalRoutes.ROUTE_REPORTER) },
                                onOpenAdmin = { navigateTopLevel(PortalRoutes.ROUTE_ADMIN) }
                            )
                        }

                        composable(PortalRoutes.ROUTE_UPAZILA) {
                            UpazilaScreen(
                                upazilas = upazilas,
                                selectedUpazilaId = selectedUpazilaId,
                                articlesState = publishedState,
                                bookmarkedIds = bookmarkedIds,
                                categoryName = viewModel::categoryName,
                                upazilaName = viewModel::upazilaName,
                                onSelectUpazila = viewModel::selectUpazila,
                                onArticleClick = { art ->
                                    navController.navigate(PortalRoutes.detailRoute(art.id))
                                },
                                onToggleBookmark = viewModel::toggleBookmark
                            )
                        }

                        composable(PortalRoutes.ROUTE_CATEGORY) {
                            CategoryScreen(
                                categories = categories,
                                selectedCategoryId = selectedCategoryId,
                                articlesState = publishedState,
                                bookmarkedIds = bookmarkedIds,
                                categoryName = viewModel::categoryName,
                                upazilaName = viewModel::upazilaName,
                                onSelectCategory = viewModel::selectCategory,
                                onArticleClick = { art ->
                                    navController.navigate(PortalRoutes.detailRoute(art.id))
                                },
                                onToggleBookmark = viewModel::toggleBookmark
                            )
                        }

                        composable(PortalRoutes.ROUTE_BOOKMARKS) {
                            BookmarksScreen(
                                bookmarksState = bookmarksState,
                                categoryName = viewModel::categoryName,
                                upazilaName = viewModel::upazilaName,
                                onOpenArticle = { artId ->
                                    navController.navigate(PortalRoutes.detailRoute(artId))
                                },
                                onRemoveBookmark = { bookmark ->
                                    viewModel.toggleBookmark(
                                        NewsArticle(
                                            id = bookmark.articleId,
                                            title = bookmark.title,
                                            categoryId = bookmark.categoryId,
                                            upazilaId = bookmark.upazilaId,
                                            imageUrl = bookmark.imageUrl
                                        )
                                    )
                                }
                            )
                        }

                        composable(PortalRoutes.ROUTE_REPORTER) {
                            ReporterScreen(
                                userDisplayName = viewModel.currentUserName,
                                userEmail = viewModel.currentUserEmail,
                                reporterProfileState = myReporterProfileState,
                                myArticlesState = mySubmittedArticlesState,
                                categories = categories,
                                upazilas = upazilas,
                                isBusy = isBusy,
                                categoryName = viewModel::categoryName,
                                upazilaName = viewModel::upazilaName,
                                onRegisterReporter = viewModel::registerReporter,
                                onSubmitArticle = viewModel::submitReporterArticle,
                                onDeleteArticle = viewModel::deleteArticle,
                                onOpenArticle = { art ->
                                    navController.navigate(PortalRoutes.detailRoute(art.id))
                                }
                            )
                        }

                        composable(PortalRoutes.ROUTE_ADMIN) {
                            AdminScreen(
                                isAdmin = isAdmin,
                                currentUserEmail = viewModel.currentUserEmail,
                                currentUserName = viewModel.currentUserName,
                                allArticlesState = adminAllArticlesState,
                                reportersState = adminReportersState,
                                categories = categories,
                                upazilas = upazilas,
                                isBusy = isBusy,
                                categoryName = viewModel::categoryName,
                                upazilaName = viewModel::upazilaName,
                                onSwitchGoogleAccount = {
                                    signOut(credentialManager = credentialManager, scope = scope)
                                },
                                onSaveArticle = viewModel::adminSaveArticle,
                                onSetArticleStatus = viewModel::adminSetArticleStatus,
                                onToggleBreaking = viewModel::adminToggleBreaking,
                                onToggleFeatured = viewModel::adminToggleFeatured,
                                onDeleteArticle = viewModel::deleteArticle,
                                onSetReporterStatus = viewModel::adminSetReporterStatus,
                                onSaveCategory = viewModel::adminSaveCategory,
                                onDeleteCategory = viewModel::adminDeleteCategory,
                                onSaveUpazila = viewModel::adminSaveUpazila,
                                onSeedDefaultTaxonomies = viewModel::adminSeedDefaultTaxonomies,
                                onSeedSampleArticles = viewModel::adminSeedSampleArticles
                            )
                        }

                        composable(
                            route = PortalRoutes.ROUTE_DETAIL,
                            arguments = listOf(navArgument("articleId") { type = NavType.StringType })
                        ) { entry ->
                            val articleId = entry.arguments?.getString("articleId").orEmpty()
                            val article = viewModel.findArticleById(articleId)
                            val allPublished = (publishedState as? UiState.Success)?.data.orEmpty()
                            val related = if (article != null) {
                                allPublished.filter {
                                    it.id != article.id &&
                                        (it.upazilaId == article.upazilaId || it.categoryId == article.categoryId)
                                }.take(4)
                            } else emptyList()

                            ArticleDetailScreen(
                                article = article,
                                relatedArticles = related,
                                isBookmarked = bookmarkedIds.contains(articleId),
                                bookmarkedIds = bookmarkedIds,
                                categoryName = viewModel::categoryName,
                                upazilaName = viewModel::upazilaName,
                                onBack = { navController.popBackStack() },
                                onRecordView = viewModel::recordArticleView,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onArticleClick = { clicked ->
                                    navController.navigate(PortalRoutes.detailRoute(clicked.id))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
