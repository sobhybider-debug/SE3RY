package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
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
import com.example.ai.Se3ryAiService
import com.example.core.AppLanguage
import com.example.core.AppThemeMode
import com.example.core.SettingsDataStore
import com.example.core.UserSettings
import com.example.core.getStrings
import com.example.data.Se3ryRepository
import com.example.model.StaffRole
import com.example.ui.auth.AuthScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAndToolsScreen
import com.example.ui.screens.CategoriesHubScreen
import com.example.ui.screens.CategoryProductsScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.TelecomHubScreen
import com.example.ui.theme.Se3ryTheme
import com.example.ui.viewmodel.Se3ryViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private object Se3ryRoutes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val COMPARE = "compare"
    const val AI = "ai?tab={tab}"
    const val PROFILE = "profile"
    const val SEARCH = "search"
    const val TELECOM = "telecom"
    const val CATEGORY_DETAIL = "category/{categoryId}"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val ADMIN = "admin"

    fun aiRoute(tab: Int = 0) = "ai?tab=$tab"
    fun categoryRoute(categoryId: String) = "category/${Uri.encode(categoryId)}"
    fun productRoute(productId: String) = "product/${Uri.encode(productId)}"
}

private data class TopNavItem(
    val routePattern: String,
    val navigateRoute: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val badgeCount: Int = 0
)

