package com.gaurav.inbox

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun RefreshSpinner(progress: Float, refreshing: Boolean, modifier: Modifier = Modifier) {
    val c = LocalColors.current
    val transition = rememberInfiniteTransition(label = "spin")
    val rot by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "rot"
    )
    Box(
        modifier.size(42.dp).shadow(8.dp, CircleShape).clip(CircleShape)
            .background(c.cardBrush).border(1.dp, c.edge, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(20.dp)) {
            val sw = 2.4.dp.toPx()
            val sweep = if (refreshing) 270f else 40f + progress * 230f
            val start = if (refreshing) rot else -90f + progress * 120f
            drawArc(
                color = c.title,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(sw / 2f, sw / 2f),
                size = Size(size.width - sw, size.height - sw),
                style = Stroke(width = sw, cap = StrokeCap.Round)
            )
        }
    }
}
