package de.jamdevlab.bonanox.ui

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import de.jamdevlab.bonanox.R
import de.jamdevlab.bonanox.core.ClockMath
import de.jamdevlab.bonanox.core.DialMath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable

/** "23:05" for a minute of the day. */
fun formatMinuteOfDay(minuteOfDay: Int): String = "%02d:%02d".format(minuteOfDay / 60, minuteOfDay % 60)

/**
 * 12-hour clock face to pick an end time. The knob points at the end time; the arc runs from
 * "now" (small dot) to the end, so the length of the timer is visible at a glance.
 *
 * Unlike the duration dial, dragging is absolute: the knob follows the finger. Touches in the inner
 * area are left to [content] (a tap there opens the exact time picker).
 */
@Composable
fun ClockDial(
    minuteOfDay: Int,
    nowMinuteOfDay: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val current by rememberUpdatedState(minuteOfDay)
    val now by rememberUpdatedState(nowMinuteOfDay)
    val change by rememberUpdatedState(onChange)
    val colors = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()
    val numberStyle = MaterialTheme.typography.labelMedium.copy(color = colors.onSurfaceVariant)
    val label = stringResource(R.string.dial_clock_label)
    // Animate the distance from now instead of the time itself, so 23:30 -> 00:30 turns forward
    // across midnight. Dragging snaps, presets glide (see DurationDial).
    val distance = ClockMath.faceDistance(nowMinuteOfDay, minuteOfDay).toFloat()
    var dragging by remember { mutableStateOf(false) }
    val shown = remember { Animatable(distance) }
    LaunchedEffect(distance) {
        if (dragging) shown.snapTo(distance) else shown.animateTo(distance, DialSpring)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            // TalkBack: reads the end time; swipe up/down moves it in 5-minute steps.
            .semantics {
                contentDescription = label
                stateDescription = formatMinuteOfDay(current)
                progressBarRangeInfo = ProgressBarRangeInfo(current.toFloat(), 0f..(ClockMath.MINUTES_PER_DAY - 1).toFloat())
                setProgress { requested ->
                    if (requested != current.toFloat()) change(ClockMath.step(current, up = requested > current))
                    true
                }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val c = Offset(size.width / 2f, size.height / 2f)
                    // The inner area belongs to the center content.
                    if ((down.position - c).getDistance() < size.width * 0.3f) return@awaitEachGesture
                    fun pointAt(p: Offset) {
                        val m = ClockMath.timeAt(DialMath.angleOf(p.x - c.x, p.y - c.y), now)
                        if (m != current) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            change(m)
                        }
                    }
                    dragging = true
                    pointAt(down.position)
                    down.consume()
                    drag(down.id) { ev ->
                        pointAt(ev.position)
                        ev.consume()
                    }
                    dragging = false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = RingStroke.toPx()
            val radius = size.minDimension / 2 - stroke
            val tickRadius = radius - stroke * 1.1f

            // Ticks every 15 minutes, longer ones at the hours.
            for (i in 0 until 48) {
                val hour = i % 4 == 0
                val a = 2 * PI * i / 48 - PI / 2
                val dir = Offset(cos(a).toFloat(), sin(a).toFloat())
                val len = if (hour) 8.dp.toPx() else 4.dp.toPx()
                drawLine(
                    color = colors.outline.copy(alpha = if (hour) 0.8f else 0.35f),
                    start = center + dir * tickRadius,
                    end = center + dir * (tickRadius - len),
                    strokeWidth = if (hour) 2.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            // 12, 3, 6 and 9 as orientation.
            for (h in listOf(12, 3, 6, 9)) {
                val a = 2 * PI * (h % 12) / 12 - PI / 2
                val layout = textMeasurer.measure(h.toString(), numberStyle)
                val pos = center + Offset(cos(a).toFloat(), sin(a).toFloat()) * (tickRadius - 22.dp.toPx())
                drawText(layout, topLeft = pos - Offset(layout.size.width / 2f, layout.size.height / 2f))
            }

            drawRing(radius, stroke, colors.surfaceContainerHighest)
            val startAngle = ClockMath.angleOf(nowMinuteOfDay)
            // 720 minutes on the face = 360°, so half a degree per minute.
            val sweep = shown.value / 2f
            drawProgressArc(radius, stroke, sweep, colors.primary, colors.primary, startAngle)

            // "Now" marker at the start of the arc.
            fun onRing(deg: Float): Offset {
                val r = Math.toRadians(deg - 90.0)
                return center + Offset((radius * cos(r)).toFloat(), (radius * sin(r)).toFloat())
            }
            drawCircle(colors.onPrimary, radius = stroke * 0.22f, center = onRing(startAngle))

            // Knob at the end time.
            val knob = onRing(startAngle + sweep)
            drawCircle(colors.primary.copy(alpha = 0.25f), radius = stroke * 1.15f, center = knob)
            drawCircle(colors.onPrimaryContainer, radius = stroke * 0.7f, center = knob)
        }
        content()
    }
}

/** Dialog with the Material time picker; reports the picked time as minute of the day. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockTimePickerDialog(title: String, initialMinuteOfDay: Int, onConfirm: (Int) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val state = rememberTimePickerState(initialMinuteOfDay / 60, initialMinuteOfDay % 60, DateFormat.is24HourFormat(context))
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                )
                TimePicker(state = state)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                    TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) { Text(stringResource(R.string.ok)) }
                }
            }
        }
    }
}
