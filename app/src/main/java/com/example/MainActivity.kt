package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CatalogFactory
import com.example.data.cloud.CloudSyncRepository
import com.example.data.local.PocoDatabase
import com.example.data.local.StudioPreferencesStore
import com.example.model.AppTab
import com.example.model.CatalogKind
import com.example.ui.EnglishStrings
import com.example.ui.LocalStudioStrings
import com.example.ui.PersianStrings
import com.example.ui.components.parseHexColor
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CloudReportsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KeyboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsSheetContent
import com.example.ui.theme.DynamicThemePalette
import com.example.ui.theme.PocoStudioTheme
import com.example.viewmodel.StudioViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PocoStudioRoot()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocoStudioRoot() {
    val context = LocalContext.current
    val vm: StudioViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = PocoDatabase.getInstance(app)
                val prefs = StudioPreferencesStore(app)
                val cloudRepo = CloudSyncRepository(app)
                StudioViewModel(db.pocoDao(), prefs, cloudRepo, app)
            }
        }
    )

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            vm.bindAuthenticatedUser(auth.currentUser?.uid)
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val config by vm.launcherConfig.collectAsStateWithLifecycle()
    val keyboardState by vm.keyboardState.collectAsStateWithLifecycle()
    val savedKeyboards by vm.savedKeyboards.collectAsStateWithLifecycle()
    val notifSettings by vm.notificationSettings.collectAsStateWithLifecycle()
    val customThemes by vm.customThemes.collectAsStateWithLifecycle()
    val activeCustomTheme by vm.activeCustomTheme.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val activityLogs by vm.activityLogs.collectAsStateWithLifecycle()
    val telemetry by vm.telemetry.collectAsStateWithLifecycle()
    val cloudBackupsState by vm.cloudBackupsState.collectAsStateWithLifecycle()
    val isSyncing by vm.isSyncing.collectAsStateWithLifecycle()
    val isRestoring by vm.isRestoring.collectAsStateWithLifecycle()
    val lastSyncMs by vm.lastSyncMs.collectAsStateWithLifecycle()
    val onboardingDone by vm.onboardingDone.collectAsStateWithLifecycle()
    val savedProfiles by vm.savedProfiles.collectAsStateWithLifecycle()
    val soundVolumePct by vm.soundVolumePct.collectAsStateWithLifecycle()
    val soundPitchPct by vm.soundPitchPct.collectAsStateWithLifecycle()
    val recentHistory by vm.recentHistory.collectAsStateWithLifecycle()
    val keyboardSnippets by vm.keyboardSnippets.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var catalogKind by remember { mutableStateOf(CatalogKind.LAUNCHERS) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    // Dynamic palette driven by active 500-theme preset OR user's custom theme
    val palette = remember(config.activeThemeId, activeCustomTheme) {
        val custom = activeCustomTheme
        if (custom != null) {
            DynamicThemePalette(
                primary = parseHexColor(custom.primaryHex),
                secondary = parseHexColor(custom.secondaryHex),
                darkSurface = parseHexColor(custom.surfaceHex),
                darkBackground = parseHexColor(custom.backgroundHex),
                cornerRadiusDp = custom.cornerRadius
            )
        } else {
            val t = CatalogFactory.themeById(config.activeThemeId)
            DynamicThemePalette(
                primary = parseHexColor(t.primaryHex),
                secondary = parseHexColor(t.secondaryHex),
                darkSurface = parseHexColor(t.surfaceHex),
                darkBackground = parseHexColor(t.backgroundHex),
                cornerRadiusDp = t.cornerRadius
            )
        }
    }

    val layoutDir = if (config.languageCode == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr
    val studioStrings = if (config.languageCode == "fa") PersianStrings else EnglishStrings

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDir,
        LocalStudioStrings provides studioStrings
    ) {
        PocoStudioTheme(
            darkModePreference = config.darkModePreference,
            palette = palette
        ) {
            when (onboardingDone) {
                null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    )
                }
                false -> {
                    OnboardingScreen(onFinish = vm::completeOnboarding)
                }
                true -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = if (config.languageCode == "fa") "پوکو استودیو" else "Poco Studio",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            actions = {
                                IconButton(
                                    onClick = { showSettingsSheet = true },
                                    modifier = Modifier.testTag("open_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = stringResource(R.string.cd_settings)
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            currentTab = tab
                                            if (tab == AppTab.HOME) vm.refreshTelemetry()
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = if (config.languageCode == "fa") tab.labelFa else tab.labelEn
                                            )
                                        },
                                        label = {
                                            Text(
                                                if (config.languageCode == "fa") tab.labelFa else tab.labelEn,
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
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
                        if (useRail) {
                            NavigationRail {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = if (config.languageCode == "fa") tab.labelFa else tab.labelEn
                                            )
                                        },
                                        label = {
                                            Text(if (config.languageCode == "fa") tab.labelFa else tab.labelEn)
                                        }
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = {
                                    if (config.batterySaverEnabled) {
                                        fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                                    } else {
                                        val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                                        (slideInHorizontally(tween(260)) { fullW -> dir * (fullW / 8) } +
                                            fadeIn(tween(260)) +
                                            scaleIn(tween(260), initialScale = 0.97f)) togetherWith
                                            (slideOutHorizontally(tween(200)) { fullW -> -dir * (fullW / 10) } +
                                                fadeOut(tween(180)))
                                    }
                                },
                                label = "tab_animated_content",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 860.dp)
                            ) { tab ->
                                when (tab) {
                                    AppTab.HOME -> HomeScreen(
                                        config = config,
                                        telemetry = telemetry,
                                        savedProfiles = savedProfiles,
                                        onApplyPreset = vm::applyLauncherPreset,
                                        onApplyProfile = vm::applyProfile,
                                        onSaveProfile = vm::saveCurrentProfile,
                                        onDeleteProfile = vm::deleteProfile,
                                        onSmartShuffle = vm::smartShuffleSetup,
                                        onImportProfile = vm::importProfile,
                                        onImportTheme = vm::createCustomTheme,
                                        onUpdateConfig = vm::updateLauncherConfig,
                                        onNavigateCatalog = { kind ->
                                            catalogKind = kind
                                            currentTab = AppTab.CATALOG
                                        },
                                        onNavigateKeyboard = { currentTab = AppTab.KEYBOARD }
                                    )

                                    AppTab.CATALOG -> CatalogScreen(
                                        selectedKind = catalogKind,
                                        onSelectKind = { catalogKind = it },
                                        config = config,
                                        telemetry = telemetry,
                                        favorites = favorites,
                                        recentHistory = recentHistory,
                                        customThemes = customThemes,
                                        onApplyLauncher = vm::applyLauncherPreset,
                                        onApplyTheme = vm::applyTheme,
                                        onApplyCustomTheme = vm::applyCustomTheme,
                                        onDeleteCustomTheme = vm::deleteCustomTheme,
                                        onCreateCustomTheme = vm::createCustomTheme,
                                        onUpdateCustomTheme = vm::updateCustomTheme,
                                        onImportProfile = vm::importProfile,
                                        onApplyWallpaper = vm::applyWallpaper,
                                        onApplyIconPack = vm::applyIconPack,
                                        onApplyWidget = vm::applyWidget,
                                        onApplyHubItem = vm::applyCatalogItemByKind,
                                        onClearRecents = vm::clearRecentHistory,
                                        onPlaySound = vm::applyAndPlaySound,
                                        soundVolumePct = soundVolumePct,
                                        soundPitchPct = soundPitchPct,
                                        onSoundVolumeChange = vm::setSoundVolumePct,
                                        onSoundPitchChange = vm::setSoundPitchPct,
                                        onToggleFavorite = vm::toggleFavorite
                                    )

                                    AppTab.KEYBOARD -> KeyboardScreen(
                                        state = keyboardState,
                                        savedKeyboards = savedKeyboards,
                                        snippets = keyboardSnippets,
                                        onAddSnippet = vm::addKeyboardSnippet,
                                        onDeleteSnippet = vm::deleteKeyboardSnippet,
                                        onApplyPreset = { vm.applyKeyboardPreset(it) },
                                        onUpdateEditor = vm::updateKeyboardEditor,
                                        onSaveKeyboard = vm::saveCustomKeyboard,
                                        onLoadSavedKeyboard = vm::loadSavedKeyboard,
                                        onDeleteSavedKeyboard = vm::deleteSavedKeyboard,
                                        onKeyFeedback = vm::playKeyFeedback
                                    )

                                    AppTab.CLOUD_REPORTS -> CloudReportsScreen(
                                        currentUser = currentUser,
                                        config = config,
                                        keyboard = keyboardState,
                                        notifications = notifSettings,
                                        customThemes = customThemes,
                                        favoriteCount = favorites.size,
                                        activityLogs = activityLogs,
                                        cloudBackupsState = cloudBackupsState,
                                        isSyncing = isSyncing,
                                        isRestoring = isRestoring,
                                        lastSyncMs = lastSyncMs,
                                        onToggleAutoBackup = { enabled ->
                                            vm.updateLauncherConfig({ it.copy(autoBackupEnabled = enabled) }, "پشتیبان خودکار: $enabled")
                                        },
                                        onSyncNow = { vm.syncAllToCloud() },
                                        onRestoreAll = { vm.restoreAllFromCloud() },
                                        onRestoreSnapshot = { vm.restoreBackupSnapshot(it) },
                                        onExportDone = vm::logExport,
                                        onClearLogs = vm::clearLogs,
                                        onAuthMessage = { msg ->
                                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    )

                                    AppTab.ABOUT -> AboutScreen()
                                }
                            }
                        }
                    }
                }

                if (showSettingsSheet) {
                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = { showSettingsSheet = false },
                        sheetState = sheetState
                    ) {
                        SettingsSheetContent(
                            config = config,
                            notifications = notifSettings,
                            onSetDarkMode = vm::setDarkMode,
                            onSetLanguage = vm::setLanguage,
                            onUpdateConfig = vm::updateLauncherConfig,
                            onUpdateNotifications = vm::updateNotificationSettings,
                            onReplayOnboarding = {
                                showSettingsSheet = false
                                vm.replayOnboarding()
                            }
                        )
                    }
                }
            }
                }
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
    AppTab.CATALOG -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
    AppTab.KEYBOARD -> if (selected) Icons.Rounded.Keyboard else Icons.Outlined.Keyboard
    AppTab.CLOUD_REPORTS -> if (selected) Icons.Rounded.CloudDone else Icons.Outlined.CloudQueue
    AppTab.ABOUT -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
}
