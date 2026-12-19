package com.gaurav.inbox

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val WA = "M17.47 14.38C17.18 14.23 15.71 13.52 15.44 13.41 15.17 13.32 14.97 13.27 14.77 13.56 14.58 13.86 14.01 14.53 13.83 14.73 13.66 14.93 13.49 14.95 13.19 14.8 12.89 14.65 11.93 14.34 10.8 13.33 9.92 12.54 9.32 11.57 9.15 11.27 8.97 10.97 9.13 10.81 9.28 10.66 9.41 10.53 9.57 10.32 9.72 10.14 9.87 9.97 9.92 9.85 10.02 9.65 10.12 9.45 10.07 9.28 9.99 9.13 9.92 8.98 9.33 7.52 9.08 6.92 8.84 6.34 8.59 6.42 8.41 6.41 8.24 6.4 8.04 6.4 7.84 6.4 7.64 6.4 7.32 6.47 7.05 6.77 6.78 7.07 6.01 7.79 6.01 9.25 6.01 10.71 7.07 12.13 7.22 12.33 7.37 12.52 9.32 15.53 12.3 16.81 13.01 17.12 13.56 17.3 13.99 17.44 14.7 17.66 15.35 17.63 15.86 17.55 16.43 17.47 17.62 16.84 17.87 16.14 18.12 15.45 18.12 14.85 18.04 14.73 17.97 14.6 17.77 14.53 17.47 14.38M12.05 21.79H12.05C10.28 21.79 8.54 21.31 7.01 20.41L6.65 20.19 2.91 21.18 3.91 17.53 3.68 17.15C2.69 15.58 2.16 13.75 2.17 11.89 2.17 6.44 6.6 2.01 12.05 2.01 14.69 2.01 17.18 3.04 19.04 4.91 20.9 6.76 21.94 9.28 21.93 11.9 21.93 17.35 17.5 21.79 12.05 21.79M20.46 3.49C18.24 1.25 15.21-0.01 12.05 0 5.5 0 0.16 5.33 0.16 11.89 0.16 13.99 0.7 16.03 1.75 17.84L0.06 24 6.36 22.35C8.11 23.3 10.06 23.79 12.04 23.79H12.05C18.6 23.79 23.94 18.46 23.94 11.9 23.95 8.74 22.7 5.72 20.46 3.49Z"

