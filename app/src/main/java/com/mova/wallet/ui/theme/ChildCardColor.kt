package com.mova.wallet.ui.theme

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.mova.wallet.R

enum class ChildCardColor(
    @StringRes val labelRes: Int,
    val banner: Color,
    val onBanner: Color
) {
    BABY_BLUE(R.string.color_baby_blue, Color(0xFFB8E0F0), Color(0xFF1A4A63)),
    PASTEL_YELLOW(R.string.color_pastel_yellow, Color(0xFFFFF0B3), Color(0xFF6B5A12)),
    PISTACHIO(R.string.color_pistachio, Color(0xFFC9E8C0), Color(0xFF2F5A28)),
    PASTEL_PINK(R.string.color_pastel_pink, Color(0xFFF8C8DC), Color(0xFF6B2D45)),
    LILAC(R.string.color_lilac, Color(0xFFDCC6F0), Color(0xFF4A2F6B));

    companion object {
        fun fromName(name: String?): ChildCardColor {
            if (name == null) return BABY_BLUE
            return entries.find { it.name == name } ?: BABY_BLUE
        }

        fun defaultForIndex(index: Int): ChildCardColor {
            val defaults = listOf(
                BABY_BLUE,
                PASTEL_YELLOW,
                PASTEL_PINK,
                PISTACHIO,
                LILAC
            )
            return defaults[index % defaults.size]
        }
    }
}
