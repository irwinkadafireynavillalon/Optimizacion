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

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "model"
    val content: String,
    val modelUsed: String,
    val thinkingMode: Boolean = false,
    val mediaUri: String? = null,
    val mediaType: String? = null, // "IMAGE", "VIDEO", "AUDIO"
    val groundingInfo: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "osint_reports")
data class OsintReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val target: String,
    val scanCategory: String, // "DNS_DOH", "HTTP_TLS", "DEEP_OSINT", "MAPS_INTEL"
    val securityGrade: String,
    val rawTelemetry: String,
    val aiAnalysis: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "studio_media")
data class StudioMediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prompt: String,
    val mediaType: String, // "IMAGE" or "VIDEO"
    val modelUsed: String,
    val aspectRatio: String,
    val resolution: String,
    val base64Data: String? = null,
    val statusNote: String = "Completado",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface AegisDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearAllMessages()

    @Query("SELECT * FROM osint_reports ORDER BY timestamp DESC")
    fun getAllOsintReports(): Flow<List<OsintReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOsintReport(report: OsintReportEntity): Long

    @Query("DELETE FROM osint_reports WHERE id = :id")
    suspend fun deleteOsintReport(id: Long)

    @Query("DELETE FROM osint_reports")
    suspend fun clearAllOsintReports()

    @Query("SELECT * FROM studio_media ORDER BY timestamp DESC")
    fun getAllStudioMedia(): Flow<List<StudioMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudioMedia(media: StudioMediaEntity): Long

    @Query("DELETE FROM studio_media WHERE id = :id")
    suspend fun deleteStudioMedia(id: Long)

    @Query("DELETE FROM studio_media")
    suspend fun clearAllStudioMedia()
}

@Database(
    entities = [
        ChatMessageEntity::class,
        OsintReportEntity::class,
        StudioMediaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun aegisDao(): AegisDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aegis_cyber_vault.db"
                ).fallbackToDestructiveMigration(true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class AegisRepository(private val dao: AegisDao) {
    val allMessages: Flow<List<ChatMessageEntity>> = dao.getAllMessages()
    val allOsintReports: Flow<List<OsintReportEntity>> = dao.getAllOsintReports()
    val allStudioMedia: Flow<List<StudioMediaEntity>> = dao.getAllStudioMedia()

    suspend fun insertMessage(message: ChatMessageEntity): Long = dao.insertMessage(message)
    suspend fun clearMessages() = dao.clearAllMessages()

    suspend fun insertOsintReport(report: OsintReportEntity): Long = dao.insertOsintReport(report)
    suspend fun deleteOsintReport(id: Long) = dao.deleteOsintReport(id)

    suspend fun insertStudioMedia(media: StudioMediaEntity): Long = dao.insertStudioMedia(media)
    suspend fun deleteStudioMedia(id: Long) = dao.deleteStudioMedia(id)

    suspend fun wipeEntireVault() {
        dao.clearAllMessages()
        dao.clearAllOsintReports()
        dao.clearAllStudioMedia()
    }
}
