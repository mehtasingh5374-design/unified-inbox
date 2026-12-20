package com.gaurav.inbox

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HomeScreen(
    dark: Boolean,
    lang: String,
    onToggleTheme: () -> Unit,
    onReadAll: () -> Unit,
    onLang: (String) -> Unit
) {
    val c = LocalColors.current
    val empty = MessageStore.items.isEmpty()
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
    val contentAlpha by animateFloatAsState(
        if (refreshing) 0f else 1f,
        animationSpec = tween(220),
        label = "fade"
    )

    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.fillMaxSize()) {
            Header(onMenu = {
                menuOpen = !menuOpen
                langOpen = false
            })
            if (empty) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
            }
            Box(
                Modifier.weight(1f).fillMaxWidth().clipToBounds().pullRefresh(state)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        translationY = animPull * 64.dp.toPx()
                        scaleY = 1f + animPull * 0.02f
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        alpha = contentAlpha
                    },
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 28.dp),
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
                        item {
                            Section("WhatsApp", 154.dp,
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF2FE673), Color(0xFF1BA879), Color(0xAA178C7C))
                                ), false)
                        }
                        item {
                            Section("Instagram", 156.dp,
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFFF8A3D), Color(0xFFE9457A), Color(0xFFA24CD6))
                                ), false)
                        }
                        item {
                            Section("Email", 120.dp,
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF8B97A6), Color(0xFFB5BFCC), Color(0x996E7787))
                                ), false)
                        }
                    }
                }
                PullRefreshIndicator(
                    refreshing,
                    state,
                    Modifier.align(Alignment.TopCenter),
                    backgroundColor = Color.White,
                    contentColor = Color(0xFF3B82F6)
                )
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
