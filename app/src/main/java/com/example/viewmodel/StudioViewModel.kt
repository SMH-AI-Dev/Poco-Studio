package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogFactory
import com.example.data.cloud.CloudBackupSnapshot
import com.example.data.cloud.CloudCustomTheme
import com.example.data.cloud.CloudSyncRepository
import com.example.data.local.ActivityLogEntity
import com.example.data.local.CustomThemeEntity
import com.example.data.local.FavoriteItemEntity
import com.example.data.local.PocoDao
import com.example.data.local.SavedKeyboardEntity
import com.example.data.local.StudioPreferencesStore
import com.example.model.CatalogKind
import com.example.model.DarkModePreference
import com.example.model.DeviceTelemetry
import com.example.model.KeyboardEditorState
import com.example.model.KeyboardPreset
import com.example.model.LauncherConfig
import com.example.model.LauncherPreset
import com.example.model.NotificationSettings
import com.example.model.SoundPreset
import com.example.util.DeviceTelemetryProvider
import com.example.util.SoundEngine
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface CloudBackupsUiState {
    data object SignedOut : CloudBackupsUiState
    data object Loading : CloudBackupsUiState
    data class Success(val items: List<CloudBackupSnapshot>) : CloudBackupsUiState
    data class Error(val message: String) : CloudBackupsUiState
}

