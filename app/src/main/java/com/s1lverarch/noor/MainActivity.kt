package com.s1lverarch.noor

import com.s1lverarch.noor.ui.screens.AboutScreen
import com.s1lverarch.noor.domain.model.AppLanguage
import com.s1lverarch.noor.domain.model.ThemeMode
import com.s1lverarch.noor.ui.screens.SettingsScreen
import com.s1lverarch.noor.ui.components.PillTab
import com.s1lverarch.noor.ui.components.PillBottomBar
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.saveable.rememberSaveable
import com.s1lverarch.noor.ui.components.NoorSplash
import com.s1lverarch.noor.ui.theme.Ink
import com.s1lverarch.noor.ui.glass.SquareBottomBar
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import android.app.UiModeManager
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.s1lverarch.noor.data.local.QuranSeedData
import com.s1lverarch.noor.media.NoorAudioController
import com.s1lverarch.noor.ui.NoorViewModel
import com.s1lverarch.noor.ui.components.FloatingAudioMiniBar
import com.s1lverarch.noor.ui.components.NoorAmbientBackdrop
import com.s1lverarch.noor.ui.screens.LiveTvScreen
import com.s1lverarch.noor.ui.screens.MosqueTvScreen
import com.s1lverarch.noor.ui.screens.PrayerHomeScreen
import com.s1lverarch.noor.ui.screens.QiblaScreen
import com.s1lverarch.noor.ui.screens.QuranScreen
import com.s1lverarch.noor.ui.screens.SettingsSheet
import com.s1lverarch.noor.ui.screens.TasbihScreen
import com.s1lverarch.noor.ui.theme.LocalNoorGlass
import com.s1lverarch.noor.ui.theme.NoorTheme
import com.s1lverarch.noor.ui.motion.NoorMotion
import com.s1lverarch.noor.ui.components.SpinIcon
import com.s1lverarch.noor.ui.screens.MoreScreen

object NoorRoutes {
  const val PRAYER = "prayer"
  const val QURAN = "quran"
  const val QIBLA = "qibla"
  const val TASBIH = "tasbih"
  const val LIVE = "live"
  const val SETTINGS = "settings"
  const val ABOUT = "about"
  const val MORE = "more"
}

