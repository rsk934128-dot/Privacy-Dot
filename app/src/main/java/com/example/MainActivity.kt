package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.isPaused
import com.example.data.shouldShowForPackage
import com.example.service.IndicatorOverlayView
import com.example.ui.PrivacyDotViewModel
import com.example.ui.components.InAppScreenOverlay
import com.example.ui.screens.AdbLabScreen
import com.example.ui.screens.AdvancedScreen
import com.example.ui.screens.AppFilterScreen
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.SetupWizardScreen
import com.example.ui.screens.ShizukuScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.strings.stringsFor
import com.example.ui.theme.PrivacyDotTheme

private const val ROUTE_MONITOR = "monitor"
private const val ROUTE_CUSTOMIZE = "customize"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_ADVANCED = "advanced"
private const val ROUTE_APP_FILTER = "app_filter"
private const val ROUTE_WATCHLIST = "watchlist"
private const val ROUTE_SHIZUKU = "shizuku"
private const val ROUTE_ADB_LAB = "adb_lab"
private const val ROUTE_SETUP_WIZARD = "setup_wizard"

private data class NavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { PrivacyDotApp() }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyDotApp(viewModel: PrivacyDotViewModel = viewModel()) {
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val monitorState by viewModel.monitorState.collectAsStateWithLifecycle()
  val shizukuState by viewModel.shizukuState.collectAsStateWithLifecycle()
  val accessLogs by viewModel.accessLogs.collectAsStateWithLifecycle()
  val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsStateWithLifecycle()
  val hasOverlayPermission by viewModel.hasOverlayPermission.collectAsStateWithLifecycle()
  val isBatteryUnrestricted by viewModel.isBatteryUnrestricted.collectAsStateWithLifecycle()
  val isWatchdogScheduled by viewModel.isWatchdogScheduled.collectAsStateWithLifecycle()
  val isProbingHardware by viewModel.isProbingHardware.collectAsStateWithLifecycle()
  val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
  val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
  val settingsLoaded by viewModel.settingsLoaded.collectAsStateWithLifecycle()
  val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()

  val context = LocalContext.current
  val strings = remember(settings.language) { stringsFor(settings.language) }
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_MONITOR
  val snackbarHostState = remember { SnackbarHostState() }
  var didAutoOpenWizard by remember { mutableStateOf(false) }

  val systemDark = isSystemInDarkTheme()
  val useDarkTheme =
    when (settings.themeMode) {
      AppThemeMode.DARK -> true
      AppThemeMode.LIGHT -> false
      AppThemeMode.SYSTEM -> systemDark
    }

  LaunchedEffect(settingsLoaded, settings.onboardingCompleted) {
    if (settingsLoaded && !settings.onboardingCompleted && !didAutoOpenWizard) {
      didAutoOpenWizard = true
      navController.navigate(ROUTE_SETUP_WIZARD) {
        launchSingleTop = true
      }
    }
  }

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshSystemPermissions()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(statusToast) {
    val msg = statusToast ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.consumeMessage()
  }

  val tabs =
    listOf(
      NavTab(
        route = ROUTE_MONITOR,
        label = strings.navMonitor,
        selectedIcon = Icons.Filled.Sensors,
        unselectedIcon = Icons.Outlined.Sensors,
        testTag = "nav_monitor",
      ),
      NavTab(
        route = ROUTE_CUSTOMIZE,
        label = strings.navCustomize,
        selectedIcon = Icons.Filled.Palette,
        unselectedIcon = Icons.Outlined.Palette,
        testTag = "nav_customize",
      ),
      NavTab(
        route = ROUTE_HISTORY,
        label = strings.navHistory,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history",
      ),
      NavTab(
        route = ROUTE_ADVANCED,
        label = strings.navAdvanced,
        selectedIcon = Icons.Filled.Terminal,
        unselectedIcon = Icons.Outlined.Terminal,
        testTag = "nav_advanced",
      ),
    )

  val suppressForModernOs =
    settings.autoHideOnModernAndroid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
  val isPausedNow = settings.isPaused()
  val allowedForApp =
    settings.shouldShowForPackage(monitorState.currentForegroundPackage)
  val showInAppCamera =
    settings.masterEnabled &&
      !isPausedNow &&
      settings.cameraEnabled &&
      (monitorState.isTestCameraActive ||
        (!suppressForModernOs && allowedForApp && monitorState.isCameraActive))
  val showInAppMic =
    settings.masterEnabled &&
      !isPausedNow &&
      settings.micEnabled &&
      (monitorState.isTestMicActive ||
        (!suppressForModernOs && allowedForApp && monitorState.isMicActive))
  val inWizard = currentRoute == ROUTE_SETUP_WIZARD

