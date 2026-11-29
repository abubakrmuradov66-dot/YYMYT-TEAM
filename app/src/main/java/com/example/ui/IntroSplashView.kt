package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium Cinematic Martial Arts Intro Animation for YMYT CLUB.
 * Automatically completes its sequence with synchronized audio theme and transitions directly to Login.
 * Non-skippable by touch to ensure full visual and auditory experience.
 */
@Composable
fun IntroSplashView(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.15f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textSlide = remember { Animatable(35f) }
    val associationAlpha = remember { Animatable(0f) }
    val energyAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "ambient_effects")
    
    // Smooth dual orbital rotation
    val rotationClockwise by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_cw"
    )
    val rotationCounter by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_ccw"
    )

    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )

    LaunchedEffect(Unit) {
        // 1. Play cinematic synthesized martial arts intro music
        try {
            TaekwondoAudioService.playEpicIntroSound()
        } catch (e: Exception) {
            // Ignore audio issues on emulator
        }

        // 2. Phase 1: Background energy and arena ignition
        energyAlpha.animateTo(1f, tween(200, easing = FastOutSlowInEasing))

        // 3. Phase 2: Emblem punch
        logoAlpha.animateTo(1f, tween(200))
        logoScale.animateTo(
            targetValue = 1.05f,
            animationSpec = tween(400, easing = FastOutSlowInEasing)
        )
        logoScale.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(150, easing = FastOutSlowInEasing)
        )

        // 4. Phase 3: Text reveal ("YMYT TEAM")
        textAlpha.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
        textSlide.animateTo(0f, tween(300, easing = FastOutSlowInEasing))

        // 5. Phase 4: Association Plaque reveal
        associationAlpha.animateTo(1f, tween(300, easing = FastOutSlowInEasing))

        // 6. Progress bar filling quickly
        progress.animateTo(1f, tween(1200, easing = LinearEasing))

        // 7. Entry into login screen
        delay(100)
        onFinish()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030712))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onFinish()
            }
    ) {
        // --- 1. CINEMATIC BACKGROUND WITH KEN BURNS SCALE ---
        Image(
            painter = painterResource(id = R.drawable.img_ymyt_hero_cover_1787166298434),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(1.0f + (progress.value * 0.09f))
                .alpha(0.35f + (energyAlpha.value * 0.25f))
        )

        // Vignette Overlay with Radial Deep Blue / Gold Ambient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1E3A8A).copy(alpha = 0.55f),
                            Color(0xFF0F172A).copy(alpha = 0.88f),
                            Color(0xFF020617).copy(alpha = 0.98f)
                        ),
                        radius = 950f
                    )
                )
        )

        // --- 2. DYNAMIC CANVAS: SPEED LINES, ELECTRIC SPARKS & SHOCKWAVE RINGS ---
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(energyAlpha.value * (1f - progress.value * 0.25f))
        ) {
            val center = Offset(size.width / 2f, size.height * 0.38f)

            // Radial energy lines
            val numRays = 20
            for (i in 0 until numRays) {
                val angle = (i * (360f / numRays) + rotationClockwise * 0.5f) * (PI / 180.0)
                val innerR = 100f + (progress.value * 60f)
                val outerR = 580f + (sin(i.toDouble() * 1.5 + rotationClockwise * 0.1) * 70f).toFloat()

                val start = Offset(
                    (center.x + innerR * cos(angle)).toFloat(),
                    (center.y + innerR * sin(angle)).toFloat()
                )
                val end = Offset(
                    (center.x + outerR * cos(angle)).toFloat(),
                    (center.y + outerR * sin(angle)).toFloat()
                )

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFD700).copy(alpha = 0.40f),
                            Color(0xFF38BDF8).copy(alpha = 0.25f),
                            Color.Transparent
                        ),
                        start = start,
                        end = end
                    ),
                    start = start,
                    end = end,
                    strokeWidth = 2.2f
                )
            }

            // Expanding golden shockwaves
            val shockwaveRadius1 = (140f + (progress.value * 320f)) % 420f
            val shockAlpha1 = (1f - (shockwaveRadius1 / 420f)).coerceIn(0f, 0.8f)
            drawCircle(
                color = Color(0xFFFFD700).copy(alpha = shockAlpha1 * 0.6f),
                radius = shockwaveRadius1,
                center = center,
                style = Stroke(width = 3.5.dp.toPx())
            )

            val shockwaveRadius2 = (80f + (progress.value * 280f)) % 360f
            val shockAlpha2 = (1f - (shockwaveRadius2 / 360f)).coerceIn(0f, 0.7f)
            drawCircle(
                color = Color(0xFF60A5FA).copy(alpha = shockAlpha2 * 0.45f),
                radius = shockwaveRadius2,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            // Dynamic floating energy particles (embers)
            for (p in 0 until 16) {
                val pAngle = (p * (360f / 16) + rotationCounter * 0.8f) * (PI / 180.0)
                val pDist = 160f + (sin(p * 2.0 + progress.value * 6.0) * 80f).toFloat()
                val particleCenter = Offset(
                    (center.x + pDist * cos(pAngle)).toFloat(),
                    (center.y + pDist * sin(pAngle) - (progress.value * 40f)).toFloat()
                )
                val particleColor = if (p % 2 == 0) Color(0xFFFFD700) else Color(0xFF38BDF8)
                drawCircle(
                    color = particleColor.copy(alpha = 0.65f),
                    radius = (2.5f + (p % 3)),
                    center = particleCenter
                )
            }
        }

        // --- 3. MAIN CENTRAL CONTENT ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Emblem container with rotating dual halos and Official Poster
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                // Outer Dynamic Taegeuk Vortex Ring (Red & Blue WT Energy - Clockwise)
                Canvas(
                    modifier = Modifier
                        .size(236.dp)
                        .rotate(rotationClockwise)
                ) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFE11D48), // Hong (Red)
                                Color(0xFFFFD700), // Gold
                                Color(0xFF1D4ED8), // Cheong (Blue)
                                Color(0xFF38BDF8), // Cyan Sparks
                                Color(0xFFE11D48)
                            )
                        ),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }

                // Inner Electric Cyan Energy Ring (Counter-Clockwise)
                Canvas(
                    modifier = Modifier
                        .size(210.dp)
                        .rotate(rotationCounter)
                ) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFF38BDF8).copy(alpha = 0.85f),
                                Color.Transparent,
                                Color(0xFFFFD700).copy(alpha = 0.9f),
                                Color.Transparent,
                                Color(0xFFE11D48).copy(alpha = 0.85f),
                                Color.Transparent,
                                Color(0xFF38BDF8).copy(alpha = 0.85f)
                            )
                        ),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }

                // Official YMYT TEAM TOKMOK CITY Poster Emblem
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF070D1D),
                    border = BorderStroke(2.5.dp, Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFF38BDF8), Color(0xFFE11D48)))),
                    shadowElevation = 28.dp,
                    modifier = Modifier
                        .size(190.dp)
                        .scale(logoScale.value * pulseGlow)
                        .alpha(logoAlpha.value)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ymyt_official_poster_1787247501804),
                        contentDescription = "YMYT TEAM WT TAEKWONDO ASSOCIATION TOKMOK CITY Official Emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(22.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Kyrgyz Republic & World Taekwondo Ribbon
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0F172A).copy(alpha = 0.85f),
                border = BorderStroke(1.2.dp, Color(0xFFFFD700).copy(alpha = 0.6f)),
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .scale(0.92f + (textAlpha.value * 0.08f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🇰🇬 КЫРГЫЗСТАН • WORLD TAEKWONDO 🥋",
                        color = Color(0xFFFFE082),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // MAIN TITLE: "YMYT TEAM"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .padding(top = textSlide.value.dp)
            ) {
                Text(
                    text = "YMYT TEAM",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 40.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // EXACT POSTER TEXT: "WT TAEKWONDO ASSOCIATION • TOKMOK CITY"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0D1B36).copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, Color(0xFF38BDF8).copy(alpha = 0.75f)),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .alpha(associationAlpha.value)
                        .scale(0.95f + (associationAlpha.value * 0.05f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "WT TAEKWONDO ASSOCIATION",
                            color = Color(0xFF67E8F9),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "TOKMOK CITY • ТОКМОК ⚡",
                            color = Color(0xFFFFD700),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Motto
            Text(
                text = "Бэкджольбулькуль • Несгибаемый Дух Чемпионов 🏆",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(associationAlpha.value)
            )
        }

        // --- 4. BOTTOM LOADING GLOW PROGRESS LINE ---
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 40.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value)
                        .height(4.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF2563EB),
                                    Color(0xFFFFD700),
                                    Color(0xFF38BDF8)
                                )
                            )
                        )
                )
            }
        }
    }
}
