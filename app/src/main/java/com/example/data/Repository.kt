package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GameRepository(
    private val userDao: UserDao,
    private val strikerDao: StrikerDao,
    private val notificationDao: NotificationDao,
    private val leaderboardDao: LeaderboardDao,
    private val dailyMissionDao: DailyMissionDao
) {
    val userState: Flow<UserEntity?> = userDao.getUserStateFlow()
    val allStrikers: Flow<List<StrikerEntity>> = strikerDao.getAllStrikersFlow()
    val ownedStrikers: Flow<List<StrikerEntity>> = strikerDao.getOwnedStrikersFlow()
    val notifications: Flow<List<NotificationEntity>> = notificationDao.getAllNotificationsFlow()
    val leaderboard: Flow<List<LeaderboardEntity>> = leaderboardDao.getLeaderboardFlow()
    val dailyMissions: Flow<List<DailyMissionEntity>> = dailyMissionDao.getAllMissionsFlow()

    suspend fun getUserState(): UserEntity? = userDao.getUserState()
    suspend fun getAllStrikers(): List<StrikerEntity> = strikerDao.getAllStrikers()
    suspend fun getOwnedStrikers(): List<StrikerEntity> = strikerDao.getOwnedStrikers()
    suspend fun getLeaderboard(): List<LeaderboardEntity> = leaderboardDao.getLeaderboard()
    suspend fun getAllMissions(): List<DailyMissionEntity> = dailyMissionDao.getAllMissions()

    suspend fun getStrikerById(id: String): StrikerEntity? = strikerDao.getStrikerById(id)

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUserState(user)
    }

    suspend fun updateStriker(striker: StrikerEntity) {
        strikerDao.updateStriker(striker)
    }

    suspend fun insertNotification(notification: NotificationEntity) {
        notificationDao.insertNotification(notification)
    }

    suspend fun deleteNotification(id: Int) {
        notificationDao.deleteNotificationById(id)
    }

    suspend fun markAllNotificationsRead() {
        notificationDao.markAllAsRead()
    }

    suspend fun clearAllNotifications() {
        notificationDao.clearAllNotifications()
    }

    suspend fun updateLeaderboard(entry: LeaderboardEntity) {
        leaderboardDao.updateLeaderboardEntry(entry)
    }

    suspend fun updateMissionProgress(id: String, value: Int, completed: Boolean, claimed: Boolean) {
        dailyMissionDao.updateMissionProgress(id, value, completed, claimed)
    }

    suspend fun updateMission(mission: DailyMissionEntity) {
        dailyMissionDao.updateMission(mission)
    }

    suspend fun resetAllMissions() {
        dailyMissionDao.resetAllMissions()
    }

    suspend fun initializeMissionsIfEmpty() {
        val existingMissions = dailyMissionDao.getAllMissions()
        if (existingMissions.isEmpty()) {
            val initialMissions = listOf(
                DailyMissionEntity("train_striker", "Train a Striker", "Hone any striker's attributes in the Training Gym.", 1, 0, 40),
                DailyMissionEntity("perform_scout", "Draw a Scout Pack", "Scan talent databases & extract strikers.", 1, 0, 50),
                DailyMissionEntity("play_match", "Play any Match", "Complete a simulated match or Penalty Shootout.", 1, 0, 30),
                DailyMissionEntity("win_match", "Secure a Victory", "Defeat any team in Match Simulation or Penalty Shootout.", 1, 0, 60)
            )
            dailyMissionDao.insertMissions(initialMissions)
        }
    }

    // Initialize/seed the database if empty
    suspend fun initializeDatabaseIfEmpty() {
        initializeMissionsIfEmpty()
        val existingUser = userDao.getUserState()
        if (existingUser == null) {
            // Seed User State
            userDao.insertUserState(UserEntity())
            
            // Seed Strikers (Initial Pool)
            val strikers = listOf(
                StrikerEntity(
                    id = "isagi",
                    name = "Isagi Yoichi",
                    rarity = "LEGENDARY",
                    egoQuote = "I will find my own light... the egoist way!",
                    shootPower = 85,
                    dribble = 82,
                    speed = 84,
                    tactics = 96, // Metavision
                    physical = 78,
                    egoRating = 92,
                    marketValue = 290,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "rin",
                    name = "Itoshi Rin",
                    rarity = "LEGENDARY",
                    egoQuote = "Kill my emotions. I will destroy everyone in my way.",
                    shootPower = 95,
                    dribble = 92,
                    speed = 88,
                    tactics = 94,
                    physical = 86,
                    egoRating = 96,
                    marketValue = 290,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "bachira",
                    name = "Bachira Meguru",
                    rarity = "LEGENDARY",
                    egoQuote = "My monster tells me to run wild! Dance with me!",
                    shootPower = 80,
                    dribble = 96,
                    speed = 86,
                    tactics = 85,
                    physical = 76,
                    egoRating = 89,
                    marketValue = 290,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "nagi",
                    name = "Nagi Seishiro",
                    rarity = "LEGENDARY",
                    egoQuote = "Football is actually fun... as long as I can dominate.",
                    shootPower = 94,
                    dribble = 88,
                    speed = 82,
                    tactics = 84,
                    physical = 82,
                    egoRating = 91,
                    marketValue = 290,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "barou",
                    name = "Barou Shohei",
                    rarity = "LEGENDARY",
                    egoQuote = "I am the King. Move aside for my goals!",
                    shootPower = 96,
                    dribble = 84,
                    speed = 85,
                    tactics = 78,
                    physical = 95,
                    egoRating = 93,
                    marketValue = 290,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "shidou",
                    name = "Shidou Ryusei",
                    rarity = "LEGENDARY",
                    egoQuote = "Explode! Soccer is the ultimate cellular combustion!",
                    shootPower = 97,
                    dribble = 85,
                    speed = 91,
                    tactics = 76,
                    physical = 93,
                    egoRating = 94,
                    marketValue = 290,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "sae",
                    name = "Itoshi Sae",
                    rarity = "LEGENDARY",
                    egoQuote = "This country's football is pathetic. I'll show you the world.",
                    shootPower = 91,
                    dribble = 95,
                    speed = 90,
                    tactics = 98,
                    physical = 84,
                    egoRating = 97,
                    marketValue = 290,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "chigiri",
                    name = "Chigiri Hyoma",
                    rarity = "RARE",
                    egoQuote = "I won't run away from my speed anymore!",
                    shootPower = 78,
                    dribble = 82,
                    speed = 97,
                    tactics = 78,
                    physical = 75,
                    egoRating = 85,
                    marketValue = 190,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "kunigami",
                    name = "Kunigami Rensuke",
                    rarity = "RARE",
                    egoQuote = "I will become a soccer superhero on this pitch!",
                    shootPower = 91,
                    dribble = 75,
                    speed = 80,
                    tactics = 74,
                    physical = 94,
                    egoRating = 86,
                    marketValue = 190,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "reo",
                    name = "Mikage Reo",
                    rarity = "RARE",
                    egoQuote = "I'll copy everything to make Nagi the world's best.",
                    shootPower = 82,
                    dribble = 84,
                    speed = 82,
                    tactics = 86,
                    physical = 82,
                    egoRating = 83,
                    marketValue = 190,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "gagamaru",
                    name = "Gagamaru Gin",
                    rarity = "COMMON",
                    egoQuote = "I'll stop any ball, even if I have to fly.",
                    shootPower = 75,
                    dribble = 65,
                    speed = 80,
                    tactics = 70,
                    physical = 88,
                    egoRating = 76,
                    marketValue = 50,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "kurona",
                    name = "Kurona Ranze",
                    rarity = "COMMON",
                    egoQuote = "Planet hotline, passing back and forth!",
                    shootPower = 70,
                    dribble = 80,
                    speed = 89,
                    tactics = 82,
                    physical = 72,
                    egoRating = 78,
                    marketValue = 50,
                    isOwned = false,
                    isCaptain = false
                ),
                StrikerEntity(
                    id = "raichi",
                    name = "Raichi Jingo",
                    rarity = "COMMON",
                    egoQuote = "It's all about sexy football and maximum struggle!",
                    shootPower = 73,
                    dribble = 68,
                    speed = 75,
                    tactics = 74,
                    physical = 91,
                    egoRating = 75,
                    marketValue = 50,
                    isOwned = false,
                    isCaptain = false
                )
            )
            strikerDao.insertStrikers(strikers)
            
            // Seed Leaderboard (Simulating top worldwide striker teams)
            val leaderboardEntries = listOf(
                LeaderboardEntity("l1", "Itoshi Rin", "Marionette FC", 24, 2, 98, "rin"),
                LeaderboardEntity("l2", "Itoshi Sae", "Real Madrid Youth", 22, 1, 97, "sae"),
                LeaderboardEntity("l3", "Shidou Ryusei", "Demon Core", 21, 4, 94, "shidou"),
                LeaderboardEntity("l4", "Barou Shohei", "Ubers Kings", 19, 5, 93, "barou"),
                LeaderboardEntity("l5", "Isagi Yoichi", "Egoist Hotline", 18, 3, 92, "isagi"),
                LeaderboardEntity("l6", "Nagi Seishiro", "Manshine Lazy", 17, 6, 91, "nagi"),
                LeaderboardEntity("l7", "Bachira Meguru", "Barcha Playful", 16, 5, 89, "bachira"),
                LeaderboardEntity("l8", "Kunigami Rensuke", "Wildcard FC", 15, 7, 86, "kunigami")
            )
            leaderboardDao.insertLeaderboard(leaderboardEntries)

            // Seed Welcome Notifications
            val notifications = listOf(
                NotificationEntity(
                    title = "Welcome to Blue Lock",
                    message = "Hone your elite soccer skills, train your egoist striker, customize your squad jersey, and dominate the global rankings!",
                    timestamp = System.currentTimeMillis(),
                    type = "SCOUT_NEWS"
                ),
                NotificationEntity(
                    title = "Tournament Update",
                    message = "The Blue Lock Phase 2 World Cup Tournament has begun! High-stakes matches await you.",
                    timestamp = System.currentTimeMillis() - 600000,
                    type = "TOURNAMENT"
                ),
                NotificationEntity(
                    title = "Challenge Request",
                    message = "Team PXG has issued an exhibition match challenge! Do you have the ego to face them?",
                    timestamp = System.currentTimeMillis() - 1200000,
                    type = "MATCH_REQUEST"
                )
            )
            for (notif in notifications) {
                notificationDao.insertNotification(notif)
            }
        }
    }
}
