package com.gaurav.inbox

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    val c = LocalColors.current
    val chrono = msgs.reversed()
    val shown = if (expanded) chrono.takeLast(30) else chrono.takeLast(1)
    val avatarMsg = msgs.firstOrNull { it.avatar.isNotEmpty() } ?: msgs.first()
    Column(Modifier.panel().heightIn(min = minHeight).padding(14.dp)) {
        Chip {
            Avatar(avatarMsg, 22.dp)
            Spacer(Modifier.width(8.dp))
            Text(sender, color = c.name, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    val c = LocalColors.current
    var open by remember { mutableStateOf(false) }
    val full = expanded || open
    val bmp = remember(m.image) {
        if (m.image.isEmpty()) null
        else BitmapFactory.decodeFile(m.image)?.asImageBitmap()
    }
    Column(Modifier.fillMaxWidth().clickable { open = !open }) {
        Text(
            m.text,
            color = c.msg,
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
    val c = LocalColors.current
    val s = LocalStrings.current
    val ctx = LocalContext.current
    var typing by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    if (!typing) {
        Box(
            Modifier.clip(RoundedCornerShape(16.dp)).background(c.chipFill)
                .border(1.dp, c.chipEdge, RoundedCornerShape(16.dp))
                .clickable { typing = true }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(s.reply, color = c.name, fontSize = 13.sp)
        }
    } else {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = TextStyle(color = c.title, fontSize = 14.sp),
                cursorBrush = SolidColor(c.title),
                modifier = Modifier.weight(1f)
                    .clip(RoundedCornerShape(16.dp)).background(c.chipFill)
                    .border(1.dp, c.chipEdge, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                decorationBox = { inner ->
                    Box {
                        if (text.isEmpty()) {
                            Text(s.writeReply, color = c.muted, fontSize = 14.sp)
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
                                if (ok) s.sent else s.failed,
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
                Text(s.send, color = Color.White, fontSize = 13.sp)
            }
        }
    }
}
