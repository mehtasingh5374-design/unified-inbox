package com.gaurav.inbox

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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

@Composable
fun Modifier.panel(): Modifier {
    val c = LocalColors.current
    return this.fillMaxWidth()
        .clip(InnerShape)
        .background(c.innerBrush)
        .border(1.dp, c.innerEdge, InnerShape)
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun InboxScreen(
    dark: Boolean,
    lang: String,
    onToggleTheme: () -> Unit,
    onReadAll: () -> Unit,
    onLang: (String) -> Unit
) {
    val c = LocalColors.current
    var refreshing by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var langOpen by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val state = rememberPullRefreshState(refreshing, {
        scope.launch {
            refreshing = true
            delay(1000)
            refreshing = false
        }
    })
    val pull = if (refreshing) 0.5f else state.progress.coerceIn(0f, 1.4f)
    val animPull by animateFloatAsState(pull, label = "pull")

    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.fillMaxSize()) {
            Header(onMenu = {
                menuOpen = !menuOpen
                langOpen = false
            })
            Box(Modifier.weight(1f).fillMaxWidth().pullRefresh(state)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        translationY = animPull * 64.dp.toPx()
                        scaleY = 1f + animPull * 0.02f
                        transformOrigin = TransformOrigin(0.5f, 0f)
                    },
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Section("WhatsApp", 154.dp,
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2FE673), Color(0xFF1BA879), Color(0xAA178C7C))
                            ), refreshing)
                    }
                    item {
                        Section("Instagram", 156.dp,
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFF8A3D), Color(0xFFE9457A), Color(0xFFA24CD6))
                            ), refreshing)
                    }
                    item {
                        Section("Email", 120.dp,
                            Brush.horizontalGradient(
                                listOf(Color(0xFF8B97A6), Color(0xFFB5BFCC), Color(0x996E7787))
                            ), refreshing)
                    }
                }
            }
        }
        if (menuOpen) {
            Box(
                Modifier.fillMaxSize().clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    menuOpen = false
                    langOpen = false
                }
            )
            Box(Modifier.align(Alignment.TopEnd).padding(top = 62.dp, end = 14.dp)) {
                SettingsMenu(
                    dark = dark,
                    lang = lang,
                    langOpen = langOpen,
                    onToggleTheme = onToggleTheme,
                    onReadAll = {
                        onReadAll()
                        menuOpen = false
                    },
                    onLangRow = { langOpen = true },
                    onPickLang = { l ->
                        onLang(l)
                        langOpen = false
                        menuOpen = false
                    }
                )
            }
        }
    }
}

@Composable
fun Header(onMenu: () -> Unit) {
    val c = LocalColors.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color.Black)
                .border(1.dp, Color(0xFF2A2C33), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("I.", color = Color.White, fontSize = 21.sp,
                fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        }
        Spacer(Modifier.width(12.dp))
        Text("Inbox", color = c.title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(c.btnFill)
                .border(1.dp, c.btnEdge, RoundedCornerShape(10.dp))
                .clickable { onMenu() },
            contentAlignment = Alignment.Center
        ) {
            Text("⋮", color = c.title, fontSize = 20.sp)
        }
    }
}