class StudioViewModel(
    private val dao: PocoDao,
    private val prefs: StudioPreferencesStore,
    private val cloudRepo: CloudSyncRepository,
    appContext: Context
) : ViewModel() {

    private val context = appContext.applicationContext

    val launcherConfig: StateFlow<LauncherConfig> = prefs.launcherConfigFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LauncherConfig())

    val keyboardState: StateFlow<KeyboardEditorState> = prefs.keyboardStateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), KeyboardEditorState())

    val notificationSettings: StateFlow<NotificationSettings> = prefs.notificationSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), NotificationSettings())

    val lastSyncMs: StateFlow<Long> = prefs.lastSyncMsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0L)

    val customThemes: StateFlow<List<CustomThemeEntity>> = dao.observeCustomThemes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val favorites: StateFlow<List<FavoriteItemEntity>> = dao.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activityLogs: StateFlow<List<ActivityLogEntity>> = dao.observeActivityLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val savedKeyboards: StateFlow<List<SavedKeyboardEntity>> = dao.observeSavedKeyboards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _telemetry = MutableStateFlow(DeviceTelemetryProvider.read(context))
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private val _activeCustomTheme = MutableStateFlow<CustomThemeEntity?>(null)
    val activeCustomTheme: StateFlow<CustomThemeEntity?> = _activeCustomTheme.asStateFlow()

    private val _cloudBackupsState = MutableStateFlow<CloudBackupsUiState>(CloudBackupsUiState.SignedOut)
    val cloudBackupsState: StateFlow<CloudBackupsUiState> = _cloudBackupsState.asStateFlow()

    private val _cloudThemes = MutableStateFlow<List<CloudCustomTheme>>(emptyList())
    val cloudThemes: StateFlow<List<CloudCustomTheme>> = _cloudThemes.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    private var cloudObserveJob: Job? = null
    private var cloudThemesJob: Job? = null
    private var signedInUid: String? = null

    init {
        viewModelScope.launch {
            val existing = dao.observeActivityLogs().first()
            if (existing.isEmpty()) {
                logActivity("launcher", "راه‌اندازی استودیو پوکو", "۵۰۰ لانچر و ۳۵۰۰ آیتم آماده استفاده آفلاین")
            }
        }
    }

    fun refreshTelemetry() {
        _telemetry.value = DeviceTelemetryProvider.read(context)
    }

    fun bindAuthenticatedUser(uid: String?) {
        if (uid == signedInUid) return
        cloudObserveJob?.cancel()
        cloudThemesJob?.cancel()
        cloudObserveJob = null
        cloudThemesJob = null
        signedInUid = uid

        if (uid.isNullOrBlank()) {
            _cloudBackupsState.value = CloudBackupsUiState.SignedOut
            _cloudThemes.value = emptyList()
            return
        }

        _cloudBackupsState.value = CloudBackupsUiState.Loading
        cloudObserveJob = viewModelScope.launch {
            cloudRepo.observeBackups(uid)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w("StudioVM", "Cloud backups observe error", fsError ?: error)
                    _cloudBackupsState.value = CloudBackupsUiState.Error(
                        fsError?.message ?: "خطا در دریافت پشتیبان‌های ابری"
                    )
                }
                .collect { items ->
                    _cloudBackupsState.value = CloudBackupsUiState.Success(items)
                }
        }

        cloudThemesJob = viewModelScope.launch {
            cloudRepo.observeCloudThemes(uid)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w("StudioVM", "Cloud themes observe error", fsError ?: error)
                }
                .collect { themes ->
                    _cloudThemes.value = themes
                }
        }
    }

    fun applyLauncherPreset(preset: LauncherPreset) {
        _activeCustomTheme.value = null
        val updated = launcherConfig.value.copy(
            activeLauncherId = preset.id,
            activeThemeId = preset.themeId,
            activeWallpaperId = preset.wallpaperId,
            activeIconPackId = preset.iconPackId,
            activeWidgetId = preset.widgetId,
            activeSoundId = preset.soundId,
            activeKeyboardId = preset.keyboardId,
            gridCols = preset.gridCols,
            gridRows = preset.gridRows,
            iconSizeDp = preset.iconSizeDp,
            dockStyle = preset.dockStyle,
            folderStyle = preset.folderStyle,
            transitionStyle = preset.transitionStyle,
            badgeStyle = preset.badgeStyle,
            batterySaverEnabled = preset.ultraBatteryFriendly
        )
        saveConfigInternal(updated)
        applyKeyboardPreset(CatalogFactory.keyboardById(preset.keyboardId), log = false)
        logActivity("launcher", "اعمال ${preset.nameFa}", "شبکه ${preset.gridCols}×${preset.gridRows} • تم #${preset.themeId}")
        toast("لانچر ${preset.nameFa} اعمال شد")
    }

    fun applyTheme(themeId: Int, nameFa: String) {
        _activeCustomTheme.value = null
        val updated = launcherConfig.value.copy(activeThemeId = themeId)
        saveConfigInternal(updated)
        logActivity("theme", "تغییر تم", nameFa)
        toast("$nameFa فعال شد")
    }

    fun applyCustomTheme(theme: CustomThemeEntity) {
        _activeCustomTheme.value = theme
        logActivity("theme", "اعمال تم سفارشی", theme.name)
        toast("تم سفارشی «${theme.name}» فعال شد")
    }

    fun applyWallpaper(id: Int, nameFa: String) {
        saveConfigInternal(launcherConfig.value.copy(activeWallpaperId = id))
        logActivity("wallpaper", "تغییر تصویر زمینه", nameFa)
        toast("$nameFa روی پیش‌نمایش اعمال شد")
    }

    fun applyIconPack(id: Int, nameFa: String) {
        saveConfigInternal(launcherConfig.value.copy(activeIconPackId = id))
        logActivity("icon", "تغییر پک آیکون", nameFa)
        toast("$nameFa اعمال شد")
    }

    fun applyWidget(id: Int, nameFa: String) {
        saveConfigInternal(launcherConfig.value.copy(activeWidgetId = id))
        logActivity("widget", "تغییر ویجت خانه", nameFa)
        toast("$nameFa روی صفحه خانه قرار گرفت")
    }

    fun applyAndPlaySound(preset: SoundPreset) {
        saveConfigInternal(launcherConfig.value.copy(activeSoundId = preset.id))
        SoundEngine.playPreset(preset)
        logActivity("sound", "انتخاب افکت صوتی", preset.nameFa)
    }

    fun playKeyFeedback() {
        val kb = keyboardState.value
        if (kb.soundEnabled) {
            SoundEngine.playPreset(CatalogFactory.soundById(launcherConfig.value.activeSoundId))
        }
        if (kb.hapticEnabled) {
            SoundEngine.vibrateLight(context)
        }
    }

    fun updateLauncherConfig(transform: (LauncherConfig) -> LauncherConfig, logDetail: String? = null) {
        val next = transform(launcherConfig.value)
        saveConfigInternal(next)
        if (logDetail != null) {
            logActivity("launcher", "شخصی‌سازی لانچر", logDetail)
        }
    }

    fun setDarkMode(mode: DarkModePreference) {
        saveConfigInternal(launcherConfig.value.copy(darkModePreference = mode))
        logActivity("theme", "تغییر حالت نمایش", mode.labelFa)
    }

    fun setLanguage(code: String) {
        saveConfigInternal(launcherConfig.value.copy(languageCode = code))
        logActivity("settings", "تغییر زبان برنامه", if (code == "fa") "فارسی (راست‌به‌چپ)" else "English (LTR)")
    }

    fun updateNotificationSettings(settings: NotificationSettings) {
        viewModelScope.launch {
            prefs.saveNotificationSettings(settings)
            logActivity("notifications", "بروزرسانی تنظیمات اعلان", "ساعات سکوت: ${if (settings.quietHoursEnabled) "فعال" else "غیرفعال"}")
        }
    }

    fun applyKeyboardPreset(preset: KeyboardPreset, log: Boolean = true) {
        val current = keyboardState.value
        val next = KeyboardEditorState(
            presetId = preset.id,
            name = preset.nameFa,
            visualStyle = preset.visualStyle,
            backgroundHex = preset.backgroundHex,
            keyHex = preset.keyHex,
            accentKeyHex = preset.accentKeyHex,
            textHex = preset.textHex,
            borderHex = preset.borderHex,
            heightDp = preset.heightDp,
            keyGapDp = preset.keyGapDp,
            cornerRadiusDp = preset.cornerRadiusDp,
            fontScalePct = preset.fontScalePct,
            showNumberRow = preset.showNumberRow,
            soundEnabled = current.soundEnabled,
            hapticEnabled = current.hapticEnabled,
            persianLayout = current.persianLayout
        )
        viewModelScope.launch {
            prefs.saveKeyboardState(next)
            prefs.saveLauncherConfig(launcherConfig.value.copy(activeKeyboardId = preset.id))
        }
        if (log) {
            logActivity("keyboard", "انتخاب کیبورد", preset.nameFa)
            toast("${preset.nameFa} اعمال شد")
        }
    }

    fun updateKeyboardEditor(transform: (KeyboardEditorState) -> KeyboardEditorState) {
        val next = transform(keyboardState.value)
        viewModelScope.launch { prefs.saveKeyboardState(next) }
    }

    fun saveCustomKeyboard() {
        val state = keyboardState.value
        viewModelScope.launch {
            val entity = SavedKeyboardEntity(
                id = "kb_${System.currentTimeMillis()}",
                presetId = state.presetId,
                name = state.name.ifBlank { "کیبورد سفارشی" },
                visualStyle = state.visualStyle.name,
                backgroundHex = state.backgroundHex,
                keyHex = state.keyHex,
                accentKeyHex = state.accentKeyHex,
                textHex = state.textHex,
                borderHex = state.borderHex,
                heightDp = state.heightDp,
                keyGapDp = state.keyGapDp,
                cornerRadiusDp = state.cornerRadiusDp,
                fontScalePct = state.fontScalePct,
                showNumberRow = state.showNumberRow,
                soundEnabled = state.soundEnabled,
                hapticEnabled = state.hapticEnabled,
                persianLayout = state.persianLayout
            )
            dao.insertSavedKeyboard(entity)
            if (signedInUid != null) {
                cloudRepo.syncKeyboardConfig(state)
            }
            logActivity("keyboard", "ذخیره کیبورد سفارشی", entity.name)
            toast("کیبورد «${entity.name}» ذخیره شد")
        }
    }

    fun createCustomTheme(
        name: String,
        primaryHex: String,
        secondaryHex: String,
        surfaceHex: String,
        backgroundHex: String,
        cornerRadius: Int,
        blurStrength: Int,
        darkVariant: Boolean,
        note: String
    ) {
        val id = "ct_${UUID.randomUUID().toString().take(8)}"
        val entity = CustomThemeEntity(
            id = id,
            name = name.trim().ifBlank { "تم دلخواه من" }.take(60),
            primaryHex = primaryHex,
            secondaryHex = secondaryHex,
            surfaceHex = surfaceHex,
            backgroundHex = backgroundHex,
            cornerRadius = cornerRadius,
            blurStrength = blurStrength,
            darkVariant = darkVariant,
            authorNote = note.trim().take(160)
        )
        viewModelScope.launch {
            dao.insertCustomTheme(entity)
            _activeCustomTheme.value = entity
            if (signedInUid != null && launcherConfig.value.autoBackupEnabled) {
                cloudRepo.syncCustomTheme(
                    themeId = entity.id,
                    name = entity.name,
                    primaryHex = entity.primaryHex,
                    secondaryHex = entity.secondaryHex,
                    surfaceHex = entity.surfaceHex,
                    backgroundHex = entity.backgroundHex,
                    cornerRadius = entity.cornerRadius,
                    blurStrength = entity.blurStrength,
                    darkVariant = entity.darkVariant,
                    authorNote = entity.authorNote
                )
            }
            logActivity("theme", "ساخت تم دلخواه", entity.name)
            toast("تم «${entity.name}» ساخته و ذخیره شد")
        }
    }

    fun deleteCustomTheme(id: String) {
        viewModelScope.launch {
            dao.deleteCustomTheme(id)
            if (_activeCustomTheme.value?.id == id) {
                _activeCustomTheme.value = null
            }
            if (signedInUid != null) {
                cloudRepo.deleteCustomTheme(id)
            }
            logActivity("theme", "حذف تم سفارشی", id)
        }
    }

    fun toggleFavorite(kind: CatalogKind, itemId: Int, labelFa: String) {
        viewModelScope.launch {
            val isFav = favorites.value.any { it.kind == kind.name && it.itemId == itemId }
            if (isFav) {
                dao.removeFavorite(kind.name, itemId)
                toast("از علاقه‌مندی‌ها حذف شد")
            } else {
                dao.addFavorite(FavoriteItemEntity(kind.name, itemId))
                logActivity("favorite", "افزودن به علاقه‌مندی", "${kind.labelFa}: $labelFa")
                toast("به علاقه‌مندی‌ها اضافه شد")
            }
        }
    }

    fun syncAllToCloud(label: String = "پشتیبان کامل ابری") {
        if (signedInUid.isNullOrBlank()) {
            toast("ابتدا با حساب گوگل وارد شوید")
            return
        }
        viewModelScope.launch {
            _isSyncing.value = true
            val cfg = launcherConfig.value
            val kb = keyboardState.value
            val notif = notificationSettings.value
            val stateRes = cloudRepo.syncLauncherState(cfg, notif.quietHoursEnabled)
            val kbRes = cloudRepo.syncKeyboardConfig(kb)
            customThemes.value.take(20).forEach { theme ->
                cloudRepo.syncCustomTheme(
                    themeId = theme.id,
                    name = theme.name,
                    primaryHex = theme.primaryHex,
                    secondaryHex = theme.secondaryHex,
                    surfaceHex = theme.surfaceHex,
                    backgroundHex = theme.backgroundHex,
                    cornerRadius = theme.cornerRadius,
                    blurStrength = theme.blurStrength,
                    darkVariant = theme.darkVariant,
                    authorNote = theme.authorNote
                )
            }
            val bkRes = cloudRepo.createBackupSnapshot(
                label = label,
                config = cfg,
                customThemeCount = customThemes.value.size,
                favoriteCount = favorites.value.size
            )
            _isSyncing.value = false
            if (stateRes.isSuccess && kbRes.isSuccess && bkRes.isSuccess) {
                val now = System.currentTimeMillis()
                prefs.setLastSyncMs(now)
                logActivity("cloud", "همگام‌سازی موفق ابری", label)
                toast("همه تنظیمات با موفقیت در ابر ذخیره شد")
            } else {
                val msg = stateRes.exceptionOrNull()?.localizedMessage
                    ?: kbRes.exceptionOrNull()?.localizedMessage
                    ?: bkRes.exceptionOrNull()?.localizedMessage
                    ?: "خطا در همگام‌سازی"
                toast("خطا در اتصال ابری: $msg")
            }
        }
    }

    fun logExport(formatLabel: String) {
        logActivity("export", "خروجی گرفتن از اطلاعات", "فرمت $formatLabel")
        toast("فایل گزارش با فرمت $formatLabel آماده شد")
    }

    fun clearLogs() {
        viewModelScope.launch {
            dao.clearActivityLogs()
            toast("تاریخچه گزارش‌ها پاک‌سازی شد")
        }
    }

    private fun saveConfigInternal(config: LauncherConfig) {
        viewModelScope.launch {
            prefs.saveLauncherConfig(config)
            if (signedInUid != null && config.autoBackupEnabled) {
                cloudRepo.syncLauncherState(config, notificationSettings.value.quietHoursEnabled)
            }
        }
    }

    private fun logActivity(category: String, titleFa: String, detailFa: String) {
        viewModelScope.launch {
            dao.insertActivityLog(
                ActivityLogEntity(
                    category = category,
                    titleFa = titleFa,
                    detailFa = detailFa
                )
            )
        }
    }

    private fun toast(msg: String) {
        _messages.tryEmit(msg)
    }
}
