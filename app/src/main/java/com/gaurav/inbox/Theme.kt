package com.gaurav.inbox

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class AppColors(
    val bg: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val edge: Color,
    val innerTop: Color,
    val innerBottom: Color,
    val innerEdge: Color,
    val divider: Color,
    val bar: Color,
    val chipFill: Color,
    val chipEdge: Color,
    val title: Color,
    val name: Color,
    val msg: Color,
    val muted: Color,
    val chevron: Color,
    val menuBg: Color,
    val menuEdge: Color,
    val btnFill: Color,
    val btnEdge: Color,
    val switchTrack: Color,
    val switchEdge: Color,
    val switchKnob: Color,
    val primary: Color,
    val onPrimary: Color
) {
    val cardBrush: Brush get() = Brush.verticalGradient(listOf(cardTop, cardBottom))
    val innerBrush: Brush get() = Brush.verticalGradient(listOf(innerTop, innerBottom))
}

val DarkColors = AppColors(
    bg = Color(0xFF0A0A0B),
    cardTop = Color(0xFF1A1C21),
    cardBottom = Color(0xFF15171B),
    edge = Color(0xFF2C333C),
    innerTop = Color(0xFF212329),
    innerBottom = Color(0xFF1D1F24),
    innerEdge = Color(0xFF2D3038),
    divider = Color(0xFF2B2E35),
    bar = Color(0xFF474B54),
    chipFill = Color(0xFF1B1D22),
    chipEdge = Color(0xFF353941),
    title = Color(0xFFFFFFFF),
    name = Color(0xFFDDE2EA),
    msg = Color(0xFFEDEFF4),
    muted = Color(0xFFA0A7B3),
    chevron = Color(0xFFA9B0BC),
    menuBg = Color(0xFF1F2024),
    menuEdge = Color(0xFF34373E),
    btnFill = Color(0xFF1C1D22),
    btnEdge = Color(0xFF2A2C33),
    switchTrack = Color(0xFF2A2C33),
    switchEdge = Color(0xFF5A5E68),
    switchKnob = Color(0xFF9AA0AB),
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF0A0A0B)
)

val LightColors = AppColors(
    bg = Color(0xFFF4F6F8),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFFCFCFD),
    edge = Color(0xFFE1E5EA),
    innerTop = Color(0xFFFFFFFF),
    innerBottom = Color(0xFFFAFBFC),
    innerEdge = Color(0xFFE3E7EC),
    divider = Color(0xFFE8EBEF),
    bar = Color(0xFFE2E5E9),
    chipFill = Color(0xFFFFFFFF),
    chipEdge = Color(0xFFDDE1E7),
    title = Color(0xFF111827),
    name = Color(0xFF1F2937),
    msg = Color(0xFF3F4756),
    muted = Color(0xFF6B7280),
    chevron = Color(0xFF6B7280),
    menuBg = Color(0xFFFFFFFF),
    menuEdge = Color(0xFFE5E7EB),
    btnFill = Color(0xFFFFFFFF),
    btnEdge = Color(0xFFE3E6EB),
    switchTrack = Color(0xFFE5E9F0),
    switchEdge = Color(0xFFB9C2D0),
    switchKnob = Color(0xFF9AA5B8),
    primary = Color(0xFF111827),
    onPrimary = Color(0xFFFFFFFF)
)

val LocalColors = staticCompositionLocalOf { DarkColors }

data class Strings(
    val darkLight: String,
    val readAll: String,
    val language: String,
    val reply: String,
    val send: String,
    val writeReply: String,
    val sent: String,
    val failed: String,
    val step1Of: String,
    val step2Of: String,
    val step1Title: String,
    val step1Body: String,
    val step1Hint: String,
    val step1Button: String,
    val step2Title: String,
    val step2Body: String,
    val step2Button: String,
    val step2Link: String
)

val EnStrings = Strings(
    darkLight = "Dark - Light",
    readAll = "Read all",
    language = "Language",
    reply = "Reply",
    send = "Send",
    writeReply = "Write a reply...",
    sent = "Reply sent",
    failed = "Couldn't send. Open the chat app to reply.",
    step1Of = "Step 1 of 2",
    step2Of = "Step 2 of 2",
    step1Title = "Allow restricted settings",
    step1Body = "Android blocks notification access for apps installed outside the Play Store. Tap the button below, then tap the three dots at the top right and choose \"Allow restricted settings\".",
    step1Hint = "Don't see that option? Just come back. Step 2 will unlock it.",
    step1Button = "Allow restricted settings",
    step2Title = "Turn on notification access",
    step2Body = "Find Inbox in the list and switch it on. Your messages will show up here after that.",
    step2Button = "Open notification access",
    step2Link = "Switch is greyed out? Allow restricted settings"
)

val HiStrings = Strings(
    darkLight = "डार्क - लाइट",
    readAll = "सब पढ़ा हुआ करें",
    language = "भाषा",
    reply = "जवाब दें",
    send = "भेजें",
    writeReply = "जवाब लिखें...",
    sent = "जवाब भेज दिया",
    failed = "भेज नहीं पाए। जवाब देने के लिए चैट ऐप खोलें।",
    step1Of = "चरण 1 / 2",
    step2Of = "चरण 2 / 2",
    step1Title = "Restricted settings की अनुमति दें",
    step1Body = "जो ऐप Play Store के बाहर से install होते हैं, Android उनका notification access रोक देता है। नीचे का बटन दबाओ, फिर ऊपर दाईं तरफ तीन बिंदु दबाकर \"Allow restricted settings\" चुनो।",
    step1Hint = "वो विकल्प न दिखे तो वापस आ जाओ। चरण 2 उसे खोल देगा।",
    step1Button = "Restricted settings की अनुमति दें",
    step2Title = "Notification access चालू करें",
    step2Body = "लिस्ट में Inbox ढूँढकर उसे चालू करो। उसके बाद तुम्हारे मैसेज यहाँ दिखेंगे।",
    step2Button = "Notification access खोलें",
    step2Link = "स्विच धुंधला है? Restricted settings की अनुमति दें"
)

val LocalStrings = staticCompositionLocalOf { EnStrings }
