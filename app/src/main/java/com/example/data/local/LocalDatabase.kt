package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "custom_themes")
data class CustomThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val primaryHex: String,
    val secondaryHex: String,
    val surfaceHex: String,
    val backgroundHex: String,
    val cornerRadius: Int,
    val blurStrength: Int,
    val darkVariant: Boolean,
    val authorNote: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites", primaryKeys = ["kind", "itemId"])
data class FavoriteItemEntity(
    val kind: String,
    val itemId: Int,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val titleFa: String,
    val detailFa: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_keyboards")
data class SavedKeyboardEntity(
    @PrimaryKey val id: String,
    val presetId: Int,
    val name: String,
    val visualStyle: String,
    val backgroundHex: String,
    val keyHex: String,
    val accentKeyHex: String,
    val textHex: String,
    val borderHex: String,
    val heightDp: Int,
    val keyGapDp: Int,
    val cornerRadiusDp: Int,
    val fontScalePct: Int,
    val showNumberRow: Boolean,
    val soundEnabled: Boolean,
    val hapticEnabled: Boolean,
    val persianLayout: Boolean,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Dao
interface PocoDao {
    @Query("SELECT * FROM custom_themes ORDER BY createdAtMs DESC")
    fun observeCustomThemes(): Flow<List<CustomThemeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomTheme(theme: CustomThemeEntity)

    @Query("DELETE FROM custom_themes WHERE id = :id")
    suspend fun deleteCustomTheme(id: String)

    @Query("SELECT * FROM favorites ORDER BY createdAtMs DESC")
    fun observeFavorites(): Flow<List<FavoriteItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(item: FavoriteItemEntity)

    @Query("DELETE FROM favorites WHERE kind = :kind AND itemId = :itemId")
    suspend fun removeFavorite(kind: String, itemId: Int)

    @Query("SELECT * FROM activity_logs ORDER BY timestampMs DESC LIMIT 200")
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity)

    @Query("DELETE FROM activity_logs")
    suspend fun clearActivityLogs()

    @Query("SELECT * FROM saved_keyboards ORDER BY updatedAtMs DESC")
    fun observeSavedKeyboards(): Flow<List<SavedKeyboardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedKeyboard(keyboard: SavedKeyboardEntity)

    @Query("DELETE FROM saved_keyboards WHERE id = :id")
    suspend fun deleteSavedKeyboard(id: String)
}

@Database(
    entities = [
        CustomThemeEntity::class,
        FavoriteItemEntity::class,
        ActivityLogEntity::class,
        SavedKeyboardEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PocoDatabase : RoomDatabase() {
    abstract fun pocoDao(): PocoDao

    companion object {
        @Volatile
        private var INSTANCE: PocoDatabase? = null

        fun getInstance(context: Context): PocoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PocoDatabase::class.java,
                    "poco_studio_offline.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
