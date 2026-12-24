package com.iadigital.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.provider.Settings
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.materialswitch.MaterialSwitch

class SettingsActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("keyboard_prefs", Context.MODE_PRIVATE) }
    private val bg = Color.rgb(9, 8, 18)
    private val surface = Color.rgb(20, 18, 33)
    private val surfaceVariant = Color.rgb(33, 28, 50)
    private val foregroundColor = Color.rgb(245, 240, 255)
    private val muted = Color.rgb(174, 164, 194)
    private var preview: LinearLayout? = null
    private var previewCard: MaterialCardView? = null
    private var imageUri: Uri? = null
    private var themeButtons = mutableListOf<MaterialButton>()
    private lateinit var sizeValue: TextView
    private lateinit var heightValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imageUri = prefs.getString("keyboard_bg_uri", null)?.let { runCatching { Uri.parse(it) }.getOrNull() }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(30))
            setBackgroundColor(bg)
        }
        content.addView(text("IA DIGITAL", 12f, colorForTheme("secondary"), true))
        content.addView(text("Keyboard", 32f, foregroundColor, true).apply { setPadding(0, dp(4), 0, dp(2)) })
        content.addView(text("Make your keyboard feel like yours.", 14f, muted, false))

        val hero = card()
        val heroBody = column(18)
        heroBody.addView(text("A calmer way to type", 20f, foregroundColor, true))
        heroBody.addView(text("Persian + English · Offline · Free · No ads", 13f, muted, false))
        heroBody.addView(MaterialButton(this).apply {
            text = "Enable keyboard"
            cornerRadius = dp(15)
            backgroundTintList = ColorStateList.valueOf(colorForTheme("primary"))
            setTextColor(Color.rgb(34, 20, 56))
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        heroBody.addView(MaterialButton(this).apply {
            text = "Choose IA Digital Keyboard"
            cornerRadius = dp(15)
            backgroundTintList = ColorStateList.valueOf(surfaceVariant)
            setTextColor(foregroundColor)
            setOnClickListener { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }
        })
        hero.addView(heroBody)
        content.addView(hero, margins(20, 22))

        content.addView(section("Live keyboard preview"))
        previewCard = card()
        preview = column(8).apply {
            setPadding(dp(8), dp(10), dp(8), dp(10))
            minimumHeight = dp(166)
        }
        previewCard!!.addView(preview)
        content.addView(previewCard, margins(8, 20))
        refreshPreview()

        content.addView(section("Choose a theme"))
        val themeCard = card()
        val themeColumn = column(8)
        val themeGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        ThemeCatalog.all.chunked(3).forEach { group ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            group.forEach { theme ->
                val button = MaterialButton(this).apply {
                    isAllCaps = false
                    cornerRadius = dp(14)
                    text = theme.name
                    setOnClickListener {
                        prefs.edit().putString("keyboard_theme", theme.id).apply()
                        updateThemeButtons()
                        refreshPreview()
                    }
                    setOnLongClickListener {
                        val favorites = prefs.getStringSet("favorite_themes", emptySet())?.toMutableSet() ?: mutableSetOf()
                        if (!favorites.add(theme.id)) favorites.remove(theme.id)
                        prefs.edit().putStringSet("favorite_themes", favorites).apply()
                        updateThemeButtons()
                        true
                    }
                }
                themeButtons.add(button)
                row.addView(button, LinearLayout.LayoutParams(0, dp(46), 1f).apply {
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                })
            }
            repeat(3 - group.size) { row.addView(View(this), LinearLayout.LayoutParams(0, dp(46), 1f)) }
            themeGrid.addView(row)
        }
        themeColumn.addView(themeGrid)
        themeColumn.addView(text("Tap to apply a theme. Long-press to save or remove it from favorites.", 12f, muted, false))
        themeCard.addView(themeColumn)
        content.addView(themeCard, margins(8, 20))
        updateThemeButtons()

        content.addView(section("Keyboard background"))
        val backgroundCard = card()
        val backgroundBody = column(10)
        backgroundBody.addView(text("Use one of your own pictures as the keyboard background.", 13f, muted, false))
        backgroundBody.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(MaterialButton(this@SettingsActivity).apply {
                text = "Choose image"
                cornerRadius = dp(14)
                setOnClickListener { openImagePicker() }
            }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(0, 0, dp(5), 0) })
            addView(MaterialButton(this@SettingsActivity).apply {
                text = "Remove"
                cornerRadius = dp(14)
                backgroundTintList = ColorStateList.valueOf(surfaceVariant)
                setTextColor(foregroundColor)
                setOnClickListener {
                    prefs.edit().remove("keyboard_bg_uri").apply()
                    imageUri = null
                    refreshPreview()
                }
            }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(5), 0, 0, 0) })
        })
        backgroundCard.addView(backgroundBody)
        content.addView(backgroundCard, margins(8, 20))

        content.addView(section("Key size and height"))
        val dimensions = card()
        val dimensionBody = column(8)
        sizeValue = text("", 13f, colorForTheme("secondary"), true)
        heightValue = text("", 13f, colorForTheme("secondary"), true)
        dimensionBody.addView(sizeValue)
        dimensionBody.addView(seekBar(80, 120, prefs.getInt("key_size", 100)) {
            prefs.edit().putInt("key_size", it).apply()
            sizeValue.text = "Key size  ·  $it%"
            refreshPreview()
        })
        dimensionBody.addView(heightValue)
        dimensionBody.addView(seekBar(40, 66, prefs.getInt("key_height", 48)) {
            prefs.edit().putInt("key_height", it).apply()
            heightValue.text = "Key height  ·  $it dp"
            refreshPreview()
        })
        sizeValue.text = "Key size  ·  ${prefs.getInt("key_size", 100)}%"
        heightValue.text = "Key height  ·  ${prefs.getInt("key_height", 48)} dp"
        dimensions.addView(dimensionBody)
        content.addView(dimensions, margins(8, 20))

        content.addView(section("Typing preferences"))
        val options = card()
        val optionColumn = column(8)
        optionColumn.addView(settingSwitch("Number row", "Keep digits visible above the letters", prefs.getBoolean("number_row", false)) {
            prefs.edit().putBoolean("number_row", it).apply()
        })
        optionColumn.addView(divider())
        optionColumn.addView(settingSwitch("Key vibration", "A subtle haptic response when typing", prefs.getBoolean("haptics", false)) {
            prefs.edit().putBoolean("haptics", it).apply()
        })
        options.addView(optionColumn)
        content.addView(options, margins(8, 20))

        content.addView(section("Privacy by design"))
        val privacy = card()
        val privacyBody = column(8)
        privacyBody.addView(text("◈  Your words stay yours", 17f, colorForTheme("secondary"), true))
        privacyBody.addView(text(getString(R.string.privacy_body), 14f, muted, false))
        privacy.addView(privacyBody)
        content.addView(privacy, margins(8, 18))
        content.addView(text("IA DIGITAL  •  FREE  •  NO ADS", 11f, muted, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(22), 0, dp(8))
        })

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(bg)
            addView(content)
        })
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, 741)
    }

    @Deprecated("Deprecated in Android but retained for broad API compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 741 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            imageUri = uri
            prefs.edit().putString("keyboard_bg_uri", uri.toString()).apply()
            refreshPreview()
        }
    }

    private fun refreshPreview() {
        val host = preview ?: return
        host.removeAllViews()
        val palette = palette()
        val height = prefs.getInt("key_height", 48).coerceIn(40, 66)
        val scale = prefs.getInt("key_size", 100).coerceIn(80, 120) / 100f
        val image = imageUri
        if (image != null) {
            try {
                val input = contentResolver.openInputStream(image)
                val drawable = input?.use { android.graphics.drawable.Drawable.createFromStream(it, null) }
                if (drawable != null) {
                    host.background = drawable.mutate().apply { alpha = 115 }
                } else host.setBackgroundColor(palette.first)
            } catch (_: Exception) { host.setBackgroundColor(palette.first) }
        } else host.setBackgroundColor(palette.first)

        host.addView(TextView(this).apply {
            text = "IA DIGITAL     EN · FA"
            textSize = 11f
            setTextColor(palette.third)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(27)))
        listOf("q w e r t y u i o p", "a s d f g h j k l", "⇧  z x c v b n m  ⌫").forEach { rowText ->
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
            rowText.split(" ").filter { it.isNotBlank() }.forEach { key ->
                val keyView = TextView(this).apply {
                    text = key
                    gravity = Gravity.CENTER
                    textSize = 14f * scale
                    setTextColor(foregroundColor)
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(palette.second)
                        cornerRadius = dp(8).toFloat()
                        setStroke(dp(1), Color.argb(55, Color.red(palette.third), Color.green(palette.third), Color.blue(palette.third)))
                    }
                }
                row.addView(keyView, LinearLayout.LayoutParams(0, dp(height), 1f).apply { setMargins(dp(2), dp(2), dp(2), dp(2)) })
            }
            host.addView(row)
        }
        val bottom = TextView(this).apply {
            text = "?123       English       ↵"
            gravity = Gravity.CENTER
            textSize = 12f
            setTextColor(palette.third)
        }
        host.addView(bottom, LinearLayout.LayoutParams(-1, dp((height * .8f).toInt())))
    }

    private fun updateThemeButtons() {
        val selected = prefs.getString("keyboard_theme", "amoled")
        val favorites = prefs.getStringSet("favorite_themes", emptySet()) ?: emptySet()
        themeButtons.forEachIndexed { index, button ->
            val theme = ThemeCatalog.all[index]
            val active = theme.id == selected
            button.text = theme.name + if (theme.id in favorites) "  ♥" else ""
            button.backgroundTintList = ColorStateList.valueOf(if (active) theme.accent else surfaceVariant)
            button.setTextColor(if (active) Color.rgb(24, 20, 34) else foregroundColor)
        }
    }

    private fun palette(): Triple<Int, Int, Int> {
        val theme = ThemeCatalog.get(prefs.getString("keyboard_theme", "amoled"))
        return Triple(theme.background, theme.key, theme.accent)
    }

    private fun colorForTheme(which: String): Int = when (which) {
        "secondary" -> palette().third
        else -> palette().third
    }

    private fun seekBar(min: Int, max: Int, initial: Int, changed: (Int) -> Unit) = SeekBar(this).apply {
        this.max = max - min
        progress = (initial - min).coerceIn(0, max - min)
        progressTintList = ColorStateList.valueOf(palette().third)
        thumbTintList = ColorStateList.valueOf(palette().third)
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { if (fromUser) changed(progress + min) }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun settingSwitch(title: String, subtitle: String, checked: Boolean, onChanged: (Boolean) -> Unit): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(10), 0, dp(10)) }
        val texts = column(2)
        texts.addView(text(title, 16f, foregroundColor, false))
        texts.addView(text(subtitle, 12f, muted, false))
        row.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(MaterialSwitch(this).apply { isChecked = checked; setOnCheckedChangeListener { _, value -> onChanged(value) } })
        return row
    }

    private fun section(value: String) = text(value, 18f, foregroundColor, true).apply { setPadding(0, dp(2), 0, dp(2)) }
    private fun text(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }
    private fun card() = MaterialCardView(this).apply {
        radius = dp(20).toFloat()
        setCardBackgroundColor(surface)
        strokeColor = Color.rgb(54, 46, 70)
        strokeWidth = dp(1)
        useCompatPadding = false
    }
    private fun column(padding: Int) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(padding), dp(padding), dp(padding), dp(padding))
    }
    private fun divider() = View(this).apply { setBackgroundColor(Color.rgb(54, 46, 70)); layoutParams = LinearLayout.LayoutParams(-1, dp(1)) }
    private fun margins(top: Int, bottom: Int) = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top); bottomMargin = dp(bottom) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
