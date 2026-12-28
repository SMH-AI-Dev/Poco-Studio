package com.example.data.cloud

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.example.model.KeyboardEditorState
import com.example.model.LauncherConfig
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class CloudLauncherState(
    @DocumentId val id: String = "",
    val activeLauncherId: Long = 1L,
    val activeThemeId: Long = 1L,
    val activeWallpaperId: Long = 1L,
    val activeIconPackId: Long = 1L,
    val activeWidgetId: Long = 1L,
    val activeSoundId: Long = 1L,
    val activeKeyboardId: Long = 1L,
    val gridCols: Long = 4L,
    val gridRows: Long = 5L,
    val iconSizeDp: Long = 52L,
    val darkModePreference: String = "DARK",
    val languageCode: String = "fa",
    val autoBackupEnabled: Boolean = true,
    val batterySaverEnabled: Boolean = false,
    val showLabels: Boolean = true,
    val dockStyle: String = "",
    val folderStyle: String = "",
    val transitionStyle: String = "",
    val badgeStyle: String = "",
    val quietHoursEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCustomTheme(
    @DocumentId val id: String = "",
    val name: String = "",
    val primaryHex: String = "#FFD600",
    val secondaryHex: String = "#00E5FF",
    val surfaceHex: String = "#111827",
    val backgroundHex: String = "#0A0E17",
    val cornerRadius: Long = 20L,
    val blurStrength: Long = 50L,
    val darkVariant: Boolean = true,
    val authorNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudKeyboardConfig(
    @DocumentId val id: String = "",
    val presetId: Long = 1L,
    val name: String = "",
    val backgroundHex: String = "#0E1525",
    val keyHex: String = "#1D2840",
    val accentKeyHex: String = "#FFD600",
    val textHex: String = "#F8FAFC",
    val borderHex: String = "#334155",
    val heightDp: Long = 250L,
    val keyGapDp: Long = 5L,
    val cornerRadiusDp: Long = 10L,
    val fontScalePct: Long = 100L,
    val showNumberRow: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val persianLayout: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBackupSnapshot(
    @DocumentId val id: String = "",
    val label: String = "",
    val launcherId: Long = 1L,
    val themeId: Long = 1L,
    val keyboardId: Long = 1L,
    val customThemeCount: Long = 0L,
    val favoriteCount: Long = 0L,
    val backupFormat: String = "CLOUD_JSON",
    @ServerTimestamp val createdAt: Timestamp? = null
)

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        return cleaned.ifBlank { "item_1" }
    }

    private fun normalizeHex(raw: String, fallback: String): String {
        val trimmed = raw.trim().let { if (it.startsWith("#")) it else "#$it" }
        return if (Regex("^#[0-9A-Fa-f]{6}$").matches(trimmed)) trimmed.uppercase() else fallback
    }

    fun observeBackups(userId: String): Flow<List<CloudBackupSnapshot>> {
        val path = "users/$userId/cloud_backups"
        return db.collection("users").document(userId).collection("cloud_backups")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudBackupSnapshot::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val ex = firestoreError ?: (error as? Exception)
                if (ex != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(ex, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeCloudThemes(userId: String): Flow<List<CloudCustomTheme>> {
        val path = "users/$userId/custom_themes"
        return db.collection("users").document(userId).collection("custom_themes")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudCustomTheme::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val ex = firestoreError ?: (error as? Exception)
                if (ex != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(ex, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun syncLauncherState(config: LauncherConfig, quietHoursEnabled: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/launcher_state/current"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("launcher_state").document("current")
            docPath = docRef.path
            val existing = docRef.get().await()
            val baseFields = mapOf(
                "activeLauncherId" to config.activeLauncherId.coerceIn(1, 500).toLong(),
                "activeThemeId" to config.activeThemeId.coerceIn(1, 500).toLong(),
                "activeWallpaperId" to config.activeWallpaperId.coerceIn(1, 500).toLong(),
                "activeIconPackId" to config.activeIconPackId.coerceIn(1, 500).toLong(),
                "activeWidgetId" to config.activeWidgetId.coerceIn(1, 500).toLong(),
                "activeSoundId" to config.activeSoundId.coerceIn(1, 500).toLong(),
                "activeKeyboardId" to config.activeKeyboardId.coerceIn(1, 500).toLong(),
                "gridCols" to config.gridCols.coerceIn(3, 7).toLong(),
                "gridRows" to config.gridRows.coerceIn(4, 8).toLong(),
                "iconSizeDp" to config.iconSizeDp.coerceIn(36, 68).toLong(),
                "darkModePreference" to config.darkModePreference.name,
                "languageCode" to if (config.languageCode == "en") "en" else "fa",
                "autoBackupEnabled" to config.autoBackupEnabled,
                "batterySaverEnabled" to config.batterySaverEnabled,
                "showLabels" to config.showLabels,
                "dockStyle" to config.dockStyle.take(40),
                "folderStyle" to config.folderStyle.take(40),
                "transitionStyle" to config.transitionStyle.take(40),
                "badgeStyle" to config.badgeStyle.take(40),
                "quietHoursEnabled" to quietHoursEnabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                docRef.update(baseFields).await()
            } else {
                docRef.set(baseFields + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncCustomTheme(
        themeId: String,
        name: String,
        primaryHex: String,
        secondaryHex: String,
        surfaceHex: String,
        backgroundHex: String,
        cornerRadius: Int,
        blurStrength: Int,
        darkVariant: Boolean,
        authorNote: String? = null
    ): Result<Unit> {
        val safeId = sanitizeId(themeId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/custom_themes/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("custom_themes").document(safeId)
            docPath = docRef.path
            val existing = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "name" to name.trim().ifBlank { "تم سفارشی" }.take(60),
                "primaryHex" to normalizeHex(primaryHex, "#FFD600"),
                "secondaryHex" to normalizeHex(secondaryHex, "#00E5FF"),
                "surfaceHex" to normalizeHex(surfaceHex, "#111827"),
                "backgroundHex" to normalizeHex(backgroundHex, "#0A0E17"),
                "cornerRadius" to cornerRadius.coerceIn(0, 40).toLong(),
                "blurStrength" to blurStrength.coerceIn(0, 100).toLong(),
                "darkVariant" to darkVariant,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!authorNote.isNullOrBlank()) {
                payload["authorNote"] = authorNote.trim().take(160)
            }
            if (existing.exists()) {
                docRef.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomTheme(themeId: String): Result<Unit> {
        val safeId = sanitizeId(themeId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/custom_themes/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("custom_themes").document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncKeyboardConfig(state: KeyboardEditorState): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/keyboard_configs/active"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("keyboard_configs").document("active")
            docPath = docRef.path
            val existing = docRef.get().await()
            val fields = mapOf(
                "presetId" to state.presetId.coerceIn(1, 500).toLong(),
                "name" to state.name.trim().ifBlank { "کیبورد سفارشی" }.take(60),
                "backgroundHex" to normalizeHex(state.backgroundHex, "#0E1525"),
                "keyHex" to normalizeHex(state.keyHex, "#1D2840"),
                "accentKeyHex" to normalizeHex(state.accentKeyHex, "#FFD600"),
                "textHex" to normalizeHex(state.textHex, "#F8FAFC"),
                "borderHex" to normalizeHex(state.borderHex, "#334155"),
                "heightDp" to state.heightDp.coerceIn(180, 340).toLong(),
                "keyGapDp" to state.keyGapDp.coerceIn(1, 12).toLong(),
                "cornerRadiusDp" to state.cornerRadiusDp.coerceIn(0, 24).toLong(),
                "fontScalePct" to state.fontScalePct.coerceIn(75, 140).toLong(),
                "showNumberRow" to state.showNumberRow,
                "soundEnabled" to state.soundEnabled,
                "hapticEnabled" to state.hapticEnabled,
                "persianLayout" to state.persianLayout,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                docRef.update(fields).await()
            } else {
                docRef.set(fields + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createBackupSnapshot(
        label: String,
        config: LauncherConfig,
        customThemeCount: Int,
        favoriteCount: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cloud_backups"
        return try {
            val uid = requireUserId()
            val backupId = sanitizeId("bk_${System.currentTimeMillis()}")
            val docRef = db.collection("users").document(uid)
                .collection("cloud_backups").document(backupId)
            docPath = docRef.path
            val payload = mapOf(
                "label" to label.trim().ifBlank { "پشتیبان ابری" }.take(80),
                "launcherId" to config.activeLauncherId.coerceIn(1, 500).toLong(),
                "themeId" to config.activeThemeId.coerceIn(1, 500).toLong(),
                "keyboardId" to config.activeKeyboardId.coerceIn(1, 500).toLong(),
                "customThemeCount" to customThemeCount.coerceIn(0, 10000).toLong(),
                "favoriteCount" to favoriteCount.coerceIn(0, 10000).toLong(),
                "backupFormat" to "CLOUD_JSON",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchLauncherState(): Result<CloudLauncherState?> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/launcher_state/current"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("launcher_state").document("current")
            docPath = docRef.path
            val snap = docRef.get().await()
            val state = if (snap.exists()) {
                snap.toObject(CloudLauncherState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(state)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchKeyboardConfig(): Result<CloudKeyboardConfig?> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/keyboard_configs/active"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("keyboard_configs").document("active")
            docPath = docRef.path
            val snap = docRef.get().await()
            val kb = if (snap.exists()) {
                snap.toObject(CloudKeyboardConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(kb)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchCloudThemesOnce(): Result<List<CloudCustomTheme>> {
        var colPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/custom_themes"
        return try {
            val uid = requireUserId()
            colPath = "users/$uid/custom_themes"
            val snap = db.collection("users").document(uid)
                .collection("custom_themes").get().await()
            val themes = snap.toObjects(
                CloudCustomTheme::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(themes)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
            Result.failure(e)
        }
    }
}
