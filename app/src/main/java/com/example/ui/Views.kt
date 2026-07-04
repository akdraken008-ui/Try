package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*

// --------------------------------------------------
// 1. VISUAL RENDERING COMPONENTS (CANVAS DRAWS)
// --------------------------------------------------

@Composable
fun AvatarPreview(user: UserEntity, size: Dp = 100.dp) {
    Canvas(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .border(2.dp, Color(android.graphics.Color.parseColor(user.avatarEyeColor)), CircleShape)
            .background(BlueLockSurfaceVariant)
    ) {
        val w = size.toPx()
        val h = size.toPx()

        // Face Skin
        val skinColor = Color(android.graphics.Color.parseColor(user.avatarSkinColor))
        drawCircle(color = skinColor, radius = w * 0.35f, center = Offset(w * 0.5f, h * 0.5f))

        // Eyes
        val eyeColor = Color(android.graphics.Color.parseColor(user.avatarEyeColor))
        val eyeY = h * 0.48f
        
        when (user.avatarEyeStyle) {
            "EGO_FLARE" -> {
                // Fiery flare eye rings
                drawCircle(color = Color.Black, radius = w * 0.05f, center = Offset(w * 0.4f, eyeY))
                drawCircle(color = Color.Black, radius = w * 0.05f, center = Offset(w * 0.6f, eyeY))
                drawCircle(color = eyeColor, radius = w * 0.025f, center = Offset(w * 0.4f, eyeY))
                drawCircle(color = eyeColor, radius = w * 0.025f, center = Offset(w * 0.6f, eyeY))
                // Flares
                drawArc(color = eyeColor, startAngle = -30f, sweepAngle = 60f, useCenter = false,
                    size = Size(w * 0.15f, h * 0.15f), topLeft = Offset(w * 0.325f, eyeY - h * 0.075f), style = Stroke(width = 3f))
                drawArc(color = eyeColor, startAngle = 150f, sweepAngle = 60f, useCenter = false,
                    size = Size(w * 0.15f, h * 0.15f), topLeft = Offset(w * 0.525f, eyeY - h * 0.075f), style = Stroke(width = 3f))
            }
            "METAVISION" -> {
                // Tech grid eyes
                drawRect(color = eyeColor, topLeft = Offset(w * 0.36f, eyeY - 4f), size = Size(w * 0.08f, 8f))
                drawRect(color = eyeColor, topLeft = Offset(w * 0.56f, eyeY - 4f), size = Size(w * 0.08f, 8f))
                drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.4f, eyeY))
                drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.6f, eyeY))
            }
            "FOCUS" -> {
                // Crosshair eyes
                drawCircle(color = Color.Black, radius = w * 0.04f, center = Offset(w * 0.4f, eyeY))
                drawCircle(color = Color.Black, radius = w * 0.04f, center = Offset(w * 0.6f, eyeY))
                drawLine(color = eyeColor, start = Offset(w * 0.35f, eyeY), end = Offset(w * 0.45f, eyeY), strokeWidth = 3f)
                drawLine(color = eyeColor, start = Offset(w * 0.4f, eyeY - 10f), end = Offset(w * 0.4f, eyeY + 10f), strokeWidth = 3f)
                drawLine(color = eyeColor, start = Offset(w * 0.55f, eyeY), end = Offset(w * 0.65f, eyeY), strokeWidth = 3f)
                drawLine(color = eyeColor, start = Offset(w * 0.6f, eyeY - 10f), end = Offset(w * 0.6f, eyeY + 10f), strokeWidth = 3f)
            }
            else -> {
                // CALM
                drawCircle(color = Color.Black, radius = w * 0.04f, center = Offset(w * 0.4f, eyeY))
                drawCircle(color = Color.Black, radius = w * 0.04f, center = Offset(w * 0.6f, eyeY))
                drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.38f, eyeY - 2f))
                drawCircle(color = Color.White, radius = w * 0.015f, center = Offset(w * 0.58f, eyeY - 2f))
            }
        }

        // Hair Styles
        val hairColor = Color(android.graphics.Color.parseColor(user.avatarHairColor))
        when (user.avatarHairStyle) {
            "SPIKY_EGO" -> {
                val path = Path().apply {
                    moveTo(w * 0.2f, h * 0.4f)
                    lineTo(w * 0.15f, h * 0.25f)
                    lineTo(w * 0.3f, h * 0.3f)
                    lineTo(w * 0.35f, h * 0.1f)
                    lineTo(w * 0.48f, h * 0.22f)
                    lineTo(w * 0.55f, h * 0.08f)
                    lineTo(w * 0.62f, h * 0.25f)
                    lineTo(w * 0.72f, h * 0.15f)
                    lineTo(w * 0.75f, h * 0.35f)
                    lineTo(w * 0.85f, h * 0.28f)
                    lineTo(w * 0.8f, h * 0.45f)
                    lineTo(w * 0.75f, h * 0.5f)
                    quadraticTo(w * 0.5f, h * 0.1f, w * 0.25f, h * 0.45f)
                    close()
                }
                drawPath(path = path, color = hairColor)
            }
            "FLOWING" -> {
                val path = Path().apply {
                    moveTo(w * 0.2f, h * 0.45f)
                    quadraticTo(w * 0.15f, h * 0.1f, w * 0.5f, h * 0.12f)
                    quadraticTo(w * 0.85f, h * 0.1f, w * 0.8f, h * 0.45f)
                    lineTo(w * 0.85f, h * 0.6f)
                    lineTo(w * 0.75f, h * 0.5f)
                    quadraticTo(w * 0.5f, h * 0.25f, w * 0.25f, h * 0.5f)
                    lineTo(w * 0.15f, h * 0.6f)
                    close()
                }
                drawPath(path = path, color = hairColor)
            }
            "MESSY" -> {
                val path = Path().apply {
                    moveTo(w * 0.22f, h * 0.42f)
                    lineTo(w * 0.28f, h * 0.2f)
                    lineTo(w * 0.4f, h * 0.25f)
                    lineTo(w * 0.45f, h * 0.15f)
                    lineTo(w * 0.55f, h * 0.18f)
                    lineTo(w * 0.65f, h * 0.14f)
                    lineTo(w * 0.7f, h * 0.28f)
                    lineTo(w * 0.78f, h * 0.38f)
                    quadraticTo(w * 0.5f, h * 0.25f, w * 0.22f, h * 0.42f)
                    close()
                }
                drawPath(path = path, color = hairColor)
            }
            else -> {
                // SHAVED / BUZZ (Simple crop)
                drawArc(color = hairColor, startAngle = 180f, sweepAngle = 180f, useCenter = true,
                    size = Size(w * 0.64f, h * 0.35f), topLeft = Offset(w * 0.18f, h * 0.2f))
            }
        }

        // Custom Jersey Collar Preview
        val jBase = Color(android.graphics.Color.parseColor(user.jerseyBaseColor))
        val jStripe = Color(android.graphics.Color.parseColor(user.jerseyStripeColor))
        val neckPath = Path().apply {
            moveTo(w * 0.35f, h * 0.72f)
            lineTo(w * 0.5f, h * 0.85f)
            lineTo(w * 0.65f, h * 0.72f)
            lineTo(w * 0.75f, h * 0.95f)
            lineTo(w * 0.25f, h * 0.95f)
            close()
        }
        drawPath(path = neckPath, color = jBase)
        
        // Collar Trim
        val collarPath = Path().apply {
            moveTo(w * 0.35f, h * 0.72f)
            lineTo(w * 0.5f, h * 0.85f)
            lineTo(w * 0.65f, h * 0.72f)
        }
        drawPath(path = collarPath, color = jStripe, style = Stroke(width = 4f))
    }
}

