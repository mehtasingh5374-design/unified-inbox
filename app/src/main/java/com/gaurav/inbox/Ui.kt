package com.gaurav.inbox

import android.graphics.BitmapFactory
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val Bg = Color(0xFF0A0A0B)
val CardBg = Color(0xFF16171B)
val Inner = Color(0xFF1C1D22)
val Line = Color(0xFF2A2C33)
val Muted = Color(0xFF9CA3AF)
val Light = Color(0xFFE5E7EB)

class FolderShape(
    private val tabWidth: Dp,
    private val tabHeight: Dp,
    private val notch: Boolean
) : Shape {
    fun build(size: Size, density: Density, topOnly: Boolean): Path {
        val w = size.width
        val h = size.height
        val tw = with(density) { tabWidth.toPx() }
        val th = with(density) { tabHeight.toPx() }
        val r = with(density) { 18.dp.toPx() }
        val s = with(density) { 22.dp.toPx() }
        val nh = if (notch) with(density) { 16.dp.toPx() } else 0f
        val nw = with(density) { 40.dp.toPx() }
        val ns = with(density) { 16.dp.toPx() }
        val bottom = h - nh
        val cx = w / 2f
        val p = Path()
        p.moveTo(0f, r)
        p.quadraticBezierTo(0f, 0f, r, 0f)
        p.lineTo(tw - s, 0f)
        p.cubicTo(tw - s / 2f, 0f, tw - s / 2f, th, tw, th)
        p.lineTo(w - r, th)
        p.quadraticBezierTo(w, th, w, th + r)
        if (topOnly) return p
        p.lineTo(w, bottom - r)
        p.quadraticBezierTo(w, bottom, w - r, bottom)
        if (notch) {
            p.lineTo(cx + nw / 2f + ns, bottom)
            p.cubicTo(
                cx + nw / 2f + ns / 2f, bottom,
                cx + nw / 2f + ns / 2f, h,
                cx + nw / 2f, h
            )
            p.lineTo(cx - nw / 2f, h)
            p.cubicTo(
                cx - nw / 2f - ns / 2f, h,
                cx - nw / 2f - ns / 2f, bottom,
                cx - nw / 2f - ns, bottom
            )
        }
        p.lineTo(r, bottom)
        p.quadraticBezierTo(0f, bottom, 0f, bottom - r)
        p.close()
        return p
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        return Outline.Generic(build(size, density, false))
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun InboxScreen(granted: Boolean, onGrant: () -> Unit) {
    var refreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val state = rememberPullRefreshState(refreshing, {
        scope.launch {
            refreshing = true
            delay(1000)
            refreshing = false
        }
    })
    Box(Modifier.fillMaxSize().background(Bg).pullRefresh(state)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item { Header() }
            if (!granted) item { Banner(onGrant) }
            item {
                Section("WhatsApp", 172.dp,
                    Brush.horizontalGradient(listOf(Color(0xFF25D366), Color(0xFF128C7E))))
            }
            item {
                Section("Instagram", 178.dp,
                    Brush.horizontalGradient(listOf(Color(0xFFFA7E1E), Color(0xFFD62976), Color(0xFF962FBF))))
            }
            item {
                Section("Email", 132.dp,
                    Brush.horizontalGradient(listOf(Color(0xFF6B7280), Color(0xFFB6BDC9))))
            }
        }
        PullRefreshIndicator(
            refreshing,
            state,
            Modifier.align(Alignment.TopCenter),
            backgroundColor = Color(0xFF23242A),
            contentColor = Color.White
        )
    }
}

@Composable
fun Header() {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color.Black)
                .border(1.dp, Line, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("I.", color = Color.White, fontSize = 22.sp,
                fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        }
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(Inner)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Text("⋮", color = Color.White, fontSize = 20.sp)
        }
    }
}

@Composable
fun Banner(onGrant: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF3A2A12)).clickable { onGrant() }.padding(14.dp)
    ) {
        Text(
            "Tap here to turn on notification access",
            color = Color(0xFFFBBF24), fontSize = 14.sp
        )
    }
}