@Composable
fun SettingsMenu(
    dark: Boolean,
    lang: String,
    langOpen: Boolean,
    onToggleTheme: () -> Unit,
    onReadAll: () -> Unit,
    onLangRow: () -> Unit,
    onPickLang: (String) -> Unit
) {
    val c = LocalColors.current
    val s = LocalStrings.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.width(210.dp).shadow(14.dp, shape).clip(shape)
            .background(c.menuBg).border(1.dp, c.menuEdge, shape)
    ) {
        if (!langOpen) {
            MenuRow(
                label = s.darkLight,
                onClick = onToggleTheme,
                icon = { ContrastIcon(c.name) }
            ) {
                ThemeSwitch(light = !dark, onToggle = onToggleTheme)
            }
            MenuDivider()
            MenuRow(
                label = s.readAll,
                onClick = onReadAll,
                icon = { DoubleCheckIcon(c.name) }
            ) { }
            MenuDivider()
            MenuRow(
                label = s.language,
                onClick = onLangRow,
                icon = { Text("文A", color = c.name, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            ) {
                ChevronRight(c.muted)
            }
        } else {
            MenuRow(label = "English", onClick = { onPickLang("en") }, icon = { }) {
                if (lang == "en") Text("✓", color = c.name, fontSize = 16.sp)
            }
            MenuDivider()
            MenuRow(label = "हिन्दी", onClick = { onPickLang("hi") }, icon = { }) {
                if (lang == "hi") Text("✓", color = c.name, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun MenuRow(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    trailing: @Composable () -> Unit
) {
    val c = LocalColors.current
    Row(
        Modifier.fillMaxWidth().height(50.dp).clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(12.dp))
        Text(label, color = c.title, fontSize = 15.sp, maxLines = 1, modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun MenuDivider() {
    val c = LocalColors.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
}

@Composable
fun ThemeSwitch(light: Boolean, onToggle: () -> Unit) {
    val c = LocalColors.current
    val x by animateDpAsState(if (light) 26.dp else 4.dp, label = "knob")
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier.width(48.dp).height(28.dp).clip(shape).background(c.switchTrack)
            .border(2.dp, c.switchEdge, shape).clickable { onToggle() }
    ) {
        Box(
            Modifier.offset(x = x, y = 5.dp).size(18.dp).clip(CircleShape)
                .background(c.switchKnob)
        )
    }
}

@Composable
fun ContrastIcon(color: Color) {
    Canvas(Modifier.size(20.dp)) {
        val inset = 3.dp.toPx()
        drawCircle(color, radius = size.minDimension / 2f - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
        drawArc(
            color, -90f, 180f, true,
            Offset(inset, inset),
            Size(size.width - 2 * inset, size.height - 2 * inset)
        )
    }
}

@Composable
fun DoubleCheckIcon(color: Color) {
    Canvas(Modifier.size(width = 22.dp, height = 16.dp)) {
        val w = size.width
        val h = size.height
        val p = Path()
        p.moveTo(w * 0.02f, h * 0.55f)
        p.lineTo(w * 0.25f, h * 0.80f)
        p.lineTo(w * 0.62f, h * 0.20f)
        p.moveTo(w * 0.34f, h * 0.55f)
        p.lineTo(w * 0.57f, h * 0.80f)
        p.lineTo(w * 0.94f, h * 0.20f)
        drawPath(
            p, color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun ChevronRight(color: Color) {
    Canvas(Modifier.size(width = 7.dp, height = 12.dp)) {
        val w = size.width
        val h = size.height
        val p = Path()
        p.moveTo(0f, 0f)
        p.lineTo(w, h / 2f)
        p.lineTo(0f, h)
        drawPath(
            p, color,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun Onboarding(step: Int, onMain: () -> Unit, onLink: () -> Unit) {
    val c = LocalColors.current
    val s = LocalStrings.current
    Column(
        Modifier.fillMaxSize().background(c.bg).padding(28.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(Color.Black)
                .border(1.dp, Color(0xFF2A2C33), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("I.", color = Color.White, fontSize = 26.sp,
                fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        }
        Spacer(Modifier.height(28.dp))
        Text(if (step == 0) s.step1Of else s.step2Of, color = c.muted, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            if (step == 0) s.step1Title else s.step2Title,
            color = c.title, fontSize = 26.sp, fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(14.dp))
        Text(
            if (step == 0) s.step1Body else s.step2Body,
            color = c.msg, fontSize = 16.sp, lineHeight = 23.sp
        )
        if (step == 0) {
            Spacer(Modifier.height(12.dp))
            Text(s.step1Hint, color = c.muted, fontSize = 14.sp, lineHeight = 20.sp)
        }
        Spacer(Modifier.height(32.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.primary)
                .clickable { onMain() }.padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (step == 0) s.step1Button else s.step2Button,
                color = c.onPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold
            )
        }
        if (step == 1) {
            Spacer(Modifier.height(18.dp))
            Text(
                s.step2Link, color = c.muted, fontSize = 14.sp,
                modifier = Modifier.clickable { onLink() }.padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
fun Chevron(up: Boolean, modifier: Modifier = Modifier) {
    val c = LocalColors.current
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
            p, c.chevron,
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
    val c = LocalColors.current
    Row(
        Modifier.clip(RoundedCornerShape(16.dp)).background(c.chipFill)
            .border(1.dp, c.chipEdge, RoundedCornerShape(16.dp))
            .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun SkeletonChip() {
    val c = LocalColors.current
    Chip {
        Box(Modifier.size(22.dp).clip(CircleShape).background(c.bar))
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.width(56.dp).height(6.dp)
                .clip(RoundedCornerShape(3.dp)).background(c.bar)
        )
    }
}

@Composable
fun Bar(frac: Float) {
    val c = LocalColors.current
    Box(
        Modifier.fillMaxWidth(frac).height(5.dp)
            .clip(RoundedCornerShape(3.dp)).background(c.bar)
    )
}

@Composable
fun Divider1() {
    val c = LocalColors.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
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
fun Section(name: String, tabWidth: Dp, brush: Brush, loading: Boolean) {
    val c = LocalColors.current
    val all = MessageStore.items.filter { it.app == name }
    val convos = all.groupBy { it.sender }.entries.toList()
    var open by remember { mutableStateOf(false) }
    val showSkeleton = convos.isEmpty() || loading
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
            .background(c.cardBrush)
            .border(1.dp, c.edge, shape)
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
            Text(name, color = c.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp)
        ) {
            if (showSkeleton) {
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
                        
