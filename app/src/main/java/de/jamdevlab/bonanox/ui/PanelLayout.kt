package de.jamdevlab.bonanox.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Portrait: top, dial, bottom stacked. Wide: dial on the left, top and bottom on the right. */
@Composable
internal fun PanelLayout(
    wide: Boolean,
    modifier: Modifier,
    top: @Composable () -> Unit,
    dial: @Composable () -> Unit,
    bottom: @Composable ColumnScope.() -> Unit,
) {
    if (wide) {
        Row(modifier.widthIn(max = 960.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { dial() }
            Spacer(Modifier.width(24.dp))
            Column(Modifier.weight(1f)) {
                top()
                Spacer(Modifier.height(12.dp))
                bottom()
            }
        }
    } else {
        Column(modifier.widthIn(max = 480.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            top()
            Spacer(Modifier.height(24.dp))
            // The dial sits centered in the free space between top row and card.
            Spacer(Modifier.weight(1f))
            dial()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(16.dp)) // minimum gap when the screen is too short
            bottom()
        }
    }
}
