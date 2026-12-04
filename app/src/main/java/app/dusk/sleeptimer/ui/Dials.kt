package app.dusk.sleeptimer.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val RingStroke = 20.dp

/**
 * Circular dial to pick a duration by dragging around the ring (one full turn = [maxMinutes]).
 *
 * Compose note: the Canvas only draws; touch handling sits in `pointerInput`. Because that block is
 * started once, it reads the latest value through `rememberUpdatedState` instead of a stale copy.
 */
@Composable
fun DurationDial(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maxMinutes: Int = 120,
    content: @Composable BoxScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val current by rememberUpdatedState(minutes)
    val onChange by rememberUpdatedState(onMinutesChange)
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .pointerInput(maxMinutes) {
                fun update(pos: Offset) {
                    val dx = pos.x - size.width / 2f
                    val dy = pos.y - size.height / 2f
                    // 0° at 12 o'clock, growing clockwise.
                    val deg = (Math.toDegrees(atan2(dx, -dy).toDouble()) + 360) % 360
                    var m = (deg / 360 * maxMinutes).roundToInt()
                    // Don't jump from the end of the ring to the start (or back) when crossing 12 o'clock.
                    if (current > maxMinutes * 3 / 4 && m < maxMinutes / 4) m = maxMinutes
                    if (current < maxMinutes / 4 && m > maxMinutes * 3 / 4) m = 1
                    m = m.coerceIn(1, maxMinutes)
                    if (m != current) {
                        if (m % 5 == 0) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onChange(m)
                    }
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    update(down.position)
                    drag(down.id) { change ->
                        update(change.position)
                        change.consume()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = RingStroke.toPx()
            val radius = size.minDimension / 2 - stroke
            drawTicks(radius - stroke * 1.1f, maxMinutes, colors.outline)
            drawRing(radius, stroke, colors.surfaceContainerHighest)
            val sweep = (minutes.toFloat() / maxMinutes).coerceAtMost(1f) * 360f
            drawProgressArc(radius, stroke, sweep, colors.tertiary, colors.primary)
            // Knob
            val angle = Math.toRadians(sweep - 90.0)
            val knob = center + Offset((radius * cos(angle)).toFloat(), (radius * sin(angle)).toFloat())
            drawCircle(colors.primary.copy(alpha = 0.25f), radius = stroke * 1.15f, center = knob)
            drawCircle(colors.onPrimaryContainer, radius = stroke * 0.7f, center = knob)
        }
        content()
    }
}

/** Ring showing how much of the running timer is left, with a slow "breathing" glow. */
@Composable
fun ProgressRing(progress: Float, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val glow by rememberInfiniteTransition(label = "glow").animateFloat(
        initialValue = 0.10f, targetValue = 0.32f,
        animationSpec = infiniteRepeatable(tween(2800), RepeatMode.Reverse), label = "glowAlpha",
    )
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = RingStroke.toPx()
            val radius = size.minDimension / 2 - stroke
            drawRing(radius, stroke, colors.surfaceContainerHighest)
            val sweep = progress.coerceIn(0f, 1f) * 360f
            if (sweep > 0f) {
                rotate(-90f) {
                    drawArc(
                        color = colors.primary.copy(alpha = glow),
                        startAngle = 0f, sweepAngle = sweep, useCenter = false,
                        topLeft = center - Offset(radius, radius), size = Size(radius * 2, radius * 2),
                        style = Stroke(stroke * 2.2f, cap = StrokeCap.Round),
                    )
                }
            }
            drawProgressArc(radius, stroke, sweep, colors.tertiary, colors.primary)
        }
        content()
    }
}

private fun DrawScope.drawRing(radius: Float, stroke: Float, color: Color) {
    drawCircle(color, radius = radius, style = Stroke(stroke))
}

private fun DrawScope.drawProgressArc(radius: Float, stroke: Float, sweep: Float, start: Color, end: Color) {
    if (sweep <= 0f) return
    // The sweep gradient starts at 3 o'clock, so draw rotated by -90° to start at 12 o'clock.
    rotate(-90f) {
        drawArc(
            brush = Brush.sweepGradient(0f to start, (sweep / 360f).coerceAtLeast(0.01f) to end, center = center),
            startAngle = 0f, sweepAngle = sweep, useCenter = false,
            topLeft = center - Offset(radius, radius), size = Size(radius * 2, radius * 2),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}

/** Small tick marks every 5 minutes, longer ones every 15 minutes. */
private fun DrawScope.drawTicks(radius: Float, maxMinutes: Int, color: Color) {
    val steps = maxMinutes / 5
    for (i in 0 until steps) {
        val major = (i * 5) % 15 == 0
        val a = 2 * PI * i / steps - PI / 2
        val len = if (major) 10.dp.toPx() else 5.dp.toPx()
        val dir = Offset(cos(a).toFloat(), sin(a).toFloat())
        drawLine(
            color = color.copy(alpha = if (major) 0.8f else 0.4f),
            start = center + dir * radius,
            end = center + dir * (radius - len),
            strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
