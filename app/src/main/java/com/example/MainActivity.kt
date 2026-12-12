package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.OnboardingPreferences
import com.example.core.attemptAutoSignIn
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOut
import com.example.data.AiStudioSpec
import com.example.data.PlanTier
import com.example.data.StudioCatalog
import com.example.ui.components.MainTab
import com.example.ui.components.RsBottomNavigationBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateStudioScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LearningAcademyDialog
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.SecurityCenterScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudioWorkspaceScreen
import com.example.ui.screens.SubscriptionPlansDialog
import com.example.ui.theme.PureBlack
import com.example.ui.theme.RsEditorTheme
import com.example.ui.viewmodel.ResourceState
import com.example.ui.viewmodel.RsEditorViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private sealed interface ActiveOverlayScreen {
    data object None : ActiveOverlayScreen
    data class StudioWorkspace(val studio: AiStudioSpec, val initialPrompt: String?) : ActiveOverlayScreen
    data object Notifications : ActiveOverlayScreen
    data object SecurityCenter : ActiveOverlayScreen
    data object EditProfile : ActiveOverlayScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            RsEditorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PureBlack
                ) {
                    RsEditorRootApp()
                }
            }
        }
    }
}

@Composable
private fun RsEditorRootApp(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val onboardingPrefs = remember(context) { OnboardingPreferences(context.applicationContext) }
    val onboardingCompleted by onboardingPrefs.onboardingCompleted.collectAsStateWithLifecycle(initialValue = null)

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var forceOnboarding by rememberSaveable { mutableStateOf(false) }

    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        val credentialManager = CredentialManager.create(context)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    when {
        showSplash -> {
            SplashScreen(onSplashFinished = { showSplash = false })
        }
        forceOnboarding || onboardingCompleted == false -> {
            OnboardingScreen(
                onComplete = {
                    forceOnboarding = false
                    scope.launch { onboardingPrefs.setOnboardingCompleted(true) }
                }
            )
        }
        currentUser == null -> {
            AuthScreen(
                onAuthSuccess = {},
                onReplayOnboarding = { forceOnboarding = true }
            )
        }
        else -> {
            val user = currentUser!!
            key(user.uid) {
                AuthenticatedWorkspace(
                    userId = user.uid,
                    userEmail = user.email,
                    onInitProfile = { vm -> vm.ensureInitialProfile(user) }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedWorkspace(
    userId: String,
    userEmail: String?,
    onInitProfile: (RsEditorViewModel) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: RsEditorViewModel = viewModel(
        key = userId,
        factory = RsEditorViewModel.provideFactory(
            databaseId = context.getString(R.string.firestore_database_id),
            currentUserId = userId,
            filesDir = context.filesDir
        )
    )

    LaunchedEffect(userId) {
        onInitProfile(viewModel)
    }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val charactersState by viewModel.charactersState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val studioGenState by viewModel.studioGenState.collectAsStateWithLifecycle()
    val promptAssistState by viewModel.promptAssistState.collectAsStateWithLifecycle()
    val actionBanner by viewModel.actionBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionBanner) {
        actionBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var galleryInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var activeOverlay by remember { mutableStateOf<ActiveOverlayScreen>(ActiveOverlayScreen.None) }
    var skippedInitialSetup by rememberSaveable(userId) { mutableStateOf(false) }
    var showPlansDialog by remember { mutableStateOf(false) }
    var showAcademyDialog by remember { mutableStateOf(false) }

    val profile = (profileState as? ResourceState.Success)?.data
    val projects = (projectsState as? ResourceState.Success)?.data.orEmpty()
    val characters = (charactersState as? ResourceState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? ResourceState.Success)?.data.orEmpty()
    val unreadCount = notifications.count { it.unread }

    val performSignOut: () -> Unit = {
        signOut(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = {}
        )
    }

    val openStudio: (AiStudioSpec, String?) -> Unit = { studio, prompt ->
        viewModel.resetStudioGeneration()
        activeOverlay = ActiveOverlayScreen.StudioWorkspace(studio, prompt)
    }

    // First-time Creator Profile Setup gate after login
    val needsProfileSetup = profile != null && !profile.profileComplete && !skippedInitialSetup

    if (needsProfileSetup) {
        ProfileSetupScreen(
            existingProfile = profile,
            isEditingExisting = false,
            onSaveProfile = { name, handle, bio, avatar ->
                viewModel.saveProfileSetup(name, handle, bio, avatar) {
                    skippedInitialSetup = true
                }
            },
            onBackOrSkip = { skippedInitialSetup = true }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val overlay = activeOverlay) {
            is ActiveOverlayScreen.StudioWorkspace -> {
                StudioWorkspaceScreen(
                    studio = overlay.studio,
                    initialPrompt = overlay.initialPrompt,
                    characters = characters,
                    genState = studioGenState,
                    promptAssistState = promptAssistState,
                    onBack = { activeOverlay = ActiveOverlayScreen.None },
                    onEnhancePrompt = { rawIdea, style, character, onDone ->
                        viewModel.enhancePrompt(overlay.studio, rawIdea, style, character) { result ->
                            onDone(result.enhancedPrompt, result.suggestedTitle)
                        }
                    },
                    onGenerateBlueprint = { prompt, style, character, refBitmap ->
                        viewModel.generateStudioBlueprint(overlay.studio, prompt, style, character, refBitmap)
                    },
                    onGenerateArtwork = { prompt, style, aspect, character, refBitmap ->
                        viewModel.generateStudioArtwork(overlay.studio, prompt, style, aspect, character, refBitmap)
                    },
                    onSaveToGallery = { title, prompt, enhancedPrompt, style ->
                        viewModel.saveCurrentGenerationToGallery(
                            title = title,
                            studio = overlay.studio,
                            prompt = prompt,
                            enhancedPrompt = enhancedPrompt,
                            styleTag = style
                        )
                    }
                )
            }
            is ActiveOverlayScreen.Notifications -> {
                NotificationsScreen(
                    notificationsState = notificationsState,
                    onBack = { activeOverlay = ActiveOverlayScreen.None },
                    onMarkRead = { viewModel.markNotificationRead(it) },
                    onMarkAllRead = { viewModel.markAllNotificationsRead(it) }
                )
            }
            is ActiveOverlayScreen.SecurityCenter -> {
                SecurityCenterScreen(
                    profile = profile,
                    userEmail = userEmail,
                    onBack = { activeOverlay = ActiveOverlayScreen.None },
                    onUpdateSecurity = { alerts, publicProf, aiHist ->
                        viewModel.updateSecuritySettings(alerts, publicProf, aiHist)
                    },
                    onSignOut = performSignOut
                )
            }
            is ActiveOverlayScreen.EditProfile -> {
                ProfileSetupScreen(
                    existingProfile = profile,
                    isEditingExisting = true,
                    onSaveProfile = { name, handle, bio, avatar ->
                        viewModel.saveProfileSetup(name, handle, bio, avatar) {
                            activeOverlay = ActiveOverlayScreen.None
                        }
                    },
                    onBackOrSkip = { activeOverlay = ActiveOverlayScreen.None }
                )
            }
            ActiveOverlayScreen.None -> {
                Scaffold(
                    containerColor = PureBlack,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        RsBottomNavigationBar(
                            selectedTab = selectedTab,
                            onSelectTab = { tab ->
                                if (tab == MainTab.GALLERY) galleryInitialTab = 0
                                selectedTab = tab
                            },
                            onCentralCreateClick = {
                                openStudio(StudioCatalog.findById("image_generator"), null)
                            }
                        )
                    }
                ) { innerPadding ->
                    when (selectedTab) {
                        MainTab.HOME -> {
                            HomeDashboardScreen(
                                profile = profile,
                                unreadNotificationCount = unreadCount,
                                projectCount = projects.size,
                                onOpenStudio = openStudio,
                                onOpenCreateTab = { selectedTab = MainTab.CREATE },
                                onOpenCharacters = {
                                    galleryInitialTab = 1
                                    selectedTab = MainTab.GALLERY
                                },
                                onOpenNotifications = { activeOverlay = ActiveOverlayScreen.Notifications },
                                onOpenSecurityCenter = { activeOverlay = ActiveOverlayScreen.SecurityCenter },
                                onOpenAcademy = { showAcademyDialog = true },
                                contentPadding = innerPadding
                            )
                        }
                        MainTab.CREATE -> {
                            CreateStudioScreen(
                                characters = characters,
                                onSelectStudio = openStudio,
                                onOpenCharacters = {
                                    galleryInitialTab = 1
                                    selectedTab = MainTab.GALLERY
                                },
                                contentPadding = innerPadding
                            )
                        }
                        MainTab.GALLERY -> {
                            GalleryScreen(
                                projectsState = projectsState,
                                charactersState = charactersState,
                                initialTabIndex = galleryInitialTab,
                                onToggleFavorite = { viewModel.toggleFavoriteProject(it) },
                                onDeleteProject = { viewModel.deleteProject(it) },
                                onRemixInStudio = { studio, prompt -> openStudio(studio, prompt) },
                                onCreateCharacter = { name, arch, app, pers, style, story ->
                                    viewModel.saveCharacter(name, arch, app, pers, style, story)
                                },
                                onDeleteCharacter = { viewModel.deleteCharacter(it) },
                                onOpenCreateTab = { selectedTab = MainTab.CREATE },
                                contentPadding = innerPadding
                            )
                        }
                        MainTab.PROFILE -> {
                            ProfileScreen(
                                profile = profile,
                                userEmail = userEmail,
                                projectCount = projects.size,
                                characterCount = characters.size,
                                unreadNotificationCount = unreadCount,
                                onEditProfile = { activeOverlay = ActiveOverlayScreen.EditProfile },
                                onOpenNotifications = { activeOverlay = ActiveOverlayScreen.Notifications },
                                onOpenSecurityCenter = { activeOverlay = ActiveOverlayScreen.SecurityCenter },
                                onOpenPlans = { showPlansDialog = true },
                                onOpenAcademy = { showAcademyDialog = true },
                                onSignOut = performSignOut,
                                contentPadding = innerPadding
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPlansDialog) {
        SubscriptionPlansDialog(
            currentTier = profile?.tierEnum ?: PlanTier.FREE,
            onSelectTier = { tier -> viewModel.selectPlanTier(tier) },
            onDismiss = { showPlansDialog = false }
        )
    }

    if (showAcademyDialog) {
        LearningAcademyDialog(onDismiss = { showAcademyDialog = false })
    }
}
