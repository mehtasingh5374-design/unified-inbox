package com.gaurav.inbox

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Bg = Color(0xFF0A0A0B)
val CardBg = Color(0xFF16171B)
val Inner = Color(0xFF1C1D22)
val Line = Color(0xFF2A2C33)
val Muted = Color(0xFF9CA3AF)
val Light = Color(0xFFE5E7EB)

@Composable
fun InboxScreen(granted: Boolean, onGrant: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Bg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Header() }
        if (!granted) item { Banner(onGrant) }
        item {
            Section("WhatsApp", "W", Color(0xFF25D366),
                Brush.horizontalGradient(listOf(Color(0xFF25D366), Color(0xFF128C7E))))
        }
        item {
            Section("Insta", "I", Color(0xFFD62976),
                Brush.horizontalGradient(listOf(Color(0xFFFA7E1E), Color(0xFFD62976), Color(0xFF962FBF))))
        }
        item {
            Section("Email", "E", Color(0xFFEA4335),
                Brush.horizontalGradient(listOf(Color(0xFF4B5563), Color(0xFF9CA3AF))))
        }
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
        Text("Notification access चालू करने के लिए यहाँ दबाओ", color = Color(0xFFFBBF24), fontSize = 14.sp)
    }
}

@Composable
fun Section(name: String, badge: String, badgeColor: Color, brush: Brush) {
    val all = MessageStore.items.filter { it.app == name }
    var open by remember { mutableStateOf(false) }
    val shown = if (open) all.take(30) else all.take(2)
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(CardBg)
            .border(1.dp, brush, shape).padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(badge, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Text(name, color = Light, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            if (all.isNotEmpty()) Text("${all.size}", color = Muted, fontSize = 14.sp)
        }
        if (shown.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Inner).padding(12.dp)
            ) {
                shown.forEachIndexed { i, m ->
                    if (i > 0) {
                        Spacer(Modifier.height(10.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                        Spacer(Modifier.height(10.dp))
                    }
                    MsgRow(m)
                }
            }
            if (all.size > 2) {
                Text(
                    if (open) "⌃" else "⌄",
                    color = Muted, fontSize = 22.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                        .clickable { open = !open }
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun MsgRow(m: Msg) {
    Column {
        Row(
            Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF23242A))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(Color(0xFF3B82F6)),
                contentAlignment = Alignment.Center
            ) {
                Text(m.sender.take(1).uppercase(), color = Color.White, fontSize = 12.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(m.sender, color = Light, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(6.dp))
        Text(m.text, color = Muted, fontSize = 14.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}