@Composable
fun JerseyPreview(user: UserEntity, size: Dp = 120.dp) {
    Canvas(
        modifier = Modifier
            .size(size)
            .background(Color.Transparent)
    ) {
        val w = size.toPx()
        val h = size.toPx()

        val baseCol = Color(android.graphics.Color.parseColor(user.jerseyBaseColor))
        val stripeCol = Color(android.graphics.Color.parseColor(user.jerseyStripeColor))

        // Jersey Shape
        val jerseyPath = Path().apply {
            moveTo(w * 0.3f, h * 0.15f) // Left neck
            lineTo(w * 0.15f, h * 0.25f) // Left shoulder
            lineTo(w * 0.05f, h * 0.45f) // Left sleeve out
            lineTo(w * 0.18f, h * 0.52f) // Left sleeve under
            lineTo(w * 0.24f, h * 0.42f) // Left armpit
            lineTo(w * 0.24f, h * 0.95f) // Left body down
            lineTo(w * 0.76f, h * 0.95f) // Bottom right
            lineTo(w * 0.76f, h * 0.42f) // Right armpit
            lineTo(w * 0.82f, h * 0.52f) // Right sleeve under
            lineTo(w * 0.95f, h * 0.45f) // Right sleeve out
            lineTo(w * 0.85f, h * 0.25f) // Right shoulder
            lineTo(w * 0.7f, h * 0.15f) // Right neck
            quadraticTo(w * 0.5f, h * 0.26f, w * 0.3f, h * 0.15f) // Neck collar
            close()
        }
        drawPath(path = jerseyPath, color = baseCol)

        // Draw Custom Stripes / Patterns
        when (user.jerseyPattern) {
            "VERTICAL_STRIPES" -> {
                drawRect(color = stripeCol, topLeft = Offset(w * 0.35f, h * 0.22f), size = Size(w * 0.06f, h * 0.73f))
                drawRect(color = stripeCol, topLeft = Offset(w * 0.47f, h * 0.22f), size = Size(w * 0.06f, h * 0.73f))
                drawRect(color = stripeCol, topLeft = Offset(w * 0.59f, h * 0.22f), size = Size(w * 0.06f, h * 0.73f))
            }
            "HORIZONTAL_STRIPES" -> {
                drawRect(color = stripeCol, topLeft = Offset(w * 0.24f, h * 0.35f), size = Size(w * 0.52f, h * 0.06f))
                drawRect(color = stripeCol, topLeft = Offset(w * 0.24f, h * 0.55f), size = Size(w * 0.52f, h * 0.06f))
                drawRect(color = stripeCol, topLeft = Offset(w * 0.24f, h * 0.75f), size = Size(w * 0.52f, h * 0.06f))
            }
            "HEXAGON" -> {
                // High-tech ego grids
                drawRect(color = stripeCol, topLeft = Offset(w * 0.24f, h * 0.45f), size = Size(w * 0.52f, 4f))
                drawLine(color = stripeCol, start = Offset(w * 0.35f, h * 0.3f), end = Offset(w * 0.65f, h * 0.7f), strokeWidth = 3f)
                drawLine(color = stripeCol, start = Offset(w * 0.65f, h * 0.3f), end = Offset(w * 0.35f, h * 0.7f), strokeWidth = 3f)
            }
            else -> {
                // SOLID (Collar and sleeve highlights)
                drawCircle(color = stripeCol, radius = w * 0.04f, center = Offset(w * 0.5f, h * 0.24f))
            }
        }

        // Sleeve trims
        drawLine(color = stripeCol, start = Offset(w * 0.05f, h * 0.45f), end = Offset(w * 0.18f, h * 0.52f), strokeWidth = 6f)
        drawLine(color = stripeCol, start = Offset(w * 0.95f, h * 0.45f), end = Offset(w * 0.82f, h * 0.52f), strokeWidth = 6f)
    }
}


// --------------------------------------------------
// 2. PRIMARY SCREEN IMPLEMENTATIONS (LANDSCAPE LAYOUT)
// --------------------------------------------------

