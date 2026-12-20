package com.gaurav.inbox

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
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
val Inner = Color(0xFF1C1D22)
val Line = Color(0xFF2A2C33)
val Muted = Color(0xFFA0A7B3)
val Light = Color(0xFFDDE2EA)
val MsgColor = Color(0xFFEDEFF4)
val EdgeColor = Color(0xFF2C333C)
val DividerColor = Color(0xFF2B2E35)
val BarColor = Color(0xFF474B54)
val ChipFill = Color(0xFF1B1D22)
val ChipEdge = Color(0xFF353941)
val InnerEdge = Color(0xFF2D3038)
val CardBrush = Brush.verticalGradient(listOf(Color(0xFF1A1C21), Color(0xFF15171B)))
val InnerBrush = Brush.verticalGradient(listOf(Color(0xFF212329), Color(0xFF1D1F24)))
val InnerShape = RoundedCornerShape(16.dp)

class FolderShape(
    private val tabWidth: Dp,
    private val tabHeight: Dp
) : Shape {
    fun build(size: Size, density: Density, topOnly: Boolean): Path {
        val w = size.width
        val h = size.height
        val tw = with(density) { tabWidth.toPx() }
        val th = with(density) { tabHeight.toPx() }
        val r = with(density) { 16.dp.toPx() }
        val rt = with(density) { 14.dp.toPx() }
        val s = with(density) { 26.dp.toPx() }
        val nh = with(density) { 13.dp.toPx() }
        val tHalf = with(density) { 25.dp.toPx() }
        val bHalf = with(density) { 12.dp.toPx() }
        val k = with(density) { 6.dp.toPx() }
        val bottom = h - nh
        val cx = w / 2f
        val p = Path()
        p.moveTo(0f, rt)
        p.quadraticBezierTo(0f, 0f, rt, 0f)
        p.lineTo(tw - s, 0f)
        p.cubicTo(tw - s / 2f, 0f, tw - s / 2f, th, tw, th)
        p.lineTo(w - r, th)
        p.quadraticBezierTo(w, th, w, th + r)
        if (topOnly) return p
        p.lineTo(w, bottom - r)
        p.quadraticBezierTo(w, bottom, w - r, bottom)
        p.lineTo(cx + tHalf, bottom)
        p.cubicTo(cx + tHalf - k, bottom, cx + bHalf + k, h, cx + bHalf, h)
        p.lineTo(cx - bHalf, h)
        p.cubicTo(cx - bHalf - k, h, cx - tHalf + k, bottom, cx - tHalf, bottom)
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

fun Modifier.panel(): Modifier =
    this.fillMaxWidth()
        .clip(InnerShape)
        .background(InnerBrush)
        .border(1.dp, InnerEdge, InnerShape)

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Header() }
            if (!granted) item { Banner(onGrant) }
            item {
                Section("WhatsApp", 154.dp,
                    Brush.horizontalGradient(
                        listOf(Color(0xFF2FE673), Color(0xFF1BA879), Color(0xAA178C7C))
                    ))
            }
            item {
                Section("Instagram", 156.dp,
                    Brush.horizontalGradient(
                        listOf(Color(0xFFFF8A3D), Color(0xFFE9457A), Color(0xFFA24CD6))
                    ))
            }
            item {
                Section("Email", 120.dp,
                    Brush.horizontalGradient(
                        listOf(Color(0xFF8B97A6), Color(0xFFB5BFCC), Color(0x996E7787))
                    ))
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
    Canvas(modifier.size(width = 11.dp, height = 6.dp)) {
        val w = size.width
        val h = size.height
        val p = Path()
        if (up) {
            p.moveTo(0f, h); p.lineTo(w / 2f, 0f); p.lineTo(w, h)
        } else {
            p.moveTo(0f, 0f); p.lineTo(w / 2f, h); p.lineTo(w, 0f)
        }
        drawPath(
            p, Color(0xFFA9B0BC),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun ArrowBar(open: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(25.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            Modifier.width(96.dp).height(25.dp).clickable { onClick() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Chevron(up = open, modifier = Modifier.padding(bottom = 3.5.dp))
        }
    }
}

@Composable
fun Chip(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(16.dp)).background(ChipFill)
            .border(1.dp, ChipEdge, RoundedCornerShape(16.dp))
            .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun SkeletonChip() {
    Chip {
        Box(Modifier.size(22.dp).clip(CircleShape).background(BarColor))
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.width(56.dp).height(6.dp)
                .clip(RoundedCornerShape(3.dp)).background(BarColor)
        )
    }
}

@Composable
fun Bar(frac: Float) {
    Box(
        Modifier.fillMaxWidth(frac).height(5.dp)
            .clip(RoundedCornerShape(3.dp)).background(BarColor)
    )
}

@Composable
fun Divider1() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(DividerColor))
}

@Composable
fun SkeletonA() {
    Column(Modifier.panel().heightIn(min = 176.dp).padding(14.dp)) {
        SkeletonChip()
        Spacer(Modifier.height(14.dp))
        Bar(0.85f)
        Spacer(Modifier.height(12.dp))
        Bar(0.49f)
        Spacer(Modifier.height(14.dp))
        Divider1()
        Spacer(Modifier.height(14.dp))
        Bar(0.92f)
        Spacer(Modifier.height(12.dp))
        Bar(0.27f)
        Spacer(Modifier.height(14.dp))
        Divider1()
        Spacer(Modifier.height(14.dp))
        Bar(0.73f)
    }
}

@Composable
fun SkeletonB() {
    Column(Modifier.panel().heightIn(min = 168.dp).padding(14.dp)) {
        SkeletonChip()
        Spacer(Modifier.height(16.dp))
        Bar(0.92f)
        Spacer(Modifier.height(12.dp))
        Bar(0.67f)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth()) {
            Bar(0.24f)
            Spacer(Modifier.width(10.dp))
            Bar(0.31f)
        }
        Spacer(Modifier.height(16.dp))
        Divider1()
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth()) {
            Bar(0.25f)
            Spacer(Modifier.width(10.dp))
            Bar(0.21f)
        }
    }
}

