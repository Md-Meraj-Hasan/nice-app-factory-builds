package com.niceappfactory.buildloginspector.ui

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Pure-JVM theme palette & WCAG >= 4.5:1 contrast helper
 * modeled directly on Md-Meraj-Hasan/MOBILE-EXCEL.
 */
data class DayPalette(
    val name: String,
    val primaryArgb: Int,
    val paleArgb: Int,
    val inkArgb: Int,
    val softSurfaceArgb: Int,
    val borderArgb: Int,
)

object ThemeContrastHelper {
    val palettes: List<DayPalette> = listOf(
        DayPalette("Green", 0xFF115E39.toInt(), 0xFFD1FAE5.toInt(), 0xFF064E3B.toInt(), 0xFFE3F4EA.toInt(), 0xFFCCDAD1.toInt()),
        DayPalette("Ocean Blue", 0xFF1E5696.toInt(), 0xFFDBEAFE.toInt(), 0xFF1E4073.toInt(), 0xFFE6F0FF.toInt(), 0xFFBED2EE.toInt()),
        DayPalette("Royal Purple", 0xFF693796.toInt(), 0xFFEDE0FF.toInt(), 0xFF4C1D78.toInt(), 0xFFF5EDFF.toInt(), 0xFFD7C4EE.toInt()),
        DayPalette("Teal", 0xFF006969.toInt(), 0xFFCCFBF1.toInt(), 0xFF114E4E.toInt(), 0xFFE0F7F4.toInt(), 0xFFB4DED8.toInt()),
        DayPalette("Sunset Orange", 0xFFB45309.toInt(), 0xFFFFEDD5.toInt(), 0xFF7C2D12.toInt(), 0xFFFFF4E6.toInt(), 0xFFF0CDAE.toInt()),
        DayPalette("Ruby Red", 0xFF9F2337.toInt(), 0xFFFFE4E6.toInt(), 0xFF881323.toInt(), 0xFFFFEFF0.toInt(), 0xFFEFBEC4.toInt()),
        DayPalette("Rose Pink", 0xFF9D2D69.toInt(), 0xFFFCE7F3.toInt(), 0xFF831855.toInt(), 0xFFFDF2F8.toInt(), 0xFFEBC3DA.toInt()),
        DayPalette("Indigo", 0xFF433896.toInt(), 0xFFE0E7FF.toInt(), 0xFF312E81.toInt(), 0xFFEEF0FF.toInt(), 0xFFC2C7EF.toInt()),
        DayPalette("Earth Brown", 0xFF784826.toInt(), 0xFFF5E6D3.toInt(), 0xFF5C3317.toInt(), 0xFFFAF2E8.toInt(), 0xFFE1CCB4.toInt()),
        DayPalette("Slate Gray", 0xFF475569.toInt(), 0xFFE2E8F0.toInt(), 0xFF334155.toInt(), 0xFFF1F5F9.toInt(), 0xFFCBD5E1.toInt()),
        DayPalette("Charcoal", 0xFF181C24.toInt(), 0xFFEEEEEE.toInt(), 0xFF141414.toInt(), 0xFFFAFAFA.toInt(), 0xFFCDCDCD.toInt()),
    )

    private fun linearize(channel: Int): Double {
        val c = (channel and 0xFF) / 255.0
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    fun relativeLuminance(argb: Int): Double {
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        return 0.2126 * linearize(r) + 0.7152 * linearize(g) + 0.0722 * linearize(b)
    }

    fun contrastRatio(foregroundArgb: Int, backgroundArgb: Int): Double {
        val fg = relativeLuminance(foregroundArgb)
        val bg = relativeLuminance(backgroundArgb)
        return (max(fg, bg) + 0.05) / (min(fg, bg) + 0.05)
    }

    /** Lifts low-luminance explicit text colors on dark backgrounds and enforces >= 4.5:1 contrast. */
    fun contrastAwareTextColor(foregroundArgb: Int, backgroundArgb: Int): Int {
        if (contrastRatio(foregroundArgb, backgroundArgb) >= 4.5) return foregroundArgb
        val blackArgb = 0xFF000000.toInt()
        val whiteArgb = 0xFFFFFFFF.toInt()
        return if (contrastRatio(blackArgb, backgroundArgb) >= contrastRatio(whiteArgb, backgroundArgb)) {
            blackArgb
        } else {
            whiteArgb
        }
    }
}
