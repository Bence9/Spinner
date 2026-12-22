package com.example.wheel

import androidx.compose.ui.graphics.Color

// Szinék: a DoMORE redesign képernyőképéről mintavételezve
val Bg = Color(0xFF151718)          // oldal háttere

val CardColor = Color(0xFF1E2021)   // kártyák, mezők

val TextColor = Color(0xFFF5F5F2)   // fő szöveg

val MutedColor = Color(0xFF9A9EA0)  // másodlagos szöveg

val Accent = Color(0xFFB5EB45)      // a DoMORE lime kiemelő szín

// Az elemek választható színei (az elem a színét indexszel tárolja).
// Az első a lime, a többi ahhoz illő, jól megkülönböztethető szín a keréknek.
val ItemColors = listOf(
    Color(0xFFB5EB45), // 0: Lime
    Color(0xFF38BDF8), // 1: Egszinkek
    Color(0xFFFF7A59), // 2: Korall
    Color(0xFFA78BFA), // 3: Levendula
    Color(0xFFFACC15), // 4: Sarga
    Color(0xFF2DD4BF), // 5: Turkiz
    Color(0xFFFB7185), // 6: Malna
)

// Szovegszinek: fekete elol, utana az osszes ItemColors szin (es ha kell, feher a vegen)
val TextColors = listOf(
    Color(0xFF000000), // 0: Fekete
    Color(0xFFFFFFFF)  // 1: Feher
) + ItemColors

fun resolveItemTextColor(item: Item, hasImage: Boolean): Color {
    return TextColors.getOrElse(item.textColor) {
        if (hasImage) Color.White else Bg
    }
}
