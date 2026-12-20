package com.gaurav.inbox

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun sparkle(cx: Float, cy: Float, r: Float, u: Float): Path {
    val p = Path()
    p.moveTo(cx * u, (cy - r) * u)
    p.quadraticBezierTo(cx * u, cy * u, (cx + r) * u, cy * u)
    p.quadraticBezierTo(cx * u, cy * u, cx * u, (cy + r) * u)
    p.quadraticBezierTo(cx * u, cy * u, (cx - r) * u, cy * u)
    p.quadraticBezierTo(cx * u, cy * u, cx * u, (cy - r) * u)
    p.close()
    return p
}

@Composable
fun EmptyIllustration(dark: Boolean) {
    Box(Modifier.size(width = 260.dp, height = 230.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val u = 1.dp.toPx()
            val ol = Color(0xFF6E82A6)
            val sw = Stroke(width = 2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)

            val glow = if (dark) Color(0x334A6A99) else Color(0x33A9C1E6)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(glow, Color.Transparent),
                    center = Offset(130f * u, 120f * u),
                    radius = 130f * u
                ),
                radius = 130f * u,
                center = Offset(130f * u, 120f * u)
            )

            val cloudBrush = Brush.verticalGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFD5DEEC)),
                startY = 110f * u,
                endY = 206f * u
            )
            val circles = listOf(
                Triple(62f, 150f, 32f),
                Triple(130f, 150f, 36f),
                Triple(198f, 146f, 36f),
                Triple(226f, 164f, 24f)
            )
            for ((x, y, r) in circles) {
                drawCircle(ol, radius = (r + 2f) * u, center = Offset(x * u, y * u))
            }
            drawRoundRect(
                ol, Offset(14f * u, 146f * u), Size(232f * u, 62f * u),
                CornerRadius(30f * u)
            )
            for ((x, y, r) in circles) {
                drawCircle(cloudBrush, radius = r * u, center = Offset(x * u, y * u))
            }
            drawRoundRect(
                cloudBrush, Offset(16f * u, 148f * u), Size(228f * u, 58f * u),
                CornerRadius(28f * u)
            )

            val back = Path()
            back.moveTo(56f * u, 76f * u)
            back.quadraticBezierTo(56f * u, 66f * u, 66f * u, 66f * u)
            back.lineTo(102f * u, 66f * u)
            back.lineTo(112f * u, 76f * u)
            back.lineTo(194f * u, 76f * u)
            back.quadraticBezierTo(204f * u, 76f * u, 204f * u, 86f * u)
            back.lineTo(204f * u, 184f * u)
            back.lineTo(56f * u, 184f * u)
            back.close()
            drawPath(
                back,
                Brush.verticalGradient(
                    listOf(Color(0xFFCBD5E6), Color(0xFFB3C0D8)),
                    startY = 66f * u, endY = 184f * u
                )
            )
            drawPath(back, ol, style = sw)

            rotate(degrees = -4f, pivot = Offset(130f * u, 115f * u)) {
                val envBrush = Brush.verticalGradient(
                    listOf(Color(0xFFFFFFFF), Color(0xFFE4EAF5)),
                    startY = 76f * u, endY = 148f * u
                )
                drawRoundRect(
                    envBrush, Offset(80f * u, 76f * u), Size(100f * u, 72f * u),
                    CornerRadius(6f * u)
                )
                drawRoundRect(
                    ol, Offset(80f * u, 76f * u), Size(100f * u, 72f * u),
                    CornerRadius(6f * u), style = sw
                )
                drawArc(
                    ol, 0f, 180f, false,
                    Offset(106f * u, 92f * u), Size(12f * u, 8f * u), style = sw
                )
                drawArc(
                    ol, 0f, 180f, false,
                    Offset(142f * u, 92f * u), Size(12f * u, 8f * u), style = sw
                )
                drawArc(
                    ol, 0f, 180f, false,
                    Offset(122f * u, 99f * u), Size(16f * u, 10f * u), style = sw
                )
            }

            val front = Path()
            front.moveTo(54f * u, 132f * u)
            front.lineTo(206f * u, 132f * u)
            front.lineTo(200f * u, 186f * u)
            front.quadraticBezierTo(199f * u, 192f * u, 192f * u, 192f * u)
            front.lineTo(68f * u, 192f * u)
            front.quadraticBezierTo(61f * u, 192f * u, 60f * u, 186f * u)
            front.close()
            drawPath(
                front,
                Brush.verticalGradient(
                    listOf(Color(0xFFE9EEF7), Color(0xFFC3CFE2)),
                    startY = 132f * u, endY = 192f * u
                )
            )
            drawPath(front, ol, style = sw)

            drawRoundRect(
                cloudBrush, Offset(28f * u, 174f * u), Size(204f * u, 32f * u),
                CornerRadius(22f * u)
            )
            val rim = Path()
            rim.moveTo(52f * u, 174f * u)
            rim.quadraticBezierTo(130f * u, 162f * u, 208f * u, 174f * u)
            drawPath(rim, ol, style = sw)

            val sp = Color(0xFFA9C1E6)
            drawPath(sparkle(40f, 92f, 8f, u), sp)
            drawPath(sparkle(222f, 80f, 14f, u), sp)
            drawPath(sparkle(62f, 60f, 4f, u), sp)
            drawCircle(sp, radius = 3f * u, center = Offset(238f * u, 124f * u))
        }
        val zc = Color(0xFF8DA2C6)
        Text("z", color = zc, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.offset(x = 112.dp, y = 38.dp))
        Text("Z", color = zc, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.offset(x = 127.dp, y = 20.dp))
        Text("Z", color = zc, fontSize = 22.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.offset(x = 149.dp, y = 2.dp))
    }
}

@Composable
fun EmptyState(dark: Boolean, lang: String) {
    val c = LocalColors.current
    val hi = lang == "hi"
    Column(
        Modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EmptyIllustration(dark)
        Spacer(Modifier.height(20.dp))
        Text(
            if (hi) "सब कुछ देख लिया!" else "All caught up!",
            color = c.title, fontSize = 28.sp, fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        Text(
            if (hi) "आपका इनबॉक्स खाली है। नई सूचनाओं के लिए बाद में देखें।"
            else "Your inbox is empty. Check back later for new notifications.",
            color = c.muted, fontSize = 16.sp, lineHeight = 23.sp,
            textAlign = TextAlign.Center
        )
    }
}