@Composable
fun Chevron(up: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.size(width = 14.dp, height = 8.dp)) {
        val w = size.width
        val h = size.height
        val p = Path()
        if (up) {
            p.moveTo(0f, h); p.lineTo(w / 2f, 0f); p.lineTo(w, h)
        } else {
            p.moveTo(0f, 0f); p.lineTo(w / 2f, h); p.lineTo(w, 0f)
        }
        drawPath(
            p, Muted,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun EmptyPanel() {
    Column(
        Modifier.fillMaxWidth().height(140.dp)
            .clip(RoundedCornerShape(14.dp)).background(Inner)
    ) {
        Spacer(Modifier.weight(1f))
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(1.dp).background(Line))
        Spacer(Modifier.weight(1f))
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(1.dp).background(Line))
        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun Section(name: String, tabWidth: Dp, brush: Brush) {
    val all = MessageStore.items.filter { it.app == name }
    val convos = all.groupBy { it.sender }.entries.toList()
    var open by remember { mutableStateOf(false) }
    val hasMsgs = convos.isNotEmpty()
    val shown = if (open) convos.take(20) else convos.take(2)
    val tabH = 46.dp
    val shape = FolderShape(tabWidth, tabH, true)

    Column(
        Modifier.fillMaxWidth()
            .drawWithContent {
                drawContent()
                drawPath(
                    shape.build(size, this, true),
                    brush,
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            .clip(shape)
            .background(CardBg)
            .border(1.dp, Line, shape)
    ) {
        Row(
            Modifier.height(tabH).padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (name) {
                "Email" -> GmailLogo(28.dp)
                "Instagram" -> BrandLogo("Insta", 28.dp)
                else -> BrandLogo(name, 28.dp)
            }
            Spacer(Modifier.width(9.dp))
            Text(name, color = Light, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            if (!hasMsgs) {
                EmptyPanel()
            } else {
                val minH = if (shown.size == 1) 140.dp else 0.dp
                shown.forEachIndexed { i, entry ->
                    if (i > 0) Spacer(Modifier.height(10.dp))
                    ConversationBox(entry.key, entry.value, open, minH)
                }
            }
        }
        Box(
            Modifier.fillMaxWidth().height(34.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                Modifier.width(80.dp).height(34.dp).clickable { open = !open },
                contentAlignment = Alignment.BottomCenter
            ) {
                Chevron(up = open, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
}

@Composable
fun Avatar(m: Msg) {
    val bmp = remember(m.avatar) {
        if (m.avatar.isEmpty()) null
        else BitmapFactory.decodeFile(m.avatar)?.asImageBitmap()
    }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(26.dp).clip(CircleShape)
        )
    } else {
        Box(
            Modifier.size(26.dp).clip(CircleShape).background(Color(0xFF3B82F6)),
            contentAlignment = Alignment.Center
        ) {
            Text(m.sender.take(1).uppercase(), color = Color.White, fontSize = 12.sp)
        }
    }
}

@Composable
fun ConversationBox(sender: String, msgs: List<Msg>, expanded: Boolean, minHeight: Dp) {
    val chrono = msgs.reversed()
    val shown = if (expanded) chrono.takeLast(30) else chrono.takeLast(1)
    val avatarMsg = msgs.firstOrNull { it.avatar.isNotEmpty() } ?: msgs.first()
    Column(
        Modifier.fillMaxWidth().heightIn(min = minHeight)
            .clip(RoundedCornerShape(14.dp))
            .background(Inner).padding(12.dp)
    ) {
        Row(
            Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF23242A))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(avatarMsg)
            Spacer(Modifier.width(8.dp))
            Text(sender, color = Light, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(8.dp))
        shown.forEachIndexed { i, m ->
            if (i > 0) {
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                Spacer(Modifier.height(8.dp))
            }
            MsgBody(m, expanded)
        }
    }
}

@Composable
fun MsgBody(m: Msg, expanded: Boolean) {
    val bmp = remember(m.image) {
        if (m.image.isEmpty()) null
        else BitmapFactory.decodeFile(m.image)?.asImageBitmap()
    }
    Column {
        Text(
            m.text,
            color = Muted,
            fontSize = 14.sp,
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis
        )
        if (bmp != null) {
            Spacer(Modifier.height(8.dp))
            Image(
                bitmap = bmp,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }
    }
}
