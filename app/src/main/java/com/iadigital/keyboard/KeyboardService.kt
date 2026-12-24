package com.iadigital.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class KeyboardService : InputMethodService() {
    private var language = "EN"
    private var caps = false
    private var root: LinearLayout? = null
    private val purple = Color.rgb(179, 136, 255)
    private val keyColor = Color.rgb(35, 34, 49)
    private val surface = Color.rgb(13, 13, 22)
    private val prefs by lazy { getSharedPreferences("keyboard_prefs", MODE_PRIVATE) }

    override fun onCreateInputView(): View {
        return buildKeyboard()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (info?.inputType?.and(android.text.InputType.TYPE_MASK_CLASS) == android.text.InputType.TYPE_CLASS_TEXT) {
            caps = info.let { it?.initialCapsMode != 0 } 
        }
        rebuild()
    }

    private fun buildKeyboard(): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(7), dp(6), dp(8))
            setBackgroundColor(surface)
        }
        root = panel
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        toolbar.addView(label("IA DIGITAL", 13f, purple, true), weight(1f))
        toolbar.addView(action(if (language == "EN") "EN · FA" else "FA · EN") { toggleLanguage() }, weight(1.1f))
        toolbar.addView(action("⚙") {
            val intent = android.content.Intent(this, SettingsActivity::class.java)
                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }, weight(.55f))
        panel.addView(toolbar, LinearLayout.LayoutParams(-1, dp(38)))
        val suggestions = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        listOf("•", "Offline keyboard", "•").forEach { suggestions.addView(label(it, 12f, Color.LTGRAY, false), weight(1f)) }
        panel.addView(suggestions, LinearLayout.LayoutParams(-1, dp(32)))

        val rows = if (language == "EN") {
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
        rows.forEachIndexed { index, keys ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            keys.forEach { key ->
                val v = keyView(key, special = key == "⇧" || key == "⌫")
                row.addView(v, LinearLayout.LayoutParams(0, dp(48), if (key == "⇧" || key == "⌫") 1.35f else 1f).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                })
            }
            panel.addView(row, LinearLayout.LayoutParams(-1, dp(54)))
        }
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("?123", ",", "☻", if (language == "EN") "English" else "فارسی", ".", "↵").forEach { key ->
            val v = keyView(key, special = key == "?123" || key == "↵")
            bottom.addView(v, LinearLayout.LayoutParams(0, dp(49), when (key) {
                "English", "فارسی" -> 3f
                "?123", "↵" -> 1.5f
                else -> 1f
            }).apply { setMargins(dp(2), dp(3), dp(2), dp(2)) })
        }
        panel.addView(bottom, LinearLayout.LayoutParams(-1, dp(54)))
        return panel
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
        rebuild()
    }

    private fun keyView(value: String, special: Boolean): TextView {
        return TextView(this).apply {
            text = when {
                value == "English" -> "EN"
                value == "فارسی" -> "FA"
                value.length == 1 && value[0].isLetter() && caps && language == "EN" -> value.uppercase()
                else -> value
            }
            textSize = if (value.length > 2) 13f else 19f
            setTextColor(if (special) purple else Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = rounded(if (special) Color.rgb(53, 43, 76) else keyColor, dp(8))
            isClickable = true
            isFocusable = true
            setOnClickListener { handleKey(value) }
        }
    }

    private fun handleKey(key: String) {
        val ic = currentInputConnection ?: return
        when (key) {
            "⌫" -> {
                val selected = ic.getSelectedText(0)
                if (!selected.isNullOrEmpty()) ic.commitText("", 1)
                else ic.deleteSurroundingText(1, 0)
            }
            "↵" -> {
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) ic.performEditorAction(action)
                else ic.commitText("\n", 1)
            }
            "⇧" -> { caps = !caps; rebuild() }
            "English", "فارسی" -> toggleLanguage()
            "?123" -> {
                ic.commitText(if (language == "EN") "123" else "۱۲۳", 1)
            }
            "☻" -> ic.commitText("😊", 1)
            "," , "." -> ic.commitText(key, 1)
            " " -> ic.commitText(" ", 1)
            else -> ic.commitText(if (language == "EN" && caps) key.uppercase() else key, 1)
        }
    }

    private fun action(text: String, onClick: () -> Unit) = TextView(this).apply {
        this.text = text
        textSize = 13f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        background = rounded(keyColor, dp(8))
        setOnClickListener { onClick() }
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
        setStroke(dp(1), Color.argb(35, 255, 255, 255))
    }

    private fun weight(w: Float) = LinearLayout.LayoutParams(0, -1, w).apply { setMargins(dp(3), 0, dp(3), 0) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
