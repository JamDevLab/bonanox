package de.jamdevlab.bonanox.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The two Material icons that material-icons-core lacks. Path data copied from Material Symbols
 * (Apache-2.0), so we don't need the large material-icons-extended dependency.
 */
object BonaNoxIcons {
    val Pause = icon("M6,19h4L10,5L6,5v14zM14,5v14h4L18,5h-4z")
    val VolumeDown = icon("M18.5,12c0,-1.77 -1.02,-3.29 -2.5,-4.03v8.05c1.48,-0.73 2.5,-2.25 2.5,-4.02zM5,9v6h4l5,5V4L9,9H5z")

    private fun icon(path: String) =
        ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(addPathNodes(path), fill = SolidColor(Color.Black))
            .build()
}
