package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.AiTutorRepository
import com.example.data.firebase.KognisiaRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutUser
import com.example.data.model.QuestionMasteryDoc
import com.example.data.model.UiState
import com.example.data.preferences.DisplayPreferences
import com.example.data.preferences.ThemePreferencesRepository
import com.example.ui.KognisiaViewModel
import com.example.ui.SocialAndAiViewModel
import com.example.ui.components.AuthWelcomeScreen
import com.example.ui.components.KognisiaBottomBar
import com.example.ui.components.KognisiaTopUtilityBar
import com.example.ui.components.LiquidCanvasBackground
import com.example.ui.components.MainNavTab
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AkunScreen
import com.example.ui.screens.BerandaScreen
import com.example.ui.screens.CbtExamScreen
import com.example.ui.screens.LatihanScreen
import com.example.ui.screens.MateriScreen
import com.example.ui.screens.MedsosScreen
import com.example.ui.screens.PengaturanScreen
import com.example.ui.screens.ProgresScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.TryoutScreen
import com.example.ui.theme.KognisiaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val ROUTE_CBT = "cbt"
private const val ROUTE_REVIEW = "review"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_AI = "ai_tutor"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Configure Firebase App Check before any Firebase or ViewModel operations.
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      val context = LocalContext.current
      val scope = rememberCoroutineScope()
      val prefsRepository = remember { ThemePreferencesRepository(context.applicationContext) }
      val repository = remember { KognisiaRepository(context.applicationContext) }
      val credentialManager = remember { CredentialManager.create(context.applicationContext) }

      val displayPrefs by
        prefsRepository.displayPreferences.collectAsStateWithLifecycle(
          initialValue = DisplayPreferences()
        )
      var currentUser by remember { mutableStateOf<FirebaseUser?>(null) }
      var authLoading by remember { mutableStateOf(false) }
      var authError by remember { mutableStateOf<String?>(null) }

      LaunchedEffect(Unit) {
        // Yield until the first frame is drawn so SurfaceSyncGroup completes promptly.
        withFrameNanos { }
        val authInstance = withContext(Dispatchers.IO) { Firebase.auth }
        currentUser = authInstance.currentUser
        launch(Dispatchers.IO) { repository.warmUp() }

        launch {
          authInstance.authStateFlow().collect { user ->
            currentUser = user
          }
        }

        if (authInstance.currentUser == null) {
          delay(250L)
          authLoading = true
          attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
              authLoading = false
              authError = null
            },
            onUnauthenticated = { authLoading = false },
            scope = scope,
          )
        }
      }

      KognisiaTheme(
        darkTheme = displayPrefs.darkMode,
        solidFocusMode = displayPrefs.solidFocusMode,
      ) {
        val user = currentUser
        if (user == null) {
          AuthWelcomeScreen(
            isLoading = authLoading,
            errorMessage = authError,
            onSignInClick = {
              authLoading = true
              authError = null
              onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                  authLoading = false
                  authError = null
                },
                onAuthError = { err ->
                  authLoading = false
                  authError = err
                },
                scope = scope,
                onAuthCancelled = { authLoading = false },
              )
            },
          )
        } else {
          val uid = user.uid
          val displayName =
            user.displayName?.takeIf { it.isNotBlank() }
              ?: user.email?.substringBefore("@")
              ?: "Pejuang UTBK"
          val email = user.email ?: ""
          key(uid) {
            KognisiaAuthenticatedApp(
              currentUserId = uid,
              currentUserDisplayName = displayName,
              currentUserEmail = email,
              displayPrefs = displayPrefs,
              repository = repository,
              prefsRepository = prefsRepository,
              onSignOut = {
                signOutUser(
                  credentialManager = credentialManager,
                  scope = scope,
                )
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun KognisiaAuthenticatedApp(
  currentUserId: String,
  currentUserDisplayName: String,
  currentUserEmail: String,
  displayPrefs: DisplayPreferences,
  repository: KognisiaRepository,
  prefsRepository: ThemePreferencesRepository,
  onSignOut: () -> Unit,
) {
  val viewModel: KognisiaViewModel =
    viewModel(
      key = currentUserId,
      factory = viewModelFactory {
        initializer {
          KognisiaViewModel(
            repository = repository,
            prefsRepository = prefsRepository,
            currentUserId = currentUserId,
          )
        }
      },
    )

  val aiRepository = remember { AiTutorRepository() }
  val socialAndAiViewModel: SocialAndAiViewModel =
    viewModel(
      key = "social_ai_$currentUserId",
      factory = viewModelFactory {
        initializer {
          SocialAndAiViewModel(
            repository = repository,
            aiRepository = aiRepository,
            currentUserId = currentUserId,
            currentUserName = currentUserDisplayName,
          )
        }
      },
    )

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: MainNavTab.BERANDA.route
  val activeTryout by viewModel.activeTryout.collectAsStateWithLifecycle()
  val latestReview by viewModel.latestReview.collectAsStateWithLifecycle()
  val masteryState by viewModel.questionMasteryState.collectAsStateWithLifecycle()

  val masteryDocs: List<QuestionMasteryDoc> =
    when (val s = masteryState) {
      is UiState.Success -> s.data
      else -> emptyList()
    }

  // Handle automatic timer finish during CBT
  LaunchedEffect(activeTryout, latestReview, currentRoute) {
    if (currentRoute == ROUTE_CBT && activeTryout == null) {
      if (latestReview != null) {
        navController.navigate(ROUTE_REVIEW) {
          popUpTo(MainNavTab.TRYOUT.route) { inclusive = false }
          launchSingleTop = true
        }
      } else {
        navController.popBackStack()
      }
    }
  }

  val currentTab =
    MainNavTab.entries.firstOrNull { it.route == currentRoute } ?: MainNavTab.BERANDA
  val showChrome =
    currentRoute != ROUTE_CBT &&
      currentRoute != ROUTE_REVIEW &&
      currentRoute != ROUTE_SETTINGS &&
      currentRoute != ROUTE_AI

  val (topTitle, topSubtitle) =
    when (currentTab) {
      MainNavTab.BERANDA -> "Kognisia SNBT" to "Fundamental → Master UTBK"
      MainNavTab.MATERI -> "Materi UTBK" to "Mode ${displayPrefs.learningMode.title}"
      MainNavTab.LATIHAN -> "Latihan Adaptif" to "Custom Drill Per Subtes"
      MainNavTab.TRYOUT -> "Try Out CBT" to "Mini & Full Blocking Time"
      MainNavTab.STATS -> "Statistik Belajar" to "Analitik Pemahaman Subtes"
      MainNavTab.MEDSOS -> "Medsos Belajar" to "Komunitas Pejuang UTBK"
      MainNavTab.AKUN -> "Akun & Profil" to "Kognisia SNBT"
    }

  fun navigateToTab(tab: MainNavTab) {
    navController.navigate(tab.route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun openSettings() {
    navController.navigate(ROUTE_SETTINGS) { launchSingleTop = true }
  }

  fun openAiTutor() {
    navController.navigate(ROUTE_AI) { launchSingleTop = true }
  }

  LiquidCanvasBackground {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = Color.Transparent,
      topBar = {
        if (showChrome) {
          KognisiaTopUtilityBar(
            title = topTitle,
            subtitle = topSubtitle,
            learningModeBadge = displayPrefs.learningMode.badge,
            darkMode = displayPrefs.darkMode,
            onOpenSettings = { openSettings() },
            onOpenAi = { openAiTutor() },
            onToggleDarkMode = { viewModel.toggleDarkMode(!displayPrefs.darkMode) },
            onOpenAccount = { navigateToTab(MainNavTab.AKUN) },
          )
        }
      },
      bottomBar = {
        if (showChrome) {
          KognisiaBottomBar(
            currentTab = currentTab,
            onSelectTab = { tab -> navigateToTab(tab) },
          )
        }
      },
    ) { innerPadding: PaddingValues ->
      NavHost(
        navController = navController,
        startDestination = MainNavTab.BERANDA.route,
      ) {
        composable(MainNavTab.BERANDA.route) {
          BerandaScreen(
            userName = currentUserDisplayName,
            learningMode = displayPrefs.learningMode,
            viewModel = viewModel,
            contentPadding = innerPadding,
            onNavigateTab = { tab -> navigateToTab(tab) },
            onOpenSettings = { openSettings() },
            onOpenAi = { openAiTutor() },
            onQuickRecoverWeakest = { subtestCode ->
              viewModel.startQuickRecoveryForSubtest(subtestCode, masteryDocs)
              navigateToTab(MainNavTab.LATIHAN)
            },
          )
        }
        composable(MainNavTab.MATERI.route) {
          MateriScreen(
            viewModel = viewModel,
            learningMode = displayPrefs.learningMode,
            contentPadding = innerPadding,
            onOpenSettings = { openSettings() },
          )
        }
        composable(MainNavTab.LATIHAN.route) {
          LatihanScreen(
            viewModel = viewModel,
            contentPadding = innerPadding,
          )
        }
        composable(MainNavTab.TRYOUT.route) {
          TryoutScreen(
            viewModel = viewModel,
            contentPadding = innerPadding,
            onStartTryout = { mode ->
              viewModel.startTryout(mode)
              navController.navigate(ROUTE_CBT) { launchSingleTop = true }
            },
          )
        }
        composable(MainNavTab.STATS.route) {
          ProgresScreen(
            viewModel = viewModel,
            contentPadding = innerPadding,
            onRecoverSubtest = { subtestCode ->
              viewModel.startQuickRecoveryForSubtest(subtestCode, masteryDocs)
              navigateToTab(MainNavTab.LATIHAN)
            },
          )
        }
        composable(MainNavTab.MEDSOS.route) {
          MedsosScreen(
            currentUserId = currentUserId,
            viewModel = socialAndAiViewModel,
            contentPadding = innerPadding,
          )
        }
        composable(MainNavTab.AKUN.route) {
          AkunScreen(
            displayName = currentUserDisplayName,
            email = currentUserEmail,
            learningMode = displayPrefs.learningMode,
            darkMode = displayPrefs.darkMode,
            viewModel = viewModel,
            contentPadding = innerPadding,
            onOpenSettings = { openSettings() },
            onOpenAi = { openAiTutor() },
            onToggleDarkMode = { viewModel.toggleDarkMode(!displayPrefs.darkMode) },
            onSignOut = onSignOut,
          )
        }
        composable(ROUTE_SETTINGS) {
          PengaturanScreen(
            displayPrefs = displayPrefs,
            onSelectLearningMode = { mode -> viewModel.setLearningMode(mode) },
            onToggleDarkMode = { enabled -> viewModel.toggleDarkMode(enabled) },
            onToggleSolidFocus = { enabled -> viewModel.toggleSolidFocusMode(enabled) },
            onBack = { navController.popBackStack() },
          )
        }
        composable(ROUTE_AI) {
          AiTutorScreen(
            viewModel = socialAndAiViewModel,
            onBack = { navController.popBackStack() },
          )
        }
        composable(ROUTE_CBT) {
          CbtExamScreen(
            viewModel = viewModel,
            onTryoutFinished = {
              navController.navigate(ROUTE_REVIEW) {
                popUpTo(MainNavTab.TRYOUT.route) { inclusive = false }
                launchSingleTop = true
              }
            },
            onExitCancelled = {
              navController.popBackStack(MainNavTab.TRYOUT.route, inclusive = false)
            },
          )
        }
        composable(ROUTE_REVIEW) {
          ReviewScreen(
            viewModel = viewModel,
            onBackToTryout = {
              navController.popBackStack(MainNavTab.TRYOUT.route, inclusive = false)
            },
            onPracticeSubtest = { subtestCode ->
              viewModel.startQuickRecoveryForSubtest(subtestCode, masteryDocs)
              navController.popBackStack(MainNavTab.TRYOUT.route, inclusive = false)
              navigateToTab(MainNavTab.LATIHAN)
            },
          )
        }
      }
    }
  }
}
