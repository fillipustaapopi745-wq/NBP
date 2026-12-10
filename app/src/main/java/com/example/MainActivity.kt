package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.PropertyListing
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.authStateFlow
import com.example.data.remote.ensureFirebaseInitialized
import com.example.data.remote.signOut
import com.example.data.repository.MarketplaceRepository
import com.example.ui.components.AccountRequiredDialog
import com.example.ui.components.FloatingBottomBar
import com.example.ui.components.RegionCityFilterSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BuildersProjectsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.MapSearchScreen
import com.example.ui.screens.PropertyDetailScreen
import com.example.ui.screens.SavedEnquiriesScreen
import com.example.ui.screens.WorkspaceScreen
import com.example.ui.state.MainDestination
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.LightBackground
import com.example.ui.theme.NamBuildTheme
import com.example.ui.theme.ObsidianBackground
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

private const val ROUTE_DETAIL = "property_detail"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureFirebaseInitialized(applicationContext)
        val lightScrim = LightBackground.toArgb()
        val darkScrim = ObsidianBackground.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(lightScrim, lightScrim),
            navigationBarStyle = SystemBarStyle.light(lightScrim, lightScrim)
        )
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(isDarkTheme) {
                if (isDarkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(darkScrim),
                        navigationBarStyle = SystemBarStyle.dark(darkScrim)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(lightScrim, lightScrim),
                        navigationBarStyle = SystemBarStyle.light(lightScrim, lightScrim)
                    )
                }
            }

            NamBuildTheme(darkTheme = isDarkTheme) {
                NamBuildApp(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@Composable
private fun NamBuildApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val firebaseReady = remember(context) { ensureFirebaseInitialized(context) }
    val auth = remember(firebaseReady) {
        if (firebaseReady) runCatching { Firebase.auth }.getOrNull() else null
    }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by (auth?.authStateFlow() ?: remember { flowOf(null) })
        .collectAsStateWithLifecycle(initialValue = auth?.currentUser)
    var showAuthScreen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(firebaseReady) {
        if (firebaseReady) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { showAuthScreen = false },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    LaunchedEffect(currentUser?.uid) {
        if (currentUser != null) {
            showAuthScreen = false
        }
    }

    val user = currentUser
    if (showAuthScreen && user == null) {
        AuthScreen(
            onAuthSuccess = { showAuthScreen = false },
            onContinueAsGuest = { showAuthScreen = false }
        )
    } else {
        key(user?.uid ?: "guest") {
            MarketplaceShell(
                currentUserId = user?.uid,
                userEmail = user?.email ?: "",
                userDisplayName = user?.displayName ?: "NamBuild User",
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onRequestSignIn = { showAuthScreen = true },
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
private fun MarketplaceShell(
    currentUserId: String?,
    userEmail: String,
    userDisplayName: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onRequestSignIn: () -> Unit,
    onSignOut: () -> Unit
) {
    val isSignedIn = !currentUserId.isNullOrBlank()
    val vmKey = currentUserId ?: "guest"

    val viewModel: MarketplaceViewModel = viewModel(
        key = vmKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = if (ensureFirebaseInitialized(app)) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    FirebaseFirestore.getInstance(databaseId)
                } else {
                    null
                }
                val firebaseAuth = if (db != null) runCatching { Firebase.auth }.getOrNull() else null
                MarketplaceViewModel(
                    repository = MarketplaceRepository(db = db, auth = firebaseAuth),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: MainDestination.EXPLORE.route
    val scope = rememberCoroutineScope()
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val exploreListState = androidx.compose.foundation.lazy.rememberLazyListState()

    val filteredListingsState by viewModel.filteredListings.collectAsStateWithLifecycle()
    val allListingsState by viewModel.listingsState.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val myListingsState by viewModel.myListingsState.collectAsStateWithLifecycle()
    val myProjectsState by viewModel.myProjectsState.collectAsStateWithLifecycle()
    val expiringOrExpiredListings by viewModel.expiringOrExpiredListings.collectAsStateWithLifecycle()
    val favourites by viewModel.favouritesState.collectAsStateWithLifecycle()
    val enquiries by viewModel.enquiriesState.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfileState.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val listingViewMode by viewModel.listingViewMode.collectAsStateWithLifecycle()
    val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
    val likedListingIds by viewModel.likedListingIds.collectAsStateWithLifecycle()
    val likeCountsByListing by viewModel.likeCountsByListing.collectAsStateWithLifecycle()
    val commentCountsByListing by viewModel.commentCountsByListing.collectAsStateWithLifecycle()
    val activeListingComments by viewModel.activeListingComments.collectAsStateWithLifecycle()
    val conversations by viewModel.conversationsState.collectAsStateWithLifecycle()
    val selectedConversationId by viewModel.selectedConversationId.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    val savedIds = remember(favourites) { favourites.map { it.listingId }.toSet() }
    val allListings = remember(allListingsState) {
        (allListingsState as? UiState.Success)?.data ?: emptyList()
    }
    var selectedListing by remember { mutableStateOf<PropertyListing?>(null) }
    var selectedListingId by rememberSaveable { mutableStateOf<String?>(null) }
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    var requestedSavedTab by rememberSaveable { mutableIntStateOf(0) }
    var savedTabRequestNonce by rememberSaveable { mutableIntStateOf(0) }
    var accountPromptFeature by rememberSaveable { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val message = actionMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearActionMessage()
        }
    }

    val initials = remember(userDisplayName) {
        userDisplayName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "NB" }
    }

    fun navigateToDestination(destination: MainDestination, savedTabOverride: Int? = null) {
        focusManager.clearFocus(force = true)
        if (destination == MainDestination.SAVED) {
            requestedSavedTab = savedTabOverride ?: 0
            savedTabRequestNonce++
            if (savedTabOverride == null) {
                viewModel.selectConversation(null)
            }
        }
        val activeRoute = navController.currentBackStackEntry?.destination?.route
        if (activeRoute == destination.route) {
            if (destination == MainDestination.EXPLORE) {
                scope.launch { exploreListState.animateScrollToItem(0) }
            }
            return
        }
        if (destination == MainDestination.EXPLORE) {
            val popped = navController.popBackStack(MainDestination.EXPLORE.route, inclusive = false)
            if (!popped) {
                navController.navigate(MainDestination.EXPLORE.route) {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
            }
        } else {
            navController.navigate(destination.route) {
                popUpTo(MainDestination.EXPLORE.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun openListingDetail(listing: PropertyListing) {
        focusManager.clearFocus(force = true)
        selectedListing = listing
        selectedListingId = listing.id
        viewModel.selectDetailListing(listing.id)
        if (navController.currentBackStackEntry?.destination?.route != ROUTE_DETAIL) {
            navController.navigate(ROUTE_DETAIL) {
                launchSingleTop = true
            }
        }
    }

    val activeNavDestination = MainDestination.entries.firstOrNull { it.route == currentRoute }
        ?: MainDestination.EXPLORE

    val inChatThread = isSignedIn && currentRoute == MainDestination.SAVED.route && selectedConversationId != null
    val showBottomBar = currentRoute != ROUTE_DETAIL && !inChatThread
    var isBottomBarVisible by rememberSaveable { mutableStateOf(true) }
    val accumulatedScrollY = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }

    LaunchedEffect(currentRoute, inChatThread, filterState, listingViewMode) {
        isBottomBarVisible = true
        accumulatedScrollY.floatValue = 0f
    }

    val bottomBarScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                val dy = consumed.y
                if (abs(dy) < 0.5f || abs(consumed.x) > abs(dy)) return Offset.Zero
                val current = accumulatedScrollY.floatValue
                val next = if ((dy < 0f && current > 0f) || (dy > 0f && current < 0f)) {
                    dy
                } else {
                    current + dy
                }
                accumulatedScrollY.floatValue = next
                if (next < -24f && isBottomBarVisible) {
                    isBottomBarVisible = false
                    accumulatedScrollY.floatValue = 0f
                } else if (next > 16f && !isBottomBarVisible) {
                    isBottomBarVisible = true
                    accumulatedScrollY.floatValue = 0f
                }
                return Offset.Zero
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = if (showBottomBar && isBottomBarVisible) 88.dp else 8.dp)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(bottomBarScrollConnection)
                .padding(bottom = if (showBottomBar) 0.dp else innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = MainDestination.EXPLORE.route,
                enterTransition = {
                    androidx.compose.animation.fadeIn(
                        animationSpec = androidx.compose.animation.core.tween(200)
                    )
                },
                exitTransition = {
                    androidx.compose.animation.fadeOut(
                        animationSpec = androidx.compose.animation.core.tween(160)
                    )
                },
                popEnterTransition = {
                    androidx.compose.animation.fadeIn(
                        animationSpec = androidx.compose.animation.core.tween(200)
                    )
                },
                popExitTransition = {
                    androidx.compose.animation.fadeOut(
                        animationSpec = androidx.compose.animation.core.tween(160)
                    )
                },
                modifier = Modifier.fillMaxSize()
            ) {
                composable(MainDestination.EXPLORE.route) {
                    ExploreScreen(
                        isSignedIn = isSignedIn,
                        listingsState = filteredListingsState,
                        filterState = filterState,
                        savedListingIds = savedIds,
                        likedListingIds = likedListingIds,
                        likeCounts = likeCountsByListing,
                        commentCounts = commentCountsByListing,
                        expiringOrExpiredCount = expiringOrExpiredListings.size,
                        userInitials = initials,
                        isDarkTheme = isDarkTheme,
                        listingViewMode = listingViewMode,
                        listState = exploreListState,
                        onToggleTheme = onToggleTheme,
                        onRequestSignIn = onRequestSignIn,
                        onSelectCategory = viewModel::selectCategory,
                        onOpenLocationFilter = { showFilterSheet = true },
                        onSelectListingViewMode = viewModel::setListingViewMode,
                        onOpenSaved = {
                            val tab = if (conversations.isNotEmpty() && favourites.isEmpty()) 1 else 0
                            navigateToDestination(MainDestination.SAVED, savedTabOverride = tab)
                        },
                        onOpenWorkspace = { navigateToDestination(MainDestination.WORKSPACE) },
                        onClearFilters = viewModel::clearFilters,
                        onSelectListing = ::openListingDetail,
                        onToggleSave = { listing, isSaved ->
                            if (!isSignedIn) accountPromptFeature = "Save Property"
                            else viewModel.toggleFavourite(listing, isSaved)
                        },
                        onToggleLike = { listing, isLiked ->
                            if (!isSignedIn) accountPromptFeature = "Like Listing"
                            else viewModel.toggleLike(listing, isLiked)
                        }
                    )
                }

                composable(MainDestination.MAP.route) {
                    MapSearchScreen(
                        listingsState = filteredListingsState,
                        filterState = filterState,
                        savedListingIds = savedIds,
                        likedListingIds = likedListingIds,
                        likeCounts = likeCountsByListing,
                        commentCounts = commentCountsByListing,
                        userLocation = userLocation,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onOpenFilterSheet = { showFilterSheet = true },
                        onSelectMajorCity = viewModel::selectMajorCity,
                        onClearLocationFilter = viewModel::clearLocationFilter,
                        onClearAllFilters = viewModel::clearFilters,
                        onGpsLocationFound = viewModel::updateUserGpsLocation,
                        onShowMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        onSelectListing = ::openListingDetail,
                        onToggleSave = { listing, isSaved ->
                            if (!isSignedIn) accountPromptFeature = "Save Property"
                            else viewModel.toggleFavourite(listing, isSaved)
                        },
                        onToggleLike = { listing, isLiked ->
                            if (!isSignedIn) accountPromptFeature = "Like Listing"
                            else viewModel.toggleLike(listing, isLiked)
                        }
                    )
                }

                composable(MainDestination.BUILDERS.route) {
                    BuildersProjectsScreen(
                        isSignedIn = isSignedIn,
                        projectsState = projectsState,
                        builders = viewModel.builders,
                        filterState = filterState,
                        onOpenFilterSheet = { showFilterSheet = true },
                        onRequireAccount = { featureName -> accountPromptFeature = featureName },
                        onShowMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        onSubmitQuoteRequest = viewModel::submitEnquiry
                    )
                }

                composable(MainDestination.SAVED.route) {
                    SavedEnquiriesScreen(
                        isSignedIn = isSignedIn,
                        currentUserId = currentUserId.orEmpty(),
                        favourites = favourites,
                        enquiries = enquiries,
                        conversations = conversations,
                        selectedConversationId = selectedConversationId,
                        activeMessages = activeMessages,
                        allListings = allListings,
                        initialTab = requestedSavedTab,
                        tabRequestNonce = savedTabRequestNonce,
                        onRequestSignIn = onRequestSignIn,
                        onSelectListing = ::openListingDetail,
                        onRemoveFavourite = { listing ->
                            if (!isSignedIn) accountPromptFeature = "Save Property"
                            else viewModel.toggleFavourite(listing, isCurrentlySaved = true)
                        },
                        onSelectConversation = viewModel::selectConversation,
                        onSendReply = { conv, text ->
                            if (!isSignedIn) {
                                accountPromptFeature = "Message Seller"
                            } else {
                                val sender = userProfile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName
                                viewModel.replyToConversation(conv, sender, text)
                            }
                        }
                    )
                }

                composable(MainDestination.WORKSPACE.route) {
                    WorkspaceScreen(
                        isSignedIn = isSignedIn,
                        userEmail = userEmail,
                        defaultDisplayName = userDisplayName,
                        userProfile = userProfile,
                        myListingsState = myListingsState,
                        myProjectsState = myProjectsState,
                        enquiryCount = enquiries.size,
                        expiringOrExpiredCount = expiringOrExpiredListings.size,
                        onRequestSignIn = onRequestSignIn,
                        onRequireAccount = { featureName -> accountPromptFeature = featureName },
                        onCreateListing = viewModel::createListing,
                        onExtendListingDuration = viewModel::extendListingDuration,
                        onToggleListingStatus = viewModel::updateListingStatus,
                        onDeleteListing = viewModel::deleteListing,
                        onCreateProject = viewModel::createProject,
                        onSaveProfile = viewModel::saveUserProfile,
                        onSignOut = onSignOut
                    )
                }

                composable(
                    route = ROUTE_DETAIL,
                    enterTransition = {
                        androidx.compose.animation.fadeIn(
                            animationSpec = androidx.compose.animation.core.tween(220)
                        ) + androidx.compose.animation.slideInVertically(
                            animationSpec = androidx.compose.animation.core.tween(220)
                        ) { it / 12 }
                    },
                    popExitTransition = {
                        androidx.compose.animation.fadeOut(
                            animationSpec = androidx.compose.animation.core.tween(180)
                        ) + androidx.compose.animation.slideOutVertically(
                            animationSpec = androidx.compose.animation.core.tween(180)
                        ) { it / 12 }
                    }
                ) {
                    val listing = selectedListingId?.let { id ->
                        allListings.firstOrNull { it.id == id }
                    } ?: selectedListing
                    val safePopBack: () -> Unit = {
                        if (navController.currentBackStackEntry?.destination?.route == ROUTE_DETAIL &&
                            navController.previousBackStackEntry != null
                        ) {
                            navController.popBackStack()
                        }
                    }
                    if (listing == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Listing details unavailable",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = safePopBack) {
                                    Text("Back to Listings")
                                }
                            }
                        }
                    } else {
                        LaunchedEffect(listing.id) {
                            viewModel.selectDetailListing(listing.id)
                        }
                        val isSaved = listing.id in savedIds
                        val isLiked = listing.id in likedListingIds
                        val likeCount = likeCountsByListing[listing.id] ?: 0
                        val activeSenderName = userProfile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName

                        PropertyDetailScreen(
                            listing = listing,
                            isSignedIn = isSignedIn,
                            currentUserId = currentUserId.orEmpty(),
                            isSaved = isSaved,
                            isLiked = isLiked,
                            likeCount = likeCount,
                            comments = activeListingComments,
                            onBack = safePopBack,
                            onToggleSave = { viewModel.toggleFavourite(listing, isSaved) },
                            onToggleLike = { viewModel.toggleLike(listing, isLiked) },
                            onAddComment = { text ->
                                viewModel.addComment(listing.id, activeSenderName, text)
                            },
                            onDeleteComment = viewModel::deleteComment,
                            onOpenOnMap = {
                                viewModel.selectMajorCity(listing.city)
                                navigateToDestination(MainDestination.MAP)
                            },
                            onSendDirectMessage = { text ->
                                viewModel.sendMessageToListing(
                                    listing = listing,
                                    senderName = activeSenderName,
                                    text = text
                                ) {
                                    navigateToDestination(MainDestination.SAVED, savedTabOverride = 1)
                                }
                            },
                            onSubmitEnquiry = { channel, message ->
                                viewModel.submitEnquiry(
                                    targetId = listing.id,
                                    targetTitle = listing.title,
                                    targetType = "listing",
                                    providerName = listing.providerName,
                                    city = listing.city,
                                    region = listing.region,
                                    contactChannel = channel,
                                    message = message
                                )
                            },
                            onRequireAccount = { featureName -> accountPromptFeature = featureName }
                        )
                    }
                }
            }

            if (showBottomBar) {
                AnimatedVisibility(
                    visible = isBottomBarVisible,
                    enter = fadeIn(animationSpec = tween(durationMillis = 220)),
                    exit = fadeOut(animationSpec = tween(durationMillis = 200)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    FloatingBottomBar(
                        currentDestination = activeNavDestination,
                        onSelectDestination = { destination ->
                            navigateToDestination(destination)
                        }
                    )
                }
            }
        }
    }

    if (showFilterSheet) {
        RegionCityFilterSheet(
            filterState = filterState,
            onSelectRegion = viewModel::selectRegion,
            onSelectMajorCity = viewModel::selectMajorCity,
            onSelectListingType = viewModel::selectListingType,
            onSelectRadiusKm = viewModel::selectRadiusKm,
            onClearFilters = viewModel::clearFilters,
            onDismiss = { showFilterSheet = false }
        )
    }

    accountPromptFeature?.let { featureName ->
        AccountRequiredDialog(
            featureName = featureName,
            onCreateAccount = {
                accountPromptFeature = null
                onRequestSignIn()
            },
            onDismiss = { accountPromptFeature = null }
        )
    }
}
