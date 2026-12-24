package com.iadigital.keyboard

import android.graphics.Color

/**
 * Bundled, offline theme catalogue. Theme data is intentionally declarative:
 * imported themes can later map to this same model without executing code.
 */
data class KeyboardTheme(
    val id: String,
    val name: String,
    val background: Int,
    val surface: Int,
    val key: Int,
    val accent: Int,
    val text: Int = Color.WHITE
)

object ThemeCatalog {
    val all: List<KeyboardTheme> = listOf(
        KeyboardTheme("amoled", "Violet", Color.rgb(9,8,18), Color.rgb(20,16,34), Color.rgb(34,29,48), Color.rgb(185,154,255)),
        KeyboardTheme("ocean", "Ocean", Color.rgb(7,18,29), Color.rgb(12,31,43), Color.rgb(19,53,69), Color.rgb(92,218,231)),
        KeyboardTheme("sunset", "Sunset", Color.rgb(29,13,22), Color.rgb(43,20,33), Color.rgb(67,31,48), Color.rgb(255,166,119)),
        KeyboardTheme("emerald", "Emerald", Color.rgb(5,24,20), Color.rgb(12,43,35), Color.rgb(22,69,55), Color.rgb(93,230,173)),
        KeyboardTheme("rose", "Rose", Color.rgb(29,10,20), Color.rgb(51,22,38), Color.rgb(78,34,57), Color.rgb(255,143,190)),
        KeyboardTheme("arctic", "Arctic", Color.rgb(12,23,36), Color.rgb(25,43,62), Color.rgb(40,65,88), Color.rgb(133,211,255)),
        KeyboardTheme("gold", "Gold", Color.rgb(25,20,9), Color.rgb(47,37,17), Color.rgb(72,56,24), Color.rgb(255,207,102)),
        KeyboardTheme("crimson", "Crimson", Color.rgb(27,8,13), Color.rgb(49,16,24), Color.rgb(76,24,36), Color.rgb(255,112,130)),
        KeyboardTheme("lavender", "Lavender", Color.rgb(20,15,32), Color.rgb(39,29,58), Color.rgb(59,44,82), Color.rgb(205,174,255)),
        KeyboardTheme("mint", "Mint", Color.rgb(10,25,24), Color.rgb(22,47,44), Color.rgb(35,68,63), Color.rgb(143,240,211)),
        KeyboardTheme("graphite", "Graphite", Color.rgb(12,14,18), Color.rgb(28,31,38), Color.rgb(47,51,60), Color.rgb(190,201,218)),
        KeyboardTheme("neon", "Neon", Color.rgb(8,10,22), Color.rgb(19,23,43), Color.rgb(31,39,68), Color.rgb(91,255,225))
    )

    fun get(id: String?): KeyboardTheme =
        all.firstOrNull { it.id == id } ?: all.first()
}
