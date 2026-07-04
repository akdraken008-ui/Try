package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GameViewModel
import com.example.ui.*
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BlueLockBg
import com.example.ui.theme.BlueLockSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: GameViewModel = viewModel()
                
                val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
                val userState by viewModel.userState.collectAsStateWithLifecycle(initialValue = null)
                val strikers by viewModel.allStrikers.collectAsStateWithLifecycle(initialValue = emptyList())
                val ownedStrikers by viewModel.ownedStrikers.collectAsStateWithLifecycle(initialValue = emptyList())
                val notifications by viewModel.notifications.collectAsStateWithLifecycle(initialValue = emptyList())
                val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle(initialValue = emptyList())
                val scoutingAnimActive by viewModel.isScoutingAnimActive.collectAsStateWithLifecycle()
                val scoutResult by viewModel.scoutResult.collectAsStateWithLifecycle()
                val penaltyState by viewModel.penaltyState.collectAsStateWithLifecycle()
                val matchSimState by viewModel.matchSimState.collectAsStateWithLifecycle()
                val interactiveMatchState by viewModel.interactiveMatchState.collectAsStateWithLifecycle()
                val trainingFeedback by viewModel.trainingFeedback.collectAsStateWithLifecycle()
                val dailyMissions by viewModel.dailyMissions.collectAsStateWithLifecycle(initialValue = emptyList())

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(BlueLockBg)
                    ) {
                        val user = userState
                        if (user == null) {
                            // Loading state
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = NeonCyan)
                            }
                        } else if (!user.onboardingCompleted) {
                            OnboardingView(viewModel = viewModel)
                        } else {
                            // Main Horizontal Game Interface with Bento Spacing
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // 1. Bento Compact Scrolling Navigation Column (Sidebar)
                                Column(
                                    modifier = Modifier
                                        .width(76.dp)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(BlueLockSurface)
                                        .border(
                                            width = 1.dp,
                                            color = BentoBorder,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top)
                                ) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    // Custom Bento Logo Badge
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(NeonCyan.copy(alpha = 0.12f))
                                            .border(1.dp, NeonCyan, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "EGO",
                                            color = NeonCyan,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            letterSpacing = 0.5.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Navigation Items as micro-bento interactive items
                                    val navItems = listOf(
                                        Triple("dashboard", Icons.Default.Home, "Home"),
                                        Triple("missions", Icons.Default.FactCheck, "Missions"),
                                        Triple("training", Icons.Default.SportsFootball, "Train"),
                                        Triple("scouting", Icons.Default.GroupAdd, "Scout"),
                                        Triple("marketplace", Icons.Default.Storefront, "Market"),
                                        Triple("matches", Icons.Default.EmojiEvents, "Matches"),
                                        Triple("dressing_room", Icons.Default.Checkroom, "Jersey"),
                                        Triple("pass", Icons.Default.ConfirmationNumber, "Pass"),
                                        Triple("leaderboard", Icons.Default.Leaderboard, "Ranks"),
                                        Triple("notifications", Icons.Default.Notifications, "Alerts")
                                    )

                                    navItems.forEach { (screen, icon, label) ->
                                        val isSelected = currentScreen == screen
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .padding(horizontal = 4.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isSelected) NeonCyan.copy(alpha = 0.12f) else Color.Transparent)
                                                .border(1.dp, if (isSelected) NeonCyan else Color.Transparent, RoundedCornerShape(12.dp))
                                                .clickable { viewModel.navigateTo(screen) }
                                                .testTag("nav_btn_$screen"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = label,
                                                    tint = if (isSelected) NeonCyan else TextSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = label,
                                                    fontSize = 7.5.sp,
                                                    color = if (isSelected) NeonCyan else TextSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                // 2. Dynamic Content Screen Workspace (Bento container spacing)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    when (currentScreen) {
                                        "dashboard" -> DashboardView(
                                            viewModel = viewModel,
                                            user = user,
                                            owned = ownedStrikers,
                                            notifs = notifications,
                                            missions = dailyMissions
                                        )
                                        "missions" -> DailyMissionsView(
                                            viewModel = viewModel,
                                            missions = dailyMissions
                                        )
                                        "training" -> TrainingView(
                                            viewModel = viewModel,
                                            owned = ownedStrikers,
                                            user = user,
                                            feedback = trainingFeedback
                                        )
                                        "scouting" -> ScoutingView(
                                            viewModel = viewModel,
                                            user = user,
                                            animActive = scoutingAnimActive,
                                            result = scoutResult
                                        )
                                        "marketplace" -> MarketplaceView(
                                            viewModel = viewModel,
                                            user = user,
                                            strikers = strikers
                                        )
                                        "matches" -> MatchesView(
                                            viewModel = viewModel
                                        )
                                        "dressing_room" -> CustomizationView(
                                            viewModel = viewModel,
                                            user = user
                                        )
                                        "pass" -> EgoPassView(
                                            viewModel = viewModel,
                                            user = user
                                        )
                                        "leaderboard" -> LeaderboardView(
                                            viewModel = viewModel,
                                            leaderboard = leaderboard
                                        )
                                        "notifications" -> NotificationsView(
                                            viewModel = viewModel,
                                            notifications = notifications
                                        )
                                        "penalty_game" -> penaltyState?.let {
                                            PenaltyGameView(viewModel = viewModel, state = it)
                                        }
                                        "match_sim" -> matchSimState?.let {
                                            MatchSimView(viewModel = viewModel, state = it)
                                        }
                                        "interactive_match" -> interactiveMatchState?.let { state ->
                                            InteractiveMatchView(viewModel = viewModel, state = state)
                                        }
                                        else -> DashboardView(
                                            viewModel = viewModel,
                                            user = user,
                                            owned = ownedStrikers,
                                            notifs = notifications,
                                            missions = dailyMissions
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
