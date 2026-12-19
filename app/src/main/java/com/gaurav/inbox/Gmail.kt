package com.gaurav.inbox

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp

private const val G_RED = "M5.46 4.64L12 9.55L18.55 4.64V11.73L12 16.64L5.46 11.73Z"
private const val G_BLUE = "M5.46 11.73L0 7.64V19.37C0 19.8 0.17 20.22 0.48 20.52C0.79 20.83 1.2 21 1.64 21H5.46Z"
private const val G_GREEN = "M18.55 11.73L24 7.64V19.37C24 20.27 23.27 21 22.36 21H18.55Z"
private const val G_DARKRED = "M0 5.46C0 3.43 2.31 2.28 3.93 3.49L5.46 4.64V11.73L0 7.64Z"
private const val G_YELLOW = "M24 5.46C24 3.43 21.69 2.28 20.07 3.49L18.55 4.64V11.73L24 7.64Z"

@Composable
fun GmailLogo(boxSize: Dp) {
    val parts = remember {
        listOf(
            PathParser().parsePathString(G_RED).toPath() to Color(0xFFEA4335),
            PathParser().parsePathString(G_BLUE).toPath() to Color(0xFF4285F4),
            PathParser().parsePathString(G_GREEN).toPath() to Color(0xFF34A853),
            PathParser().parsePathString(G_DARKRED).toPath() to Color(0xFFC5221F),
            PathParser().parsePathString(G_YELLOW).toPath() to Color(0xFFFBBC04)
        )
    }
    Canvas(Modifier.size(boxSize)) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            for ((p, c) in parts) {
                drawPath(p, c)
            }
        }
    }
}
