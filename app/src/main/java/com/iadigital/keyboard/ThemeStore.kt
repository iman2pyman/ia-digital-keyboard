package com.iadigital.keyboard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Persistent local library for user-imported IA Digital themes. */
object ThemeStore {
    private const val PREFS = "keyboard_prefs"
    private const val KEY = "custom_iathemes"

    fun all(context: Context): List<IathemeDocument> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val array = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                runCatching { fromJson(item) }.getOrNull()?.let(::add)
            }
        }
    }

    fun save(context: Context, theme: IathemeDocument) {
        val themes = all(context).filterNot { it.id == theme.id }.toMutableList()
        themes.add(theme.copy(backgroundImage = null))
        val array = JSONArray()
        themes.forEach { array.put(toJson(it)) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, array.toString()).apply()
    }

    fun delete(context: Context, id: String) {
        val array = JSONArray()
        all(context).filterNot { it.id == id }.forEach { array.put(toJson(it)) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, array.toString()).apply()
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getString("keyboard_theme", null) == id) {
            prefs.edit().putString("keyboard_theme", "amoled").apply()
        }
    }

    private fun toJson(theme: IathemeDocument) = JSONObject().apply {
        put("id", theme.id); put("name", theme.name)
        put("background", theme.background); put("surface", theme.surface)
        put("key", theme.key); put("accent", theme.accent); put("text", theme.text)
        put("specialKey", theme.specialKey); put("keyShape", theme.keyShape); put("glow", theme.glow)
    }

    private fun fromJson(json: JSONObject) = IathemeDocument(
        id = json.getString("id"), name = json.getString("name"),
        background = json.getString("background"), surface = json.getString("surface"),
        key = json.getString("key"), accent = json.getString("accent"),
        text = json.getString("text"), specialKey = json.getString("specialKey"),
        keyShape = json.getString("keyShape"), glow = json.optBoolean("glow", false)
    )
}
