package com.drl.music.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Star(
    val xRatio: Float,
    val yRatio: Float,
    val radius: Float,
    val phase: Float,
    val speed: Float,
    val tint: Color,
    val isCrossStar: Boolean
)

@Composable
fun NeonSpaceBackground(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val stars = remember {
        val rnd = Random(77713)
        val tints = listOf(
            Color.White,
            Color(0xFF9BF6FF),
            Color(0xFFE0AAFF),
            Color(0xFF72EFDD),
            Color(0xFFBDB2FF)
        )
        List(170) { idx ->
            Star(
                xRatio = rnd.nextFloat(),
                yRatio = rnd.nextFloat(),
                radius = rnd.nextFloat() * 2.4f + 0.6f,
                phase = rnd.nextFloat() * (2f * PI.toFloat()),
                speed = rnd.nextFloat() * 1.8f + 0.4f,
                tint = tints[rnd.nextInt(tints.size)],
                isCrossStar = idx % 14 == 0
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "deep_space")

    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "twinkle"
    )

    val meteorProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "meteor"
    )

    val saturnDrift by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "saturn_drift"
    )

    val musicPulse by animateFloatAsState(
        targetValue = if (isPlaying) 1.14f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "saturn_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF020206),
                    Color(0xFF070917),
                    Color(0xFF0B0719),
                    Color(0xFF030308)
                )
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x38BC13FE),
                    Color(0x142962FF),
                    Color.Transparent
                ),
                center = Offset(w * 0.12f, h * 0.22f),
                radius = w * 0.9f
            ),
            radius = w * 0.9f,
            center = Offset(w * 0.12f, h * 0.22f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x2E00F3FF),
                    Color(0x0D00FF9D),
                    Color.Transparent
                ),
                center = Offset(w * 0.88f, h * 0.68f),
                radius = w * 0.95f
            ),
            radius = w * 0.95f,
            center = Offset(w * 0.88f, h * 0.68f)
        )
        stars.forEach { star ->
            val alpha = (0.3f + 0.7f * ((sin(time * star.speed + star.phase) + 1f) / 2f))
                .coerceIn(0.15f, 1f)
            val pos = Offset(star.xRatio * w, star.yRatio * h)

            if (star.radius > 1.7f) {
                drawCircle(
                    color = star.tint.copy(alpha = alpha * 0.22f),
                    radius = star.radius * 3.6f,
                    center = pos
                )
            }

            if (star.isCrossStar) {
                val rayLen = star.radius * 5.5f * alpha
                drawLine(
                    color = star.tint.copy(alpha = alpha * 0.75f),
                    start = Offset(pos.x - rayLen, pos.y),
                    end = Offset(pos.x + rayLen, pos.y),
                    strokeWidth = 1.2f
                )
                drawLine(
                    color = star.tint.copy(alpha = alpha * 0.75f),
                    start = Offset(pos.x, pos.y - rayLen),
                    end = Offset(pos.x, pos.y + rayLen),
                    strokeWidth = 1.2f
                )
            }

            drawCircle(
                color = star.tint.copy(alpha = alpha),
                radius = star.radius,
                center = pos
            )
        }

        if (meteorProgress < 0.28f) {
            val t = meteorProgress / 0.28f
            val startX = w * (0.95f - t * 1.15f)
            val startY = h * (0.06f + t * 0.42f)
            val tailX = startX + w * 0.16f
            val tailY = startY - h * 0.06f
            val meteorAlpha = sin(t * PI.toFloat()).coerceIn(0f, 1f)

            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF00F3FF).copy(alpha = meteorAlpha),
                        Color(0xFFBC13FE).copy(alpha = meteorAlpha * 0.4f),
                        Color.Transparent
                    ),
                    start = Offset(startX, startY),
                    end = Offset(tailX, tailY)
                ),
                start = Offset(startX, startY),
                end = Offset(tailX, tailY),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color.White.copy(alpha = meteorAlpha),
                radius = 2.8f,
                center = Offset(startX, startY)
            )
        }

        drawDetailedSaturn(
            center = Offset(w * 0.75f, h * 0.17f + saturnDrift),
            planetRadius = w * 0.145f,
            pulse = musicPulse,
            orbitAngle = time
        )
    }
}

private fun DrawScope.drawDetailedSaturn(
    center: Offset,
    planetRadius: Float,
    pulse: Float,
    orbitAngle: Float
) {
    val ringWidth = planetRadius * 4.5f * pulse
    val ringHeight = planetRadius * 1.18f * pulse
    val tiltAngle = -23f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x4D00F3FF),
                Color(0x26BC13FE),
                Color.Transparent
            ),
            center = center,
            radius = planetRadius * 2.8f * pulse
        ),
        radius = planetRadius * 2.8f * pulse,
        center = center
    )

    rotate(degrees = tiltAngle, pivot = center) {
        val ringRectTopLeft = Offset(center.x - ringWidth / 2f, center.y - ringHeight / 2f)
        val ringSize = Size(ringWidth, ringHeight)

        drawArc(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0x55BC13FE), Color(0x8800F3FF), Color(0x55BC13FE))
            ),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = ringRectTopLeft,
            size = ringSize,
            style = Stroke(width = planetRadius * 0.24f)
        )

        val midW = ringWidth * 0.78f
        val midH = ringHeight * 0.78f
        drawArc(
            color = Color(0x77E0AAFF),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(center.x - midW / 2f, center.y - midH / 2f),
            size = Size(midW, midH),
            style = Stroke(width = planetRadius * 0.11f)
        )
    }

    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF00F3FF),
                Color(0xFF5A189A),
                Color(0xFF240046),
                Color(0xFF0B001A)
            ),
            start = Offset(center.x - planetRadius * 0.9f, center.y - planetRadius * 0.9f),
            end = Offset(center.x + planetRadius, center.y + planetRadius)
        ),
        radius = planetRadius,
        center = center
    )

    rotate(degrees = tiltAngle, pivot = center) {
        drawArc(
            color = Color(0x3300F3FF),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(center.x - planetRadius * 0.88f, center.y - planetRadius * 0.35f),
            size = Size(planetRadius * 1.76f, planetRadius * 0.55f),
            style = Stroke(width = planetRadius * 0.08f)
        )
    }

    drawCircle(
        color = Color(0x9900F3FF),
        radius = planetRadius,
        center = center,
        style = Stroke(width = 1.6f)
    )

    rotate(degrees = tiltAngle, pivot = center) {
        val ringRectTopLeft = Offset(center.x - ringWidth / 2f, center.y - ringHeight / 2f)
        val ringSize = Size(ringWidth, ringHeight)

        drawArc(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0x99BC13FE), Color(0xF200F3FF), Color(0x99BC13FE))
            ),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = ringRectTopLeft,
            size = ringSize,
            style = Stroke(width = planetRadius * 0.24f)
        )

        val midW = ringWidth * 0.78f
        val midH = ringHeight * 0.78f
        drawArc(
            color = Color(0xD9FFFFFF),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(center.x - midW / 2f, center.y - midH / 2f),
            size = Size(midW, midH),
            style = Stroke(width = planetRadius * 0.11f)
        )

        val moonX = center.x + cos(orbitAngle) * (ringWidth * 0.56f)
        val moonY = center.y + sin(orbitAngle) * (ringHeight * 0.65f)
        drawCircle(
            color = Color(0x6600F3FF),
            radius = planetRadius * 0.14f,
            center = Offset(moonX, moonY)
        )
        drawCircle(
            color = Color.White,
            radius = planetRadius * 0.065f,
            center = Offset(moonX, moonY)
        )
    }
}