@Composable
fun Se3ryAppRoot() {
    val context = LocalContext.current
    val settingsStore = remember(context) { SettingsDataStore(context.applicationContext) }
    val settings by settingsStore.settingsFlow.collectAsStateWithLifecycle(initialValue = UserSettings())
    val scope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val isDark = when (settings.themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val layoutDirection = if (settings.language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = remember(settings.language) { getStrings(settings.language == AppLanguage.AR) }

    Se3ryTheme(darkTheme = isDark) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            val user = currentUser
            if (user == null) {
                AuthScreen(
                    strings = strings,
                    onToggleLanguage = {
                        scope.launch {
                            val next = if (settings.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
                            settingsStore.setLanguage(next)
                        }
                    },
                    onAuthSuccess = {
                        currentUser = Firebase.auth.currentUser
                    }
                )
            } else {
                androidx.compose.runtime.key(user.uid) {
                    AuthenticatedSe3ryShell(
                        user = user,
                        settings = settings,
                        settingsStore = settingsStore,
                        isDarkTheme = isDark
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedSe3ryShell(
    user: FirebaseUser,
    settings: UserSettings,
    settingsStore: SettingsDataStore,
    isDarkTheme: Boolean
) {
    val app = LocalContext.current.applicationContext as Application
    val viewModel: Se3ryViewModel = viewModel(
        key = "se3ry_vm_${user.uid}",
        factory = viewModelFactory {
            initializer {
                Se3ryViewModel(
                    repository = Se3ryRepository(app),
                    aiService = Se3ryAiService(),
                    settingsStore = settingsStore,
                    currentUserId = user.uid,
                    userDisplayName = user.displayName ?: "SE3RY User",
                    userEmail = user.email,
                    userPhotoUrl = user.photoUrl?.toString()
                )
            }
        }
    )

    val strings = remember(settings.language) { getStrings(settings.language == AppLanguage.AR) }
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val telecomOffers by viewModel.allTelecomOffers.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val savedComparisons by viewModel.savedComparisons.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val userReports by viewModel.userReports.collectAsStateWithLifecycle()
    val staffReports by viewModel.staffReports.collectAsStateWithLifecycle()
    val staffMembers by viewModel.staffMembers.collectAsStateWithLifecycle()
    val staffRole by viewModel.staffRole.collectAsStateWithLifecycle()
    val compareIds by viewModel.compareProductIds.collectAsStateWithLifecycle()
    val compareProducts by viewModel.compareProducts.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val searchResults by viewModel.filteredSearchResults.collectAsStateWithLifecycle()
    val reviewsState by viewModel.selectedProductReviews.collectAsStateWithLifecycle()
    val alternativesState by viewModel.aiAlternativesState.collectAsStateWithLifecycle()
    val assistantMessages by viewModel.assistantMessages.collectAsStateWithLifecycle()
    val assistantLoading by viewModel.assistantLoading.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val favoriteIds = remember(favorites) { favorites.map { it.productId }.toSet() }
    val compareIdSet = remember(compareIds) { compareIds.toSet() }
    val isStaff = StaffRole.fromCode(staffRole) != StaffRole.USER

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val topNavItems = remember(strings, compareIds.size) {
        listOf(
            TopNavItem(
                routePattern = Se3ryRoutes.HOME,
                navigateRoute = Se3ryRoutes.HOME,
                label = strings.navHome,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_home"
            ),
            TopNavItem(
                routePattern = Se3ryRoutes.CATEGORIES,
                navigateRoute = Se3ryRoutes.CATEGORIES,
                label = strings.navCategories,
                selectedIcon = Icons.Rounded.Category,
                unselectedIcon = Icons.Outlined.Category,
                testTag = "nav_categories"
            ),
            TopNavItem(
                routePattern = Se3ryRoutes.COMPARE,
                navigateRoute = Se3ryRoutes.COMPARE,
                label = strings.navCompare,
                selectedIcon = Icons.Rounded.CompareArrows,
                unselectedIcon = Icons.Outlined.CompareArrows,
                testTag = "nav_compare",
                badgeCount = compareIds.size
            ),
            TopNavItem(
                routePattern = Se3ryRoutes.AI,
                navigateRoute = Se3ryRoutes.aiRoute(0),
                label = strings.navAi,
                selectedIcon = Icons.Rounded.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome,
                testTag = "nav_ai"
            ),
            TopNavItem(
                routePattern = Se3ryRoutes.PROFILE,
                navigateRoute = Se3ryRoutes.PROFILE,
                label = strings.navProfile,
                selectedIcon = Icons.Rounded.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_profile"
            )
        )
    }

    val isTopLevelRoute = currentRoute in setOf(
        Se3ryRoutes.HOME,
        Se3ryRoutes.CATEGORIES,
        Se3ryRoutes.COMPARE,
        Se3ryRoutes.AI,
        Se3ryRoutes.PROFILE
    )

    val navigateTopTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail && isTopLevelRoute) {
                    NavigationBar {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.routePattern
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(item.navigateRoute) },
                                icon = {
                                    NavTabIcon(item = item, selected = selected)
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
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
                    .consumeWindowInsets(innerPadding)
            ) {
                if (useNavigationRail && isTopLevelRoute) {
                    NavigationRail {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.routePattern
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(item.navigateRoute) },
                                icon = { NavTabIcon(item = item, selected = selected) },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Se3ryRoutes.HOME
                    ) {
                        composable(Se3ryRoutes.HOME) {
                            HomeScreen(
                                strings = strings,
                                products = products,
                                favoriteIds = favoriteIds,
                                compareIds = compareIdSet,
                                isDarkTheme = isDarkTheme,
                                isStaff = isStaff,
                                onOpenSearch = { navController.navigate(Se3ryRoutes.SEARCH) },
                                onOpenCategory = { catId -> navController.navigate(Se3ryRoutes.categoryRoute(catId)) },
                                onOpenTelecom = { navController.navigate(Se3ryRoutes.TELECOM) },
                                onOpenProduct = { id -> navController.navigate(Se3ryRoutes.productRoute(id)) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleCompare = viewModel::toggleCompareProduct,
                                onLaunchComparisonPair = { ids ->
                                    viewModel.setComparePair(ids)
                                    navigateTopTab(Se3ryRoutes.COMPARE)
                                },
                                onOpenTools = {
                                    navController.navigate(Se3ryRoutes.aiRoute(1))
                                },
                                onOpenAdmin = {
                                    navController.navigate(Se3ryRoutes.ADMIN)
                                },
                                onToggleLanguage = {
                                    val next = if (settings.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
                                    viewModel.setLanguage(next)
                                },
                                onToggleTheme = {
                                    val next = if (isDarkTheme) AppThemeMode.LIGHT else AppThemeMode.DARK
                                    viewModel.setThemeMode(next)
                                }
                            )
                        }

                        composable(Se3ryRoutes.CATEGORIES) {
                            CategoriesHubScreen(
                                strings = strings,
                                products = products,
                                onOpenCategory = { catId -> navController.navigate(Se3ryRoutes.categoryRoute(catId)) },
                                onOpenTelecom = { navController.navigate(Se3ryRoutes.TELECOM) }
                            )
                        }

                        composable(Se3ryRoutes.COMPARE) {
                            CompareScreen(
                                strings = strings,
                                compareProducts = compareProducts,
                                allProducts = products,
                                savedComparisons = savedComparisons,
                                onToggleCompare = viewModel::toggleCompareProduct,
                                onSaveComparison = viewModel::saveCurrentComparison,
                                onLoadComparison = viewModel::setComparePair,
                                onOpenProduct = { id -> navController.navigate(Se3ryRoutes.productRoute(id)) }
                            )
                        }

                        composable(
                            route = Se3ryRoutes.AI,
                            arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                        ) { entry ->
                            val tab = entry.arguments?.getInt("tab") ?: 0
                            AiAndToolsScreen(
                                strings = strings,
                                initialTab = tab,
                                messages = assistantMessages,
                                isAiLoading = assistantLoading,
                                products = products,
                                onAskAssistant = viewModel::askAiAssistant,
                                onOpenProduct = { id -> navController.navigate(Se3ryRoutes.productRoute(id)) }
                            )
                        }

                        composable(Se3ryRoutes.PROFILE) {
                            ProfileScreen(
                                strings = strings,
                                userName = user.displayName ?: "SE3RY User",
                                userEmail = user.email,
                                staffRole = staffRole,
                                currentLanguage = settings.language,
                                currentThemeMode = settings.themeMode,
                                favorites = favorites,
                                watchlist = watchlist,
                                userReports = userReports,
                                onChangeLanguage = viewModel::setLanguage,
                                onChangeTheme = viewModel::setThemeMode,
                                onOpenProduct = { id -> navController.navigate(Se3ryRoutes.productRoute(id)) },
                                onRemoveWatchlist = viewModel::removeWatchlist,
                                onSuggestProduct = { name, price, details ->
                                    viewModel.submitReport(
                                        reportType = "suggest_product",
                                        targetId = "new_suggestion",
                                        targetName = name,
                                        suggestedPrice = price,
                                        details = details
                                    )
                                },
                                onOpenAdmin = { navController.navigate(Se3ryRoutes.ADMIN) }
                            )
                        }

                        composable(Se3ryRoutes.SEARCH) {
                            SearchScreen(
                                strings = strings,
                                filter = searchFilter,
                                results = searchResults,
                                history = searchHistory,
                                favoriteIds = favoriteIds,
                                compareIds = compareIdSet,
                                onBack = { navController.popBackStack() },
                                onUpdateFilter = viewModel::updateSearchFilter,
                                onCommitSearch = { q -> viewModel.commitSearchHistory(q, searchFilter.categoryId) },
                                onOpenProduct = { id -> navController.navigate(Se3ryRoutes.productRoute(id)) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleCompare = viewModel::toggleCompareProduct
                            )
                        }

                        composable(Se3ryRoutes.TELECOM) {
                            TelecomHubScreen(
                                strings = strings,
                                offers = telecomOffers,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = Se3ryRoutes.CATEGORY_DETAIL,
                            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
                        ) { entry ->
                            val categoryId = entry.arguments?.getString("categoryId").orEmpty()
                            CategoryProductsScreen(
                                categoryId = categoryId,
                                strings = strings,
                                products = products,
                                favoriteIds = favoriteIds,
                                compareIds = compareIdSet,
                                onBack = { navController.popBackStack() },
                                onOpenProduct = { id -> navController.navigate(Se3ryRoutes.productRoute(id)) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleCompare = viewModel::toggleCompareProduct
                            )
                        }

                        composable(
                            route = Se3ryRoutes.PRODUCT_DETAIL,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType })
                        ) { entry ->
                            val productId = entry.arguments?.getString("productId").orEmpty()
                            val product = products.firstOrNull { it.id == productId }
                            if (product != null) {
                                ProductDetailScreen(
                                    product = product,
                                    allProducts = products,
                                    strings = strings,
                                    isFavorite = favoriteIds.contains(product.id),
                                    isInCompare = compareIdSet.contains(product.id),
                                    reviewsState = reviewsState,
                                    alternativesState = alternativesState,
                                    onBack = { navController.popBackStack() },
                                    onLoadExtras = { viewModel.loadProductDetailExtras(product) },
                                    onRetryAlternatives = { viewModel.fetchSmartAlternatives(product) },
                                    onToggleFavorite = { viewModel.toggleFavorite(product) },
                                    onToggleCompare = { viewModel.toggleCompareProduct(product.id) },
                                    onTrackPrice = { target -> viewModel.trackProductPrice(product, target) },
                                    onSubmitReview = { rating, comment, pros, cons ->
                                        viewModel.submitReview(product.id, rating, comment, pros, cons)
                                    },
                                    onSubmitReport = viewModel::submitReport,
                                    onOpenProduct = { id -> navController.navigate(Se3ryRoutes.productRoute(id)) }
                                )
                            }
                        }

                        composable(Se3ryRoutes.ADMIN) {
                            AdminDashboardScreen(
                                strings = strings,
                                staffRole = staffRole,
                                products = products,
                                telecomOffers = telecomOffers,
                                reports = staffReports,
                                staffMembers = staffMembers,
                                onBack = { navController.popBackStack() },
                                onSaveProduct = viewModel::adminSaveProduct,
                                onDeleteProduct = viewModel::adminDeleteProduct,
                                onSaveTelecom = viewModel::adminSaveTelecomOffer,
                                onResolveReport = viewModel::adminResolveReport,
                                onAssignStaff = viewModel::adminAssignStaff
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(item: TopNavItem, selected: Boolean) {
    val icon = if (selected) item.selectedIcon else item.unselectedIcon
    if (item.badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text("${item.badgeCount}")
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = item.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = item.label)
    }
}