@Composable
fun OnboardingView(viewModel: GameViewModel) {
    var teamName by remember { mutableStateOf("Team Blue Lock") }
    var selectedCaptainId by remember { mutableStateOf("isagi") }

    val captains = listOf(
        Pair("isagi", "Isagi Yoichi (Legendary) - Metavision direct shoot."),
        Pair("bachira", "Bachira Meguru (Legendary) - Monstruous dribbler."),
        Pair("rin", "Itoshi Rin (Legendary) - Destructive precise genius."),
        Pair("barou", "Barou Shohei (Legendary) - Domineering muscular King."),
        Pair("nagi", "Nagi Seishiro (Legendary) - Unbelievable creative trapping.")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BlueLockBg, BlueLockSurface)
                )
            )
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().align(Alignment.Center)
        ) {
            Text(
                "BLUE LOCK: EGOIST REGISTRATION",
                color = NeonCyan,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            
            Text(
                "Are you prepared to discard team harmony and become the world's ultimate striker?",
                color = TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Column: Team Input & Registration
                Column(
                    modifier = Modifier.weight(1.2f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("CHOOSE SQUAD NAME:", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    OutlinedTextField(
                        value = teamName,
                        onValueChange = { teamName = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedTextColor = TextPrimary,
                            focusedTextColor = TextPrimary,
                            unfocusedBorderColor = TextSecondary,
                            focusedBorderColor = NeonCyan
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("team_name_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Button(
                        onClick = { viewModel.selectCaptain(selectedCaptainId, teamName) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("onboarding_submit")
                    ) {
                        Text("ENTER THE BLUE LOCK CHAMBER", fontWeight = FontWeight.Bold)
                    }
                }

                // Right Column: Captain Picker List
                Column(
                    modifier = Modifier.weight(1.8f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("SELECT YOUR TEAM CAPTAIN:", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    LazyColumn(
                        modifier = Modifier.height(130.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(captains) { (id, desc) ->
                            val isSelected = selectedCaptainId == id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSelected) NeonCyan.copy(alpha = 0.2f) else BlueLockSurfaceVariant)
                                    .border(1.dp, if (isSelected) NeonCyan else Color.Transparent, RoundedCornerShape(4.dp))
                                    .clickable { selectedCaptainId = id }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedCaptainId = id },
                                    colors = RadioButtonDefaults.colors(selectedColor = NeonCyan)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(desc, color = TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardView(
    viewModel: GameViewModel,
    user: UserEntity,
    owned: List<StrikerEntity>,
    notifs: List<NotificationEntity>,
    missions: List<DailyMissionEntity>
) {
    val unreadCount = notifs.count { !it.isRead }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Column: Captain Showoff & Details (Bento Box 1)
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(BlueLockSurface)
                .border(1.dp, BentoBorder, RoundedCornerShape(20.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                AvatarPreview(user = user, size = 100.dp)
                // Rating Overlay Badge
                val capRating = owned.find { it.isCaptain }?.overallRating ?: 85
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .background(NeonCyan, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("$capRating", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(user.teamName, color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 0.5.sp)
            Text("Captain: " + (owned.find { it.isCaptain }?.name ?: "Egoist"), color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("LEVEL", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Text("${user.level}", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("COINS", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Text("${user.coins}", color = GoldLegendary, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("RECORD", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Text("${user.wins}W - ${user.losses}L", color = EgoGreen, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            val completedCount = missions.count { it.isCompleted }
            val claimedCount = missions.count { it.isClaimed }
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (completedCount == missions.size) EgoGreen.copy(alpha = 0.12f) else NeonCyan.copy(alpha = 0.08f))
                    .border(1.dp, if (completedCount == missions.size) EgoGreen else BentoBorder, RoundedCornerShape(12.dp))
                    .clickable { viewModel.navigateTo("missions") }
                    .padding(8.dp)
                    .testTag("dashboard_missions_widget"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FactCheck,
                        contentDescription = "Daily Missions Progress",
                        tint = if (completedCount == missions.size) EgoGreen else NeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "MISSIONS: $completedCount/${missions.size} done ($claimedCount claimed)",
                        color = TextPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // Right Column: General Fast Actions & Notifications Ticker (Bento Box 2 & 3)
        Column(
            modifier = Modifier
                .weight(1.8f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Notifications Ticker Banner (Horizontal Bento Card)
            val topNotif = notifs.firstOrNull()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BlueLockSurface)
                    .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                    .clickable { viewModel.navigateTo("notifications") }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(HighStakesPurple.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Alerts",
                        tint = HighStakesPurple,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("NOTIFICATIONS", color = HighStakesPurple, fontWeight = FontWeight.Black, fontSize = 9.sp, letterSpacing = 0.5.sp)
                    Text(
                        text = topNotif?.let { "[${it.title}] ${it.message}" } ?: "No pending notifications. Keep drilling!",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(EgoRed)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("$unreadCount", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Quick actions layout grid
            Text("QUICK MANAGEMENT PANEL", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 0.5.sp)
            
            // Bento Grid Actions Row 1
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Action 1: Training
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlueLockSurface)
                        .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                        .clickable { viewModel.navigateTo("training") }
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NeonCyan.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SportsFootball, contentDescription = "Train", tint = NeonCyan, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("TRAINING", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 9.sp, letterSpacing = 0.5.sp)
                            Text("HIGH-STAKES GYM", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Hone your attributes", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }

                // Action 2: Shootout
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlueLockSurface)
                        .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                        .clickable { viewModel.startPenaltyGame() }
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EgoGreen.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CrisisAlert, contentDescription = "Shootout", tint = EgoGreen, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("SHOOTOUT", color = EgoGreen, fontWeight = FontWeight.Black, fontSize = 9.sp, letterSpacing = 0.5.sp)
                            Text("PENALTY GAME", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Climb the ranks", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }

            // Bento Grid Actions Row 2
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Action 3: Scout
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlueLockSurface)
                        .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                        .clickable { viewModel.navigateTo("scouting") }
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(GoldLegendary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.GroupAdd, contentDescription = "Scout", tint = GoldLegendary, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("SCOUTING", color = GoldLegendary, fontWeight = FontWeight.Black, fontSize = 9.sp, letterSpacing = 0.5.sp)
                            Text("RECRUIT SQUAD", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Draw world-class talent", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }

                // Action 4: Jersey Designer
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlueLockSurface)
                        .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                        .clickable { viewModel.navigateTo("dressing_room") }
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(HighStakesPurple.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Checkroom, contentDescription = "Dressing", tint = HighStakesPurple, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("CUSTOMIZATION", color = HighStakesPurple, fontWeight = FontWeight.Black, fontSize = 9.sp, letterSpacing = 0.5.sp)
                            Text("JERSEY DESIGNER", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Tailor your team kit", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingView(
    viewModel: GameViewModel,
    owned: List<StrikerEntity>,
    user: UserEntity,
    feedback: String?
) {
    var selectedStrikerId by remember { mutableStateOf(owned.firstOrNull()?.id ?: "") }
    val striker = owned.find { it.id == selectedStrikerId }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Panel: Striker Select (Bento Card)
        Column(
            modifier = Modifier
                .weight(1.2f)
                .clip(RoundedCornerShape(16.dp))
                .background(BlueLockSurface)
                .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                .padding(10.dp)
        ) {
            Text("SELECT EGOIST:", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp), letterSpacing = 0.5.sp)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(owned) { item ->
                    val isSelected = item.id == selectedStrikerId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) NeonCyan.copy(alpha = 0.12f) else BlueLockSurfaceVariant)
                            .border(1.dp, if (isSelected) NeonCyan else BentoBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedStrikerId = item.id }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.name, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("R:${item.overallRating}", color = EgoGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Right Panel: High-Stakes Training Operations
        Column(
            modifier = Modifier.weight(1.8f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (striker == null) {
                Text("Hire strikers in scouting mode to train them!", color = Color.White, modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(striker.name, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(HighStakesPurple, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text("OVR ${striker.overallRating}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }

                // Feedback Message Area
                feedback?.let {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (it.contains("SUCCESS")) EgoGreen.copy(alpha = 0.12f) else EgoRed.copy(alpha = 0.12f))
                            .border(1.dp, if (it.contains("SUCCESS")) EgoGreen else EgoRed, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(it, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text("CHOOSE TARGET FIELD PROGRESSION (Balance: ${user.coins} Coins):", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                // Stats Rows and Actions (Bento Attribute Cards)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val fields = listOf(
                        Triple("SHOOT", striker.shootPower, Icons.Default.SportsFootball),
                        Triple("DRIBBLE", striker.dribble, Icons.Default.DirectionsRun),
                        Triple("SPEED", striker.speed, Icons.Default.FlashOn),
                        Triple("TACTICS", striker.tactics, Icons.Default.Psychology),
                        Triple("PHYSICAL", striker.physical, Icons.Default.FitnessCenter)
                    )
                    
                    fields.forEach { (field, stat, icon) ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BlueLockSurface),
                            border = BorderStroke(1.dp, BentoBorder),
                            modifier = Modifier.weight(1f).padding(vertical = 2.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(icon, contentDescription = field, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(field, fontSize = 9.sp, color = TextSecondary, maxLines = 1, fontWeight = FontWeight.Bold)
                                Text("$stat", fontWeight = FontWeight.Black, fontSize = 15.sp, color = TextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                // Safe Training Button
                                Button(
                                    onClick = { viewModel.performTraining(striker.id, field, isHighStakes = false) },
                                    modifier = Modifier.fillMaxWidth().height(24.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BlueLockSurfaceVariant)
                                ) {
                                    Text("SAFE (-10)", fontSize = 8.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                // High-Stakes Beast Mode Training
                                Button(
                                    onClick = { viewModel.performTraining(striker.id, field, isHighStakes = true) },
                                    modifier = Modifier.fillMaxWidth().height(24.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = HighStakesPurple)
                                ) {
                                    Text("BEAST (-20)", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                Text("SAFE: 95% Chance of +1/+2 stat. BEAST MODE: 60% Chance of +3/+5 stat, but 40% Chance of -1 fatigue drop!", color = TextSecondary, fontSize = 9.sp)
            }
        }
    }
}

@Composable
fun ScoutingView(
    viewModel: GameViewModel,
    user: UserEntity,
    animActive: Boolean,
    result: ScoutResult?
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (animActive) {
            // Intense Blue Lock Portal Draw Animation
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(54.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "DISSECTING CELLS & EGO RATINGS...",
                        color = NeonCyan,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text("Selecting perfect match for your tactical formula", color = TextSecondary, fontSize = 11.sp)
                }
            }
        } else if (result != null) {
            // Scout Result Card Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BlueLockSurface),
                    border = BorderStroke(2.dp, if (result.striker.rarity == "LEGENDARY") GoldLegendary else if (result.striker.rarity == "RARE") RareCyan else CommonSilver),
                    modifier = Modifier.width(340.dp).padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            if (result.isNew) "NEW STRIKER UNLOCKED!" else "DUPLICATE DRAW STAT BOOST!",
                            color = NeonCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Text(
                            result.striker.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Box(
                            modifier = Modifier
                                .background(
                                    if (result.striker.rarity == "LEGENDARY") GoldLegendary else if (result.striker.rarity == "RARE") RareCyan else CommonSilver,
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(result.striker.rarity, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }

                        Text(
                            "\"${result.striker.egoQuote}\"",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )

                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("SHO: ${result.striker.shootPower}", color = Color.White, fontSize = 10.sp)
                            Text("DRI: ${result.striker.dribble}", color = Color.White, fontSize = 10.sp)
                            Text("SPD: ${result.striker.speed}", color = Color.White, fontSize = 10.sp)
                            Text("TAC: ${result.striker.tactics}", color = Color.White, fontSize = 10.sp)
                        }

                        Button(
                            onClick = { viewModel.clearScoutResult() },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        ) {
                            Text("INTEGRATE SQUAD", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            // Main Scouting Screen Selector
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("BLUE LOCK RECRUITMENT CENTRE", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 0.5.sp)
                Text("Utilize in-game currency to scan talent databases & extract strikers", color = TextSecondary, fontSize = 11.sp)
                
                data class ScoutPack(
                    val rarity: String,
                    val costVal: Int,
                    val costText: String,
                    val color: Color,
                    val commonChance: String,
                    val rareChance: String,
                    val legendaryChance: String,
                    val statRange: String,
                    val ovrRange: String
                )

                val packs = listOf(
                    ScoutPack("COMMON", 50, "50 COINS", CommonSilver, "80%", "18%", "2%", "60-78", "70-78"),
                    ScoutPack("RARE", 190, "190 COINS", RareCyan, "15%", "75%", "10%", "75-88", "80-88"),
                    ScoutPack("LEGENDARY", 290, "290 COINS", GoldLegendary, "0%", "15%", "85%", "85-99", "90-98")
                )

                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    packs.forEach { pack ->
                        Card(
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, BentoBorder),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = BlueLockSurface)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp).fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(pack.color.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SportsFootball,
                                            contentDescription = pack.rarity,
                                            tint = pack.color,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(pack.rarity, fontWeight = FontWeight.Black, fontSize = 13.sp, color = pack.color, letterSpacing = 0.5.sp)
                                    Text("Talent Scout Pack", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }

                                // Chances Breakdown Info Box
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BlueLockSurfaceVariant)
                                        .border(0.5.dp, BentoBorder, RoundedCornerShape(10.dp))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text("CHANCES", color = pack.color, fontWeight = FontWeight.Black, fontSize = 8.sp, letterSpacing = 0.5.sp)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Common", color = TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Medium)
                                        Text(pack.commonChance, color = TextPrimary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Rare", color = TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Medium)
                                        Text(pack.rareChance, color = TextPrimary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Legendary", color = TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Medium)
                                        Text(pack.legendaryChance, color = TextPrimary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Obtainable Stats Info Box
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BlueLockSurfaceVariant)
                                        .border(0.5.dp, BentoBorder, RoundedCornerShape(10.dp))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text("ATTRIBUTES", color = pack.color, fontWeight = FontWeight.Black, fontSize = 8.sp, letterSpacing = 0.5.sp)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Stat Range", color = TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Medium)
                                        Text(pack.statRange, color = TextPrimary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("OVR Rating", color = TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Medium)
                                        Text(pack.ovrRange, color = TextPrimary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Cost and CTA Trigger
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.MonetizationOn, contentDescription = "Cost", tint = GoldLegendary, modifier = Modifier.size(13.dp))
                                        Text(pack.costText, fontWeight = FontWeight.Black, fontSize = 12.sp, color = TextPrimary)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = { viewModel.performScout(pack.rarity) },
                                        enabled = user.coins >= pack.costVal,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = pack.color,
                                            contentColor = Color.Black,
                                            disabledContainerColor = BlueLockSurfaceVariant,
                                            disabledContentColor = TextSecondary
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().height(32.dp).testTag("scout_${pack.rarity.lowercase()}")
                                    ) {
                                        Text("SCOUT DRAW", fontWeight = FontWeight.Black, fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                Text("Balance: ${user.coins} Coins", color = GoldLegendary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun MarketplaceView(
    viewModel: GameViewModel,
    user: UserEntity,
    strikers: List<StrikerEntity>
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Column: Direct recruitment list
        Column(
            modifier = Modifier.weight(1.5f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("DIRECT SCOUT RECRUITMENT", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            val unowned = strikers.filter { !it.isOwned }
            
            if (unowned.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("All strikers signed!", color = TextSecondary, fontSize = 12.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(unowned) { item ->
                        val rarityColor = if (item.rarity == "LEGENDARY") GoldLegendary else if (item.rarity == "RARE") RareCyan else CommonSilver
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(BlueLockSurfaceVariant)
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(item.rarity, color = rarityColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Button(
                                onClick = { viewModel.buyPlayerDirectly(item.id) },
                                enabled = user.coins >= item.marketValue,
                                colors = ButtonDefaults.buttonColors(containerColor = EgoGreen, contentColor = Color.Black),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text("SIGN (${item.marketValue})", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Right Column: Trade in (Sell)
        Column(
            modifier = Modifier.weight(1.5f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("SELL PLAYER MARKETPLACE", color = HighStakesPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            val ownedSellable = strikers.filter { it.isOwned && !it.isCaptain }

            if (ownedSellable.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No tradable bench players.", color = TextSecondary, fontSize = 11.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(ownedSellable) { item ->
                        val tradeValue = (item.marketValue * 0.7).toInt()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(BlueLockSurface)
                                .border(1.dp, BlueLockSurfaceVariant, RoundedCornerShape(4.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Value: ${item.marketValue}", color = TextSecondary, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Button(
                                onClick = { viewModel.sellPlayerDirectly(item.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = EgoRed),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text("TRADE (+$tradeValue)", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchesView(viewModel: GameViewModel) {
    val matches = listOf(
        // Career League
        Triple("CAREER", "Team V (Ep 1-3 Trials)", 74),
        Triple("CAREER", "Japan U-20 All-Stars", 84),
        Triple("CAREER", "Bastard München", 91),
        // World Cup Stage
        Triple("WORLD_CUP", "World Stage: Spain", 88),
        Triple("WORLD_CUP", "World Stage: Germany", 92),
        Triple("WORLD_CUP", "World Stage: France", 96),
        // Exhibition Matches
        Triple("EXHIBITION", "Team PXG (Quick Match)", 82),
        Triple("EXHIBITION", "Manshine City (Practice)", 85)
    )

    var activeChallengeOption by remember { mutableStateOf<Triple<String, String, Int>?>(null) }

    if (activeChallengeOption != null) {
        val (category, opponent, rating) = activeChallengeOption!!
        AlertDialog(
            onDismissRequest = { activeChallengeOption = null },
            title = {
                Text(
                    text = "SELECT MATCH FORMULA",
                    color = NeonCyan,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Match up against $opponent (Rating: $rating). Establish your absolute striker dominance.",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // Option 1: Quick simulation
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BlueLockSurfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.startMatchSimulation(category, opponent, rating, 50)
                                activeChallengeOption = null
                            },
                        border = BorderStroke(1.dp, BentoBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = "Sim",
                                tint = NeonCyan,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("QUICK AUTO-SIMULATION", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Watch simulated live text feeds of tactical moments.", color = TextSecondary, fontSize = 10.sp)
                            }
                        }
                    }

                    // Option 2: Full interactive play
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BlueLockSurfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.startInteractiveMatch(category, opponent, rating, 50)
                                activeChallengeOption = null
                            },
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsFootball,
                                contentDescription = "Play",
                                tint = EgoGreen,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("ACTIVE 2D FIELD GAMEPLAY", color = EgoGreen, fontWeight = FontWeight.Black, fontSize = 12.sp)
                                Text("Drive your captain with a joystick! Shoot (A), Pass (B), Loft (C), and Dash dribble!", color = TextSecondary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { activeChallengeOption = null }) {
                    Text("ABORT ASSIGNMENT", color = EgoRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            },
            containerColor = BlueLockSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("BLUE LOCK CRUCIBLE MATCH ROOM", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 0.5.sp)
        Text("Pit your formula against the world's best. Clutch moments decided by penalty shootouts!", color = TextSecondary, fontSize = 11.sp)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(matches) { (category, opponent, rating) ->
                val color = if (category == "WORLD_CUP") GoldLegendary else if (category == "CAREER") RareCyan else CommonSilver
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlueLockSurfaceVariant)
                        .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(color, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(category, color = Color.Black, fontWeight = FontWeight.Black, fontSize = 9.sp, letterSpacing = 0.5.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(opponent, color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        Text("Recommended Squad Rating: $rating", color = TextSecondary, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = "Reward", tint = GoldLegendary, modifier = Modifier.size(13.dp))
                                Text("WIN: +50", color = GoldLegendary, fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                            Text("LOSS/DRAW: +30/40", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = { activeChallengeOption = Triple(category, opponent, rating) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(34.dp).testTag("play_match_${opponent.replace(" ", "_")}")
                        ) {
                            Text("CHALLENGE", fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomizationView(
    viewModel: GameViewModel,
    user: UserEntity
) {
    // Preset styling selections
    val colors = listOf(
        "#0A2240" to "Deep Navy",
        "#00FFFF" to "Neon Cyan",
        "#00FFCC" to "Ego Green",
        "#FF1744" to "Crimson Red",
        "#BD00FF" to "Volt Purple",
        "#FFC107" to "Legendary Gold",
        "#FFFFFF" to "Pure White",
        "#1A1A1A" to "Jet Black"
    )

    val patterns = listOf(
        "SOLID" to "Classic Solid",
        "VERTICAL_STRIPES" to "Vertical Stripes",
        "HORIZONTAL_STRIPES" to "Horizontal Stripes",
        "HEXAGON" to "Ego Tech Matrix"
    )

    val hairStyles = listOf("SPIKY_EGO", "FLOWING", "MESSY", "SHAVED")
    val eyeStyles = listOf("EGO_FLARE", "METAVISION", "FOCUS", "CALM")

    var selectedBaseCol by remember { mutableStateOf(user.jerseyBaseColor) }
    var selectedStripeCol by remember { mutableStateOf(user.jerseyStripeColor) }
    var selectedPattern by remember { mutableStateOf(user.jerseyPattern) }
    var jerseyText by remember { mutableStateOf(user.jerseyText) }
    var jerseyNumber by remember { mutableStateOf(user.jerseyNumber) }

    var selectedHair by remember { mutableStateOf(user.avatarHairStyle) }
    var hairCol by remember { mutableStateOf(user.avatarHairColor) }
    var selectedEye by remember { mutableStateOf(user.avatarEyeStyle) }
    var eyeCol by remember { mutableStateOf(user.avatarEyeColor) }
    var selectedSkin by remember { mutableStateOf(user.avatarSkinColor) }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Column: Interactive Previews
        Column(
            modifier = Modifier
                .weight(1f)
                .background(BlueLockSurface, RoundedCornerShape(8.dp))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            Text("LIVE UNIFORM PREVIEW", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Wrap previews inside reactive states
                val previewState = user.copy(
                    jerseyBaseColor = selectedBaseCol,
                    jerseyStripeColor = selectedStripeCol,
                    jerseyPattern = selectedPattern,
                    jerseyText = jerseyText,
                    jerseyNumber = jerseyNumber,
                    avatarHairStyle = selectedHair,
                    avatarHairColor = hairCol,
                    avatarEyeStyle = selectedEye,
                    avatarEyeColor = eyeCol,
                    avatarSkinColor = selectedSkin
                )
                AvatarPreview(user = previewState, size = 80.dp)
                JerseyPreview(user = previewState, size = 80.dp)
            }
            Text("Text: $jerseyText | No: $jerseyNumber", color = Color.White, fontSize = 11.sp)
            
            Button(
                onClick = {
                    viewModel.updateJerseyDesign(selectedBaseCol, selectedStripeCol, selectedPattern, jerseyText, jerseyNumber)
                    viewModel.updateAvatarDressing(selectedHair, hairCol, selectedEye, eyeCol, selectedSkin)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EgoGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth().height(36.dp).testTag("save_customization")
            ) {
                Text("APPLY DESIGN DETAILS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        // Right Column: Editor Sliders & Textboxes
        Column(
            modifier = Modifier
                .weight(2f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("JERSEY DESIGN STUDIO", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            
            // Text Inputs
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = jerseyText,
                    onValueChange = { jerseyText = it.take(12) },
                    label = { Text("Jersey Text", color = TextSecondary, fontSize = 9.sp) },
                    colors = OutlinedTextFieldDefaults.colors(unfocusedTextColor = Color.White, focusedTextColor = Color.White),
                    modifier = Modifier.weight(1.5f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = jerseyNumber,
                    onValueChange = { jerseyNumber = it.take(2).filter { c -> c.isDigit() } },
                    label = { Text("Number", color = TextSecondary, fontSize = 9.sp) },
                    colors = OutlinedTextFieldDefaults.colors(unfocusedTextColor = Color.White, focusedTextColor = Color.White),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Colors Pickers
            Text("BASE JERSEY COLOR", color = TextSecondary, fontSize = 10.sp)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                colors.forEach { (hex, name) ->
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor(hex)))
                            .border(2.dp, if (selectedBaseCol == hex) NeonCyan else Color.Transparent, CircleShape)
                            .clickable { selectedBaseCol = hex }
                    )
                }
            }

            Text("STRIPE ACCENT COLOR", color = TextSecondary, fontSize = 10.sp)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                colors.forEach { (hex, name) ->
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor(hex)))
                            .border(2.dp, if (selectedStripeCol == hex) NeonCyan else Color.Transparent, CircleShape)
                            .clickable { selectedStripeCol = hex }
                    )
                }
            }

            // Pattern picker
            Text("PATTERN STRUCTURE", color = TextSecondary, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                patterns.forEach { (pat, title) ->
                    val isSelected = selectedPattern == pat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) NeonCyan.copy(alpha = 0.2f) else BlueLockSurfaceVariant)
                            .border(1.dp, if (isSelected) NeonCyan else Color.Transparent, RoundedCornerShape(4.dp))
                            .clickable { selectedPattern = pat }
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(title, color = Color.White, fontSize = 9.sp, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("CAPTAIN PERSONALIZATION STYLE", color = HighStakesPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)

            // Hair Styles
            Text("HAIR CUT", color = TextSecondary, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                hairStyles.forEach { hs ->
                    val isSelected = selectedHair == hs
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) HighStakesPurple.copy(alpha = 0.2f) else BlueLockSurfaceVariant)
                            .border(1.dp, if (isSelected) HighStakesPurple else Color.Transparent, RoundedCornerShape(4.dp))
                            .clickable { selectedHair = hs }
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(hs.replace("_", " "), color = Color.White, fontSize = 9.sp)
                    }
                }
            }

            // Eye Styles
            Text("EGOIST EYE STYLE", color = TextSecondary, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                eyeStyles.forEach { es ->
                    val isSelected = selectedEye == es
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) HighStakesPurple.copy(alpha = 0.2f) else BlueLockSurfaceVariant)
                            .border(1.dp, if (isSelected) HighStakesPurple else Color.Transparent, RoundedCornerShape(4.dp))
                            .clickable { selectedEye = es }
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(es.replace("_", " "), color = Color.White, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun EgoPassView(
    viewModel: GameViewModel,
    user: UserEntity
) {
    val maxLevels = 10
    
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Pass Header Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(BlueLockSurfaceVariant, HighStakesPurple.copy(alpha = 0.4f))
                    )
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("EGOIST LEVEL-UP SEASONAL PASS", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Level up by successfully training your team. Tier ${user.passLevel} Reached.", color = Color.White, fontSize = 11.sp)
                
                Spacer(modifier = Modifier.height(6.dp))
                // Progress Bar
                LinearProgressIndicator(
                    progress = { user.passExp / 100f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = NeonCyan,
                    trackColor = BlueLockSurface
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            
            // Purchase Premium Pass Button
            if (!user.isPremiumPassUnlocked) {
                Button(
                    onClick = { viewModel.purchasePremiumPass() },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldLegendary, contentColor = Color.Black),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text("ACTIVATE PREMIUM PASS", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            } else {
                Box(modifier = Modifier.background(GoldLegendary, RoundedCornerShape(4.dp)).padding(8.dp)) {
                    Text("PREMIUM PASS UNLOCKED", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }
        }

        // Pass rewards list
        Text("TIER REWARDS", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(maxLevels) { index ->
                val lvl = index + 1
                val isClaimable = lvl <= user.passLevel
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (lvl == user.passLevel) NeonCyan.copy(alpha = 0.1f) else BlueLockSurface)
                        .border(1.dp, if (lvl == user.passLevel) NeonCyan else BlueLockSurfaceVariant, RoundedCornerShape(4.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TIER $lvl", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    // Normal Pass reward
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Free Pass Reward", color = TextSecondary, fontSize = 8.sp)
                        Text("+${lvl * 30} Coins", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Button(
                            onClick = { viewModel.claimPassReward(lvl, isPremium = false) },
                            enabled = isClaimable,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                            modifier = Modifier.height(24.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("CLAIM FREE", fontSize = 8.sp)
                        }
                    }

                    // Premium rewards
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Premium Pass Reward", color = GoldLegendary, fontSize = 8.sp)
                        Text("+${lvl * 100} Coins + Pack Draw", color = GoldLegendary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Button(
                            onClick = { viewModel.claimPassReward(lvl, isPremium = true) },
                            enabled = isClaimable && user.isPremiumPassUnlocked,
                            colors = ButtonDefaults.buttonColors(containerColor = HighStakesPurple, contentColor = Color.White),
                            modifier = Modifier.height(24.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("CLAIM PREMIUM", fontSize = 8.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardView(
    viewModel: GameViewModel,
    leaderboard: List<LeaderboardEntity>
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("GLOBAL MATCH RANKINGS", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text("Simulated live rankings of top worldwide striker formulas", color = TextSecondary, fontSize = 11.sp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BlueLockSurfaceVariant, RoundedCornerShape(4.dp))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("RANK", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.5f))
            Text("STRIKER / TEAM NAME", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(2f))
            Text("RATING", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.8f))
            Text("W/L RECORD", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.8f))
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(leaderboard.size) { index ->
                val entry = leaderboard[index]
                val isUser = entry.isUser
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isUser) NeonCyan.copy(alpha = 0.15f) else BlueLockSurface)
                        .border(1.dp, if (isUser) NeonCyan else Color.Transparent, RoundedCornerShape(4.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("#${index + 1}", color = if (isUser) NeonCyan else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.5f))
                    Column(modifier = Modifier.weight(2f)) {
                        Text(entry.playerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(entry.teamName, color = TextSecondary, fontSize = 9.sp)
                    }
                    Text("${entry.rating} Ego", color = EgoGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.8f))
                    Text("${entry.wins}W - ${entry.losses}L", color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(0.8f))
                }
            }
        }
    }
}

@Composable
fun NotificationsView(
    viewModel: GameViewModel,
    notifications: List<NotificationEntity>
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("BLUE LOCK COMMUNIQUÉ SYSTEM", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = { viewModel.clearNotifications() },
                colors = ButtonDefaults.buttonColors(containerColor = BlueLockSurfaceVariant, contentColor = Color.White),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("CLEAR ALL", fontSize = 9.sp)
            }
        }

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No communications available in your queue.", color = TextSecondary, fontSize = 12.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(notifications) { item ->
                    val color = when (item.type) {
                        "MATCH_REQUEST" -> HighStakesPurple
                        "TOURNAMENT" -> GoldLegendary
                        else -> NeonCyan
                    }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(BlueLockSurfaceVariant)
                            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (item.type == "MATCH_REQUEST") Icons.Default.SportsFootball else Icons.Default.ChatBubble,
                            contentDescription = "Notif",
                            tint = color,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(item.message, color = TextSecondary, fontSize = 11.sp)
                        }
                        
                        if (item.type == "MATCH_REQUEST") {
                            Button(
                                onClick = { viewModel.acceptMatchRequest(item.id, "Team PXG", 88) },
                                colors = ButtonDefaults.buttonColors(containerColor = EgoGreen, contentColor = Color.Black),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text("ACCEPT CHALLENGE", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            IconButton(onClick = { viewModel.dismissNotification(item.id) }) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PenaltyGameView(
    viewModel: GameViewModel,
    state: PenaltyGameState
) {
    val choices = listOf("TOP_LEFT", "TOP_RIGHT", "BOTTOM_LEFT", "BOTTOM_RIGHT", "CENTER")

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Panel: Dynamic Visual representation (Custom Goal)
        Column(
            modifier = Modifier
                .weight(1.5f)
                .background(BlueLockSurface, RoundedCornerShape(8.dp))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("GOAL AREA RADAR (Round: ${state.round}/3)", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            
            // Goals Net Graphics representation
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(Color.Transparent)
            ) {
                val w = size.width
                val h = size.height

                // Draw Goal Posts
                val postWidth = 10f
                drawRect(color = Color.White, topLeft = Offset(w * 0.1f, 0f), size = Size(postWidth, h)) // Left post
                drawRect(color = Color.White, topLeft = Offset(w * 0.9f - postWidth, 0f), size = Size(postWidth, h)) // Right post
                drawRect(color = Color.White, topLeft = Offset(w * 0.1f, 0f), size = Size(w * 0.8f, postWidth)) // Crossbar

                // Draw net mesh lines (simple pattern)
                for (i in 1..8) {
                    val x = w * 0.1f + (w * 0.8f * (i / 9f))
                    drawLine(color = Color.White.copy(alpha = 0.3f), start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 2f)
                }
                for (j in 1..4) {
                    val y = h * (j / 5f)
                    drawLine(color = Color.White.copy(alpha = 0.3f), start = Offset(w * 0.1f, y), end = Offset(w * 0.9f, y), strokeWidth = 2f)
                }

                // Show target shot/save overlays
                state.lastShooterChoice?.let { choice ->
                    val offset = when (choice) {
                        "TOP_LEFT" -> Offset(w * 0.25f, h * 0.25f)
                        "TOP_RIGHT" -> Offset(w * 0.75f, h * 0.25f)
                        "BOTTOM_LEFT" -> Offset(w * 0.25f, h * 0.75f)
                        "BOTTOM_RIGHT" -> Offset(w * 0.75f, h * 0.75f)
                        else -> Offset(w * 0.5f, h * 0.5f) // Center
                    }
                    // Draw soccer ball
                    drawCircle(color = Color.White, radius = 16f, center = offset)
                    drawCircle(color = Color.Black, radius = 16f, center = offset, style = Stroke(width = 4f))
                }

                state.lastKeeperChoice?.let { choice ->
                    val offset = when (choice) {
                        "TOP_LEFT" -> Offset(w * 0.25f, h * 0.25f)
                        "TOP_RIGHT" -> Offset(w * 0.75f, h * 0.25f)
                        "BOTTOM_LEFT" -> Offset(w * 0.25f, h * 0.75f)
                        "BOTTOM_RIGHT" -> Offset(w * 0.75f, h * 0.75f)
                        else -> Offset(w * 0.5f, h * 0.5f) // Center
                    }
                    // Draw Goalkeeper Gloves
                    drawRect(color = HighStakesPurple, topLeft = Offset(offset.x - 20f, offset.y - 10f), size = Size(40f, 20f), style = Stroke(width = 4f))
                }
            }

            // Score indicator
            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("YOUR GOALS: ${state.userGoals}", color = EgoGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("AI GOALS: ${state.aiGoals}", color = EgoRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Right Panel: Text commentary and Touch interactive sectors
        Column(
            modifier = Modifier.weight(1.5f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (state.currentRole == "STRIKER") "ROLE: STRIKER" else "ROLE: GOALKEEPER",
                    color = if (state.currentRole == "STRIKER") NeonCyan else HighStakesPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    state.narrative,
                    color = Color.White,
                    fontSize = 11.sp,
                    minLines = 3,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (state.isRoundActive) {
                // Interactive target zones grid
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { viewModel.submitPenaltyChoice("TOP_LEFT") }, modifier = Modifier.weight(1f).height(30.dp).testTag("zone_top_left"), colors = ButtonDefaults.buttonColors(containerColor = BlueLockSurfaceVariant)) {
                            Text("Top Left", fontSize = 10.sp)
                        }
                        Button(onClick = { viewModel.submitPenaltyChoice("TOP_RIGHT") }, modifier = Modifier.weight(1f).height(30.dp).testTag("zone_top_right"), colors = ButtonDefaults.buttonColors(containerColor = BlueLockSurfaceVariant)) {
                            Text("Top Right", fontSize = 10.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { viewModel.submitPenaltyChoice("CENTER") }, modifier = Modifier.weight(1f).height(30.dp).testTag("zone_center"), colors = ButtonDefaults.buttonColors(containerColor = BlueLockSurfaceVariant)) {
                            Text("Center Sector", fontSize = 10.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { viewModel.submitPenaltyChoice("BOTTOM_LEFT") }, modifier = Modifier.weight(1f).height(30.dp).testTag("zone_bottom_left"), colors = ButtonDefaults.buttonColors(containerColor = BlueLockSurfaceVariant)) {
                            Text("Bottom Left", fontSize = 10.sp)
                        }
                        Button(onClick = { viewModel.submitPenaltyChoice("BOTTOM_RIGHT") }, modifier = Modifier.weight(1f).height(30.dp).testTag("zone_bottom_right"), colors = ButtonDefaults.buttonColors(containerColor = BlueLockSurfaceVariant)) {
                            Text("Bottom Right", fontSize = 10.sp)
                        }
                    }
                }
            } else {
                Button(
                    onClick = { viewModel.nextPenaltyRound() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp).testTag("next_round_penalty")
                ) {
                    Text(if (state.isGameCompleted) "FINISH GAME" else "CONTINUE TO NEXT ROUND", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun MatchSimView(
    viewModel: GameViewModel,
    state: MatchSimState
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Panel: Match Progress and live scorecard
        Column(
            modifier = Modifier
                .weight(1.2f)
                .background(BlueLockSurface, RoundedCornerShape(8.dp))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.matchType, color = HighStakesPurple, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("MATCH PROGRESS", color = TextSecondary, fontSize = 11.sp)
            }

            // Big scoreboard timer
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${state.currentMinute}'",
                    color = NeonCyan,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${state.userScore}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("VS", color = TextSecondary, fontSize = 14.sp)
                    Text("${state.opponentScore}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text(state.opponentName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        // Right Panel: Live ticker log lines
        Column(
            modifier = Modifier.weight(1.8f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("LIVE CRUCIBLE MATCH FEED TIKER", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(state.logs.reversed()) { log ->
                    Text(
                        text = log,
                        color = if (log.contains("Goal!")) EgoGreen else if (log.contains("HIGH STAKES")) HighStakesPurple else Color.White,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BlueLockSurfaceVariant)
                            .padding(6.dp)
                    )
                }
            }

            // Dynamic bottom action button based on simulation state
            when (state.status) {
                "SIMULATING" -> {
                    CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally))
                }
                "PENDING_PENALTY" -> {
                    Button(
                        onClick = {
                            viewModel.startPenaltyGame(onMatchCompleted = { success ->
                                viewModel.resolveMatchPenalty(success)
                            })
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HighStakesPurple),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("trigger_clutch_penalty")
                    ) {
                        Text("TAKE CLUTCH PENALTY KICK", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
                else -> {
                    Button(
                        onClick = { viewModel.finishMatchSim() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("finish_match_sim")
                    ) {
                        Text("RETURN TO MATCH ROOM", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DailyMissionsView(
    viewModel: GameViewModel,
    missions: List<DailyMissionEntity>
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BlueLockBg)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Bento Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BlueLockSurface)
                    .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EGOIST DAILY CHALLENGES",
                        color = NeonCyan,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Execute professional training and match scenarios to extract Ego Coins.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Reset button for manual resetting/refreshing daily targets
                Button(
                    onClick = { viewModel.resetDailyMissions() },
                    colors = ButtonDefaults.buttonColors(containerColor = BlueLockSurfaceVariant, contentColor = NeonCyan),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("reset_missions_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("RESET CHALLENGES", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Missions list container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(BlueLockSurface)
                    .border(1.dp, BentoBorder, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "ACTIVE FIELD ASSIGNMENTS",
                    color = TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (missions.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NeonCyan)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(missions) { mission ->
                            val progress = if (mission.targetValue > 0) {
                                mission.currentValue.toFloat() / mission.targetValue.toFloat()
                            } else {
                                0f
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BlueLockSurfaceVariant)
                                    .border(1.dp, if (mission.isCompleted && !mission.isClaimed) NeonCyan.copy(alpha = 0.3f) else Color.Transparent, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Left part: Title & Description & Progress Bar
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (mission.isClaimed) Icons.Default.CheckCircle else if (mission.isCompleted) Icons.Default.Check else Icons.Default.StarBorder,
                                            contentDescription = "Status",
                                            tint = if (mission.isClaimed) EgoGreen else if (mission.isCompleted) NeonCyan else TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = mission.title,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(GoldLegendary.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = "Coins",
                                                    tint = GoldLegendary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("+${mission.rewardCoins} Ego Coins", color = GoldLegendary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = mission.description,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))
                                    // Progress bar and numeric tracking
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = if (mission.isCompleted) EgoGreen else NeonCyan,
                                            trackColor = BlueLockBg
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "${mission.currentValue} / ${mission.targetValue}",
                                            color = if (mission.isCompleted) EgoGreen else TextPrimary,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                // Right part: Interactive claim/completed state
                                Box(modifier = Modifier.width(110.dp)) {
                                    if (mission.isClaimed) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(EgoGreen.copy(alpha = 0.15f))
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("CLAIMED", color = EgoGreen, fontWeight = FontWeight.Black, fontSize = 11.sp)
                                        }
                                    } else if (mission.isCompleted) {
                                        Button(
                                            onClick = { viewModel.claimMissionReward(mission.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(vertical = 8.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("claim_btn_${mission.id}")
                                        ) {
                                            Text("CLAIM REWARD", fontWeight = FontWeight.Black, fontSize = 10.sp)
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(BlueLockBg)
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("IN PROGRESS", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 10.sp)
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
}

