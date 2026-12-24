package com.iadigital.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.materialswitch.MaterialSwitch

class SettingsActivity : Activity() {
    private val backgroundColor = Color.rgb(9, 8, 18)
    private val surfaceColor = Color.rgb(20, 18, 33)
    private val surfaceVariant = Color.rgb(33, 28, 50)
    private val primary = Color.rgb(185, 154, 255)
    private val secondary = Color.rgb(112, 225, 209)
    private val onSurface = Color.rgb(245, 240, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("keyboard_prefs", Context.MODE_PRIVATE)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
            setBackgroundColor(backgroundColor)
        }

        val brand = TextView(this).apply {
            text = "IA DIGITAL"
            textSize = 12f
            letterSpacing = .22f
            setTextColor(secondary)
        }
        content.addView(brand)
        content.addView(TextView(this).apply {
            text = "Keyboard"
            textSize = 32f
            setTextColor(onSurface)
            setPadding(0, dp(4), 0, dp(2))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        content.addView(TextView(this).apply {
            text = getString(R.string.tagline)
            textSize = 14f
            setTextColor(Color.rgb(185, 177, 205))
        })

        val hero = MaterialCardView(this).apply {
            radius = dp(24).toFloat()
            cardBackgroundColor = surfaceVariant
            strokeColor = Color.rgb(83, 67, 111)
            strokeWidth = dp(1)
            useCompatPadding = false
        }
        val heroContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
        }
        heroContent.addView(TextView(this).apply {
            text = "✦"
            textSize = 28f
            setTextColor(primary)
        })
        heroContent.addView(TextView(this).apply {
            text = "A calmer way to type"
            textSize = 20f
            setTextColor(onSurface)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        heroContent.addView(TextView(this).apply {
            text = "A focused Persian + English keyboard, wrapped in a deep AMOLED look with a soft violet glow."
            textSize = 14f
            setTextColor(Color.rgb(210, 202, 226))
            setPadding(0, dp(6), 0, dp(12))
        })
        heroContent.addView(MaterialButton(this).apply {
            text = "Enable keyboard"
            cornerRadius = dp(16)
            backgroundTintList = android.content.res.ColorStateList.valueOf(primary)
            setTextColor(Color.rgb(34, 20, 56))
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        heroContent.addView(MaterialButton(this).apply {
            text = "Choose IA Digital Keyboard"
            cornerRadius = dp(16)
            backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(57, 47, 78))
            setTextColor(onSurface)
            setOnClickListener {
                (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
        })
        hero.addView(heroContent)
        content.addView(hero, marginParams(top = 22, bottom = 22))

        content.addView(sectionTitle("Personalize your keyboard"))
        val options = MaterialCardView(this).apply {
            radius = dp(20).toFloat()
            cardBackgroundColor = surfaceColor
            strokeColor = Color.rgb(54, 46, 70)
            strokeWidth = dp(1)
        }
        val optionColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        optionColumn.addView(settingSwitch(
            "Number row",
            "Keep digits visible above the letters",
            prefs.getBoolean("number_row", false)
        ) { prefs.edit().putBoolean("number_row", it).apply() })
        optionColumn.addView(divider())
        optionColumn.addView(settingSwitch(
            "Key vibration",
            "A subtle haptic response when typing",
            prefs.getBoolean("haptics", false)
        ) { prefs.edit().putBoolean("haptics", it).apply() })
        options.addView(optionColumn)
        content.addView(options, marginParams(top = 10, bottom = 22))

        content.addView(sectionTitle("Privacy by design"))
        val privacy = MaterialCardView(this).apply {
            radius = dp(20).toFloat()
            cardBackgroundColor = surfaceColor
            strokeColor = Color.rgb(54, 46, 70)
            strokeWidth = dp(1)
        }
        val privacyContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(18))
        }
        privacyContent.addView(TextView(this).apply {
            text = "◈  Your words stay yours"
            textSize = 17f
            setTextColor(secondary)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        privacyContent.addView(TextView(this).apply {
            text = getString(R.string.privacy_body)
            textSize = 14f
            setTextColor(Color.rgb(210, 202, 226))
            setPadding(0, dp(8), 0, 0)
        })
        privacy.addView(privacyContent)
        content.addView(privacy, marginParams(top = 10))

        content.addView(TextView(this).apply {
            text = "IA DIGITAL  •  FREE  •  NO ADS"
            textSize = 11f
            letterSpacing = .12f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(139, 128, 161))
            setPadding(0, dp(26), 0, dp(8))
        })

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(backgroundColor)
            addView(content)
        }
        setContentView(scroll)
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 18f
        setTextColor(onSurface)
        setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    private fun settingSwitch(
        title: String,
        subtitle: String,
        checked: Boolean,
        onChanged: (Boolean) -> Unit
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(12))
        }
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        texts.addView(TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(onSurface)
        })
        texts.addView(TextView(this).apply {
            text = subtitle
            textSize = 12f
            setTextColor(Color.rgb(164, 155, 183))
            setPadding(0, dp(3), 0, 0)
        })
        row.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(MaterialSwitch(this).apply {
            isChecked = checked
            thumbTintList = android.content.res.ColorStateList.valueOf(if (checked) primary else Color.LTGRAY)
            setOnCheckedChangeListener { _, value -> onChanged(value) }
        })
        return row
    }

    private fun divider() = View(this).apply {
        setBackgroundColor(Color.rgb(54, 46, 70))
        layoutParams = LinearLayout.LayoutParams(-1, dp(1))
    }

    private fun marginParams(top: Int = 0, bottom: Int = 0) =
        LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
