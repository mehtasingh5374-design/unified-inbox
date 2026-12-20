package com.gaurav.inbox

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.delay

private val WaBrush = Brush.horizontalGradient(
    listOf(Color(0xFF2FE673), Color(0xFF1BA879), Color(0xAA178C7C))
)
private val IgBrush = Brush.horizontalGradient(
    listOf(Color(0xFFFF8A3D), Color(0xFFE9457A), Color(0xFFA24CD6))
)
private val EmBrush = Brush.horizontalGradient(
    listOf(Color(0xFF8B97A6), Color(0xFFB5BFCC), Color(0x996E7787))
)

@Composable
fun HomeScreen(
    dark: Boolean,
    lang: String,
    onToggleTheme: () -> Unit,
    onReadAll: () -> Unit,
    onLang: (String) -> Unit
) {
    val c = LocalColors.current
    val density = LocalDensity.current
    val empty = MessageStore.items.isEmpty()
    var refreshing by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var pullPx by remember { mutableStateOf(0f) }
    var hold by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var langOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val zonePx = with(density) { 190.dp.toPx() }
    val maxPullPx = with(density) { 80.dp.toPx() }
    val triggerPx = with(density) { 56.dp.toPx() }

    LaunchedEffect(refreshing) {
        if (refreshing) {
            hold = true
            delay(1000)
            refreshing = false
        } else {
            delay(250)
            hold = false
        }
    }

    val shownPull by animateFloatAsState(
        targetValue = if (dragging) pullPx else 0f,
        animationSpec = if (dragging) snap() else spring(stiffness = Spring.StiffnessMedium),
        label = "pull"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (refreshing) 0f else 1f,
        animationSpec = tween(220),
        label = "fade"
    )
    val progress = (shownPull / triggerPx).coerceIn(0f, 1f)
    val spinAlpha by animateFloatAsState(
        targetValue = if (refreshing) 1f else progress,
        animationSpec = tween(150),
        label = "spinAlpha"
    )
    val restTop = with(density) { (shownPull / 2f).toDp() } - 20.dp
    val spinTop by animateDpAsState(
        targetValue = if (hold) 100.dp else restTop,
        animationSpec = if (hold) tween(250) else snap(),
        label = "spinTop"
    )

    Box(
        Modifier.fillMaxSize().background(c.bg).pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(
                    requireUnconsumed = false,
                    pass = PointerEventPass.Initial
                )
                val atTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset == 0
                if (down.position.y > zonePx || !atTop || refreshing || menuOpen) {
                    return@awaitEachGesture
                }
                val slop = viewConfiguration.touchSlop
                var started = false
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    val dy = change.position.y - down.position.y
                    val dx = change.position.x - down.position.x
                    if (!started) {
                        if (dy > slop * 2f && dy > abs(dx) * 1.5f) {
                            started = true
                            dragging = true
                            menuOpen = false
                        } else if (dy < -slop) {
                            break
                        }
                    }
                    if (started) {
                        pullPx = (dy * 0.5f).coerceIn(0f, maxPullPx)
                        change.consume()
                    }
                }
                if (started) {
                    val fire = pullPx >= triggerPx
                    dragging = false
                    if (fire) refreshing = true
                }
            }
        }
    ) {
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                translationY = shownPull
                scaleY = 1f + progress * 0.02f
                transformOrigin = TransformOrigin(0.5f, 0f)
                alpha = contentAlpha
            }
        ) {
            Column(Modifier.fillMaxSize()) {
                Header(onMenu = {
                    if (!refreshing) {
                        menuOpen = !menuOpen
                        langOpen = false
                    }
                })
                if (empty) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = 14.dp, end = 14.dp, top = 6.dp, bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (empty) {
                        item {
                            Box(
                                Modifier.fillParentMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                EmptyState(dark, lang)
                            }
                        }
                    } else {
                        item { Section("WhatsApp", 154.dp, WaBrush, false) }
                        item { Section("Instagram", 156.dp, IgBrush, false) }
                        item { Section("Email", 120.dp, EmBrush, false) }
                    }
                }
            }
        }
        if (spinAlpha > 0.01f) {
            RefreshSpinner(
                progress = progress,
                refreshing = refreshing,
                modifier = Modifier.align(Alignment.TopCenter)
                    .offset(y = spinTop).alpha(spinAlpha)
            )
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