private const val IG = "M7.03 0.08C5.75 0.14 4.88 0.35 4.12 0.65 3.33 0.95 2.66 1.37 2 2.04 1.33 2.7 0.92 3.37 0.62 4.16 0.32 4.93 0.12 5.8 0.06 7.08 0.01 8.35 0 8.76 0 12.02 0.01 15.28 0.02 15.69 0.08 16.97 0.14 18.25 0.35 19.12 0.65 19.88 0.96 20.67 1.37 21.34 2.04 22 2.7 22.67 3.37 23.08 4.16 23.38 4.93 23.68 5.8 23.88 7.08 23.94 8.35 23.99 8.77 24 12.02 24 15.28 23.99 15.69 23.98 16.97 23.92 18.25 23.86 19.12 23.65 19.88 23.35 20.67 23.05 21.34 22.63 22 21.97 22.67 21.3 23.08 20.63 23.38 19.84 23.68 19.07 23.88 18.2 23.94 16.92 23.99 15.64 24 15.24 24 11.98 23.99 8.72 23.98 8.31 23.92 7.03 23.86 5.75 23.65 4.88 23.35 4.12 23.05 3.33 22.63 2.66 21.97 2 21.3 1.33 20.63 0.92 19.84 0.62 19.07 0.32 18.2 0.12 16.92 0.06 15.65 0.01 15.24-0.01 11.98 0 8.72 0.01 8.31 0.02 7.03 0.08M7.17 21.78C6 21.73 5.37 21.53 4.94 21.37 4.38 21.15 3.98 20.89 3.56 20.47 3.14 20.06 2.88 19.66 2.66 19.1 2.5 18.67 2.3 18.04 2.24 16.87 2.18 15.6 2.17 15.22 2.16 12.02 2.16 8.82 2.17 8.44 2.22 7.17 2.27 6 2.47 5.37 2.63 4.94 2.85 4.38 3.11 3.98 3.53 3.56 3.95 3.14 4.35 2.88 4.91 2.66 5.33 2.5 5.96 2.3 7.13 2.24 8.4 2.18 8.78 2.17 11.98 2.17 15.18 2.16 15.56 2.17 16.83 2.23 18 2.28 18.64 2.47 19.06 2.63 19.62 2.85 20.02 3.11 20.44 3.53 20.86 3.95 21.12 4.35 21.34 4.91 21.51 5.33 21.7 5.96 21.76 7.13 21.82 8.4 21.83 8.78 21.84 11.98 21.84 15.19 21.83 15.57 21.78 16.83 21.72 18 21.53 18.64 21.37 19.06 21.15 19.62 20.89 20.02 20.47 20.44 20.05 20.86 19.65 21.12 19.09 21.34 18.67 21.51 18.04 21.7 16.87 21.76 15.6 21.82 15.22 21.83 12.02 21.84 8.81 21.84 8.44 21.83 7.17 21.78M16.95 5.59C16.95 6.17 17.31 6.69 17.84 6.92 18.38 7.14 19 7.01 19.41 6.6 19.82 6.19 19.95 5.57 19.72 5.03 19.5 4.49 18.97 4.14 18.39 4.14 17.59 4.15 16.95 4.79 16.95 5.59M5.84 12.01C5.85 15.42 8.61 18.17 12.01 18.16 15.41 18.15 18.17 15.39 18.16 11.99 18.16 8.58 15.39 5.83 11.99 5.84 8.59 5.84 5.83 8.61 5.84 12.01M8 12.01C8 9.8 9.78 8 11.99 8 14.2 8 16 9.78 16 11.99 16 14.2 14.22 16 12.01 16 10.95 16 9.93 15.58 9.18 14.83 8.43 14.09 8 13.07 8 12.01"

private const val GM = "M24 5.46V19.37C24 20.27 23.27 21 22.36 21H18.55V11.73L12 16.64 5.46 11.73V21H1.64C1.2 21 0.79 20.83 0.48 20.52 0.17 20.22 0 19.8 0 19.37V5.46C0 3.43 2.31 2.28 3.93 3.49L5.46 4.64 12 9.55 18.55 4.64 20.07 3.49C21.69 2.28 24 3.43 24 5.46Z"

@Composable
private fun Glyph(data: String, color: Color, modifier: Modifier) {
    val path = remember(data) { PathParser().parsePathString(data).toPath() }
    Canvas(modifier) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            drawPath(path, color)
        }
    }
}

@Composable
fun BrandLogo(app: String, size: Dp = 30.dp) {
    val shape = RoundedCornerShape(size * 0.28f)
    when (app) {
        "WhatsApp" -> Box(
            Modifier.size(size).clip(shape).background(
                Brush.verticalGradient(listOf(Color(0xFF5AD967), Color(0xFF1FAF38)))
            ),
            contentAlignment = Alignment.Center
        ) { Glyph(WA, Color.White, Modifier.size(size * 0.66f)) }

        "Insta" -> Box(
            Modifier.size(size).clip(shape).background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFEDA75), Color(0xFFFA7E1E), Color(0xFFD62976),
                        Color(0xFF962FBF), Color(0xFF4F5BD5)
                    ),
                    start = Offset(0f, Float.POSITIVE_INFINITY),
                    end = Offset(Float.POSITIVE_INFINITY, 0f)
                )
            ),
            contentAlignment = Alignment.Center
        ) { Glyph(IG, Color.White, Modifier.size(size * 0.62f)) }

        else -> Box(
            Modifier.size(size).clip(shape).background(Color.White),
            contentAlignment = Alignment.Center
        ) { Glyph(GM, Color(0xFFEA4335), Modifier.size(size * 0.66f)) }
    }
}
