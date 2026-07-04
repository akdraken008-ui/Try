package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_state WHERE id = 1 LIMIT 1")
    fun getUserStateFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM user_state WHERE id = 1 LIMIT 1")
    suspend fun getUserState(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserState(user: UserEntity)

    @Update
    suspend fun updateUserState(user: UserEntity)
}

@Dao
interface StrikerDao {
    @Query("SELECT * FROM strikers ORDER BY egoRating DESC")
    fun getAllStrikersFlow(): Flow<List<StrikerEntity>>

    @Query("SELECT * FROM strikers WHERE isOwned = 1 ORDER BY egoRating DESC")
    fun getOwnedStrikersFlow(): Flow<List<StrikerEntity>>

    @Query("SELECT * FROM strikers ORDER BY egoRating DESC")
    suspend fun getAllStrikers(): List<StrikerEntity>

    @Query("SELECT * FROM strikers WHERE isOwned = 1 ORDER BY egoRating DESC")
    suspend fun getOwnedStrikers(): List<StrikerEntity>

    @Query("SELECT * FROM strikers WHERE id = :id LIMIT 1")
    suspend fun getStrikerById(id: String): StrikerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStrikers(strikers: List<StrikerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStriker(striker: StrikerEntity)

    @Update
    suspend fun updateStriker(striker: StrikerEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotificationById(id: Int)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()
    
    @Query("DELETE FROM notifications")
    suspend fun clearAllNotifications()
}

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard ORDER BY rating DESC")
    fun getLeaderboardFlow(): Flow<List<LeaderboardEntity>>

    @Query("SELECT * FROM leaderboard ORDER BY rating DESC")
    suspend fun getLeaderboard(): List<LeaderboardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboard(entries: List<LeaderboardEntity>)

    @Update
    suspend fun updateLeaderboardEntry(entry: LeaderboardEntity)
}

@Dao
interface DailyMissionDao {
    @Query("SELECT * FROM daily_missions")
    fun getAllMissionsFlow(): Flow<List<DailyMissionEntity>>

    @Query("SELECT * FROM daily_missions")
    suspend fun getAllMissions(): List<DailyMissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<DailyMissionEntity>)

    @Update
    suspend fun updateMission(mission: DailyMissionEntity)

    @Query("UPDATE daily_missions SET currentValue = :value, isCompleted = :completed, isClaimed = :claimed WHERE id = :id")
    suspend fun updateMissionProgress(id: String, value: Int, completed: Boolean, claimed: Boolean)

    @Query("UPDATE daily_missions SET currentValue = 0, isCompleted = 0, isClaimed = 0")
    suspend fun resetAllMissions()
}

@Database(
    entities = [
        UserEntity::class,
        StrikerEntity::class,
        NotificationEntity::class,
        LeaderboardEntity::class,
        DailyMissionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun strikerDao(): StrikerDao
    abstract fun notificationDao(): NotificationDao
    abstract fun leaderboardDao(): LeaderboardDao
    abstract fun dailyMissionDao(): DailyMissionDao
}
