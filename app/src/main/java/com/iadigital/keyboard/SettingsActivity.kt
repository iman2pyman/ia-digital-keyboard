package com.iadigital.keyboard

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : Activity() {
    private val bg = Color.rgb(9, 9, 16)
    private val accent = Color.rgb(179, 136, 255)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("keyboard_prefs", Context.MODE_PRIVATE)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 34, 24, 24)
            setBackgroundColor(bg)
        }
        page.addView(text("IA Digital Keyboard", 26f, Color.WHITE, true))
        page.addView(text("Professional Persian · English keyboard", 14f, accent, false))
        page.addView(text("FREE  •  NO ADS  •  OFFLINE FIRST", 12f, Color.LTGRAY, true))
        page.addView(spacer())
        page.addView(button("Enable keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        page.addView(button("Select keyboard") {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })
        page.addView(spacer())
        page.addView(text("Keyboard preferences", 19f, Color.WHITE, true))
        page.addView(text("The first release uses a deep-black surface and purple accent. More visual controls are being added in upcoming milestones.", 14f, Color.LTGRAY, false))
        page.addView(button(if (prefs.getBoolean("haptics", false)) "Vibration: ON" else "Vibration: OFF") {
            val next = !prefs.getBoolean("haptics", false)
            prefs.edit().putBoolean("haptics", next).apply()
            (it as Button).text = if (next) "Vibration: ON" else "Vibration: OFF"
        })
        page.addView(button(if (prefs.getBoolean("number_row", false)) "Number row: ON" else "Number row: OFF") {
            val next = !prefs.getBoolean("number_row", false)
            prefs.edit().putBoolean("number_row", next).apply()
            (it as Button).text = if (next) "Number row: ON" else "Number row: OFF"
        })
        page.addView(spacer())
        page.addView(text("Privacy promise", 18f, accent, true))
        page.addView(text("Typed text stays on your device. This app does not request Internet access and does not collect keystrokes.", 14f, Color.WHITE, false))
        setContentView(page)
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        setPadding(0, 8, 0, 8)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }
    private fun button(value: String, click: (android.view.View) -> Unit) = Button(this).apply {
        text = value
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply { setColor(Color.rgb(42, 34, 60)); cornerRadius = 18f; setStroke(1, accent) }
        setOnClickListener { click(it) }
        val p = LinearLayout.LayoutParams(-1, 58).apply { topMargin = 10 }
        layoutParams = p
    }
    private fun spacer() = TextView(this).apply { height = 20 }
}
