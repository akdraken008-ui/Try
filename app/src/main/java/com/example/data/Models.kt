package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_state")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val teamName: String = "Team Blue Lock",
    val captainId: String = "",
    val coins: Int = 150, // Starts with enough for common scouting
    val premiumCoins: Int = 50,
    val level: Int = 1,
    val exp: Int = 0,
    val passLevel: Int = 1,
    val passExp: Int = 0,
    val isPremiumPassUnlocked: Boolean = false,
    
    // Custom Jersey Options
    val jerseyBaseColor: String = "#0A2240", // Blue Lock Navy
    val jerseyStripeColor: String = "#00FFFF", // Neon Cyan
    val jerseyPattern: String = "VERTICAL_STRIPES", // VERTICAL_STRIPES, HORIZONTAL_STRIPES, SOLID, HEXAGON
    val jerseyText: String = "EGOIST",
    val jerseyNumber: String = "11",
    
    // Custom Avatar options
    val avatarHairStyle: String = "SPIKY_EGO", // SPIKY_EGO, SHAVED, FLOWING, MESSY
    val avatarHairColor: String = "#1A1A1A",
    val avatarEyeStyle: String = "EGO_FLARE", // EGO_FLARE, METAVISION, FOCUS, CALM
    val avatarEyeColor: String = "#00FFCC",
    val avatarSkinColor: String = "#FFE0BD",
    
    val onboardingCompleted: Boolean = false,
    val wins: Int = 0,
    val losses: Int = 0
)

@Entity(tableName = "strikers")
data class StrikerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val rarity: String, // "COMMON", "RARE", "LEGENDARY"
    val egoQuote: String,
    val shootPower: Int,
    val dribble: Int,
    val speed: Int,
    val tactics: Int, // Metavision
    val physical: Int,
    val egoRating: Int, // Overall ranking level
    val marketValue: Int, // Cost in coins to buy or sell
    val isOwned: Boolean,
    val isCaptain: Boolean,
    val trainingCount: Int = 0
) {
    val overallRating: Int
        get() = (shootPower + dribble + speed + tactics + physical) / 5
}

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long,
    val type: String, // "MATCH_REQUEST", "TOURNAMENT", "SCOUT_NEWS", "EGO_QUOTE"
    val isRead: Boolean = false
)

@Entity(tableName = "leaderboard")
data class LeaderboardEntity(
    @PrimaryKey val id: String,
    val playerName: String,
    val teamName: String,
    val wins: Int,
    val losses: Int,
    val rating: Int,
    val captainId: String,
    val isUser: Boolean = false
)

data class ScoutResult(
    val striker: StrikerEntity,
    val isNew: Boolean
)

@Entity(tableName = "daily_missions")
data class DailyMissionEntity(
    @PrimaryKey val id: String, // "train_striker", "win_match", "perform_scout", "play_match"
    val title: String,
    val description: String,
    val targetValue: Int,
    val currentValue: Int,
    val rewardCoins: Int,
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false
)