@Composable
fun Section(name: String, tabWidth: Dp, brush: Brush) {
    val all = MessageStore.items.filter { it.app == name }
    val convos = all.groupBy { it.sender }.entries.toList()
    var open by remember { mutableStateOf(false) }
    val hasMsgs = convos.isNotEmpty()
    val shown = if (open) convos.take(20) else convos.take(2)
    val tabH = 36.dp
    val shape = FolderShape(tabWidth, tabH)

    Column(
        Modifier.fillMaxWidth()
            .drawWithContent {
                drawContent()
                drawPath(
                    shape.build(size, this, true),
                    brush,
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            .clip(shape)
            .background(CardBrush)
            .border(1.dp, EdgeColor, shape)
    ) {
        Row(
            Modifier.height(tabH).padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (name) {
                "Email" -> GmailLogo(24.dp)
                "Instagram" -> BrandLogo("Insta", 24.dp)
                else -> BrandLogo(name, 24.dp)
            }
            Spacer(Modifier.width(8.dp))
            Text(name, color = Light, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp)
        ) {
            if (!hasMsgs) {
                if (name == "Instagram") SkeletonB() else SkeletonA()
            } else {
                val minH = if (shown.size == 1) 176.dp else 0.dp
                shown.forEachIndexed { i, entry ->
                    if (i > 0) Spacer(Modifier.height(10.dp))
                    ConversationBox(name, entry.key, entry.value, open, minH)
                }
            }
        }
        ArrowBar(open) { open = !open }
    }
}

@Composable
fun Avatar(m: Msg, size: Dp) {
    val bmp = remember(m.avatar) {
        if (m.avatar.isEmpty()) null
        else BitmapFactory.decodeFile(m.avatar)?.asImageBitmap()
    }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape)
        )
    } else {
        Box(
            Modifier.size(size).clip(CircleShape).background(Color(0xFF3B82F6)),
            contentAlignment = Alignment.Center
        ) {
            Text(m.sender.take(1).uppercase(), color = Color.White, fontSize = 11.sp)
        }
    }
}

@Composable
fun ConversationBox(
    app: String,
    sender: String,
    msgs: List<Msg>,
    expanded: Boolean,
    minHeight: Dp
) {
    val chrono = msgs.reversed()
    val shown = if (expanded) chrono.takeLast(30) else chrono.takeLast(1)
    val avatarMsg = msgs.firstOrNull { it.avatar.isNotEmpty() } ?: msgs.first()
    Column(Modifier.panel().heightIn(min = minHeight).padding(14.dp)) {
        Chip {
            Avatar(avatarMsg, 22.dp)
            Spacer(Modifier.width(8.dp))
            Text(sender, color = Light, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(14.dp))
        shown.forEachIndexed { i, m ->
            if (i > 0) {
                Spacer(Modifier.height(14.dp))
                Divider1()
                Spacer(Modifier.height(14.dp))
            }
            MsgBody(m, expanded)
        }
        if (ReplyStore.available[ReplyStore.key(app, sender)] == true) {
            Spacer(Modifier.height(14.dp))
            ReplyBar(app, sender)
        }
    }
}

@Composable
fun MsgBody(m: Msg, expanded: Boolean) {
    var open by remember { mutableStateOf(false) }
    val full = expanded || open
    val bmp = remember(m.image) {
        if (m.image.isEmpty()) null
        else BitmapFactory.decodeFile(m.image)?.asImageBitmap()
    }
    Column(Modifier.fillMaxWidth().clickable { open = !open }) {
        Text(
            m.text,
            color = MsgColor,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            maxLines = if (full) Int.MAX_VALUE else 3,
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

@Composable
fun ReplyBar(app: String, sender: String) {
    val ctx = LocalContext.current
    var typing by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    if (!typing) {
        Box(
            Modifier.clip(RoundedCornerShape(16.dp)).background(ChipFill)
                .border(1.dp, ChipEdge, RoundedCornerShape(16.dp))
                .clickable { typing = true }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Reply", color = Light, fontSize = 13.sp)
        }
    } else {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.weight(1f)
                    .clip(RoundedCornerShape(16.dp)).background(ChipFill)
                    .border(1.dp, ChipEdge, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                decorationBox = { inner ->
                    Box {
                        if (text.isEmpty()) {
                            Text("Write a reply...", color = Muted, fontSize = 14.sp)
                        }
                        inner()
                    }
                }
            )
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF3B82F6))
                    .clickable {
                        val t = text.trim()
                        if (t.isNotEmpty()) {
                            val ok = ReplyStore.send(ctx, app, sender, t)
                            Toast.makeText(
                                ctx,
                                if (ok) "Reply sent" else "Couldn't send. Open the chat app to reply.",
                                Toast.LENGTH_SHORT
                            ).show()
                            if (ok) {
                                text = ""
                                typing = false
                            }
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text("Send", color = Color.White, fontSize = 13.sp)
            }
        }
    }
}
