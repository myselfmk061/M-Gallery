package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit
) {
    var startAnimations by remember { mutableStateOf(false) }

    // Start entrance animations as soon as mounted
    LaunchedEffect(Unit) {
        startAnimations = true
        // Delay of 2800ms before transition to the gallery screen
        delay(2800)
        onSplashComplete()
    }

    // Spring scaling for the central camera aperture logo
    val logoScale by animateFloatAsState(
        targetValue = if (startAnimations) 1.0f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    // Smooth entry rotation for the camera aperture/focus wheel
    val logoRotation by animateFloatAsState(
        targetValue = if (startAnimations) 360f else 0f,
        animationSpec = tween(
            durationMillis = 2000,
            easing = FastOutSlowInEasing
        ),
        label = "logoRotation"
    )

    // Smooth alpha fade-in for details and subtitles
    val alphaFade by animateFloatAsState(
        targetValue = if (startAnimations) 1.0f else 0.0f,
        animationSpec = tween(
            durationMillis = 1500,
            delayMillis = 500,
            easing = LinearOutSlowInEasing
        ),
        label = "alphaFade"
    )

    // Infinite ambient floating bokeh particles
    val infiniteTransition = rememberInfiniteTransition(label = "bokeh")
    val driftX1 by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftX1"
    )
    val driftY1 by infiniteTransition.animateFloat(
        initialValue = -30f,
        targetValue = 70f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftY1"
    )
    val driftX2 by infiniteTransition.animateFloat(
        initialValue = 60f,
        targetValue = -40f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftX2"
    )
    val driftY2 by infiniteTransition.animateFloat(
        initialValue = 40f,
        targetValue = -60f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftY2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0C0A0E), // Ultra-deep obsidian violet
                        Color(0xFF15121D), // Dark cosmic plum
                        Color(0xFF0F0D15)  // Rich slate black
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Floating Bokeh Lights Background
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Light 1 (Warm lavender glow)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFD0BCFF).copy(alpha = 0.07f), Color.Transparent),
                    center = Offset(size.width * 0.25f + driftX1, size.height * 0.35f + driftY1),
                    radius = 350f
                ),
                radius = 350f,
                center = Offset(size.width * 0.25f + driftX1, size.height * 0.35f + driftY1)
            )

            // Light 2 (Atmospheric deep purple glow)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF8B5CF6).copy(alpha = 0.05f), Color.Transparent),
                    center = Offset(size.width * 0.75f + driftX2, size.height * 0.65f + driftY2),
                    radius = 450f
                ),
                radius = 450f,
                center = Offset(size.width * 0.75f + driftX2, size.height * 0.65f + driftY2)
            )

            // Light 3 (Subtle secondary light)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF6366F1).copy(alpha = 0.04f), Color.Transparent),
                    center = Offset(size.width * 0.5f - driftX1 * 0.5f, size.height * 0.8f + driftY2 * 0.5f),
                    radius = 280f
                ),
                radius = 280f,
                center = Offset(size.width * 0.5f - driftX1 * 0.5f, size.height * 0.8f + driftY2 * 0.5f)
            )
        }

        // Center Content Container
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth()
        ) {
            // Elegant Rotating Camera Lens Aperture Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize(logoScale)
                ) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val primaryColor = Color(0xFFD0BCFF)
                    val accentColor = Color(0xFF8B5CF6)

                    // Draw outer dashed focus ring (rotating)
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.4f),
                        radius = size.width / 2 - 8f,
                        style = Stroke(
                            width = 3f,
                            pathEffect = PathEffect.dashPathEffect(
                                intervals = floatArrayOf(15f, 12f),
                                phase = logoRotation
                            )
                        )
                    )

                    // Draw inner aperture blade accent ring
                    drawCircle(
                        color = accentColor.copy(alpha = 0.6f),
                        radius = size.width / 2 - 24f,
                        style = Stroke(
                            width = 1.5f,
                            pathEffect = PathEffect.dashPathEffect(
                                intervals = floatArrayOf(80f, 25f),
                                phase = -logoRotation * 1.5f
                            )
                        )
                    )

                    // Draw sleek camera body ring
                    drawCircle(
                        color = primaryColor,
                        radius = size.width / 2 - 38f,
                        style = Stroke(
                            width = 6f
                        )
                    )

                    // Draw central lens reflecting highlight
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(size.width * 0.42f, size.height * 0.42f),
                            radius = size.width * 0.15f
                        ),
                        radius = size.width * 0.2f,
                        center = Offset(size.width * 0.42f, size.height * 0.42f)
                    )
                }

                // Centered dynamic stylized Emblem "M+"
                Text(
                    text = "M+",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 34.sp,
                        letterSpacing = (-1).sp,
                        color = Color.White
                    ),
                    modifier = Modifier
                        .alpha(alphaFade)
                        .padding(bottom = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Main Brand Headline
            Text(
                text = "M+ GALLERY",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Light,
                    letterSpacing = 8.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(alphaFade)
                    .padding(start = 8.dp) // Offset the trailing letter spacing to keep it perfectly centered
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Subtitle
            Text(
                text = "Smarter Memories, Clean Space",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.5.sp,
                    color = Color(0xFFCAC4D0).copy(alpha = 0.8f)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(alphaFade)
            )
        }

        // Bottom progress indicator & copyright/metadata
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 40.dp)
                .alpha(alphaFade)
        ) {
            // Elegant micro loading bar
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape)
            ) {
                val infiniteProgress = rememberInfiniteTransition(label = "progress")
                val widthPercent by infiniteProgress.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1500, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "widthPercent"
                )
                
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(widthPercent)
                        .background(Color(0xFFD0BCFF), CircleShape)
                        .align(Alignment.CenterStart)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Local Media Discovery",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFD0BCFF).copy(alpha = 0.8f)
                )
            )
        }
    }
}
