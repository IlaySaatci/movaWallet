package com.mova.wallet.ui.theme

import androidx.compose.ui.graphics.Color

enum class ChildCardColor(
    val label: String,
    val banner: Color,
    val onBanner: Color
) {
    BABY_BLUE("Bebek mavisi", Color(0xFFB8E0F0), Color(0xFF1A4A63)),
    PASTEL_YELLOW("Pastel sarı", Color(0xFFFFF0B3), Color(0xFF6B5A12)),
    PISTACHIO("Fıstık yeşili", Color(0xFFC9E8C0), Color(0xFF2F5A28)),
    PASTEL_PINK("Pastel pembe", Color(0xFFF8C8DC), Color(0xFF6B2D45)),
    LILAC("Lila", Color(0xFFDCC6F0), Color(0xFF4A2F6B));

    companion object {
        fun fromName(name: String?): ChildCardColor {
            if (name == null) return BABY_BLUE
            return entries.find { it.name == name } ?: BABY_BLUE
        }

        fun defaultForIndex(index: Int): ChildCardColor {
            return entries[index % entries.size]
        }
    }
}
