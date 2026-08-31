package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SplashParticle(
    val startAngle: Float,
    val distance: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val streakLength: Float
)

@Composable
fun YeasifGameZoneSplashScreen(
    onAnimationComplete: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    // Animation Controllers
    val backgroundGlowAlpha = remember { Animatable(0f) }
    val backgroundGlowScale = remember { Animatable(0.4f) }
    val particleProgress = remember { Animatable(0f) }
    
    // Logo 3D Reveal Controllers
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.35f) }
    val logoRotationX = remember { Animatable(40f) }
    val logoPulseScale = remember { Animatable(0.8f) }
    val logoPulseAlpha = remember { Animatable(0f) }
    
    // Cinematic Light Sweep
    val lightSweepProgress = remember { Animatable(-0.5f) }
    
    // Electric Ring Rotation
    val ringRotation = remember { Animatable(0f) }
    
    // Tagline Controllers
    val taglineAlpha = remember { Animatable(0f) }
    val taglineTranslationY = remember { Animatable(25f) }
    
    // Final Camera Zoom Transition
    val finalZoomScale = remember { Animatable(1f) }
    val finalScreenAlpha = remember { Animatable(1f) }

    // Generate pre-seeded lightweight particles for smooth 60fps
    val particles = remember {
        val colors = listOf(
            Color(0xFF00E5FF), // Neon Cyan
            Color(0xFF7C4DFF), // Electric Violet
            Color(0xFF6366F1), // Indigo
            Color(0xFFB8FF00), // Volt Lime
            Color(0xFFE0E7FF)  // Pure Ice White
        )
        List(38) {
            SplashParticle(
                startAngle = Random.nextFloat() * 360f,
                distance = 320f + Random.nextFloat() * 380f,
                speed = 0.8f + Random.nextFloat() * 0.7f,
                size = 2f + Random.nextFloat() * 3.5f,
                color = colors[it % colors.size],
                streakLength = 12f + Random.nextFloat() * 22f
            )
        }
    }

    LaunchedEffect(Unit) {
        // Continuous ring rotation in background
        launch {
            ringRotation.animateTo(
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        }

        // STEP 1 & 2: Center Blue/Purple Energy Bloom (0ms - 500ms)
        launch {
            backgroundGlowAlpha.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        }
        launch {
            backgroundGlowScale.animateTo(1.2f, tween(1800, easing = FastOutSlowInEasing))
        }
        launch {
            particleProgress.animateTo(1f, tween(1600, easing = LinearEasing))
        }

        delay(350)

        // STEP 4: Logo 3D Reveal & Neon Glow (350ms - 1150ms)
        launch {
            logoAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1.06f, tween(600, easing = FastOutSlowInEasing))
            logoScale.animateTo(1.0f, tween(250, easing = FastOutSlowInEasing))
        }
        launch {
            logoRotationX.animateTo(0f, tween(750, easing = FastOutSlowInEasing))
        }

        delay(650)

        // Haptic feedback trigger on logo lock
        try {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } catch (_: Exception) {}

        // STEP 5: Electric Shockwave / Pulse (1000ms - 1600ms)
        launch {
            logoPulseAlpha.snapTo(0.9f)
            logoPulseScale.snapTo(0.9f)
            logoPulseScale.animateTo(1.7f, tween(600, easing = FastOutLinearInEasing))
        }
        launch {
            logoPulseAlpha.animateTo(0f, tween(600, easing = FastOutLinearInEasing))
        }

        // STEP 6: Cinematic Light Sweep (1100ms - 1700ms)
        launch {
            lightSweepProgress.animateTo(1.5f, tween(650, easing = FastOutSlowInEasing))
        }

        delay(200)

        // STEP 7: Tagline Reveal (1200ms - 1700ms)
        launch {
            taglineAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            taglineTranslationY.animateTo(0f, tween(450, easing = FastOutSlowInEasing))
        }

        // STEP 8: Hold for ~1000ms (1700ms - 2500ms)
        delay(900)

        // STEP 9: Final Smooth Zoom-In & Seamless Transition to App
        launch {
            finalZoomScale.animateTo(2.3f, tween(380, easing = FastOutLinearInEasing))
        }
        launch {
            finalScreenAlpha.animateTo(0f, tween(350, easing = FastOutLinearInEasing))
        }

        delay(380)
        onAnimationComplete()
    }

    // Root Container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF030409))
            .graphicsLayer {
                alpha = finalScreenAlpha.value
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                // Tap to skip
                onAnimationComplete()
            }
            .testTag("splash_screen_yeasif_game_zone"),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current

        // 1. Subtle Futuristic Background Ambient Grid & Particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)

            // Central Blue & Purple Energy Bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00E5FF).copy(alpha = 0.35f * backgroundGlowAlpha.value),
                        Color(0xFF7C4DFF).copy(alpha = 0.28f * backgroundGlowAlpha.value),
                        Color(0xFF1E1B4B).copy(alpha = 0.15f * backgroundGlowAlpha.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = (size.width * 0.75f) * backgroundGlowScale.value
                ),
                radius = (size.width * 0.75f) * backgroundGlowScale.value,
                center = center
            )

            // Converging High-Speed Inward Stream Particles
            val currentProg = particleProgress.value
            particles.forEach { p ->
                val angleRad = (p.startAngle * PI / 180.0).toFloat()
                // Inward travel from perimeter to center
                val currentDist = (p.distance * (1f - ((currentProg * p.speed) % 1f)))
                val posX = center.x + currentDist * cos(angleRad)
                val posY = center.y + currentDist * sin(angleRad)

                // Particle dot
                drawCircle(
                    color = p.color.copy(alpha = 0.8f * backgroundGlowAlpha.value),
                    radius = p.size,
                    center = Offset(posX, posY)
                )

                // Speed trail pointing toward center
                val tailDist = currentDist + p.streakLength
                val tailX = center.x + tailDist * cos(angleRad)
                val tailY = center.y + tailDist * sin(angleRad)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(p.color.copy(alpha = 0.7f), Color.Transparent),
                        start = Offset(posX, posY),
                        end = Offset(tailX, tailY)
                    ),
                    start = Offset(posX, posY),
                    end = Offset(tailX, tailY),
                    strokeWidth = p.size * 0.8f,
                    cap = StrokeCap.Round
                )
            }

            // Expanding Electric Shockwave Pulse Ring
            if (logoPulseAlpha.value > 0.01f) {
                drawCircle(
                    color = Color(0xFF00E5FF).copy(alpha = logoPulseAlpha.value * 0.85f),
                    radius = 110.dp.toPx() * logoPulseScale.value,
                    center = center,
                    style = Stroke(
                        width = 3.dp.toPx() * (1f - (logoPulseScale.value - 0.9f) / 0.8f).coerceIn(0.2f, 1f),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(25f, 15f), ringRotation.value)
                    )
                )
                drawCircle(
                    color = Color(0xFF7C4DFF).copy(alpha = logoPulseAlpha.value * 0.5f),
                    radius = 125.dp.toPx() * logoPulseScale.value,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        // 2. Main Logo & Crest Section with 3D Reveal & Cinematic Zoom
        Column(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = logoScale.value * finalZoomScale.value
                    scaleY = logoScale.value * finalZoomScale.value
                    rotationX = logoRotationX.value
                    alpha = logoAlpha.value
                    cameraDistance = 14f * density.density
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // High-End Esports Crest / Emblem
            Box(
                modifier = Modifier.size(130.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer Cyber Tech Ring with Rotation
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = ringRotation.value }
                ) {
                    val strokeW = 2.dp.toPx()
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                Color(0xFF00E5FF),
                                Color(0xFF7C4DFF),
                                Color(0xFFB8FF00),
                                Color(0xFF00E5FF)
                            )
                        ),
                        startAngle = 0f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }

                // Inner Counter-Rotating Hex Ring
                Canvas(
                    modifier = Modifier
                        .size(112.dp)
                        .graphicsLayer { rotationZ = -ringRotation.value * 1.3f }
                ) {
                    val strokeW = 1.5.dp.toPx()
                    drawArc(
                        color = Color(0xFF00E5FF).copy(alpha = 0.6f),
                        startAngle = 45f,
                        sweepAngle = 180f,
                        useCenter = false,
                        style = Stroke(
                            width = strokeW,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                        )
                    )
                }

                // Center Shield / Emblem Badge with Shimmer
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0E1326),
                                    Color(0xFF1E1B4B),
                                    Color(0xFF0A0D18)
                                )
                            )
                        )
                        .drawWithCache {
                            onDrawWithContent {
                                drawContent()
                                // Light sweep effect
                                val sweepX = size.width * lightSweepProgress.value
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.55f),
                                            Color(0xFF00E5FF).copy(alpha = 0.7f),
                                            Color.Transparent
                                        ),
                                        startX = sweepX - 50f,
                                        endX = sweepX + 50f
                                    ),
                                    blendMode = BlendMode.Screen
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Esports Gamepad / Diamond Crest Icon
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = "YEASIF GAME ZONE Logo",
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(54.dp)
                            .graphicsLayer {
                                // Subtle metallic gradient mask
                            }
                            .drawWithCache {
                                onDrawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = Brush.linearGradient(
                                            listOf(
                                                Color(0xFFFFFFFF),
                                                Color(0xFF00E5FF),
                                                Color(0xFFB8FF00)
                                            )
                                        ),
                                        blendMode = BlendMode.SrcIn
                                    )
                                }
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Brand Title: "GAMEARENA BD"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "GAMEARENA",
                    color = Color(0xFFFFFFFF),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.drawWithCache {
                        onDrawWithContent {
                            drawContent()
                            val sweepX = size.width * lightSweepProgress.value
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.75f),
                                        Color(0xFF00E5FF).copy(alpha = 0.8f),
                                        Color.Transparent
                                    ),
                                    startX = sweepX - 60f,
                                    endX = sweepX + 60f
                                ),
                                blendMode = BlendMode.Screen
                            )
                        }
                    }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "BANGLADESH",
                        color = Color(0xFF00E5FF),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Text(
                        text = "ESPORTS",
                        color = Color(0xFFB8FF00),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tagline: "BANGLADESH'S #1 ESPORTS HUB"
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        alpha = taglineAlpha.value
                        translationY = taglineTranslationY.value
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF101426).copy(alpha = 0.75f))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "ENTER THE ARENA  •  CLAIM THE GLORY 🇧🇩",
                    color = Color(0xFF94A3B8),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp
                )
            }
        }

        // 3. Discreet Top-Right "SKIP" Button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 28.dp, end = 20.dp)
                .alpha(taglineAlpha.value)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF151A2B).copy(alpha = 0.85f))
                .clickable { onAnimationComplete() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("btn_skip_splash"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "SKIP",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Icon(
                    imageVector = Icons.Default.FastForward,
                    contentDescription = "Skip Intro",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}
