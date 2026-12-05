package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.core.OnboardingPreferences
import com.example.core.attemptAutoSignIn
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.data.ai.AiSearchService
import com.example.data.model.PlanTier
import com.example.data.model.ToolCategory
import com.example.data.payment.RazorpayPaymentCoordinator
import com.example.data.repository.AiToolHubRepository
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiSearchScreen
import com.example.ui.screens.AuthGatewayScreen
import com.example.ui.screens.AuthMode
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FreeToolsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PaymentHistoryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SubscriptionPlansScreen
import com.example.ui.screens.ToolDetailsScreen
import com.example.ui.theme.AiToolHubTheme
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CyberCyanBright
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.MainHubViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val AI_SEARCH = "ai_search"
    const val FREE_TOOLS = "free_tools"
    const val CATEGORIES = "categories"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val TOOL_DETAILS = "tool_details/{toolId}"
    const val SUBSCRIPTION_PLANS = "subscription_plans"
    const val PAYMENT_HISTORY = "payment_history"
    const val ADMIN_DASHBOARD = "admin_dashboard"

    fun toolDetails(toolId: String) = "tool_details/$toolId"
}

private data class TopLevelTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val TOP_TABS = listOf(
    TopLevelTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelTab(Routes.AI_SEARCH, "AI Search", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    TopLevelTab(Routes.FREE_TOOLS, "Free", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
    TopLevelTab(Routes.CATEGORIES, "Explore", Icons.Filled.Category, Icons.Outlined.Category),
    TopLevelTab(Routes.FAVORITES, "Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    TopLevelTab(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE Compose UI or ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Edge-to-Edge dark system bars
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        setContent {
            AiToolHubTheme {
                AiToolHubRoot()
            }
        }
    }
}

@Composable
private fun AiToolHubRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val onboardingPrefs = remember(context) { OnboardingPreferences(context) }

    var showSplash by remember { mutableStateOf(true) }
    var onboardingCompleted by remember { mutableStateOf(false) }
    var pendingDisplayName by remember { mutableStateOf<String?>(null) }
    var pendingFocusArea by remember { mutableStateOf<String?>(null) }

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        onboardingCompleted = onboardingPrefs.onboardingCompleted.first()
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope,
        )
        delay(850L)
        showSplash = false
    }

    when {
        showSplash -> SplashScreen()

        !onboardingCompleted -> OnboardingScreen(
            onFinished = {
                scope.launch {
                    onboardingPrefs.markOnboardingCompleted()
                    onboardingCompleted = true
                }
            },
        )

        currentUser == null -> AuthGatewayScreen(
            initialMode = AuthMode.LOGIN,
            onAuthSuccess = { displayName, focusArea ->
                pendingDisplayName = displayName
                pendingFocusArea = focusArea
            },
        )

        else -> {
            val uid = currentUser!!.uid
            // Key composition and ViewModel strictly by authenticated UID
            key(uid) {
                AuthenticatedAiToolHub(
                    currentUserId = uid,
                    initialDisplayName = pendingDisplayName,
                    initialFocusArea = pendingFocusArea,
                    onSignOut = {
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = {
                                pendingDisplayName = null
                                pendingFocusArea = null
                            },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedAiToolHub(
    currentUserId: String,
    initialDisplayName: String?,
    initialFocusArea: String?,
    onSignOut: () -> Unit,
) {
    val viewModel: MainHubViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainHubViewModel(
                    repository = AiToolHubRepository(db),
                    aiSearchService = AiSearchService(),
                    paymentCoordinator = RazorpayPaymentCoordinator(),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    initialFocusArea = initialFocusArea,
                )
            }
        },
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val toolsState by viewModel.publishedToolsState.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val paymentsState by viewModel.paymentHistoryState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminToolsState by viewModel.adminToolsState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val aiSearchState by viewModel.aiSearchState.collectAsStateWithLifecycle()
    val checkoutState by viewModel.checkoutState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val userTier = profile?.resolvedTier() ?: PlanTier.FREE
    val firestoreTools = (toolsState as? UiState.Success)?.data.orEmpty()
    val (catalog, isSampleCatalog) = remember(firestoreTools) {
        viewModel.effectiveCatalog(firestoreTools)
    }
    val favorites = (favoritesState as? UiState.Success)?.data.orEmpty()
    val favoriteIds = remember(favorites) { favorites.map { it.toolId }.toSet() }
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()

    var preselectedCategory by remember { mutableStateOf<ToolCategory?>(null) }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val isTopLevelRoute = TOP_TABS.any { it.route == currentRoute }

    fun navigateTopTab(route: String) {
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
            .background(ObsidianBlack),
    ) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && isTopLevelRoute) {
                NavigationRail(
                    containerColor = CarbonCard,
                    contentColor = InkPrimary,
                    windowInsets = WindowInsets.safeDrawing,
                ) {
                    TOP_TABS.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CyberCyanBright,
                                selectedTextColor = CyberCyanBright,
                                indicatorColor = ElectricPurple.copy(alpha = 0.22f),
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted,
                            ),
                            modifier = Modifier.testTag("nav_rail_${tab.route}"),
                        )
                    }
                }
            }

            Scaffold(
                containerColor = ObsidianBlack,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && isTopLevelRoute) {
                        NavigationBar(
                            containerColor = CarbonCard,
                            contentColor = InkPrimary,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            TOP_TABS.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CyberCyanBright,
                                        selectedTextColor = CyberCyanBright,
                                        indicatorColor = ElectricPurple.copy(alpha = 0.24f),
                                        unselectedIconColor = InkMuted,
                                        unselectedTextColor = InkMuted,
                                    ),
                                    modifier = Modifier.testTag("nav_bar_${tab.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp),
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                profile = profile,
                                tools = catalog,
                                isSampleCatalog = isSampleCatalog,
                                favoriteIds = favoriteIds,
                                onToolClick = { id -> navController.navigate(Routes.toolDetails(id)) },
                                onToggleFavorite = { tool, fav -> viewModel.toggleFavorite(tool, fav) },
                                onOpenAiSearch = { navigateTopTab(Routes.AI_SEARCH) },
                                onOpenFreeTools = { navigateTopTab(Routes.FREE_TOOLS) },
                                onOpenCategories = { cat ->
                                    preselectedCategory = cat
                                    navigateTopTab(Routes.CATEGORIES)
                                },
                                onOpenFavorites = { navigateTopTab(Routes.FAVORITES) },
                                onOpenPlans = { navController.navigate(Routes.SUBSCRIPTION_PLANS) },
                                onOpenProfile = { navigateTopTab(Routes.PROFILE) },
                            )
                        }

                        composable(Routes.AI_SEARCH) {
                            AiSearchScreen(
                                tools = catalog,
                                favoriteIds = favoriteIds,
                                userTier = userTier,
                                aiSearchState = aiSearchState,
                                onRunAiSearch = { q -> viewModel.runAiSearch(q, catalog) },
                                onResetAiSearch = { viewModel.resetAiSearch() },
                                onToolClick = { id -> navController.navigate(Routes.toolDetails(id)) },
                                onToggleFavorite = { tool, fav -> viewModel.toggleFavorite(tool, fav) },
                            )
                        }

                        composable(Routes.FREE_TOOLS) {
                            FreeToolsScreen(
                                tools = catalog,
                                favoriteIds = favoriteIds,
                                userTier = userTier,
                                onToolClick = { id -> navController.navigate(Routes.toolDetails(id)) },
                                onToggleFavorite = { tool, fav -> viewModel.toggleFavorite(tool, fav) },
                            )
                        }

                        composable(Routes.CATEGORIES) {
                            CategoriesScreen(
                                tools = catalog,
                                favoriteIds = favoriteIds,
                                userTier = userTier,
                                initialCategory = preselectedCategory,
                                onToolClick = { id -> navController.navigate(Routes.toolDetails(id)) },
                                onToggleFavorite = { tool, fav -> viewModel.toggleFavorite(tool, fav) },
                            )
                        }

                        composable(Routes.FAVORITES) {
                            FavoritesScreen(
                                favorites = favorites,
                                catalog = catalog,
                                userTier = userTier,
                                onToolClick = { id -> navController.navigate(Routes.toolDetails(id)) },
                                onRemoveFavorite = { tool -> viewModel.toggleFavorite(tool, true) },
                                onExploreClick = { navigateTopTab(Routes.HOME) },
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                profile = profile,
                                isAdmin = isAdmin,
                                favoriteCount = favorites.size,
                                paymentCount = payments.size,
                                onSaveProfile = { name, bio, focus ->
                                    viewModel.updateProfile(name, bio, focus)
                                },
                                onOpenPlans = { navController.navigate(Routes.SUBSCRIPTION_PLANS) },
                                onOpenPaymentHistory = { navController.navigate(Routes.PAYMENT_HISTORY) },
                                onOpenAdminDashboard = { navController.navigate(Routes.ADMIN_DASHBOARD) },
                                onSignOut = onSignOut,
                            )
                        }

                        composable(
                            route = Routes.TOOL_DETAILS,
                            arguments = listOf(navArgument("toolId") { type = NavType.StringType }),
                        ) { entry ->
                            val toolId = entry.arguments?.getString("toolId").orEmpty()
                            val tool = catalog.firstOrNull { it.id == toolId }
                            ToolDetailsScreen(
                                tool = tool,
                                isFavorited = toolId in favoriteIds,
                                userTier = userTier,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = {
                                    if (tool != null) {
                                        viewModel.toggleFavorite(tool, toolId in favoriteIds)
                                    }
                                },
                                onUpgradeClick = { navController.navigate(Routes.SUBSCRIPTION_PLANS) },
                            )
                        }

                        composable(Routes.SUBSCRIPTION_PLANS) {
                            SubscriptionPlansScreen(
                                profile = profile,
                                testMode = viewModel.paymentCoordinator.testMode,
                                checkoutState = checkoutState,
                                onBack = { navController.popBackStack() },
                                onInitiateCheckout = { tier, cycle, amount, method ->
                                    viewModel.startRazorpayCheckoutPreparation(tier, cycle, amount, method)
                                },
                                onDismissCheckoutState = { viewModel.dismissCheckoutState() },
                                onCancelMembership = { viewModel.cancelMembership() },
                                onOpenPaymentHistory = { navController.navigate(Routes.PAYMENT_HISTORY) },
                            )
                        }

                        composable(Routes.PAYMENT_HISTORY) {
                            PaymentHistoryScreen(
                                payments = payments,
                                onBack = { navController.popBackStack() },
                                onOpenPlans = { navController.navigate(Routes.SUBSCRIPTION_PLANS) },
                            )
                        }

                        composable(Routes.ADMIN_DASHBOARD) {
                            AdminDashboardScreen(
                                isAdmin = isAdmin,
                                adminToolsState = adminToolsState,
                                adminUsersState = adminUsersState,
                                isPaymentBackendConfigured = viewModel.paymentCoordinator.isBackendConfigured,
                                onBack = { navController.popBackStack() },
                                onSeedSampleCatalog = { viewModel.seedSampleCatalogAsAdmin() },
                                onSaveTool = { id, name, tagline, desc, cat, price, tier, url, rating, feat, pub, tags, hi ->
                                    viewModel.saveToolAsAdmin(
                                        toolId = id,
                                        name = name,
                                        tagline = tagline,
                                        description = desc,
                                        category = cat,
                                        pricingModel = price,
                                        requiredTier = tier,
                                        websiteUrl = url,
                                        rating = rating,
                                        featured = feat,
                                        published = pub,
                                        tagsRaw = tags,
                                        highlightsRaw = hi,
                                    )
                                },
                                onDeleteTool = { id -> viewModel.deleteToolAsAdmin(id) },
                            )
                        }
                    }
                }
            }
        }
    }
}
