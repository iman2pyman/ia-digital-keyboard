package com.iadigital.keyboard

import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class KeyboardService : InputMethodService() {
    private var language = "EN"
    private var caps = false
    private var numeric = false
    private var root: LinearLayout? = null
    private val prefs by lazy { getSharedPreferences("keyboard_prefs", MODE_PRIVATE) }

    private data class Palette(val background: Int, val surface: Int, val key: Int, val accent: Int, val text: Int)
    private fun palette(): Palette = when (prefs.getString("keyboard_theme", "amoled")) {
        "ocean" -> Palette(Color.rgb(7, 18, 29), Color.rgb(12, 31, 43), Color.rgb(19, 53, 69), Color.rgb(92, 218, 231), Color.WHITE)
        "sunset" -> Palette(Color.rgb(29, 13, 22), Color.rgb(43, 20, 33), Color.rgb(67, 31, 48), Color.rgb(255, 166, 119), Color.WHITE)
        else -> Palette(Color.rgb(9, 8, 18), Color.rgb(20, 16, 34), Color.rgb(34, 29, 48), Color.rgb(185, 154, 255), Color.WHITE)
    }

    private val keyHeight get() = prefs.getInt("key_height", 48).coerceIn(40, 66)
    private val keyScale get() = prefs.getInt("key_size", 100).coerceIn(80, 120) / 100f

    override fun onCreateInputView(): View = buildKeyboard()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        val inputClass = info?.inputType?.and(android.text.InputType.TYPE_MASK_CLASS)
        if (inputClass == android.text.InputType.TYPE_CLASS_NUMBER || inputClass == android.text.InputType.TYPE_CLASS_PHONE) {
            numeric = true
        } else if (inputClass == android.text.InputType.TYPE_CLASS_TEXT) {
            numeric = false
            caps = ((info?.initialCapsMode ?: 0) != 0)
        }
        rebuild()
    }

    private fun buildKeyboard(): View {
        val p = palette()
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(7), dp(6), dp(8))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(p.surface, p.background)).apply { cornerRadius = dp(18).toFloat() }
        }
        root = panel
        applyCustomBackground(panel)

        val toolbar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        toolbar.addView(label("IA DIGITAL", 13f, p.accent, true), weight(1f))
        toolbar.addView(action(if (language == "EN") "EN · FA" else "FA · EN") { toggleLanguage() }, weight(1.1f))
        toolbar.addView(action("⚙") {
            startActivity(android.content.Intent(this, SettingsActivity::class.java).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
        }, weight(.55f))
        panel.addView(toolbar, LinearLayout.LayoutParams(-1, dp(38)))

        val suggestions = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        listOf("✦", "IA Digital · Offline", "✦").forEach { suggestions.addView(label(it, 12f, Color.LTGRAY, false), weight(1f)) }
        panel.addView(suggestions, LinearLayout.LayoutParams(-1, dp(30)))

        if (prefs.getBoolean("number_row", false) && !numeric) {
            addKeyRow(panel, if (language == "EN") "1234567890".map { it.toString() } else "۱۲۳۴۵۶۷۸۹۰".map { it.toString() })
        }
        val rows = if (numeric) {
            listOf(
                "1234567890".map { it.toString() },
                listOf("@", "#", "\\$", "%", "&", "-", "+", "(", ")"),
                listOf("=< >", "*", "/", ":", ";", "!", "?", "⌫")
            )
        } else if (language == "EN") {
            listOf(
                "qwertyuiop".map { it.toString() },
                "asdfghjkl".map { it.toString() },
                listOf("⇧") + "zxcvbnm".map { it.toString() } + "⌫"
            )
        } else {
            listOf(
                "ضصثقفغعهخحج".map { it.toString() },
                "شسیبلاتنمکگ".map { it.toString() },
                listOf("⇧") + "ظطزرذدئو".map { it.toString() } + "⌫"
            )
        }
        rows.forEach { addKeyRow(panel, it) }

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("?123", ",", "☻", "space", ".", "↵").forEach { key ->
            val view = keyView(key, key == "?123" || key == "↵" || key == "space")
            val w = when (key) { "space" -> 4.2f; "?123", "↵" -> 1.4f; else -> 1f }
            bottom.addView(view, LinearLayout.LayoutParams(0, dp((keyHeight * 1.08f).toInt()), w).apply { setMargins(dp(2), dp(3), dp(2), dp(2)) })
        }
        panel.addView(bottom, LinearLayout.LayoutParams(-1, dp((keyHeight * 1.18f).toInt())))
        return panel
    }

    private fun applyCustomBackground(panel: LinearLayout) {
        val uriText = prefs.getString("keyboard_bg_uri", null) ?: return
        try {
            val bitmap = contentResolver.openInputStream(Uri.parse(uriText))?.use { BitmapFactory.decodeStream(it) } ?: return
            val drawable = BitmapDrawable(resources, bitmap).apply {
                gravity = Gravity.FILL
                alpha = 105
            }
            panel.background = drawable
        } catch (_: Exception) { }
    }

    private fun addKeyRow(panel: LinearLayout, keys: List<String>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        keys.forEach { key ->
            val special = key == "⇧" || key == "⌫"
            row.addView(keyView(key, special), LinearLayout.LayoutParams(0, dp(keyHeight), if (special) 1.35f else 1f).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            })
        }
        panel.addView(row, LinearLayout.LayoutParams(-1, dp(keyHeight + 6)))
    }

    private fun rebuild() {
        val old = root ?: return
        val parent = old.parent as? android.view.ViewGroup ?: return
        val index = parent.indexOfChild(old)
        parent.removeView(old)
        parent.addView(buildKeyboard(), index)
    }

    private fun toggleLanguage() {
        language = if (language == "EN") "FA" else "EN"
        numeric = false
        rebuild()
    }

    private fun keyView(value: String, special: Boolean): TextView {
        val p = palette()
        return TextView(this).apply {
            text = when {
                value == "space" -> if (language == "EN") "English" else "فارسی"
                value.length == 1 && value[0].isLetter() && caps && language == "EN" -> value.uppercase()
                else -> value
            }
            textSize = (if (value == "space" || value.length > 2) 12f else 19f) * keyScale
            setTextColor(if (special) p.accent else p.text)
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = rounded(if (special) blend(p.key, p.accent, .30f) else p.key, dp(10), p.accent)
            elevation = dp(if (special) 3 else 1).toFloat()
            isClickable = true
            isFocusable = true
            setOnClickListener {
                if (prefs.getBoolean("haptics", false)) it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                handleKey(value)
            }
        }
    }

    private fun handleKey(key: String) {
        val ic = currentInputConnection ?: return
        when (key) {
            "⌫" -> {
                val selected = ic.getSelectedText(0)
                if (!selected.isNullOrEmpty()) ic.commitText("", 1) else ic.deleteSurroundingText(1, 0)
            }
            "↵" -> {
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) ic.performEditorAction(action)
                else ic.commitText("\n", 1)
            }
            "⇧" -> { caps = !caps; rebuild() }
            "?123" -> { numeric = !numeric; rebuild() }
            "☻" -> ic.commitText("😊", 1)
            "space" -> ic.commitText(" ", 1)
            ",", "." -> ic.commitText(key, 1)
            else -> ic.commitText(if (language == "EN" && caps) key.uppercase() else key, 1)
        }
    }

    private fun action(text: String, onClick: () -> Unit) = TextView(this).apply {
        this.text = text; textSize = 13f; gravity = Gravity.CENTER
        setTextColor(Color.WHITE); background = rounded(palette().key, dp(8), palette().accent)
        setOnClickListener { onClick() }
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(color); gravity = Gravity.CENTER
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun rounded(color: Int, radius: Int, accent: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius.toFloat()
        setStroke(dp(1), Color.argb(55, Color.red(accent), Color.green(accent), Color.blue(accent)))
    }

    private fun blend(base: Int, tint: Int, ratio: Float): Int = Color.rgb(
        (Color.red(base) * (1 - ratio) + Color.red(tint) * ratio).toInt(),
        (Color.green(base) * (1 - ratio) + Color.green(tint) * ratio).toInt(),
        (Color.blue(base) * (1 - ratio) + Color.blue(tint) * ratio).toInt()
    )

    private fun weight(w: Float) = LinearLayout.LayoutParams(0, -1, w).apply { setMargins(dp(3), 0, dp(3), 0) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
