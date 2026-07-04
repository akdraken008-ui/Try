package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameViewModel
import com.example.data.InteractiveMatchState
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.*
import kotlin.random.Random

// Replay frame representing gameplay positions captured at a specific tick
data class ReplayFrame(
    val playerX: Float,
    val playerY: Float,
    val teammateX: Float,
    val teammateY: Float,
    val ballX: Float,
    val ballY: Float,
    val ballZ: Float,
    val gkY: Float,
    val opponents: List<Offset>
)

data class OpponentCoords(
    val id: Int,
    var x: Float,
    var y: Float,
    var speed: Float = 2.5f,
    var stunTime: Int = 0
)

@Composable
fun InteractiveMatchView(
    viewModel: GameViewModel,
    state: InteractiveMatchState
) {
    val density = LocalDensity.current
    val pitchWidth = 800f
    val pitchHeight = 500f

    // 1. GAMEPLAY STATE
    var playerX by remember { mutableStateOf(150f) }
    var playerY by remember { mutableStateOf(250f) }
    var playerSprintActive by remember { mutableStateOf(false) }
    var playerDribbleDashTime by remember { mutableStateOf(0) }

    var teammateX by remember { mutableStateOf(200f) }
    var teammateY by remember { mutableStateOf(150f) }

    var ballX by remember { mutableStateOf(160f) }
    var ballY by remember { mutableStateOf(250f) }
    var ballVx by remember { mutableStateOf(0f) }
    var ballVy by remember { mutableStateOf(0f) }
    var ballZ by remember { mutableStateOf(0f) }
    var ballZTargetDuration by remember { mutableStateOf(0) }
    var ballPossession by remember { mutableStateOf("PLAYER") } // "PLAYER", "TEAMMATE", "OPPONENT", "GK", "FREE"

    var gameMinutes by remember { mutableStateOf(0) }
    var userGoals by remember { mutableStateOf(0) }
    var opponentGoals by remember { mutableStateOf(0) }
    var gameEndedState by remember { mutableStateOf(false) }

    // Opponents state
    val opponents = remember {
        mutableStateListOf(
            OpponentCoords(1, 450f, 150f, 2.2f),
            OpponentCoords(2, 550f, 350f, 2.4f),
            OpponentCoords(3, 650f, 250f, 2.6f)
        )
    }
    var gkY by remember { mutableStateOf(250f) }

    // Visual indicators
    var goalCelebrationActive by remember { mutableStateOf(false) }
    var goalMessage by remember { mutableStateOf("GOAL!") }

    // 2. JOYSTICK STATE
    var joystickOffset by remember { mutableStateOf(Offset.Zero) }
    val maxJoystickRadius = with(density) { 60.dp.toPx() }
    var joystickActiveDirectionX by remember { mutableStateOf(0f) }
    var joystickActiveDirectionY by remember { mutableStateOf(0f) }

    // 3. STATS STATE
    var shotsTaken by remember { mutableStateOf(0) }
    var shotsTarget by remember { mutableStateOf(0) }
    var passesAttempted by remember { mutableStateOf(0) }
    var passesCompleted by remember { mutableStateOf(0) }
    var possessionUserTicks by remember { mutableStateOf(0) }
    var possessionOpponentTicks by remember { mutableStateOf(0) }
    var successfulDribbles by remember { mutableStateOf(0) }
    var lastActionWasPass by remember { mutableStateOf(false) }

    // 4. TEAM MANAGEMENT STATE
    var formationMode by remember { mutableStateOf("BALANCED") } // BALANCED, DEFENSIVE, ATTACK
    var egoRole by remember { mutableStateOf("STRIKER") } // STRIKER, PLAYMAKER, SPEEDSTER

    // 5. PAUSE MENU & REPLAY STATE
    var isPaused by remember { mutableStateOf(false) }
    var isReplaying by remember { mutableStateOf(false) }
    var replayFrameIndex by remember { mutableStateOf(0) }
    val replayBuffer = remember { mutableStateListOf<ReplayFrame>() }
    val goalReplay = remember { mutableStateListOf<ReplayFrame>() }

    // Helper: Reset play coordinates
    fun resetPositions() {
        playerX = 150f
        playerY = 250f
        teammateX = 200f
        teammateY = 150f
        ballX = 170f
        ballY = 250f
        ballVx = 0f
        ballVy = 0f
        ballZ = 0f
        ballZTargetDuration = 0
        opponents[0].x = 450f; opponents[0].y = 150f; opponents[0].stunTime = 0
        opponents[1].x = 550f; opponents[1].y = 350f; opponents[1].stunTime = 0
        opponents[2].x = 650f; opponents[2].y = 250f; opponents[2].stunTime = 0
        gkY = 250f
        ballPossession = "PLAYER"
        lastActionWasPass = false
    }

    // Capture gameplay ticks into circular buffer for Goal Replays
    fun captureReplayFrame() {
        val frame = ReplayFrame(
            playerX = playerX, playerY = playerY,
            teammateX = teammateX, teammateY = teammateY,
            ballX = ballX, ballY = ballY, ballZ = ballZ,
            gkY = gkY,
            opponents = opponents.map { Offset(it.x, it.y) }
        )
        replayBuffer.add(frame)
        if (replayBuffer.size > 180) {
            replayBuffer.removeAt(0)
        }
    }

    // 6. MAIN GAMEPLAY CLOCK LOOP
    LaunchedEffect(gameEndedState, isPaused, isReplaying) {
        if (gameEndedState || isPaused || isReplaying) return@LaunchedEffect

        while (gameMinutes < 90) {
            delay(16) // ~60 FPS

            // Match Minutes Clock Tick
            if (Random.nextFloat() < 0.015f) {
                gameMinutes++
                if (gameMinutes >= 90) {
                    gameEndedState = true
                    break
                }
            }

            // Decrement status timers
            if (playerDribbleDashTime > 0) {
                playerDribbleDashTime--
            }

            opponents.forEach { opp ->
                if (opp.stunTime > 0) opp.stunTime--
            }

            // Track dynamic possession statistics
            if (ballPossession == "PLAYER" || ballPossession == "TEAMMATE") {
                possessionUserTicks++
            } else if (ballPossession == "OPPONENT") {
                possessionOpponentTicks++
            }

            // --- USER MOVEMENT (JOYSTICK) ---
            if (joystickOffset != Offset.Zero) {
                val dx = joystickOffset.x
                val dy = joystickOffset.y
                val dist = sqrt(dx * dx + dy * dy)
                if (dist > 0) {
                    joystickActiveDirectionX = dx / dist
                    joystickActiveDirectionY = dy / dist

                    val dragPercent = (dist / maxJoystickRadius).coerceAtMost(1f)
                    
                    // SPEEDSTER role modifies base speed and sprint multiplier
                    var baseSpeed = if (egoRole == "SPEEDSTER") 5.0f else 3.8f
                    var currentSpeed = baseSpeed * dragPercent

                    if (dragPercent > 0.65f) {
                        playerSprintActive = true
                        val sprintMult = if (egoRole == "SPEEDSTER") 2.1f else 1.8f
                        currentSpeed *= sprintMult
                    } else {
                        playerSprintActive = false
                    }

                    if (playerDribbleDashTime > 0) {
                        currentSpeed *= 1.5f
                    }

                    playerX = (playerX + joystickActiveDirectionX * currentSpeed).coerceIn(20f, pitchWidth - 20f)
                    playerY = (playerY + joystickActiveDirectionY * currentSpeed).coerceIn(20f, pitchHeight - 20f)
                }
            } else {
                playerSprintActive = false
                joystickActiveDirectionX = 0f
                joystickActiveDirectionY = 0f
            }

            // --- SUPPORTING TEAMMATE AI (Modified by Formations) ---
            val targetTeammateX = when (formationMode) {
                "DEFENSIVE" -> playerX - 90f
                "ATTACK" -> playerX + 160f
                else -> playerX + 80f
            }
            val targetTeammateY = if (playerY < pitchHeight / 2) playerY + 110f else playerY - 110f
            
            // PLAYMAKER role speeds up teammate support movement
            val supportReaction = if (egoRole == "PLAYMAKER") 0.08f else 0.04f
            teammateX += (targetTeammateX - teammateX) * supportReaction
            teammateY += (targetTeammateY - teammateY) * supportReaction

            // --- OPPONENT GOALKEEPER AI ---
            val targetGkY = ballY.coerceIn(200f, 300f)
            gkY += (targetGkY - gkY) * 0.08f

            // --- OPPONENT DEFENDERS AI ---
            opponents.forEach { opp ->
                if (opp.stunTime <= 0) {
                    val targetX: Float
                    val targetY: Float
                    if (ballPossession == "PLAYER") {
                        targetX = playerX
                        targetY = playerY
                    } else if (ballPossession == "TEAMMATE") {
                        targetX = teammateX
                        targetY = teammateY
                    } else {
                        targetX = ballX
                        targetY = ballY
                    }

                    val dx = targetX - opp.x
                    val dy = targetY - opp.y
                    val dDist = sqrt(dx * dx + dy * dy)
                    if (dDist > 0) {
                        opp.x += (dx / dDist) * opp.speed
                        opp.y += (dy / dDist) * opp.speed
                    }

                    // Tackle collision check
                    if (ballPossession == "PLAYER") {
                        val playerDist = sqrt((opp.x - playerX).pow(2) + (opp.y - playerY).pow(2))
                        if (playerDist < 25f) {
                            if (playerDribbleDashTime > 0) {
                                // Dash immunity stuns opponent
                                opp.stunTime = 70
                                opp.x -= (dx / dDist) * 45f // Push back defender
                                successfulDribbles++
                            } else {
                                // Loss of ball
                                ballPossession = "OPPONENT"
                                ballVx = -4f - Random.nextFloat() * 4f
                                ballVy = (Random.nextFloat() - 0.5f) * 6f
                            }
                        }
                    }
                }
            }

            // --- BALL PHYSICS ---
            if (ballPossession == "PLAYER") {
                val faceX = if (joystickActiveDirectionX != 0f) joystickActiveDirectionX else 1.0f
                val faceY = joystickActiveDirectionY
                ballX = playerX + faceX * 18f
                ballY = playerY + faceY * 18f
                ballVx = 0f
                ballVy = 0f
                ballZ = 0f
            } else if (ballPossession == "TEAMMATE") {
                ballX = teammateX + 12f
                ballY = teammateY
                ballVx = 0f
                ballVy = 0f
                ballZ = 0f
            } else {
                // Free ball movement
                ballX += ballVx
                ballY += ballVy
                ballVx *= 0.98f
                ballVy *= 0.98f

                // Boundaries limits
                if (ballX < 20f || ballX > pitchWidth - 20f) {
                    ballVx = -ballVx
                    ballX = ballX.coerceIn(20f, pitchWidth - 20f)
                }
                if (ballY < 20f || ballY > pitchHeight - 20f) {
                    ballVy = -ballVy
                    ballY = ballY.coerceIn(20f, pitchHeight - 20f)
                }

                // Loft high-pass parabolic height calculation
                if (ballZTargetDuration > 0) {
                    ballZTargetDuration--
                    val progress = (30 - ballZTargetDuration) / 30f
                    ballZ = sin(progress * Math.PI).toFloat() * 30f
                    if (ballZTargetDuration == 0) {
                        ballZ = 0f
                        // Catch checking at land
                        val teammateDist = sqrt((ballX - teammateX).pow(2) + (ballY - teammateY).pow(2))
                        if (teammateDist < 42f) {
                            ballPossession = "TEAMMATE"
                            if (lastActionWasPass) {
                                passesCompleted++
                                lastActionWasPass = false
                            }
                        } else {
                            ballPossession = "FREE"
                            lastActionWasPass = false
                        }
                    }
                }

                // Interceptions
                if (ballZ < 10f) {
                    opponents.forEach { opp ->
                        val oppDist = sqrt((ballX - opp.x).pow(2) + (ballY - opp.y).pow(2))
                        if (oppDist < 20f && opp.stunTime <= 0 && ballPossession != "PLAYER") {
                            ballPossession = "OPPONENT"
                            ballVx = -3f - Random.nextFloat() * 4f
                            ballVy = (Random.nextFloat() - 0.5f) * 6f
                            lastActionWasPass = false
                        }
                    }

                    val teammateDist = sqrt((ballX - teammateX).pow(2) + (ballY - teammateY).pow(2))
                    if (teammateDist < 24f && ballPossession != "OPPONENT") {
                        ballPossession = "TEAMMATE"
                        if (lastActionWasPass) {
                            passesCompleted++
                            lastActionWasPass = false
                        }
                    }

                    val playerDist = sqrt((ballX - playerX).pow(2) + (ballY - playerY).pow(2))
                    if (playerDist < 24f && ballPossession != "OPPONENT") {
                        ballPossession = "PLAYER"
                        lastActionWasPass = false
                    }
                }
            }

            // --- GOAL CRITERIA & DETECTIONS ---
            // Attacking Right Goal: x = 760-800, y = 200-300
            if (ballX >= 760f && ballY >= 200f && ballY <= 300f) {
                val gkDist = abs(ballY - gkY)
                if (gkDist < 30f && ballX < 775f && ballZ < 16f) {
                    // Goalkeeper saves/parries
                    ballVx = -8f
                    ballVy = (Random.nextFloat() - 0.5f) * 8f
                    ballPossession = "FREE"
                    shotsTarget++
                } else {
                    // User Goal!
                    userGoals++
                    shotsTarget++
                    goalMessage = "GOAL! CLUTCH EGOIST!"
                    
                    // Capture final replay before reset
                    captureReplayFrame()
                    goalReplay.clear()
                    goalReplay.addAll(replayBuffer)
                    
                    goalCelebrationActive = true
                    resetPositions()
                    delay(2200)
                    goalCelebrationActive = false
                }
            }

            // Conceded Left Goal: x = 0-40, y = 200-300
            if (ballX <= 40f && ballY >= 200f && ballY <= 300f) {
                opponentGoals++
                goalMessage = "GOAL CONCEDED!"
                
                // Capture final replay before reset
                captureReplayFrame()
                goalReplay.clear()
                goalReplay.addAll(replayBuffer)

                goalCelebrationActive = true
                resetPositions()
                delay(2200)
                goalCelebrationActive = false
            }

            // Teammate auto passes back support
            if (ballPossession == "TEAMMATE" && Random.nextFloat() < 0.02f) {
                ballPossession = "FREE"
                val dx = playerX - teammateX
                val dy = playerY - teammateY
                val dist = sqrt(dx * dx + dy * dy)
                if (dist > 0) {
                    val passVel = if (egoRole == "PLAYMAKER") 11.5f else 8.5f
                    ballVx = (dx / dist) * passVel
                    ballVy = (dy / dist) * passVel
                }
            }

            // Capture standard tick frame for replay history buffer
            captureReplayFrame()
        }
    }

    // 7. CINEMATIC 3D GOAL REPLAY TICK LOOP
    LaunchedEffect(isReplaying) {
        if (isReplaying && goalReplay.isNotEmpty()) {
            replayFrameIndex = 0
            while (replayFrameIndex < goalReplay.lastIndex && isReplaying) {
                delay(30) // Smooth half-speed slow-mo playback
                replayFrameIndex++
            }
            isReplaying = false
        }
    }

    // 3D Perspective Projection calculation converter
    fun projectPoint(modelX: Float, modelY: Float, modelZ: Float, viewWidth: Float, viewHeight: Float): Offset {
        val horizonY = viewHeight * 0.15f
        val pitchRenderHeight = viewHeight * 0.75f
        val normY = (modelY / 500f).coerceIn(0f, 1f)
        
        // Tilt perspective exponential distribution
        val projectedY = horizonY + normY.pow(1.22f) * pitchRenderHeight
        
        // Depth scale: narrowest (0.5) at the back, widest (1.0) at the front edge
        val scale = 0.50f + 0.50f * normY
        
        val centerX = viewWidth / 2f
        val normXFromCenter = (modelX - 400f) / 400f
        
        // Project horizontal alignment with scaling
        val projectedX = centerX + normXFromCenter * scale * (viewWidth * 0.46f)
        
        // Scale 3D vertical height coordinates
        val projectedZ = modelZ * scale * 1.8f
        
        return Offset(projectedX, projectedY - projectedZ)
    }

    // Capture exact render positions source (Live vs Replay frame)
    val frame = if (isReplaying && goalReplay.isNotEmpty()) {
        goalReplay[replayFrameIndex.coerceIn(0, goalReplay.lastIndex)]
    } else null

    val renderPlayerX = frame?.playerX ?: playerX
    val renderPlayerY = frame?.playerY ?: playerY
    val renderTeammateX = frame?.teammateX ?: teammateX
    val renderTeammateY = frame?.teammateY ?: teammateY
    val renderBallX = frame?.ballX ?: ballX
    val renderBallY = frame?.ballY ?: ballY
    val renderBallZ = frame?.ballZ ?: ballZ
    val renderGkY = frame?.gkY ?: gkY
    val renderOpponents = frame?.opponents ?: opponents.map { Offset(it.x, it.y) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BlueLockBg)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // HEADER BAR: Scoreboard with pause trigger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BlueLockSurface)
                    .border(1.dp, BentoBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "3D ARENA STADIUM",
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                        if (isReplaying) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(EgoRed, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("REPLAY", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                    Text(
                        text = "VS ${state.opponentName}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Match clock timer
                    Box(
                        modifier = Modifier
                            .background(HighStakesPurple.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                            .border(1.dp, HighStakesPurple.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$gameMinutes'",
                            color = NeonCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }

                    // Score block
                    Row(
                        modifier = Modifier
                            .background(BlueLockSurfaceVariant, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("$userGoals", color = EgoGreen, fontWeight = FontWeight.Black, fontSize = 15.sp)
                        Text(":", color = TextSecondary, fontSize = 11.sp)
                        Text("$opponentGoals", color = EgoRed, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }

                    // Tactical pause button trigger
                    IconButton(
                        onClick = { isPaused = true },
                        modifier = Modifier
                            .size(34.dp)
                            .background(BlueLockSurfaceVariant, CircleShape)
                            .border(1.dp, BentoBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pause,
                            contentDescription = "Tactical Menu",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // PITCH AREA: Simulated 3D projection Canvas render
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0F1E0C), Color(0xFF1B3814), Color(0xFF0C1909))
                        )
                    )
                    .border(2.dp, BentoBorder, RoundedCornerShape(16.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // 1. STADIUM DECORATIVE GRASS CUTS (3D visual lines)
                    val cutCount = 10
                    for (i in 0 until cutCount) {
                        val startY = (i.toFloat() / cutCount) * pitchHeight
                        val endY = ((i + 1).toFloat() / cutCount) * pitchHeight
                        
                        val pTL = projectPoint(0f, startY, 0f, w, h)
                        val pTR = projectPoint(800f, startY, 0f, w, h)
                        val pBR = projectPoint(800f, endY, 0f, w, h)
                        val pBL = projectPoint(0f, endY, 0f, w, h)

                        val path = Path().apply {
                            moveTo(pTL.x, pTL.y)
                            lineTo(pTR.x, pTR.y)
                            lineTo(pBR.x, pBR.y)
                            lineTo(pBL.x, pBL.y)
                            close()
                        }
                        
                        val grassColor = if (i % 2 == 0) {
                            Color(0xFF1E3D17).copy(alpha = 0.35f)
                        } else {
                            Color(0xFF142C0F).copy(alpha = 0.35f)
                        }
                        drawPath(path = path, color = grassColor)
                    }

                    // 2. FIELD WHITE BOUNDARY MARKINGS
                    val borderTL = projectPoint(0f, 0f, 0f, w, h)
                    val borderTR = projectPoint(800f, 0f, 0f, w, h)
                    val borderBR = projectPoint(800f, 500f, 0f, w, h)
                    val borderBL = projectPoint(0f, 500f, 0f, w, h)

                    drawLine(color = Color.White.copy(alpha = 0.25f), start = borderTL, end = borderTR, strokeWidth = 3f)
                    drawLine(color = Color.White.copy(alpha = 0.25f), start = borderTR, end = borderBR, strokeWidth = 3f)
                    drawLine(color = Color.White.copy(alpha = 0.25f), start = borderBR, end = borderBL, strokeWidth = 3f)
                    drawLine(color = Color.White.copy(alpha = 0.25f), start = borderBL, end = borderTL, strokeWidth = 3f)

                    // Halfway Line
                    val halfTop = projectPoint(400f, 0f, 0f, w, h)
                    val halfBottom = projectPoint(400f, 500f, 0f, w, h)
                    drawLine(color = Color.White.copy(alpha = 0.25f), start = halfTop, end = halfBottom, strokeWidth = 3f)

                    // Center Circle in 3D perspective
                    val centerCircleSegments = 32
                    var prevCirclePt: Offset? = null
                    for (i in 0..centerCircleSegments) {
                        val angle = (i * 2 * Math.PI / centerCircleSegments)
                        val cx = 400f + cos(angle).toFloat() * 70f
                        val cy = 250f + sin(angle).toFloat() * 70f
                        val pt = projectPoint(cx, cy, 0f, w, h)
                        if (prevCirclePt != null) {
                            drawLine(color = Color.White.copy(alpha = 0.22f), start = prevCirclePt, end = pt, strokeWidth = 3f)
                        }
                        prevCirclePt = pt
                    }

                    // Attacking Penalty Box (Left)
                    val penL_TL = projectPoint(0f, 150f, 0f, w, h)
                    val penL_TR = projectPoint(120f, 150f, 0f, w, h)
                    val penL_BR = projectPoint(120f, 350f, 0f, w, h)
                    val penL_BL = projectPoint(0f, 350f, 0f, w, h)
                    drawLine(color = Color.White.copy(alpha = 0.2f), start = penL_TL, end = penL_TR, strokeWidth = 3f)
                    drawLine(color = Color.White.copy(alpha = 0.2f), start = penL_TR, end = penL_BR, strokeWidth = 3f)
                    drawLine(color = Color.White.copy(alpha = 0.2f), start = penL_BR, end = penL_BL, strokeWidth = 3f)

                    // Defending Penalty Box (Right)
                    val penR_TL = projectPoint(800f, 150f, 0f, w, h)
                    val penR_TR = projectPoint(680f, 150f, 0f, w, h)
                    val penR_BR = projectPoint(680f, 350f, 0f, w, h)
                    val penR_BL = projectPoint(800f, 350f, 0f, w, h)
                    drawLine(color = Color.White.copy(alpha = 0.2f), start = penR_TL, end = penR_TR, strokeWidth = 3f)
                    drawLine(color = Color.White.copy(alpha = 0.2f), start = penR_TR, end = penR_BR, strokeWidth = 3f)
                    drawLine(color = Color.White.copy(alpha = 0.2f), start = penR_BR, end = penR_BL, strokeWidth = 3f)

                    // 3. 3D STANDING GOALPOSTS
                    // Left Goal (Attacked)
                    val lgBotGround = projectPoint(10f, 200f, 0f, w, h)
                    val lgTopGround = projectPoint(10f, 300f, 0f, w, h)
                    val lgBotRoof = projectPoint(10f, 200f, 40f, w, h)
                    val lgTopRoof = projectPoint(10f, 300f, 40f, w, h)
                    
                    // Vertical left posts
                    drawLine(color = EgoRed.copy(alpha = 0.8f), start = lgBotGround, end = lgBotRoof, strokeWidth = 4f)
                    drawLine(color = EgoRed.copy(alpha = 0.8f), start = lgTopGround, end = lgTopRoof, strokeWidth = 4f)
                    // Crossbar
                    drawLine(color = Color.White, start = lgBotRoof, end = lgTopRoof, strokeWidth = 4f)

                    // Right Goal (Defended)
                    val rgBotGround = projectPoint(790f, 200f, 0f, w, h)
                    val rgTopGround = projectPoint(790f, 300f, 0f, w, h)
                    val rgBotRoof = projectPoint(790f, 200f, 40f, w, h)
                    val rgTopRoof = projectPoint(790f, 300f, 40f, w, h)

                    // Vertical right posts
                    drawLine(color = NeonCyan.copy(alpha = 0.8f), start = rgBotGround, end = rgBotRoof, strokeWidth = 4f)
                    drawLine(color = NeonCyan.copy(alpha = 0.8f), start = rgTopGround, end = rgTopRoof, strokeWidth = 4f)
                    // Crossbar
                    drawLine(color = Color.White, start = rgBotRoof, end = rgTopRoof, strokeWidth = 4f)

                    // 4. RENDER 3D PLAYERS AS VERTICAL CYLINDER CAPSULES WITH ACCENTS
                    // User Hero Striker
                    val pGround = projectPoint(renderPlayerX, renderPlayerY, 0f, w, h)
                    val pTop = projectPoint(renderPlayerX, renderPlayerY, 22f, w, h)
                    val pScale = 0.5f + 0.5f * (renderPlayerY / pitchHeight)
                    val pRad = 11f * pScale

                    // Shadow base
                    drawCircle(color = Color.Black.copy(alpha = 0.45f), radius = pRad * 1.4f, center = pGround)
                    // User cursor selector ring
                    drawCircle(color = NeonCyan, radius = pRad * 1.7f, center = pGround, style = Stroke(width = 2.5f))
                    // Cylinder Body Connection
                    drawLine(color = NeonCyan, start = pGround, end = pTop, strokeWidth = pRad * 1.9f)
                    // Core and Face Glimmer
                    drawCircle(color = NeonCyan, radius = pRad, center = pTop)
                    drawCircle(color = Color.White, radius = pRad * 0.5f, center = pTop)

                    if (playerDribbleDashTime > 0) {
                        // Dash green sparkle ring
                        drawCircle(color = EgoGreen, radius = pRad * 2.3f, center = pGround, style = Stroke(width = 2f))
                    }

                    // Teammate Player (Ego Green)
                    val tGround = projectPoint(renderTeammateX, renderTeammateY, 0f, w, h)
                    val tTop = projectPoint(renderTeammateX, renderTeammateY, 20f, w, h)
                    val tScale = 0.5f + 0.5f * (renderTeammateY / pitchHeight)
                    val tRad = 10f * tScale

                    drawCircle(color = Color.Black.copy(alpha = 0.4f), radius = tRad * 1.3f, center = tGround)
                    drawLine(color = EgoGreen, start = tGround, end = tTop, strokeWidth = tRad * 1.8f)
                    drawCircle(color = EgoGreen, radius = tRad, center = tTop)
                    drawCircle(color = Color.White, radius = tRad * 0.4f, center = tTop)

                    // Goalkeeper (Gold/Orange)
                    val gkGround = projectPoint(760f, renderGkY, 0f, w, h)
                    val gkTop = projectPoint(760f, renderGkY, 22f, w, h)
                    val gkScale = 0.5f + 0.5f * (renderGkY / pitchHeight)
                    val gkRad = 10.5f * gkScale

                    drawCircle(color = Color.Black.copy(alpha = 0.45f), radius = gkRad * 1.3f, center = gkGround)
                    drawLine(color = Color(0xFFFF9800), start = gkGround, end = gkTop, strokeWidth = gkRad * 1.8f)
                    drawCircle(color = Color(0xFFFF9800), radius = gkRad, center = gkTop)

                    // Opponent defenders (Ego Red)
                    renderOpponents.forEachIndexed { index, oppPt ->
                        val oGround = projectPoint(oppPt.x, oppPt.y, 0f, w, h)
                        val oTop = projectPoint(oppPt.x, oppPt.y, 20f, w, h)
                        val oScale = 0.5f + 0.5f * (oppPt.y / pitchHeight)
                        val oRad = 10f * oScale

                        val isStunned = !isReplaying && index < opponents.size && opponents[index].stunTime > 0

                        drawCircle(color = Color.Black.copy(alpha = 0.4f), radius = oRad * 1.3f, center = oGround)
                        
                        val defColor = if (isStunned) Color.Gray else EgoRed
                        drawLine(color = defColor, start = oGround, end = oTop, strokeWidth = oRad * 1.8f)
                        drawCircle(color = defColor, radius = oRad, center = oTop)
                        
                        if (isStunned) {
                            // Floating Stun star aura
                            drawCircle(color = GoldLegendary, radius = oRad * 1.6f, center = oTop, style = Stroke(width = 2f))
                        }
                    }

                    // 5. 3D BALL WITH LOFTS AND DYNAMIC SHADOWS
                    val bGround = projectPoint(renderBallX, renderBallY, 0f, w, h)
                    val bTop = projectPoint(renderBallX, renderBallY, renderBallZ, w, h)
                    val bScale = 0.5f + 0.5f * (renderBallY / pitchHeight)
                    
                    // Ball height scaling
                    val bSizeFactor = 1f + (renderBallZ / 30f)
                    val ballRad = 7f * bScale * bSizeFactor

                    // Ball shadow (Separates from ball in 3D when lofted)
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.55f),
                        radius = (ballRad * 0.9f) / bSizeFactor,
                        center = bGround
                    )

                    // Core Soccer Ball
                    drawCircle(
                        color = if (ballPossession == "PLAYER") NeonCyan else Color.White,
                        radius = ballRad,
                        center = bTop
                    )
                    drawCircle(
                        color = Color.Black,
                        radius = ballRad,
                        center = bTop,
                        style = Stroke(width = 2f)
                    )
                }

                // CRT scanlines or vignette for cinematic replay overlay
                if (isReplaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        EgoRed.copy(alpha = 0.08f),
                                        Color.Transparent,
                                        EgoRed.copy(alpha = 0.08f)
                                    )
                                )
                            )
                    ) {
                        Text(
                            text = "VAR REPLAY SYSTEM  •  SLOW MO",
                            color = EgoRed,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        )
                    }
                }

                // Goal scoring big flash message
                if (goalCelebrationActive) {
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                            .border(2.dp, NeonCyan, RoundedCornerShape(12.dp))
                            .padding(horizontal = 24.dp, vertical = 14.dp)
                            .align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = goalMessage,
                            color = if (goalMessage.contains("CLUTCH")) EgoGreen else EgoRed,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // CONTROLS & MINI MAP BENTO SECTION
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // JOYSTICK PANEL (Left side)
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .background(BlueLockSurface, RoundedCornerShape(16.dp))
                        .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "JOYSTICK ENGINE",
                        color = TextSecondary,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(BlueLockBg)
                            .border(1.dp, BlueLockSurfaceVariant, CircleShape)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { },
                                    onDragEnd = { joystickOffset = Offset.Zero },
                                    onDragCancel = { joystickOffset = Offset.Zero },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val newOffset = joystickOffset + dragAmount
                                        val dist = sqrt(newOffset.x.pow(2) + newOffset.y.pow(2))
                                        joystickOffset = if (dist <= maxJoystickRadius) {
                                            newOffset
                                        } else {
                                            Offset(
                                                (newOffset.x / dist) * maxJoystickRadius,
                                                (newOffset.y / dist) * maxJoystickRadius
                                            )
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(color = BlueLockSurfaceVariant.copy(alpha = 0.3f), radius = maxJoystickRadius)
                            drawCircle(color = NeonCyan.copy(alpha = 0.2f), radius = maxJoystickRadius - 10f, style = Stroke(width = 1f))
                        }

                        // Joystick Knob thumb
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = with(density) { joystickOffset.x.toDp() },
                                    y = with(density) { joystickOffset.y.toDp() }
                                )
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(NeonCyan, HighStakesPurple)
                                    )
                                )
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (playerSprintActive) "🔥 SPRINTING" else "🕹️ MOVE & RUN",
                        color = if (playerSprintActive) EgoGreen else TextSecondary,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // CONTROLS & DYNAMIC MINI MAP (Right side)
                Column(
                    modifier = Modifier.weight(2f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // TACTICAL MINI MAP (Required: below the center show a mini map and show where the player and ball are)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BlueLockSurface)
                            .border(1.dp, BentoBorder, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Outer border of mini-map pitch
                            drawRect(
                                color = Color.White.copy(alpha = 0.15f),
                                topLeft = Offset(4f, 4f),
                                size = Size(w - 8f, h - 8f),
                                style = Stroke(width = 1f)
                            )
                            // Halfway division line
                            drawLine(
                                color = Color.White.copy(alpha = 0.15f),
                                start = Offset(w / 2f, 4f),
                                end = Offset(w / 2f, h - 4f),
                                strokeWidth = 1f
                            )

                            // Render scaled player dots
                            // User Striker
                            val sx = (playerX / pitchWidth) * w
                            val sy = (playerY / pitchHeight) * h
                            drawCircle(color = NeonCyan, radius = 3.5f, center = Offset(sx, sy))

                            // Supporting teammate
                            val tx = (teammateX / pitchWidth) * w
                            val ty = (teammateY / pitchHeight) * h
                            drawCircle(color = EgoGreen, radius = 3f, center = Offset(tx, ty))

                            // Opponent Defenders
                            opponents.forEach { opp ->
                                val ox = (opp.x / pitchWidth) * w
                                val oy = (opp.y / pitchHeight) * h
                                drawCircle(color = EgoRed, radius = 2.5f, center = Offset(ox, oy))
                            }

                            // Goalkeeper
                            val gx = (760f / pitchWidth) * w
                            val gy = (gkY / pitchHeight) * h
                            drawCircle(color = Color(0xFFFF9800), radius = 2.5f, center = Offset(gx, gy))

                            // Soccer Ball (Golden indicator)
                            val bx = (ballX / pitchWidth) * w
                            val by = (ballY / pitchHeight) * h
                            drawCircle(color = Color.Yellow, radius = 3f, center = Offset(bx, by))
                        }
                    }

                    // MAIN BUTTON GRID: A, B, C, dash (Prompt required buttons)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // button dash: Dribble/dash
                        Button(
                            onClick = {
                                if (playerDribbleDashTime <= 0) {
                                    playerDribbleDashTime = 25
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EgoGreen, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("btn_dash"),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("dash", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                Text("DRIBBLE", fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // button C: Loft Pass
                        Button(
                            onClick = {
                                if (ballPossession == "PLAYER") {
                                    ballPossession = "FREE"
                                    ballZTargetDuration = 30
                                    passesAttempted++
                                    lastActionWasPass = true
                                    
                                    val dx = teammateX - playerX
                                    val dy = teammateY - playerY
                                    val dist = sqrt(dx * dx + dy * dy)
                                    if (dist > 0) {
                                        ballVx = (dx / dist) * 7f
                                        ballVy = (dy / dist) * 7f
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HighStakesPurple, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("btn_c"),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("C", fontWeight = FontWeight.Black, fontSize = 13.sp)
                                Text("LOFT", fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // button B: Pass
                        Button(
                            onClick = {
                                if (ballPossession == "PLAYER") {
                                    ballPossession = "FREE"
                                    passesAttempted++
                                    lastActionWasPass = true
                                    
                                    val dx = teammateX - playerX
                                    val dy = teammateY - playerY
                                    val dist = sqrt(dx * dx + dy * dy)
                                    if (dist > 0) {
                                        val passVel = if (egoRole == "PLAYMAKER") 11.5f else 8.5f
                                        ballVx = (dx / dist) * passVel
                                        ballVy = (dy / dist) * passVel
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(52.dp)
                                .testTag("btn_b"),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("B", fontWeight = FontWeight.Black, fontSize = 13.sp)
                                Text("PASS", fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // button A: Shoot
                        Button(
                            onClick = {
                                if (ballPossession == "PLAYER") {
                                    ballPossession = "FREE"
                                    shotsTaken++
                                    
                                    val dx = 780f - playerX
                                    val dy = 250f - playerY
                                    val dist = sqrt(dx * dx + dy * dy)
                                    if (dist > 0) {
                                        val shootVel = if (egoRole == "STRIKER") 15f else 11f
                                        ballVx = (dx / dist) * shootVel
                                        ballVy = (dy / dist) * shootVel
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EgoRed, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(52.dp)
                                .testTag("btn_a"),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("A", fontWeight = FontWeight.Black, fontSize = 13.sp)
                                Text("SHOOT", fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // TACTICAL INTERACTIVE PAUSE MENU DIALOG OVERLAY (Required: Change team management, Match Stats, Quit, Resume, Review last goal)
        if (isPaused) {
            AlertDialog(
                onDismissRequest = { isPaused = false },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TACTICAL CONTROL CENTER",
                            color = NeonCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            letterSpacing = 1.sp
                        )
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Gear",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                text = {
                    var selectedSubTab by remember { mutableStateOf("STATS") } // STATS, TEAM, ACTION

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Tactical Tabs navigation
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(BlueLockSurfaceVariant)
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("STATS", "TACTICS").forEach { tab ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedSubTab == tab) NeonCyan else Color.Transparent)
                                        .clickable { selectedSubTab = tab }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab,
                                        color = if (selectedSubTab == tab) Color.Black else TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }

                        if (selectedSubTab == "STATS") {
                            // MATCH STATS SECTION (Required)
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BlueLockSurfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .border(1.dp, BentoBorder, RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    "LIVE MATCH STATISTICS",
                                    color = NeonCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))

                                // Score
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Ego Strikers Score", color = TextSecondary, fontSize = 11.sp)
                                    Text("$userGoals Goals", color = EgoGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Opponent Score", color = TextSecondary, fontSize = 11.sp)
                                    Text("$opponentGoals Goals", color = EgoRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }

                                Divider(color = BentoBorder.copy(alpha = 0.5f))

                                // Shots
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Total Shots taken", color = TextSecondary, fontSize = 11.sp)
                                    Text("$shotsTaken ($shotsTarget On Target)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }

                                // Passes
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Passes Completed", color = TextSecondary, fontSize = 11.sp)
                                    val pct = if (passesAttempted > 0) (passesCompleted * 100) / passesAttempted else 0
                                    Text("$passesCompleted / $passesAttempted ($pct%)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }

                                // Possession
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Ball Possession Rate", color = TextSecondary, fontSize = 11.sp)
                                    val totalTicks = possessionUserTicks + possessionOpponentTicks + 1
                                    val userPct = (possessionUserTicks * 100) / totalTicks
                                    Text("$userPct% User / ${100 - userPct}% Opp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }

                                // Dribbles
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Annihilated Defenders (Dash)", color = TextSecondary, fontSize = 11.sp)
                                    Text("$successfulDribbles Dribbles", color = EgoGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        } else {
                            // TEAM MANAGEMENT SECTION (Required: change team management)
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Team formation selection
                                Text(
                                    "TACTICAL TEAM FORMATION",
                                    color = NeonCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "DEFENSIVE" to "3-4-1 (Stable)",
                                        "BALANCED" to "4-3-3 (Default)",
                                        "ATTACK" to "3-2-5 (Ego-Out)"
                                    ).forEach { (mode, label) ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (formationMode == mode) NeonCyan.copy(alpha = 0.2f) else BlueLockSurfaceVariant)
                                                .border(1.dp, if (formationMode == mode) NeonCyan else BentoBorder, RoundedCornerShape(8.dp))
                                                .clickable { formationMode = mode }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(mode, color = if (formationMode == mode) NeonCyan else Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                                Text(label, color = TextSecondary, fontSize = 7.5.sp)
                                            }
                                        }
                                    }
                                }

                                // Captain Ego Role selector
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "CAPTAIN EXCLUSIVE EGO ROLE",
                                    color = NeonCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "STRIKER" to "Finisher (Shoot speed+)",
                                        "PLAYMAKER" to "Conductor (Pass velocity+)",
                                        "SPEEDSTER" to "Flash (Run/Sprint speed+)"
                                    ).forEach { (role, label) ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (egoRole == role) HighStakesPurple.copy(alpha = 0.25f) else BlueLockSurfaceVariant)
                                                .border(1.dp, if (egoRole == role) HighStakesPurple else BentoBorder, RoundedCornerShape(8.dp))
                                                .clickable { egoRole = role }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(role, color = if (egoRole == role) HighStakesPurple else Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                                Text(label, color = TextSecondary, fontSize = 7.5.sp, textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // REVIEW THE GOAL BUTTON (Required: review the goal)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                if (goalReplay.isNotEmpty()) {
                                    isPaused = false
                                    isReplaying = true
                                }
                            },
                            enabled = goalReplay.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HighStakesPurple,
                                contentColor = Color.White,
                                disabledContainerColor = BlueLockSurfaceVariant.copy(alpha = 0.5f),
                                disabledContentColor = TextSecondary.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Videocam, contentDescription = "Review Goal", modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (goalReplay.isNotEmpty()) "REVIEW LAST GOAL (CINEMATIC 3D)" else "NO GOALS TO REVIEW YET",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { isPaused = false }, // Resume the match (Required)
                        colors = ButtonDefaults.buttonColors(containerColor = EgoGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Resume", modifier = Modifier.size(14.dp))
                            Text("RESUME MATCH", fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            isPaused = false
                            viewModel.cancelInteractiveMatch() // Quit the match (Required)
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = EgoRed)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Quit", modifier = Modifier.size(14.dp))
                            Text("QUIT MATCH", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                },
                containerColor = BlueLockSurface,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Standard Game Completed Results dialog
        if (gameEndedState) {
            AlertDialog(
                onDismissRequest = { },
                title = {
                    Text(
                        text = "MATCH TIME COMPLETED",
                        color = NeonCyan,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp
                    )
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (userGoals > opponentGoals) "👑 VICTORY!" else if (userGoals == opponentGoals) "🤝 DRAW" else "💀 DEFEAT",
                            color = if (userGoals > opponentGoals) EgoGreen else if (userGoals == opponentGoals) Color.White else EgoRed,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )

                        Text(
                            text = "Final score: $userGoals - $opponentGoals",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (userGoals > opponentGoals) {
                                "Your absolute ego has triumphed on the pitch! You earned +${state.rewardCoins} Ego Coins."
                            } else if (userGoals == opponentGoals) {
                                "A respectable draw. You earned +${(state.rewardCoins * 0.7f).toInt()} Ego Coins."
                            } else {
                                "The defenders crushed your formula. You earned +${(state.rewardCoins * 0.5f).toInt()} Ego Coins."
                            },
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.finishInteractiveMatch(userGoals, opponentGoals)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("CLAIM REWARDS & EXIT", fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = BlueLockSurface,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}
