package com.gaurav.inbox

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EmptyState(dark: Boolean, lang: String) {
    val c = LocalColors.current
    val hi = lang == "hi"
    Column(
        Modifier.padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(width = 340.dp, height = 300.dp),
            contentAlignment = Alignment.Center
        ) {
            if (dark) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0x2E4A6A99), Color.Transparent),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.minDimension / 2f
                        )
                    )
                }
            }
            Image(
                painter = painterResource(R.drawable.empty_illustration),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.width(264.dp).aspectRatio(1.1268f)
            )
        }
        Spacer(Modifier.height(4.dp))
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
