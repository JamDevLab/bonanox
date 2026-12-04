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
import app.dusk.sleeptimer.core.DialMath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val RingStroke = 20.dp

/**
 * Circular dial to pick a duration. One full turn = 60 minutes; keep turning for more hours.
 *
 * Compose note: the Canvas only draws; touch handling sits in `pointerInput`. Because that block is
 * started once, it reads the latest value through `rememberUpdatedState` instead of a stale copy.
 * Dragging is relative (see [DialMath]): the finger can start anywhere on the dial and each movement
 * adds its angle difference, which is what makes several turns possible.
 */
@Composable
fun DurationDial(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val current by rememberUpdatedState(minutes)
    val onChange by rememberUpdatedState(onMinutesChange)
    val colors = MaterialTheme.colorScheme
    val design = LocalDesign.current

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val c = Offset(size.width / 2f, size.height / 2f)
                    // Angles very close to the center jump around wildly, so ignore those samples.
                    val deadZone = size.width * 0.12f
                    var lastAngle = DialMath.angleOf(down.position.x - c.x, down.position.y - c.y)
                    var exact = current.toFloat()
                    drag(down.id) { change ->
                        val d = change.position - c
                        if (d.getDistance() > deadZone) {
                            val angle = DialMath.angleOf(d.x, d.y)
                            exact = DialMath.applyDelta(exact, DialMath.wrapDelta(lastAngle, angle))
                            lastAngle = angle
                            val m = exact.roundToInt()
                            if (m != current) {
                                // A little tick every 5 minutes, like a physical dial.
                                if (m / 5 != current / 5) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChange(m)
                            }
                        }
                        change.consume()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = RingStroke.toPx()
            val radius = size.minDimension / 2 - stroke
            drawTicks(radius - stroke * 1.1f, DialMath.MINUTES_PER_TURN, colors.outline)
            val (laps, part) = DialMath.laps(minutes)
            // Completed hours: the whole ring glows softly, once more per extra hour.
            drawRing(radius, stroke, colors.surfaceContainerHighest)
            repeat(laps.coerceAtMost(3)) { drawRing(radius, stroke, colors.primary.copy(alpha = 0.22f)) }
            val sweep = part.toFloat() / DialMath.MINUTES_PER_TURN * 360f
            drawProgressArc(radius, stroke, sweep, if (design.gradient) colors.tertiary else colors.primary, colors.primary)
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
    val design = LocalDesign.current
    val glow = if (design.glow) {
        rememberInfiniteTransition(label = "glow").animateFloat(
            initialValue = 0.10f, targetValue = 0.32f,
            animationSpec = infiniteRepeatable(tween(2800), RepeatMode.Reverse), label = "glowAlpha",
        ).value
    } else 0f
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = RingStroke.toPx()
            val radius = size.minDimension / 2 - stroke
            drawRing(radius, stroke, colors.surfaceContainerHighest)
            val sweep = progress.coerceIn(0f, 1f) * 360f
            if (sweep > 0f && glow > 0f) {
                rotate(-90f) {
                    drawArc(
                        color = colors.primary.copy(alpha = glow),
                        startAngle = 0f, sweepAngle = sweep, useCenter = false,
                        topLeft = center - Offset(radius, radius), size = Size(radius * 2, radius * 2),
                        style = Stroke(stroke * 2.2f, cap = StrokeCap.Round),
                    )
                }
            }
            drawProgressArc(radius, stroke, sweep, if (design.gradient) colors.tertiary else colors.primary, colors.primary)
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