private data class NavTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val noorTabs =
  listOf(
    NavTab(NoorRoutes.PRAYER, R.string.nav_prayer, Icons.Filled.AccessTimeFilled, Icons.Outlined.AccessTime, "nav_prayer"),
    NavTab(NoorRoutes.QURAN, R.string.nav_quran, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_quran"),
    NavTab(NoorRoutes.TASBIH, R.string.nav_athkar, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_athkar"),
    NavTab(NoorRoutes.MORE, R.string.nav_more, Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz, "nav_more"),
    NavTab(NoorRoutes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings"),
  )

class MainActivity : AppCompatActivity() {

  override fun onNewIntent(intent: android.content.Intent) {
    super.onNewIntent(intent)
    intent.getStringExtra(com.s1lverarch.noor.updates.UpdateInstaller.EXTRA_UPDATE_APK)?.let { url ->
      Thread { com.s1lverarch.noor.updates.UpdateInstaller.downloadAndInstall(this, url) }.start()
    }
  }

  private val viewModel: NoorViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Launch-time update check, at most every six hours. Tapping the notification installs.
    intent?.getStringExtra(com.s1lverarch.noor.updates.UpdateInstaller.EXTRA_UPDATE_APK)?.let { url ->
      Thread { com.s1lverarch.noor.updates.UpdateInstaller.downloadAndInstall(this, url) }.start()
    }
    val updatePrefs = getSharedPreferences("noor_updates", MODE_PRIVATE)
    if (!com.s1lverarch.noor.updates.UpdateInstaller.isInstalledFromFdroid(this) &&
      System.currentTimeMillis() - updatePrefs.getLong("last_check", 0L) > 6L * 60 * 60 * 1000) {
      updatePrefs.edit().putLong("last_check", System.currentTimeMillis()).apply()
      Thread {
        val result = com.s1lverarch.noor.updates.UpdateChecker.check(
          com.s1lverarch.noor.updates.UpdateInstaller.versionName(this)
        )
        if (result is com.s1lverarch.noor.updates.UpdateResult.Available) {
          com.s1lverarch.noor.updates.UpdateInstaller.notifyUpdate(this, result.info)
        }
      }.start()
    }
    enableEdgeToEdge()

    val uiModeManager = getSystemService(UI_MODE_SERVICE) as? UiModeManager
    val isTelevision =
      uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION

    setContent {
      val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
      val prayerState by viewModel.prayerUiState.collectAsStateWithLifecycle()
      val compassReading by viewModel.compassReading.collectAsStateWithLifecycle()
      val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
      val surahState by viewModel.surahContentState.collectAsStateWithLifecycle()
      val surahQuery by viewModel.surahQuery.collectAsStateWithLifecycle()
      val isDetectingLocation by viewModel.isDetectingLocation.collectAsStateWithLifecycle()
      val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
      val audioState by NoorAudioController.state.collectAsStateWithLifecycle()

      var isMosqueTvMode by rememberSaveable { mutableStateOf(isTelevision) }
      val showSettings = false // old swipe-up sheet retired; Settings is a tab

      NoorTheme(
        themeMode = prefs.themeMode,
        dynamicColor = prefs.dynamicColor,
        uiScale = prefs.uiScale,
        textScale = prefs.textScale,
        arabicFace = prefs.fontChoice == "plex",
        blurLevel = prefs.blurLevel,
        glassOpacity = prefs.glassOpacity,
        accentArgb = prefs.accentArgb,
      ) {
        var splashDone by rememberSaveable { mutableStateOf(false) }
        if (!splashDone) {
          NoorSplash { splashDone = true }
        } else if (isMosqueTvMode) {
          MosqueTvScreen(
            prayerState = prayerState,
            prefs = prefs,
            audioState = audioState,
            onToggleAmbientQuran = {
              if (audioState.isVisible) {
                NoorAudioController.togglePlayPause()
              } else {
                viewModel.playSurahMp3(this@MainActivity, QuranSeedData.allSurahs.first())
              }
            },
            onExit = { isMosqueTvMode = false },
          )
        } else {
          NoorMainApp(
            viewModel = viewModel,
            onOpenMosqueTv = { isMosqueTvMode = true },
            onOpenSettings = {},
            statusMessage = statusMessage,
            onClearStatus = viewModel::clearStatusMessage,
          )
        }

        if (showSettings) {
          SettingsSheet(
            prefs = prefs,
            onDismiss = { showSettings = false },
            onSelectLanguage = viewModel::setLanguage,
            onSelectMethod = viewModel::setCalculationMethod,
            onSelectMadhab = viewModel::setMadhab,
            onSelectAdhanSound = viewModel::setAdhanSound,
            onSelectReminderOffset = viewModel::setReminderOffset,
            onSetIqamahOffset = viewModel::setIqamahOffset,
            onSetMosqueName = viewModel::setMosqueName,
            onSetThemeMode = viewModel::setThemeMode,
            onSetDynamicColor = viewModel::setDynamicColor,
            onSetUiScale = viewModel::setUiScale,
            onSetTextScale = viewModel::setTextScale,
            onSetFontChoice = viewModel::setFontChoice,
            onTestAdhan = { viewModel.testAdhanNotification(this@MainActivity) },
          )
        }
      }
    }
  }
}

@Composable
private fun NoorMainApp(
  viewModel: NoorViewModel,
  onOpenMosqueTv: () -> Unit,
  onOpenSettings: () -> Unit,
  statusMessage: String?,
  onClearStatus: () -> Unit,
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: NoorRoutes.PRAYER
  val snackbarHostState = remember { SnackbarHostState() }

  val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
  val prayerState by viewModel.prayerUiState.collectAsStateWithLifecycle()
  val compassReading by viewModel.compassReading.collectAsStateWithLifecycle()
  val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
  val surahState by viewModel.surahContentState.collectAsStateWithLifecycle()
  val surahQuery by viewModel.surahQuery.collectAsStateWithLifecycle()
  val isDetectingLocation by viewModel.isDetectingLocation.collectAsStateWithLifecycle()
  val audioState by NoorAudioController.state.collectAsStateWithLifecycle()
  val glass = LocalNoorGlass.current
  val context = androidx.compose.ui.platform.LocalContext.current

  LaunchedEffect(statusMessage) {
    if (statusMessage != null) {
      snackbarHostState.showSnackbar(statusMessage)
      onClearStatus()
    }
  }

  NoorAmbientBackdrop {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 600.dp

      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
          if (!useNavRail) {
            Column(modifier = Modifier.navigationBarsPadding()) {
              FloatingAudioMiniBar(
                audioState = audioState,
                onTogglePlayPause = NoorAudioController::togglePlayPause,
                onCycleSpeed = NoorAudioController::cycleSpeed,
                onClose = NoorAudioController::stopAndHide,
              )
              PillBottomBar(
                items = noorTabs.map { PillTab(it.route, it.labelRes, it.selectedIcon, it.unselectedIcon) },
                selectedRoute = currentRoute,
                onSelect = { tab ->
                  if (tab.route == NoorRoutes.SETTINGS) {
                    navController.navigate(NoorRoutes.SETTINGS) { launchSingleTop = true; restoreState = true }
                  } else {
                    navController.navigate(tab.route) {
                      popUpTo(navController.graph.startDestinationId) { saveState = true }
                      launchSingleTop = true
                      restoreState = true
                    }
                  }
                },
              )
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (useNavRail) {
            NavigationRail(
              containerColor = glass.glassFillElevated,
              modifier = Modifier.fillMaxHeight(),
            ) {
              noorTabs.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationRailItem(
                  selected = selected,
                  onClick = {
                    if (tab.route == NoorRoutes.SETTINGS) {
                      navController.navigate(NoorRoutes.SETTINGS) { launchSingleTop = true; restoreState = true }
                    } else navController.navigate(tab.route) {
                      popUpTo(navController.graph.startDestinationId) { saveState = true }
                      launchSingleTop = true
                      restoreState = true
                    }
                  },
                  icon = {
                    SpinIcon(selected = selected) {
                      Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = stringResource(tab.labelRes),
                      )
                    }
                  },
                  label = { Text(stringResource(tab.labelRes)) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }

          Column(modifier = Modifier.weight(1f).fillMaxSize()) {
            if (useNavRail && audioState.isVisible) {
              FloatingAudioMiniBar(
                audioState = audioState,
                onTogglePlayPause = NoorAudioController::togglePlayPause,
                onCycleSpeed = NoorAudioController::cycleSpeed,
                onClose = NoorAudioController::stopAndHide,
              )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
              NavHost(
                navController = navController,
                startDestination = NoorRoutes.PRAYER,
                enterTransition = { NoorMotion.TabEnter },
                exitTransition = { NoorMotion.TabExit },
                popEnterTransition = { NoorMotion.TabEnter },
                popExitTransition = { NoorMotion.TabExit },
              ) {
                composable(NoorRoutes.PRAYER) {
                  PrayerHomeScreen(
                    prayerState = prayerState,
                    prefs = prefs,
                    isDetectingLocation = isDetectingLocation,
                    onDetectLocation = { viewModel.detectLocation(context) },
                    onSelectCity = viewModel::selectCity,
                    onTogglePrayerNotif = viewModel::setPrayerNotification,
                    onCycleDailyVerse = viewModel::cycleDailyVerse,
                    onOpenMosqueTv = onOpenMosqueTv,
                    onOpenSettings = { navController.navigate(NoorRoutes.SETTINGS) { launchSingleTop = true; restoreState = true } },
                    onNavigateToQibla = {
                      navController.navigate(NoorRoutes.QIBLA) { launchSingleTop = true }
                    },
                  )
                }
                composable(NoorRoutes.QURAN) {
                  QuranScreen(
                    prefs = prefs,
                    surahQuery = surahQuery,
                    surahContentState = surahState,
                    bookmarks = bookmarks,
                    onQueryChange = viewModel::updateSurahQuery,
                    onOpenSurah = viewModel::openSurah,
                    onCloseSurah = viewModel::closeSurah,
                    onPlaySurahMp3 = { surah -> viewModel.playSurahMp3(context, surah) },
                    onPlayAyahMp3 = { surah, ayahNum ->
                      viewModel.playAyahMp3(context, surah, ayahNum)
                    },
                    onToggleBookmark = viewModel::toggleBookmark,
                    onSelectReciter = viewModel::setReciter,
                    onFontScaleChange = viewModel::setArabicFontScale,
                    onToggleTranslation = viewModel::setShowTranslation,
                  )
                }
                composable(NoorRoutes.QIBLA) {
                  QiblaScreen(prefs = prefs, compassReading = compassReading)
                }
                composable(NoorRoutes.TASBIH) {
                  TasbihScreen(
                    prefs = prefs,
                    onIncrement = viewModel::incrementTasbih,
                    onReset = viewModel::resetTasbih,
                    onSetTarget = viewModel::setTasbihTarget,
                    onSelectDhikr = viewModel::selectDhikr,
                  )
                }
                composable(NoorRoutes.SETTINGS) {
                  SettingsScreen(
                    darkMode = prefs.themeMode == ThemeMode.DARK,
                    onDarkModeChange = { viewModel.setThemeMode(if (it) ThemeMode.DARK else ThemeMode.LIGHT) },
                    languageName = prefs.language.nativeName,
                    languages = AppLanguage.entries,
                    selectedLanguage = prefs.language,
                    onLanguageChange = viewModel::setLanguage,
                    onOpenMethod = {},
                    onOpenLocation = {},
                    onOpenNotifications = {},
                    onOpenAbout = { navController.navigate(NoorRoutes.ABOUT) { launchSingleTop = true } },
                    blurLevel = prefs.blurLevel,
                    onBlurChange = viewModel::setBlurLevel,
                    glassOpacity = prefs.glassOpacity,
                    onOpacityChange = viewModel::setGlassOpacity,
                    accentArgb = prefs.accentArgb,
                    onAccentChange = viewModel::setAccentArgb,
                    materialYou = prefs.dynamicColor,
                    onMaterialYouChange = viewModel::setDynamicColor,
                  )
                }
                composable(NoorRoutes.ABOUT) {
                  AboutScreen(onBack = { navController.popBackStack() })
                }
                composable(NoorRoutes.MORE) {
                  MoreScreen(
                    onOpenQibla = { navController.navigate(NoorRoutes.QIBLA) { launchSingleTop = true } },
                    onOpenLive = { navController.navigate(NoorRoutes.LIVE) { launchSingleTop = true } },
                    onOpenMosqueTv = onOpenMosqueTv,
                  )
                }
                composable(NoorRoutes.LIVE) {
                  LiveTvScreen(onOpenMosqueTv = onOpenMosqueTv)
                }
              }
            }
          }
        }
      }
    }
  }
}