  PrivacyDotTheme(darkTheme = useDarkTheme) {
    Box(modifier = Modifier.fillMaxSize()) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          TopAppBar(
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
              ),
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                // Mini dual-LED hardware emblem
                Box(
                  modifier =
                    Modifier.size(34.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.surface)
                      .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                      modifier =
                        Modifier.size(8.dp)
                          .clip(CircleShape)
                          .background(Color(settings.cameraColorHex))
                    )
                    Box(
                      modifier =
                        Modifier.size(8.dp)
                          .clip(CircleShape)
                          .background(Color(settings.micColorHex))
                    )
                  }
                }
                Column {
                  Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.titleLarge,
                  )
                  Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                  )
                }
              }
            },
            actions = {
              LanguageToggleChip(
                language = settings.language,
                onClick = viewModel::toggleLanguage,
                modifier = Modifier.padding(end = 12.dp),
              )
            },
          )
        },
        bottomBar = {
          if (!useRail && !inWizard) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              windowInsets = WindowInsets.navigationBars,
            ) {
              tabs.forEach { tab ->
                val selected =
                  currentRoute == tab.route ||
                    (tab.route == ROUTE_ADVANCED &&
                      (currentRoute == ROUTE_SHIZUKU ||
                        currentRoute == ROUTE_ADB_LAB ||
                        currentRoute == ROUTE_WATCHLIST))
                NavigationBarItem(
                  selected = selected,
                  onClick = {
                    navController.navigate(tab.route) {
                      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                      launchSingleTop = true
                      restoreState = true
                    }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (useRail && !inWizard) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxHeight(),
            ) {
              Spacer(Modifier.weight(1f))
              tabs.forEach { tab ->
                val selected =
                  currentRoute == tab.route ||
                    (tab.route == ROUTE_ADVANCED &&
                      (currentRoute == ROUTE_SHIZUKU ||
                        currentRoute == ROUTE_ADB_LAB ||
                        currentRoute == ROUTE_WATCHLIST))
                NavigationRailItem(
                  selected = selected,
                  onClick = {
                    navController.navigate(tab.route) {
                      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                      launchSingleTop = true
                      restoreState = true
                    }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
              Spacer(Modifier.weight(1f))
            }
          }

          NavHost(
            navController = navController,
            startDestination = ROUTE_MONITOR,
            modifier = Modifier.weight(1f).fillMaxHeight(),
          ) {
            composable(ROUTE_MONITOR) {
              MonitorScreen(
                strings = strings,
                settings = settings,
                monitorState = monitorState,
                isAccessibilityEnabled = isAccessibilityEnabled,
                hasOverlayPermission = hasOverlayPermission,
                isBatteryUnrestricted = isBatteryUnrestricted,
                isProbingHardware = isProbingHardware,
                onToggleMaster = viewModel::setMasterEnabled,
                onToggleCamera = viewModel::setCameraEnabled,
                onToggleMic = viewModel::setMicEnabled,
                onToggleVibrate = viewModel::setVibrateOnAccess,
                onToggleLogHistory = viewModel::setLogHistoryEnabled,
                onPauseForDuration = viewModel::pauseForDuration,
                onPauseUntilTomorrow = viewModel::pauseUntilTomorrow,
                onResumeFromPause = viewModel::resumeFromPause,
                onPreviewLed = viewModel::previewLed,
                onRunRealCameraProbe = { viewModel.runRealCameraProbe(strings.hardwareUnavailableMsg) },
                onRunRealMicProbe = { viewModel.runRealMicProbe(strings.hardwareUnavailableMsg) },
                onPermissionDeniedFallback = { cam, mic ->
                  viewModel.showMessage(strings.permissionDeniedMsg)
                  viewModel.previewLed(cam, mic)
                },
                onOpenAppFilter = { navController.navigate(ROUTE_APP_FILTER) },
              )
            }
            composable(ROUTE_CUSTOMIZE) {
              CustomizeScreen(
                strings = strings,
                settings = settings,
                onSelectStyle = viewModel::setStyle,
                onSelectPosition = viewModel::setPosition,
                onChangeDotSize = viewModel::setDotSize,
                onChangeHorizontalOffset = viewModel::setHorizontalOffset,
                onChangeVerticalOffset = viewModel::setVerticalOffset,
                onChangeOpacity = viewModel::setOpacity,
                onTogglePulse = viewModel::setPulseEnabled,
                onToggleTapOverlayOpensPrivacy = viewModel::setTapOverlayOpensPrivacy,
                onToggleAutoDimInFullscreen = viewModel::setAutoDimInFullscreen,
                onSelectThemeMode = viewModel::setThemeMode,
                onSelectCameraColor = viewModel::setCameraColor,
                onSelectMicColor = viewModel::setMicColor,
                onResetDefaults = viewModel::resetDefaults,
              )
            }
            composable(ROUTE_HISTORY) {
              HistoryScreen(
                strings = strings,
                settings = settings,
                logs = accessLogs,
                onToggleHideSelfTests = viewModel::setHideSelfTests,
                onSelectRetentionPeriod = { period ->
                  viewModel.setLogRetentionPeriod(period, strings.prunedLogsMsgFormat)
                },
                onDeleteLog = viewModel::deleteLog,
                onClearAllLogs = viewModel::clearAllLogs,
              )
            }
            composable(ROUTE_ADVANCED) {
              AdvancedScreen(
                strings = strings,
                settings = settings,
                monitorState = monitorState,
                shizukuState = shizukuState,
                isWatchdogScheduled = isWatchdogScheduled,
                logCount = accessLogs.size,
                onToggleAutoHideModern = viewModel::setAutoHideOnModernAndroid,
                onToggleBackgroundAlert = viewModel::setBackgroundAlertEnabled,
                onToggleScreenOffAlert = viewModel::setScreenOffAlertEnabled,
                onToggleFallbackPolling = viewModel::setFallbackPollingEnabled,
                onReRegisterCallbacks = {
                  viewModel.reRegisterHardwareCallbacks(strings.reRegisteredMsg)
                },
                onOpenShizukuScreen = { navController.navigate(ROUTE_SHIZUKU) },
                onOpenAdbLabScreen = { navController.navigate(ROUTE_ADB_LAB) },
                onOpenSetupWizard = { navController.navigate(ROUTE_SETUP_WIZARD) },
                onOpenWatchlist = { navController.navigate(ROUTE_WATCHLIST) },
                onBuildExportJson = viewModel::buildExportLogsJson,
                onOpenAppFilter = { navController.navigate(ROUTE_APP_FILTER) },
                onShowMessage = viewModel::showMessage,
              )
            }
            composable(ROUTE_SETUP_WIZARD) {
              SetupWizardScreen(
                strings = strings,
                settings = settings,
                hasOverlayPermission = hasOverlayPermission,
                isAccessibilityEnabled = isAccessibilityEnabled,
                isBatteryUnrestricted = isBatteryUnrestricted,
                onTestLed = { viewModel.previewLed(camera = true, mic = true) },
                onComplete = {
                  viewModel.setOnboardingCompleted(true)
                  navController.navigate(ROUTE_MONITOR) {
                    popUpTo(ROUTE_SETUP_WIZARD) { inclusive = true }
                    launchSingleTop = true
                  }
                },
              )
            }
            composable(ROUTE_SHIZUKU) {
              ShizukuScreen(
                strings = strings,
                settings = settings,
                monitorState = monitorState,
                shizukuState = shizukuState,
                onRequestShizukuPermission = viewModel::requestShizukuPermission,
                onRefreshShizuku = viewModel::refreshSystemPermissions,
                onToggleAutoApplyShizuku = viewModel::setAutoApplyShizukuOnBoot,
                onToggleShizukuSensorSync = viewModel::setShizukuSensorSyncEnabled,
                onRunShizukuSensorSync = viewModel::runShizukuSensorSync,
                onOpenAdbLab = { navController.navigate(ROUTE_ADB_LAB) },
                onBack = { navController.popBackStack() },
              )
            }
            composable(ROUTE_ADB_LAB) {
              AdbLabScreen(
                strings = strings,
                shizukuState = shizukuState,
                onRunShizukuCommand = { cmd ->
                  viewModel.runShizukuCommand(
                    command = cmd,
                    successMsg = strings.shizukuCmdSuccess,
                    failedMsg = strings.shizukuCmdFailed,
                  )
                },
                onClearShizukuOutput = viewModel::clearShizukuOutput,
                onShowMessage = viewModel::showMessage,
                onBack = { navController.popBackStack() },
              )
            }
            composable(ROUTE_APP_FILTER) {
              AppFilterScreen(
                strings = strings,
                settings = settings,
                installedApps = installedApps,
                isLoadingApps = isLoadingApps,
                isAccessibilityEnabled = isAccessibilityEnabled,
                onLoadApps = { viewModel.loadInstalledApps() },
                onSelectMode = viewModel::setAppFilterMode,
                onTogglePackage = viewModel::toggleFilteredPackage,
                onClearAll = viewModel::clearFilteredPackages,
                onBack = { navController.popBackStack() },
              )
            }
            composable(ROUTE_WATCHLIST) {
              WatchlistScreen(
                strings = strings,
                settings = settings,
                installedApps = installedApps,
                isLoadingApps = isLoadingApps,
                onLoadApps = { viewModel.loadInstalledApps() },
                onTogglePackage = viewModel::toggleWatchlistPackage,
                onClearAll = viewModel::clearWatchlistPackages,
                onBack = { navController.popBackStack() },
              )
            }
          }
        }
      }
    }

    // Live in-app LED indicator overlay (also visible immediately during previews or probes)
      InAppScreenOverlay(
        settings = settings,
        showCamera = showInAppCamera,
        showMic = showInAppMic,
        onTap = { IndicatorOverlayView.openPrivacyControls(context) },
      )
    }
  }
}

@Composable
private fun LanguageToggleChip(
  language: AppLanguage,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 6.dp)
        .testTag("language_toggle_btn"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = "বাং",
      style = MaterialTheme.typography.labelMedium,
      color =
        if (language == AppLanguage.BENGALI) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = "/",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.outline,
    )
    Text(
      text = "EN",
      style = MaterialTheme.typography.labelMedium,
      color =
        if (language == AppLanguage.ENGLISH) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
