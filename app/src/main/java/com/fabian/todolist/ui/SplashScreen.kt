package com.fabian.todolist.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseInOutQuad
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fabian.todolist.BuildConfig
import com.fabian.todolist.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Stable
class PixelTransitionState {
    val progress = Animatable(0f)
    val running = mutableStateOf(true)
    private var isDismissing = false

    suspend fun dismiss() {
        if (isDismissing) return
        isDismissing = true
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 520,
                easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
            )
        )
        delay(40)
        running.value = false
    }

    suspend fun start() {
        dismiss()
    }
}

fun lerp(start: Float, end: Float, t: Float): Float {
    return start + (end - start) * t
}

private fun buildScallopedPixelPath(
    center: Offset,
    baseRadius: Float,
    amplitude: Float,
    lobes: Int = 10,
    steps: Int = 120
): Path {
    val path = Path()
    for (i in 0..steps) {
        val theta = (i.toFloat() / steps.toFloat()) * (2f * PI.toFloat())
        val r = baseRadius + amplitude * cos(lobes * theta)
        val x = center.x + r * cos(theta)
        val y = center.y + r * sin(theta)
        if (i == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }
    path.close()
    return path
}

@Composable
fun PixelSplashScene(
    t: Float,
    isFirstLaunch: Boolean = true,
    onStartClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val backgroundColor = colorScheme.background
    val primaryColor = colorScheme.primary
    val primaryContainer = colorScheme.primaryContainer
    val secondaryContainer = colorScheme.secondaryContainer
    val tertiaryContainer = colorScheme.tertiaryContainer
    val onPrimary = colorScheme.onPrimary
    val onBackground = colorScheme.onBackground
    val onSurfaceVariant = colorScheme.onSurfaceVariant

    // FabiPlayer-inspired staged entrance animations
    val badgeScale = remember { Animatable(0.45f) }
    val badgeAlpha = remember { Animatable(0f) }
    val innerSquircleScale = remember { Animatable(0.6f) }
    val checkmarkDrawProgress = remember { Animatable(0f) }

    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(32f) }
    val badgeVersionAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    val buttonAlpha = remember { Animatable(0f) }
    val buttonOffsetY = remember { Animatable(26f) }
    var isButtonClicked by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "fabi_pixel_splash")

    val scallopedRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scalloped_rotation"
    )

    val orbitalRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbital_rotation"
    )

    val floatOffsetDp by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )

    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_pulse"
    )

    LaunchedEffect(Unit) {
        badgeAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 260, easing = EaseOutCubic)
        )
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(Unit) {
        delay(120)
        innerSquircleScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        delay(80)
        checkmarkDrawProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 680,
                easing = FastOutSlowInEasing
            )
        )
        titleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = EaseOutCubic)
        )
    }

    LaunchedEffect(Unit) {
        delay(320)
        titleOffsetY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        subtitleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 380, easing = LinearOutSlowInEasing)
        )
        badgeVersionAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 300, easing = LinearOutSlowInEasing)
        )
        delay(120)
        buttonAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360, easing = EaseOutCubic)
        )
        buttonOffsetY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .systemBarsPadding()
            .graphicsLayer {
                alpha = (1f - t * 1.15f).coerceIn(0f, 1f)
                scaleX = lerp(1f, 1.06f, t)
                scaleY = lerp(1f, 1.06f, t)
            },
        contentAlignment = Alignment.Center
    ) {
        // Atmospheric Material 3 Expressive radial backdrop & orbiting Pixel geometry
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val minDim = size.minDimension

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryContainer.copy(alpha = 0.42f),
                        backgroundColor.copy(alpha = 0f)
                    ),
                    center = Offset(cx, cy - minDim * 0.08f),
                    radius = minDim * 0.72f
                ),
                radius = minDim * 0.72f,
                center = Offset(cx, cy - minDim * 0.08f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tertiaryContainer.copy(alpha = 0.28f),
                        backgroundColor.copy(alpha = 0f)
                    ),
                    center = Offset(cx + minDim * 0.28f, cy + minDim * 0.24f),
                    radius = minDim * 0.55f
                ),
                radius = minDim * 0.55f,
                center = Offset(cx + minDim * 0.28f, cy + minDim * 0.24f)
            )

            // Orbiting Pixel micro-shapes
            rotate(orbitalRotation, pivot = Offset(cx, cy)) {
                val orbitRadii = listOf(148.dp.toPx(), 188.dp.toPx(), 228.dp.toPx())
                val angles = listOf(22f, 95f, 168f, 232f, 305f)
                angles.forEachIndexed { index, angleDeg ->
                    val r = orbitRadii[index % orbitRadii.size]
                    val rad = Math.toRadians(angleDeg.toDouble())
                    val px = cx + (r * cos(rad)).toFloat()
                    val py = cy + (r * sin(rad)).toFloat()
                    val shapeColor = when (index % 3) {
                        0 -> primaryColor.copy(alpha = 0.22f * badgeAlpha.value)
                        1 -> secondaryContainer.copy(alpha = 0.45f * badgeAlpha.value)
                        else -> tertiaryContainer.copy(alpha = 0.40f * badgeAlpha.value)
                    }
                    if (index % 2 == 0) {
                        drawCircle(
                            color = shapeColor,
                            radius = (5 + (index % 3) * 2).dp.toPx(),
                            center = Offset(px, py)
                        )
                    } else {
                        val side = 12.dp.toPx()
                        drawRoundRect(
                            color = shapeColor,
                            topLeft = Offset(px - side / 2f, py - side / 2f),
                            size = Size(side, side),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 28.dp)
        ) {
            // Centered FabiPlayer-inspired Expressive Scalloped Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(188.dp)
                    .graphicsLayer {
                        translationY = floatOffsetDp.dp.toPx()
                        scaleX = badgeScale.value
                        scaleY = badgeScale.value
                        alpha = badgeAlpha.value
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val center = Offset(w / 2f, h / 2f)

                    // Outer soft expressive ring
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.12f * (2f - auraPulse)),
                        radius = (w * 0.49f) * auraPulse,
                        center = center
                    )

                    // Rotating scalloped Pixel polygon
                    rotate(scallopedRotation, pivot = center) {
                        val scallopedPath = buildScallopedPixelPath(
                            center = center,
                            baseRadius = w * 0.39f,
                            amplitude = w * 0.042f,
                            lobes = 10
                        )
                        drawPath(
                            path = scallopedPath,
                            color = primaryContainer.copy(alpha = 0.92f)
                        )
                        drawPath(
                            path = scallopedPath,
                            color = primaryColor.copy(alpha = 0.25f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // Inner rounded squircle brand tile
                    val squircleScale = innerSquircleScale.value
                    val squircleSize = w * 0.50f * squircleScale
                    val topLeft = Offset(
                        x = center.x - squircleSize / 2f,
                        y = center.y - squircleSize / 2f
                    )
                    val corner = 28.dp.toPx() * squircleScale
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = topLeft,
                        size = Size(squircleSize, squircleSize),
                        cornerRadius = CornerRadius(corner, corner)
                    )

                    // Animated checkmark inside the squircle
                    val p = checkmarkDrawProgress.value
                    if (p > 0f && squircleScale > 0.2f) {
                        val p0x = center.x - squircleSize * 0.20f
                        val p0y = center.y + squircleSize * 0.03f
                        val p1x = center.x - squircleSize * 0.04f
                        val p1y = center.y + squircleSize * 0.19f
                        val p2x = center.x + squircleSize * 0.24f
                        val p2y = center.y - squircleSize * 0.18f

                        val checkPath = Path().apply {
                            moveTo(p0x, p0y)
                            if (p <= 0.42f) {
                                val ratio = p / 0.42f
                                lineTo(lerp(p0x, p1x, ratio), lerp(p0y, p1y, ratio))
                            } else {
                                lineTo(p1x, p1y)
                                val ratio = (p - 0.42f) / 0.58f
                                lineTo(lerp(p1x, p2x, ratio), lerp(p1y, p2y, ratio))
                            }
                        }

                        drawPath(
                            path = checkPath,
                            color = onPrimary,
                            style = Stroke(
                                width = 8.dp.toPx() * squircleScale,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Staggered Title + Version Pill + Subtitle
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffsetY.value
                }
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 40.sp,
                        letterSpacing = (-0.8).sp
                    ),
                    color = onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.splash_subtitle),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.2.sp
                    ),
                    color = onSurfaceVariant.copy(alpha = subtitleAlpha.value * 0.88f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceContainerHigh,
                    modifier = Modifier.graphicsLayer {
                        alpha = badgeVersionAlpha.value
                    }
                ) {
                    Text(
                        text = stringResource(R.string.settings_hero_version_chip, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                if (isFirstLaunch) {
                    Spacer(modifier = Modifier.height(38.dp))

                    Button(
                        onClick = {
                            if (!isButtonClicked) {
                                isButtonClicked = true
                                onStartClick()
                            }
                        },
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryColor,
                            contentColor = onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 1.dp
                        ),
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = buttonAlpha.value
                                translationY = buttonOffsetY.value
                            }
                            .shadow(
                                elevation = 10.dp,
                                shape = RoundedCornerShape(28.dp),
                                spotColor = primaryColor.copy(alpha = 0.35f)
                            )
                            .heightIn(min = 56.dp)
                            .testTag("splash_start_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.splash_start_setup),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.3.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Radial circular reveal veil on exit (FabiPlayer handoff)
        if (t > 0.01f) {
            PixelMorphBackground(t = t)
        }
    }
}

@Composable
fun PixelMorphBackground(t: Float) {
    val targetColor = MaterialTheme.colorScheme.background

    Canvas(Modifier.fillMaxSize()) {
        val maxRadius = size.maxDimension * 1.414f
        val radius = lerp(0f, maxRadius, t)
        drawCircle(
            color = targetColor,
            radius = radius,
            alpha = (t * 1.15f).coerceIn(0f, 1f)
        )
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    // Compatibility stub
}
