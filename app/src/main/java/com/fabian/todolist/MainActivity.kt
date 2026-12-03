package com.fabian.todolist

import android.os.Bundle
import android.os.Build
import android.content.Intent
import com.fabian.todolist.data.Task
import java.util.UUID
import kotlinx.coroutines.launch
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.fabian.todolist.ui.TaskScreen
import com.fabian.todolist.ui.TaskViewModel
import com.fabian.todolist.ui.SettingsViewModel
import com.fabian.todolist.ui.theme.FabiToDoTheme

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fabian.todolist.ui.AuthViewModel
import com.fabian.todolist.ui.theme.LocalDateFormat
import com.fabian.todolist.ui.theme.LocalTimeFormat

import android.content.Context
import android.content.ContextWrapper
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.content.ContextCompat

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    installSplashScreen()
    // Apply language on startup using modern AppCompat API
    val prefs = getSharedPreferences("fabitodo_preferences", MODE_PRIVATE)
    val savedLang = prefs.getString("app_locale", "system") ?: "system"
    
    if (savedLang != "system") {
      try {
        val appLocale = androidx.core.os.LocaleListCompat.forLanguageTags(savedLang)
        androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(appLocale)
      } catch (e: Exception) {
        android.util.Log.e("MainActivity", "Error setting locale using AppCompatDelegate", e)
      }
    }

    super.onCreate(savedInstanceState)
    com.fabian.todolist.util.configureAppCheck(this, intent)

    enableEdgeToEdge()
    setContent {
      val viewModel: TaskViewModel = hiltViewModel()
      val settingsViewModel: SettingsViewModel = hiltViewModel()
      
      val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
      androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START) {
                viewModel.onAppForegroundStateChanged(true)
            } else if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                viewModel.onAppForegroundStateChanged(false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
      }

      // Handle intent if it carries shared text or a notification tap.
      // We wrap the intent in a MutableState so onNewIntent can re-trigger the
      // LaunchedEffect — previously the effect was keyed on the activity's
      // intent property which Compose does not observe.
      val intentState = remember { androidx.compose.runtime.mutableStateOf(intent) }
      currentIntentHolder = intentState
      androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { currentIntentHolder = null }
      }
      val currentIntent by intentState
      LaunchedEffect(currentIntent) {
        handleIntent(currentIntent, viewModel)
      }
      val accentColor by settingsViewModel.themeAccent.collectAsStateWithLifecycle()
      val themeDark by settingsViewModel.themeDark.collectAsStateWithLifecycle()

      // CORRECCIÓN: aplicar el idioma en caliente también cuando llega por
      // sincronización remota. Antes solo se aplicaba al cambiarlo localmente o al
      // reiniciar la app, así que el idioma sincronizado "parecía no sincronizar".
      val languageCode by settingsViewModel.languageCode.collectAsStateWithLifecycle()
      LaunchedEffect(languageCode) {
        val appLocale = if (languageCode == "system") {
          androidx.core.os.LocaleListCompat.getEmptyLocaleList()
        } else {
          androidx.core.os.LocaleListCompat.forLanguageTags(languageCode)
        }
        if (androidx.appcompat.app.AppCompatDelegate.getApplicationLocales() != appLocale) {
          androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(appLocale)
        }
      }

      // CORRECCIÓN: reprogramar el recordatorio rápido cuando cambia el intervalo
      // (local o remotamente). Antes solo se reprogramaba al reiniciar la app.
      val quickAddInterval by settingsViewModel.quickAddNotificationInterval.collectAsStateWithLifecycle()
      var lastScheduledInterval by rememberSaveable { mutableStateOf<String?>(null) }
      LaunchedEffect(quickAddInterval) {
        val shouldReplace = lastScheduledInterval != null && lastScheduledInterval != quickAddInterval
        com.fabian.todolist.util.QuickAddNotificationHelper.schedulePeriodicReminders(
          context = this@MainActivity,
          intervalCode = quickAddInterval,
          replaceExisting = shouldReplace
        )
        lastScheduledInterval = quickAddInterval
      }

      val dateFormat by settingsViewModel.dateFormat.collectAsStateWithLifecycle()
      val timeFormat by settingsViewModel.timeFormat.collectAsStateWithLifecycle()
      val requireBiometrics by settingsViewModel.requireBiometrics.collectAsStateWithLifecycle()
      val secureScreenMode by settingsViewModel.secureScreenMode.collectAsStateWithLifecycle()

      FabiToDoTheme(
        selectedColor = accentColor,
        selectedDarkTheme = themeDark
      ) {
        CompositionLocalProvider(
          LocalDateFormat provides dateFormat,
          LocalTimeFormat provides timeFormat
        ) {
          val authViewModel: AuthViewModel = hiltViewModel()
          val context = LocalContext.current
          val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

          val localPrefs = remember { context.getSharedPreferences("fabitodo_preferences", android.content.Context.MODE_PRIVATE) }
          var hasPromptedSignIn by remember { mutableStateOf(localPrefs.getBoolean("has_prompted_google_signin", false)) }
          var hasCompletedFirstLaunch by remember { mutableStateOf(localPrefs.getBoolean("has_completed_first_launch", false)) }
          var hasCompletedQuickConfig by rememberSaveable {
            mutableStateOf(localPrefs.getBoolean("quick_config_completed", false))
          }

          val coroutineScope = rememberCoroutineScope()
          val navController = rememberNavController()
          val transition = remember { com.fabian.todolist.ui.PixelTransitionState() }

          LaunchedEffect(hasCompletedQuickConfig) {
            if (hasCompletedQuickConfig) {
              kotlinx.coroutines.delay(1450)
              transition.dismiss()
            }
          }

          LaunchedEffect(currentUser, transition.running.value, requireBiometrics, hasCompletedQuickConfig) {
            if (hasCompletedQuickConfig && !transition.running.value && !requireBiometrics && currentUser == null && !hasPromptedSignIn) {
              hasPromptedSignIn = true
              localPrefs.edit().putBoolean("has_prompted_google_signin", true).apply()
              authViewModel.signInWithGoogle(context)
            }
          }
          val appContent: @Composable () -> Unit = {
            NavHost(
              navController = navController,
              startDestination = "home",
              modifier = Modifier.fillMaxSize(),
              enterTransition = { fadeIn(animationSpec = tween(380, easing = FastOutSlowInEasing)) + slideInHorizontally(initialOffsetX = { it / 5 }, animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.8f)) },
              exitTransition = { fadeOut(animationSpec = tween(280)) + slideOutHorizontally(targetOffsetX = { -it / 5 }, animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.8f)) },
              popEnterTransition = { fadeIn(animationSpec = tween(380, easing = FastOutSlowInEasing)) + slideInHorizontally(initialOffsetX = { -it / 5 }, animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.8f)) },
              popExitTransition = { fadeOut(animationSpec = tween(280)) + slideOutHorizontally(targetOffsetX = { it / 5 }, animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.8f)) }
            ) {
              composable("home") {
                TaskScreen(
                  viewModel = viewModel,
                  settingsViewModel = settingsViewModel,
                  authViewModel = authViewModel,
                  onNavigateToGoogleLogin = {
                    authViewModel.signInWithGoogle(context)
                  },
                  modifier = Modifier.fillMaxSize()
                )
              }
            }
          }

          Box(modifier = Modifier.fillMaxSize()) {
            val isRunning = transition.running.value

            Box(
              modifier = Modifier
                .fillMaxSize()
                .then(
                  if (isRunning) {
                    Modifier.graphicsLayer {
                      val t = transition.progress.value
                      alpha = 1f
                      scaleX = com.fabian.todolist.ui.lerp(0.985f, 1f, t)
                      scaleY = com.fabian.todolist.ui.lerp(0.985f, 1f, t)
                    }
                  } else Modifier
                )
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
            ) {
              LaunchedEffect(secureScreenMode) {
                if (secureScreenMode) {
                  window.setFlags(
                    android.view.WindowManager.LayoutParams.FLAG_SECURE,
                    android.view.WindowManager.LayoutParams.FLAG_SECURE
                  )
                } else {
                  window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                }
              }
              com.fabian.todolist.ui.components.BiometricAuthOverlay(requireBiometrics = requireBiometrics) {
                appContent()
              }
            }

            val completeQuickConfig: () -> Unit = {
              localPrefs.edit()
                .putBoolean("quick_config_completed", true)
                .putBoolean("has_completed_first_launch", true)
                .apply()
              hasCompletedFirstLaunch = true
              hasCompletedQuickConfig = true
              settingsViewModel.setOnboardingCompleted(true)
            }

            AnimatedVisibility(
              visible = !isRunning && !hasCompletedQuickConfig,
              enter = fadeIn(animationSpec = tween(280)) + scaleIn(initialScale = 0.97f, animationSpec = tween(280)),
              exit = fadeOut(animationSpec = tween(260)) + scaleOut(targetScale = 1.02f, animationSpec = tween(260))
            ) {
              com.fabian.todolist.ui.QuickConfigScreen(
                settingsViewModel = settingsViewModel,
                authViewModel = authViewModel,
                isRevisit = false,
                onFinish = completeQuickConfig,
                onSkip = completeQuickConfig
              )
            }

            if (isRunning) {
              com.fabian.todolist.ui.PixelSplashScene(
                t = transition.progress.value,
                isFirstLaunch = !hasCompletedQuickConfig,
                onStartClick = {
                  localPrefs.edit().putBoolean("has_completed_first_launch", true).apply()
                  hasCompletedFirstLaunch = true
                  coroutineScope.launch {
                    transition.dismiss()
                  }
                }
              )
            }
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    // Forward the new intent to the Composable layer so LaunchedEffect
    // re-fires. Without this, ACTION_SEND / ACTION_ADD_TASK arriving while
    // the app is already open were silently dropped.
    currentIntentHolder?.value = intent
  }

  // Holds a reference to the Compose-side MutableState<Intent> so onNewIntent
  // can update it. Set in setContent, cleared on dispose.
  private var currentIntentHolder: androidx.compose.runtime.MutableState<Intent?>? = null

  private fun handleIntent(intent: Intent?, viewModel: TaskViewModel? = null) {
    if (intent == null) return

    if (intent.action == "com.fabian.todolist.ACTION_ADD_TASK") {
      viewModel?.setShouldShowAddDialog(true)
      intent.action = null
      return
    }

    if (intent.action == Intent.ACTION_VIEW) {
      val title = intent.getStringExtra("title")
      val description = intent.getStringExtra("description")

      if (!title.isNullOrEmpty()) {
         viewModel?.setPrefilledTask(
           Task(
             title = title,
             description = description ?: "",
             category = getString(R.string.category_general)
           )
         )
         intent.action = null
         return
      }
    }

    if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
      intent.getStringExtra(Intent.EXTRA_TEXT)?.let { sharedText ->
        viewModel?.setPrefilledTask(
          Task(
            title = sharedText.take(50),
            description = if (sharedText.length > 50) sharedText else "",
            category = getString(R.string.category_general)
          )
        )
      }
      // Consume the intent action so it doesn't get processed again on recomposition/restart
      intent.action = null
      return
    }

    if (intent.action == ACTION_OPEN_UPDATES) {
      viewModel?.requestOpenSettings(com.fabian.todolist.ui.SettingsDestinations.UPDATES)
      intent.action = null
      return
    }

    if (intent.action == ACTION_OPEN_CHANGELOG) {
      viewModel?.requestOpenSettings(com.fabian.todolist.ui.SettingsDestinations.CHANGELOG)
      intent.action = null
      return
    }

    // Tapping a reminder notification opens MainActivity with NOTIFICATION_TASK_ID extra.
    // Surface the requested task id to the ViewModel so the UI can scroll to it / open edit.
    val notificationTaskId = intent.getIntExtra("NOTIFICATION_TASK_ID", -1)
    if (notificationTaskId != -1) {
      viewModel?.setPendingTaskIdFromNotification(notificationTaskId)
      intent.removeExtra("NOTIFICATION_TASK_ID")
    }
  }

  companion object {
    const val ACTION_OPEN_UPDATES = "com.fabian.todolist.ACTION_OPEN_UPDATES"
    const val ACTION_OPEN_CHANGELOG = "com.fabian.todolist.ACTION_OPEN_CHANGELOG"
  }
}
