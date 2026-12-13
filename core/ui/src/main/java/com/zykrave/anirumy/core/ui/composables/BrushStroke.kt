package com.zykrave.anirumy.core.ui.composables

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

/**
 * Draws a hand-painted ink brushstroke with pointed ends, rising slightly to the right,
 * accompanied by a thinner, fainter secondary streak.
 */
@Composable
fun BrushStroke(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val mainPath = Path().apply {
            moveTo(0f, h * 0.80f)
            cubicTo(
                w * 0.22f, h * 0.42f,
                w * 0.56f, h * 0.08f,
                w, h * 0.24f
            )
            cubicTo(
                w * 0.68f, h * 0.78f,
                w * 0.30f, h * 0.94f,
                0f, h * 0.80f
            )
            close()
        }

        val streakPath = Path().apply {
            moveTo(w * 0.14f, h * 0.96f)
            cubicTo(
                w * 0.36f, h * 0.78f,
                w * 0.66f, h * 0.60f,
                w * 0.92f, h * 0.52f
            )
            cubicTo(
                w * 0.68f, h * 0.74f,
                w * 0.38f, h * 0.90f,
                w * 0.14f, h * 0.96f
            )
            close()
        }

        drawPath(path = streakPath, color = color.copy(alpha = 0.45f))
        drawPath(path = mainPath, color = color)
    }
}
