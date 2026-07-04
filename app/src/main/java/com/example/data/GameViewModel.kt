package com.example.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "blue_lock_egoist_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = GameRepository(
        db.userDao(),
        db.strikerDao(),
        db.notificationDao(),
        db.leaderboardDao(),
        db.dailyMissionDao()
    )

    // UI Navigation State
    private val _currentScreen = MutableStateFlow("onboarding") // onboarding, dashboard, training, scouting, marketplace, matches, dressing_room, pass, leaderboard, notifications, penalty_game, match_sim
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Core Flows from Room
    val userState = repository.userState
    val allStrikers = repository.allStrikers
    val ownedStrikers = repository.ownedStrikers
    val notifications = repository.notifications
    val leaderboard = repository.leaderboard
    val dailyMissions = repository.dailyMissions

    // Scouting Animation & Result States
    private val _scoutResult = MutableStateFlow<ScoutResult?>(null)
    val scoutResult: StateFlow<ScoutResult?> = _scoutResult.asStateFlow()
    
    private val _isScoutingAnimActive = MutableStateFlow(false)
    val isScoutingAnimActive: StateFlow<Boolean> = _isScoutingAnimActive.asStateFlow()

    // Active Penalty Shootout Game State
    private val _penaltyState = MutableStateFlow<PenaltyGameState?>(null)
    val penaltyState: StateFlow<PenaltyGameState?> = _penaltyState.asStateFlow()

    // Active Match Simulation State
    private val _matchSimState = MutableStateFlow<MatchSimState?>(null)
    val matchSimState: StateFlow<MatchSimState?> = _matchSimState.asStateFlow()

    // Active Interactive Match State
    private val _interactiveMatchState = MutableStateFlow<InteractiveMatchState?>(null)
    val interactiveMatchState: StateFlow<InteractiveMatchState?> = _interactiveMatchState.asStateFlow()

    // Training State
    private val _trainingFeedback = MutableStateFlow<String?>(null)
    val trainingFeedback: StateFlow<String?> = _trainingFeedback.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeDatabaseIfEmpty()
            // Check onboarding
            userState.collect { user ->
                if (user != null) {
                    if (user.onboardingCompleted && _currentScreen.value == "onboarding") {
                        _currentScreen.value = "dashboard"
                    } else if (!user.onboardingCompleted && _currentScreen.value != "onboarding") {
                        _currentScreen.value = "onboarding"
                    }
                }
            }
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
        _trainingFeedback.value = null
    }

    fun advanceMissionProgress(missionId: String, increment: Int = 1) {
        viewModelScope.launch {
            val missions = repository.getAllMissions()
            val mission = missions.find { it.id == missionId } ?: return@launch
            if (mission.isCompleted) return@launch
            
            val newVal = (mission.currentValue + increment).coerceAtMost(mission.targetValue)
            val isCompleted = newVal >= mission.targetValue
            
            repository.updateMissionProgress(
                id = missionId,
                value = newVal,
                completed = isCompleted,
                claimed = mission.isClaimed
            )
            
            if (isCompleted) {
                repository.insertNotification(
                    NotificationEntity(
                        title = "Mission Completed!",
                        message = "Ego unlocked! You completed: '${mission.title}'. Claim your +${mission.rewardCoins} Ego Coins!",
                        timestamp = System.currentTimeMillis(),
                        type = "TOURNAMENT"
                    )
                )
            }
        }
    }

    fun claimMissionReward(missionId: String) {
        viewModelScope.launch {
            val missions = repository.getAllMissions()
            val mission = missions.find { it.id == missionId } ?: return@launch
            if (!mission.isCompleted || mission.isClaimed) return@launch
            
            val user = repository.getUserState() ?: return@launch
            
            repository.updateMission(mission.copy(isClaimed = true))
            repository.updateUser(user.copy(coins = user.coins + mission.rewardCoins))
            
            repository.insertNotification(
                NotificationEntity(
                    title = "Mission Reward Claimed",
                    message = "Received +${mission.rewardCoins} Ego Coins for completing '${mission.title}'!",
                    timestamp = System.currentTimeMillis(),
                    type = "TOURNAMENT"
                )
            )
        }
    }

    fun resetDailyMissions() {
        viewModelScope.launch {
            repository.resetAllMissions()
            repository.insertNotification(
                NotificationEntity(
                    title = "Missions Reset!",
                    message = "New daily missions are active! Hone your ego and claim maximum rewards.",
                    timestamp = System.currentTimeMillis(),
                    type = "TOURNAMENT"
                )
            )
        }
    }

    // 1. Captain Selection / Onboarding
    fun selectCaptain(captainId: String, teamName: String) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: UserEntity()
            val captainStriker = repository.getStrikerById(captainId)
            
            if (captainStriker != null) {
                // Update striker ownership
                repository.updateStriker(captainStriker.copy(isOwned = true, isCaptain = true))
                
                // Get default captain style colors
                val hairColor = when (captainId) {
                    "isagi" -> "#0D1B2A"
                    "rin" -> "#122620"
                    "bachira" -> "#E5A93B"
                    "nagi" -> "#EAEAEA"
                    "barou" -> "#2B1A3B"
                    else -> "#1A1A1A"
                }
                
                val eyeColor = when (captainId) {
                    "isagi" -> "#4CC9F0"
                    "rin" -> "#48CAE4"
                    "bachira" -> "#FFB703"
                    "nagi" -> "#FFFFFF"
                    "barou" -> "#D90429"
                    else -> "#00FFCC"
                }

                val updatedUser = user.copy(
                    teamName = teamName.ifBlank { "Team Blue Lock" },
                    captainId = captainId,
                    avatarHairColor = hairColor,
                    avatarEyeColor = eyeColor,
                    onboardingCompleted = true,
                    coins = 150 // start currency
                )
                repository.updateUser(updatedUser)
                
                // Add user to simulated leaderboards
                repository.updateLeaderboard(
                    LeaderboardEntity(
                        id = "user",
                        playerName = "Egoist (You)",
                        teamName = updatedUser.teamName,
                        wins = 0,
                        losses = 0,
                        rating = captainStriker.egoRating,
                        captainId = captainId,
                        isUser = true
                    )
                )
                
                _currentScreen.value = "dashboard"
            }
        }
    }

    // 2. High-Stakes Realistic Training
    fun performTraining(strikerId: String, attribute: String, isHighStakes: Boolean) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            val striker = repository.getStrikerById(strikerId) ?: return@launch
            
            // Validate stats limits and cost
            val trainingCost = if (isHighStakes) 20 else 10
            if (user.coins < trainingCost) {
                _trainingFeedback.value = "Insufficient Ego Coins! Need $trainingCost."
                return@launch
            }

            // Deduct coins
            val updatedCoins = user.coins - trainingCost
            
            // Calculate training outcome
            val successProbability = if (isHighStakes) 60 else 95
            val roll = Random.nextInt(100)
            val isSuccess = roll < successProbability
            
            var updatedStriker = striker.copy(trainingCount = striker.trainingCount + 1)
            var statGain = 0
            
            if (isSuccess) {
                statGain = if (isHighStakes) Random.nextInt(3, 6) else Random.nextInt(1, 3)
                updatedStriker = when (attribute) {
                    "SHOOT" -> updatedStriker.copy(shootPower = (striker.shootPower + statGain).coerceAtMost(100))
                    "DRIBBLE" -> updatedStriker.copy(dribble = (striker.dribble + statGain).coerceAtMost(100))
                    "SPEED" -> updatedStriker.copy(speed = (striker.speed + statGain).coerceAtMost(100))
                    "TACTICS" -> updatedStriker.copy(tactics = (striker.tactics + statGain).coerceAtMost(100))
                    "PHYSICAL" -> updatedStriker.copy(physical = (striker.physical + statGain).coerceAtMost(100))
                    else -> updatedStriker
                }
                
                // Recalculate overall ego rating
                val newEgoRating = updatedStriker.overallRating + 2
                updatedStriker = updatedStriker.copy(egoRating = newEgoRating.coerceAtMost(100))
                
                _trainingFeedback.value = "TRAINING SUCCESS! ${striker.name}'s $attribute grew by +$statGain! (+${statGain * 10} XP)"
            } else {
                // High-Stakes Failure penalty: lose 1 stat point or receive fatigue (represented as -1 temporary drop)
                statGain = -1
                updatedStriker = when (attribute) {
                    "SHOOT" -> updatedStriker.copy(shootPower = (striker.shootPower + statGain).coerceAtLeast(40))
                    "DRIBBLE" -> updatedStriker.copy(dribble = (striker.dribble + statGain).coerceAtLeast(40))
                    "SPEED" -> updatedStriker.copy(speed = (striker.speed + statGain).coerceAtLeast(40))
                    "TACTICS" -> updatedStriker.copy(tactics = (striker.tactics + statGain).coerceAtLeast(40))
                    "PHYSICAL" -> updatedStriker.copy(physical = (striker.physical + statGain).coerceAtLeast(40))
                    else -> updatedStriker
                }
                
                val newEgoRating = (updatedStriker.egoRating - 1).coerceAtLeast(50)
                updatedStriker = updatedStriker.copy(egoRating = newEgoRating)
                _trainingFeedback.value = "TRAINING FAILURE! Over-trained! ${striker.name}'s $attribute dropped by -1 due to fatigue."
            }
            
            repository.updateStriker(updatedStriker)
            
            // Earn player level EXP & Pass EXP
            val expGain = if (isSuccess) (if (isHighStakes) 50 else 25) else 10
            val passExpGain = if (isSuccess) (if (isHighStakes) 40 else 20) else 5
            
            var newExp = user.exp + expGain
            var newLevel = user.level
            if (newExp >= 100) {
                newLevel++
                newExp -= 100
                repository.insertNotification(
                    NotificationEntity(
                        title = "Team Level Up!",
                        message = "Your overall managerial level reached Level $newLevel! +100 Ego Coins bonus rewarded.",
                        timestamp = System.currentTimeMillis(),
                        type = "SCOUT_NEWS"
                    )
                )
            }
            
            // Advance Pass level
            var newPassExp = user.passExp + passExpGain
            var newPassLevel = user.passLevel
            if (newPassExp >= 100) {
                if (newPassLevel < 10) {
                    newPassLevel++
                    newPassExp -= 100
                    repository.insertNotification(
                        NotificationEntity(
                            title = "Ego Pass Progress!",
                            message = "You reached Tier $newPassLevel in your Level-Up Pass! Claim your rewards.",
                            timestamp = System.currentTimeMillis(),
                            type = "TOURNAMENT"
                        )
                    )
                } else {
                    newPassExp = 100 // Cap
                }
            }

            // Save user
            repository.updateUser(
                user.copy(
                    coins = updatedCoins + (if (isSuccess && newLevel > user.level) 100 else 0),
                    level = newLevel,
                    exp = newExp,
                    passLevel = newPassLevel,
                    passExp = newPassExp
                )
            )
            
            // Update User Leaderboard Entry
            val updatedUserRecord = repository.getLeaderboard().find { it.isUser }
            if (updatedUserRecord != null) {
                repository.updateLeaderboard(updatedUserRecord.copy(rating = updatedStriker.egoRating))
            }
            advanceMissionProgress("train_striker")
        }
    }

    // 3. Scouting Draw System
    fun performScout(rarityCategory: String) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            val cost = when (rarityCategory) {
                "COMMON" -> 50
                "RARE" -> 190
                "LEGENDARY" -> 290
                else -> 50
            }
            
            if (user.coins < cost) {
                return@launch
            }
            
            // Trigger animation
            _isScoutingAnimActive.value = true
            _scoutResult.value = null
            delay(2000) // Beautiful 2 seconds dramatic delay
            
            // Tier-based drawing probability calculation
            val randomVal = (1..100).random()
            val drawnRarity = when (rarityCategory) {
                "COMMON" -> {
                    when {
                        randomVal <= 80 -> "COMMON"    // 80% chance
                        randomVal <= 98 -> "RARE"      // 18% chance
                        else -> "LEGENDARY"            // 2% chance
                    }
                }
                "RARE" -> {
                    when {
                        randomVal <= 15 -> "COMMON"    // 15% chance
                        randomVal <= 90 -> "RARE"      // 75% chance
                        else -> "LEGENDARY"            // 10% chance
                    }
                }
                "LEGENDARY" -> {
                    when {
                        randomVal <= 15 -> "RARE"      // 15% chance
                        else -> "LEGENDARY"            // 85% chance
                    }
                }
                else -> "COMMON"
            }
            
            // Filter database strikers
            val all = repository.getAllStrikers()
            var pool = all.filter { it.rarity == drawnRarity }
            if (pool.isEmpty()) {
                pool = all.filter { it.rarity == rarityCategory }
            }
            
            if (pool.isNotEmpty()) {
                val selected = pool.random()
                val isNew = !selected.isOwned
                
                val finalStriker = if (isNew) {
                    selected.copy(isOwned = true)
                } else {
                    // Duplicate Draw Stat Boost: Increases each attribute by +1 up to maximum elite limits
                    selected.copy(
                        shootPower = (selected.shootPower + 1).coerceAtMost(99),
                        dribble = (selected.dribble + 1).coerceAtMost(99),
                        speed = (selected.speed + 1).coerceAtMost(99),
                        tactics = (selected.tactics + 1).coerceAtMost(99),
                        physical = (selected.physical + 1).coerceAtMost(99),
                        egoRating = (selected.egoRating + 1).coerceAtMost(99)
                    )
                }
                
                // Mark as owned and update stats
                repository.updateStriker(finalStriker)
                
                // Deduct coins
                repository.updateUser(user.copy(coins = user.coins - cost))
                
                // Set scouting result
                _scoutResult.value = ScoutResult(finalStriker, isNew)
                
                // Add notification
                val notificationTitle = if (isNew) "Scout Secured!" else "Duplicate Boost!"
                val notificationMsg = if (isNew) {
                    "Egoist striker ${finalStriker.name} (${finalStriker.rarity}) has joined your Blue Lock training program!"
                } else {
                    "DUPLICATE DRAW! ${finalStriker.name} received a +1 attribute boost across all areas (OVR: ${finalStriker.overallRating})!"
                }
                
                repository.insertNotification(
                    NotificationEntity(
                        title = notificationTitle,
                        message = notificationMsg,
                        timestamp = System.currentTimeMillis(),
                        type = "SCOUT_NEWS"
                    )
                )
                advanceMissionProgress("perform_scout")
            }
            _isScoutingAnimActive.value = false
        }
    }
    
    fun clearScoutResult() {
        _scoutResult.value = null
    }

    // 4. Marketplace: Buy or Trade-in (Sell)
    fun buyPlayerDirectly(strikerId: String) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            val striker = repository.getStrikerById(strikerId) ?: return@launch
            
            if (user.coins >= striker.marketValue && !striker.isOwned) {
                repository.updateStriker(striker.copy(isOwned = true))
                repository.updateUser(user.copy(coins = user.coins - striker.marketValue))
                repository.insertNotification(
                    NotificationEntity(
                        title = "Player Acquired",
                        message = "You signed ${striker.name} from the Egoist Market for ${striker.marketValue} Coins!",
                        timestamp = System.currentTimeMillis(),
                        type = "SCOUT_NEWS"
                    )
                )
            }
        }
    }

    fun sellPlayerDirectly(strikerId: String) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            val striker = repository.getStrikerById(strikerId) ?: return@launch
            
            if (striker.isOwned && !striker.isCaptain) {
                // Return 70% trade-in value
                val tradeValue = (striker.marketValue * 0.7).toInt()
                repository.updateStriker(striker.copy(isOwned = false))
                repository.updateUser(user.copy(coins = user.coins + tradeValue))
                repository.insertNotification(
                    NotificationEntity(
                        title = "Player Traded Out",
                        message = "You traded ${striker.name} back to the marketplace for $tradeValue Coins.",
                        timestamp = System.currentTimeMillis(),
                        type = "SCOUT_NEWS"
                    )
                )
            }
        }
    }

    // 5. Custom Jersey & Dressing personalization
    fun updateJerseyDesign(baseColor: String, stripeColor: String, pattern: String, text: String, number: String) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            repository.updateUser(
                user.copy(
                    jerseyBaseColor = baseColor,
                    jerseyStripeColor = stripeColor,
                    jerseyPattern = pattern,
                    jerseyText = text.ifBlank { "EGOIST" },
                    jerseyNumber = number.ifBlank { "11" }
                )
            )
        }
    }

    fun updateAvatarDressing(hairStyle: String, hairColor: String, eyeStyle: String, eyeColor: String, skinColor: String) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            repository.updateUser(
                user.copy(
                    avatarHairStyle = hairStyle,
                    avatarHairColor = hairColor,
                    avatarEyeStyle = eyeStyle,
                    avatarEyeColor = eyeColor,
                    avatarSkinColor = skinColor
                )
            )
        }
    }

    // 6. Pass Claim Rewards
    fun claimPassReward(level: Int, isPremium: Boolean) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            if (level > user.passLevel) return@launch
            
            // Give reward
            val coinReward = if (isPremium) {
                if (!user.isPremiumPassUnlocked) return@launch
                when (level) {
                    1 -> 150
                    2 -> 200
                    3 -> 250
                    4 -> 300
                    5 -> 400
                    6 -> 500
                    7 -> 600
                    8 -> 700
                    9 -> 800
                    10 -> 1000
                    else -> 100
                }
            } else {
                when (level) {
                    1 -> 30
                    2 -> 50
                    3 -> 70
                    4 -> 90
                    5 -> 120
                    6 -> 150
                    7 -> 180
                    8 -> 210
                    9 -> 250
                    10 -> 400
                    else -> 20
                }
            }
            
            repository.updateUser(user.copy(coins = user.coins + coinReward))
            repository.insertNotification(
                NotificationEntity(
                    title = "Pass Reward Claimed!",
                    message = "Claimed Tier $level ${if (isPremium) "Premium" else "Free"} Reward! Recieved +$coinReward Ego Coins.",
                    timestamp = System.currentTimeMillis(),
                    type = "SCOUT_NEWS"
                )
            )
        }
    }

    fun purchasePremiumPass() {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            // Unlocks Premium Pass directly!
            repository.updateUser(user.copy(isPremiumPassUnlocked = true, premiumCoins = (user.premiumCoins - 30).coerceAtLeast(0)))
            repository.insertNotification(
                NotificationEntity(
                    title = "Premium Pass Active!",
                    message = "Congratulations! You have unlocked the Ego Premium Level-Up Pass! Massive Legendary rewards await.",
                    timestamp = System.currentTimeMillis(),
                    type = "TOURNAMENT"
                )
            )
        }
    }

    // 7. Standalone & Intertwined Penalty Shootout Game
    fun startPenaltyGame(onMatchCompleted: ((Boolean) -> Unit)? = null) {
        _penaltyState.value = PenaltyGameState(
            round = 1,
            userGoals = 0,
            aiGoals = 0,
            currentRole = "STRIKER", // alternate "STRIKER" (shoot) and "GOALKEEPER" (save)
            narrative = "The spotlight is on you. Focus your ego and take the shot!",
            lastShooterChoice = null,
            lastKeeperChoice = null,
            isRoundActive = true,
            isGameCompleted = false,
            onMatchCompleted = onMatchCompleted
        )
        _currentScreen.value = "penalty_game"
    }

    fun submitPenaltyChoice(choice: String) { // "TOP_LEFT", "TOP_RIGHT", "BOTTOM_LEFT", "BOTTOM_RIGHT", "CENTER"
        val state = _penaltyState.value ?: return
        if (!state.isRoundActive || state.isGameCompleted) return
        
        viewModelScope.launch {
            val aiChoices = listOf("TOP_LEFT", "TOP_RIGHT", "BOTTOM_LEFT", "BOTTOM_RIGHT", "CENTER")
            val aiChoice = aiChoices.random()
            
            var userGoals = state.userGoals
            var aiGoals = state.aiGoals
            var outcomeText = ""
            
            if (state.currentRole == "STRIKER") {
                // User is shooting, AI is keeper
                if (choice == aiChoice) {
                    outcomeText = "SAVED! The AI goalkeeper read your eyes perfectly and dived $aiChoice!"
                } else {
                    userGoals++
                    outcomeText = "GOAL! You blasted it into the $choice while the goalkeeper dived $aiChoice!"
                }
            } else {
                // AI is shooting, User is keeper (diving)
                if (choice == aiChoice) {
                    outcomeText = "EXCEPTIONAL SAVE! You read their run-up perfectly and locked down the $choice!"
                } else {
                    aiGoals++
                    outcomeText = "CONCEDED! The AI striker slipped it into the $aiChoice while you dived $choice."
                }
            }
            
            // Advance role or round
            val nextRole = if (state.currentRole == "STRIKER") "GOALKEEPER" else "STRIKER"
            val nextRound = if (nextRole == "STRIKER") state.round + 1 else state.round
            
            // Check if game is completed (standard 3 rounds in our quick simulator to keep it fast and horizontal, or 5 rounds)
            val maxRounds = 3
            val isCompleted = nextRound > maxRounds
            
            var gameResultNarrative = outcomeText
            if (isCompleted) {
                val win = userGoals >= aiGoals
                gameResultNarrative += if (win) {
                    "\n\nVICTORY! You dominated the penalty box. Your ego reigns supreme! (+50 Ego Coins)"
                } else {
                    "\n\nDEFEAT! Your ego faltered in the clutch. Train harder and reclaim your throne. (+30 Ego Coins)"
                }
                
                // Reward coins and update user stats
                val user = repository.getUserState()
                if (user != null) {
                    val reward = if (win) 50 else 30
                    val newWins = if (win) user.wins + 1 else user.wins
                    val newLosses = if (win) user.losses else user.losses + 1
                    
                    repository.updateUser(user.copy(
                        coins = user.coins + reward,
                        wins = newWins,
                        losses = newLosses
                    ))
                    
                    // Update user's leaderboard rating
                    val userRecord = repository.getLeaderboard().find { it.isUser }
                    if (userRecord != null) {
                        repository.updateLeaderboard(userRecord.copy(
                            wins = newWins,
                            losses = newLosses,
                            rating = (userRecord.rating + (if (win) 15 else -5)).coerceAtLeast(10)
                        ))
                    }
                }
                
                // Track daily missions for play and win
                advanceMissionProgress("play_match")
                if (win) {
                    advanceMissionProgress("win_match")
                }
                
                // Callback if embedded in career match
                state.onMatchCompleted?.invoke(win)
            }
            
            _penaltyState.value = state.copy(
                round = nextRound,
                userGoals = userGoals,
                aiGoals = aiGoals,
                currentRole = nextRole,
                narrative = gameResultNarrative,
                lastShooterChoice = if (state.currentRole == "STRIKER") choice else aiChoice,
                lastKeeperChoice = if (state.currentRole == "STRIKER") aiChoice else choice,
                isRoundActive = false,
                isGameCompleted = isCompleted
            )
        }
    }
    
    fun nextPenaltyRound() {
        val state = _penaltyState.value ?: return
        if (state.isGameCompleted) {
            _currentScreen.value = "dashboard"
            _penaltyState.value = null
        } else {
            _penaltyState.value = state.copy(
                isRoundActive = true,
                narrative = if (state.currentRole == "STRIKER") {
                    "Round ${state.round}: You are the Striker. Pick a target area to strike!"
                } else {
                    "Round ${state.round}: You are the Goalkeeper. Pick a corner to dive and save!"
                }
            )
        }
    }

    // 8. Match Simulation Mode
    fun startMatchSimulation(matchType: String, opponentName: String, opponentRating: Int, rewardCoins: Int) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            val owned = repository.getOwnedStrikers()
            
            if (owned.isEmpty()) {
                _trainingFeedback.value = "Select a captain or hire strikers before playing matches!"
                return@launch
            }
            
            val teamRating = owned.map { it.overallRating }.average().toInt()
            
            _matchSimState.value = MatchSimState(
                matchType = matchType,
                opponentName = opponentName,
                opponentRating = opponentRating,
                userTeamRating = teamRating,
                currentMinute = 0,
                userScore = 0,
                opponentScore = 0,
                logs = listOf("The match between ${user.teamName} and $opponentName has kicked off!"),
                status = "SIMULATING",
                rewardCoins = rewardCoins
            )
            _currentScreen.value = "match_sim"
            runSimulatedMatchTimeline()
        }
    }

    private fun runSimulatedMatchTimeline() {
        viewModelScope.launch {
            var state = _matchSimState.value ?: return@launch
            val narrativeQuotes = listOf(
                "Isagi analyzes the defense, triggering Metavision!",
                "Rin shreds the midfield with a cold, ruthless dribble.",
                "Bachira launches an eccentric elastic dance down the flank!",
                "Barou screams and muscles his way through the center-backs!",
                "Nagi traps a wild, looping lob in mid-air with unbelievable poise!"
            )
            
            // Simulating 3 key game events
            for (i in 1..3) {
                delay(1200)
                state = _matchSimState.value ?: return@launch
                val currentMinute = i * 25 + Random.nextInt(-5, 5)
                
                // Determine event outcome
                val ratio = state.userTeamRating.toFloat() / (state.userTeamRating + state.opponentRating)
                val isUserEvent = Random.nextFloat() < ratio
                
                var userScore = state.userScore
                var opponentScore = state.opponentScore
                val eventLog: String
                
                if (isUserEvent) {
                    val isGoal = Random.nextBoolean()
                    if (isGoal) {
                        userScore++
                        eventLog = "Goal! [${currentMinute}'] ${narrativeQuotes.random()} He blasts a stunning shot past the keeper!"
                    } else {
                        eventLog = "Opportunity! [${currentMinute}'] Your squad breaks through the backline, but the keeper deflects it out."
                    }
                } else {
                    val isGoal = Random.nextBoolean()
                    if (isGoal) {
                        opponentScore++
                        eventLog = "Goal! [${currentMinute}'] $state.opponentName mounts a crushing tactical counter and slips one in."
                    } else {
                        eventLog = "Defended! [${currentMinute}'] $state.opponentName unleashes a thunderous strike, but your goalie acrobaticaly parries."
                    }
                }
                
                _matchSimState.value = state.copy(
                    currentMinute = currentMinute,
                    userScore = userScore,
                    opponentScore = opponentScore,
                    logs = state.logs + eventLog
                )
            }
            
            // High-stakes moment! At 85th minute, final score is locked, but triggers high-stakes penalty kicker moment to decide!
            delay(1200)
            state = _matchSimState.value ?: return@launch
            val highStakesLog = "HIGH STAKES CLUTCH MOMENT! [85'] Score is ${state.userScore} - ${state.opponentScore}. The referee blows the whistle for a penalty! Your captain steps up..."
            _matchSimState.value = state.copy(
                currentMinute = 85,
                logs = state.logs + highStakesLog,
                status = "PENDING_PENALTY"
            )
        }
    }
    
    fun resolveMatchPenalty(userWonPenalty: Boolean) {
        viewModelScope.launch {
            val state = _matchSimState.value ?: return@launch
            var userScore = state.userScore
            var opponentScore = state.opponentScore
            
            if (userWonPenalty) {
                userScore++
            } else {
                opponentScore++
            }
            
            val isDrawAt90 = userScore == opponentScore
            
            if (isDrawAt90) {
                // If draw at 90', we trigger Extra 40 minutes of intense play!
                val extraTimeIntroLog = "FULL TIME DEADLOCK! [90'] Score: $userScore - $opponentScore. " +
                        "As per Blue Lock Crucible rules, a level score at 90 minutes triggers an extra 40 minutes of grueling extra time to decide the ultimate egoist!"
                
                _matchSimState.value = state.copy(
                    currentMinute = 90,
                    userScore = userScore,
                    opponentScore = opponentScore,
                    logs = state.logs + extraTimeIntroLog,
                    status = "SIMULATING"
                )
                
                // Simulate extra time events in a timeline
                delay(1800)
                
                // Minute 110: First extra time event
                val currentState1 = _matchSimState.value ?: return@launch
                val ratio = currentState1.userTeamRating.toFloat() / (currentState1.userTeamRating + currentState1.opponentRating)
                val isUserEvent1 = Random.nextFloat() < ratio
                val isGoal1 = Random.nextFloat() < 0.35f // 35% chance of goal during extra time
                
                val eventLog1: String
                if (isUserEvent1) {
                    if (isGoal1) {
                        userScore++
                        eventLog1 = "Goal! [110'] Rin curls an incredible curved trivela shot into the upper 90! Extra time advantage to your squad!"
                    } else {
                        eventLog1 = "Opportunity! [110'] Isagi fires a volley off a corner kick, but the tired opponent goalie acrobatically tips it over."
                    }
                } else {
                    if (isGoal1) {
                        opponentScore++
                        eventLog1 = "Goal! [110'] ${state.opponentName} exploits a defensive gap and slots home an elegant extra-time goal!"
                    } else {
                        eventLog1 = "Defended! [110'] ${state.opponentName} fires from a distance, but your center-backs form an impenetrable block!"
                    }
                }
                
                _matchSimState.value = currentState1.copy(
                    currentMinute = 110,
                    userScore = userScore,
                    opponentScore = opponentScore,
                    logs = currentState1.logs + eventLog1
                )
                
                delay(1800)
                
                // Minute 130: End of extra 40 minutes!
                val currentState2 = _matchSimState.value ?: return@launch
                val isUserEvent2 = Random.nextFloat() < ratio
                val isGoal2 = Random.nextFloat() < 0.30f // 30% chance of a late late goal
                
                val eventLog2: String
                if (isUserEvent2) {
                    if (isGoal2) {
                        userScore++
                        eventLog2 = "Goal! [130'] CLUTCH! Barou charges forward like a wild beast and smashes a thunderous strike into the net! Pure ego!"
                    } else {
                        eventLog2 = "Opportunity! [130'] Bachira executes a brilliant elastic dance but is slide-tackled at the last fraction of a second."
                    }
                } else {
                    if (isGoal2) {
                        opponentScore++
                        eventLog2 = "Goal! [130'] HEARTBREAK! ${state.opponentName} converts a lightning-fast counter-attack in the final minute!"
                    } else {
                        eventLog2 = "Saved! [130'] Your goalkeeper dives full stretch to keep out a dangerous low header. Phenomenal save!"
                    }
                }
                
                val isVictory = userScore > opponentScore
                val isDraw = userScore == opponentScore
                
                val finalLog = "EXTRA TIME FULL TIME! [130'] Final score: $userScore - $opponentScore. " + when {
                    isVictory -> "A magnificent egoist triumph in extra time! You conquered ${state.opponentName}."
                    isDraw -> "A legendary battle ends in a draw even after extra time. Your egos are immortalized."
                    else -> "Defeat after 130 minutes of exhausting play. Rest, train, and return stronger."
                }
                
                // Save final results
                val user = repository.getUserState()
                if (user != null) {
                    val coinsEarned = if (isVictory) 50 else if (isDraw) 40 else 30
                    val newWins = if (isVictory) user.wins + 1 else user.wins
                    val newLosses = if (!isVictory && !isDraw) user.losses + 1 else user.losses
                    
                    repository.updateUser(user.copy(
                        coins = user.coins + coinsEarned,
                        wins = newWins,
                        losses = newLosses
                    ))
                    
                    // Update leaderboard user record
                    val userRecord = repository.getLeaderboard().find { it.isUser }
                    if (userRecord != null) {
                        val ratingChange = if (isVictory) 20 else if (isDraw) 5 else -10
                        repository.updateLeaderboard(userRecord.copy(
                            wins = newWins,
                            losses = newLosses,
                            rating = (userRecord.rating + ratingChange).coerceAtLeast(10)
                        ))
                    }
                    
                    // Add Notification
                    repository.insertNotification(
                        NotificationEntity(
                            title = "Match Results (Extra Time)",
                            message = "Your match against ${state.opponentName} ended $userScore - $opponentScore after Extra Time! You claimed +$coinsEarned Coins!",
                            timestamp = System.currentTimeMillis(),
                            type = "TOURNAMENT"
                        )
                    )
                    
                    // Track daily missions for match completion
                    advanceMissionProgress("play_match")
                    if (isVictory) {
                        advanceMissionProgress("win_match")
                    }
                }
                
                _matchSimState.value = currentState2.copy(
                    currentMinute = 130,
                    userScore = userScore,
                    opponentScore = opponentScore,
                    logs = currentState2.logs + eventLog2 + finalLog,
                    status = if (isVictory) "VICTORY" else if (isDraw) "DRAW" else "DEFEAT"
                )
                
            } else {
                // If not draw, standard 90' finish
                val isVictory = userScore > opponentScore
                val isDraw = userScore == opponentScore
                
                val finalLog = "FULL TIME! [90'] Final score: $userScore - $opponentScore. " + when {
                    isVictory -> "A magnificent egoist triumph! You conquered ${state.opponentName}."
                    isDraw -> "A grueling battle ends in a draw. Iron sharpens iron."
                    else -> "Defeat. Your strikers failed to establish dominance."
                }
                
                // Save results
                val user = repository.getUserState()
                if (user != null) {
                    val coinsEarned = if (isVictory) 50 else if (isDraw) 40 else 30
                    val newWins = if (isVictory) user.wins + 1 else user.wins
                    val newLosses = if (!isVictory && !isDraw) user.losses + 1 else user.losses
                    
                    repository.updateUser(user.copy(
                        coins = user.coins + coinsEarned,
                        wins = newWins,
                        losses = newLosses
                    ))
                    
                    // Update leaderboard user record
                    val userRecord = repository.getLeaderboard().find { it.isUser }
                    if (userRecord != null) {
                        val ratingChange = if (isVictory) 20 else if (isDraw) 5 else -10
                        repository.updateLeaderboard(userRecord.copy(
                            wins = newWins,
                            losses = newLosses,
                            rating = (userRecord.rating + ratingChange).coerceAtLeast(10)
                        ))
                    }
                    
                    // Add Notification
                    repository.insertNotification(
                        NotificationEntity(
                            title = "Match Results",
                            message = "Your match against ${state.opponentName} ended $userScore - $opponentScore. You claimed +$coinsEarned Coins!",
                            timestamp = System.currentTimeMillis(),
                            type = "TOURNAMENT"
                        )
                    )
                    
                    // Track daily missions for match completion
                    advanceMissionProgress("play_match")
                    if (isVictory) {
                        advanceMissionProgress("win_match")
                    }
                }
                
                _matchSimState.value = state.copy(
                    currentMinute = 90,
                    userScore = userScore,
                    opponentScore = opponentScore,
                    logs = state.logs + finalLog,
                    status = if (isVictory) "VICTORY" else if (isDraw) "DRAW" else "DEFEAT"
                )
            }
        }
    }
    
    fun finishMatchSim() {
        _matchSimState.value = null
        _currentScreen.value = "matches"
    }

    fun startInteractiveMatch(matchType: String, opponentName: String, opponentRating: Int, rewardCoins: Int) {
        viewModelScope.launch {
            val user = repository.getUserState() ?: return@launch
            val owned = repository.getOwnedStrikers()
            
            if (owned.isEmpty()) {
                _trainingFeedback.value = "Select a captain or hire strikers before playing matches!"
                return@launch
            }
            
            val teamRating = owned.map { it.overallRating }.average().toInt()
            
            _interactiveMatchState.value = InteractiveMatchState(
                opponentName = opponentName,
                opponentRating = opponentRating,
                userTeamRating = teamRating,
                rewardCoins = rewardCoins,
                isGameCompleted = false,
                userScore = 0,
                opponentScore = 0
            )
            _currentScreen.value = "interactive_match"
        }
    }

    fun finishInteractiveMatch(userScore: Int, opponentScore: Int) {
        viewModelScope.launch {
            val state = _interactiveMatchState.value ?: return@launch
            val isVictory = userScore > opponentScore
            val isDraw = userScore == opponentScore
            
            val user = repository.getUserState()
            if (user != null) {
                val coinsEarned = if (isVictory) state.rewardCoins else if (isDraw) (state.rewardCoins * 0.7f).toInt() else (state.rewardCoins * 0.5f).toInt()
                val newWins = if (isVictory) user.wins + 1 else user.wins
                val newLosses = if (!isVictory && !isDraw) user.losses + 1 else user.losses
                
                repository.updateUser(user.copy(
                    coins = user.coins + coinsEarned,
                    wins = newWins,
                    losses = newLosses
                ))
                
                // Update leaderboard user record
                val userRecord = repository.getLeaderboard().find { it.isUser }
                if (userRecord != null) {
                    val ratingChange = if (isVictory) 20 else if (isDraw) 5 else -10
                    repository.updateLeaderboard(userRecord.copy(
                        wins = newWins,
                        losses = newLosses,
                        rating = (userRecord.rating + ratingChange).coerceAtLeast(10)
                    ))
                }
                
                // Add Notification
                repository.insertNotification(
                    NotificationEntity(
                        title = "Interactive Match Results",
                        message = "Your active field match against ${state.opponentName} ended $userScore - $opponentScore! You claimed +$coinsEarned Coins!",
                        timestamp = System.currentTimeMillis(),
                        type = "TOURNAMENT"
                    )
                )
                
                // Track daily missions for match completion
                advanceMissionProgress("play_match")
                if (isVictory) {
                    advanceMissionProgress("win_match")
                }
            }
            
            _interactiveMatchState.value = null
            _currentScreen.value = "matches"
        }
    }

    fun cancelInteractiveMatch() {
        _interactiveMatchState.value = null
        _currentScreen.value = "matches"
    }

    // 9. Interactive Notifications Action
    fun acceptMatchRequest(notificationId: Int, opponentName: String, opponentRating: Int) {
        viewModelScope.launch {
            repository.deleteNotification(notificationId)
            // Launch exhibition match instantly!
            startMatchSimulation("EXHIBITION", opponentName, opponentRating, 100)
        }
    }
    
    fun dismissNotification(id: Int) {
        viewModelScope.launch {
            repository.deleteNotification(id)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }
}

data class PenaltyGameState(
    val round: Int,
    val userGoals: Int,
    val aiGoals: Int,
    val currentRole: String, // STRIKER, GOALKEEPER
    val narrative: String,
    val lastShooterChoice: String?,
    val lastKeeperChoice: String?,
    val isRoundActive: Boolean,
    val isGameCompleted: Boolean,
    val onMatchCompleted: ((Boolean) -> Unit)? = null
)

data class MatchSimState(
    val matchType: String,
    val opponentName: String,
    val opponentRating: Int,
    val userTeamRating: Int,
    val currentMinute: Int,
    val userScore: Int,
    val opponentScore: Int,
    val logs: List<String>,
    val status: String, // SIMULATING, PENDING_PENALTY, VICTORY, DRAW, DEFEAT
    val rewardCoins: Int
)

data class InteractiveMatchState(
    val opponentName: String,
    val opponentRating: Int,
    val userTeamRating: Int,
    val rewardCoins: Int,
    val isGameCompleted: Boolean = false,
    val userScore: Int = 0,
    val opponentScore: Int = 0
)
