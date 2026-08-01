package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val ParchmentBackground = Color(0xFFF5EFE6)
val ParchmentSurface = Color(0xFFEFE8DD)
val TerracottaPrimary = Color(0xFFC97A54)
val CharcoalText = Color(0xFF3B322C)
val SoftCaramel = Color(0xFFD4A373)
val MutedOlive = Color(0xFF8A9A5B)
val DustyTeal = Color(0xFF5F9EA0)

val ShadowLight = Color(0xB3FFFFFF) // rgba(255,255,255,0.7)
val ShadowDark = Color(0x66B4AAA0) // rgba(180,170,160,0.4)

val LightColors = androidx.compose.material3.lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    secondary = SoftCaramel,
    onSecondary = CharcoalText,
    background = ParchmentBackground,
    onBackground = CharcoalText,
    surface = ParchmentSurface,
    onSurface = CharcoalText,
    surfaceVariant = ParchmentSurface,
    onSurfaceVariant = CharcoalText,
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

val DarkColors = androidx.compose.material3.darkColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    secondary = SoftCaramel,
    onSecondary = Color(0xFFEFE8DD),
    background = Color(0xFF2C2420),
    onBackground = Color(0xFFF5EFE6),
    surface = Color(0xFF3B322C),
    onSurface = Color(0xFFF5EFE6),
    surfaceVariant = Color(0xFF4A4038),
    onSurfaceVariant = Color(0xFFF5EFE6),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)
