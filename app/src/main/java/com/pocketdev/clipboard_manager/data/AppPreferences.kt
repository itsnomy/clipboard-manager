package com.pocketdev.clipboard_manager.data

import android.content.Context
import android.content.SharedPreferences
import com.pocketdev.clipboard_manager.model.AppLanguage
import com.pocketdev.clipboard_manager.model.AppSettings
import com.pocketdev.clipboard_manager.model.AppTheme
import com.pocketdev.clipboard_manager.model.BuiltInFont
import com.pocketdev.clipboard_manager.model.SortOrder
import com.pocketdev.clipboard_manager.model.ThemeMode
import org.json.JSONObject

class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("clipboard_manager_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        return AppSettings(
            language = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)),
            hasSelectedLanguage = prefs.getBoolean(KEY_LANGUAGE_SELECTED, false),
            theme = AppTheme.fromKey(prefs.getString(KEY_THEME, AppTheme.INDIGO.key)),
            themeMode = ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key)),
            clipFontSizeSp = prefs.getFloat(KEY_CLIP_FONT_SIZE, 15f).coerceIn(12f, 26f),
            fontOption = BuiltInFont.fromKey(prefs.getString(KEY_FONT_OPTION, BuiltInFont.SYSTEM.key)),
            customFontFileName = prefs.getString(KEY_CUSTOM_FONT_FILE, null),
            autoCaptureClipboard = prefs.getBoolean(KEY_AUTO_CAPTURE, true),
            sortOrder = SortOrder.fromKey(prefs.getString(KEY_SORT_ORDER, SortOrder.NEWEST_FIRST.key)),
            hasPinConfigured = !prefs.getString(KEY_PIN_HASH, null).isNullOrEmpty()
        )
    }

    fun setLanguage(language: AppLanguage, markSelected: Boolean = true) {
        prefs.edit()
            .putString(KEY_LANGUAGE, language.code)
            .apply {
                if (markSelected) putBoolean(KEY_LANGUAGE_SELECTED, true)
            }
            .apply()
    }

    fun setTheme(theme: AppTheme) {
        prefs.edit().putString(KEY_THEME, theme.key).apply()
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.key).apply()
    }

    fun setClipFontSize(sizeSp: Float) {
        prefs.edit().putFloat(KEY_CLIP_FONT_SIZE, sizeSp.coerceIn(12f, 26f)).apply()
    }

    fun setFont(option: BuiltInFont, customFileName: String? = null) {
        prefs.edit()
            .putString(KEY_FONT_OPTION, option.key)
            .putString(KEY_CUSTOM_FONT_FILE, customFileName)
            .apply()
    }

    fun setAutoCapture(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_CAPTURE, enabled).apply()
    }

    fun setSortOrder(order: SortOrder) {
        prefs.edit().putString(KEY_SORT_ORDER, order.key).apply()
    }

    fun getPinHash(): String? = prefs.getString(KEY_PIN_HASH, null)
    fun getPinSalt(): String? = prefs.getString(KEY_PIN_SALT, null)

    fun savePin(hash: String, salt: String) {
        prefs.edit()
            .putString(KEY_PIN_HASH, hash)
            .putString(KEY_PIN_SALT, salt)
            .apply()
    }

    fun clearPin() {
        prefs.edit()
            .remove(KEY_PIN_HASH)
            .remove(KEY_PIN_SALT)
            .apply()
    }

    fun getLastCapturedClipboardHash(): String? = prefs.getString(KEY_LAST_CLIP_HASH, null)

    fun setLastCapturedClipboardHash(hash: String) {
        prefs.edit().putString(KEY_LAST_CLIP_HASH, hash).apply()
    }

    fun exportToJson(): JSONObject {
        val s = loadSettings()
        return JSONObject().apply {
            put("language", s.language.code)
            put("hasSelectedLanguage", s.hasSelectedLanguage)
            put("theme", s.theme.key)
            put("themeMode", s.themeMode.key)
            put("clipFontSizeSp", s.clipFontSizeSp.toDouble())
            put("fontOption", s.fontOption.key)
            put("customFontFileName", s.customFontFileName ?: "")
            put("autoCaptureClipboard", s.autoCaptureClipboard)
            put("sortOrder", s.sortOrder.key)
            getPinHash()?.let { put("pinHash", it) }
            getPinSalt()?.let { put("pinSalt", it) }
        }
    }

    fun restoreFromJson(json: JSONObject) {
        val editor = prefs.edit()
        if (json.has("language")) editor.putString(KEY_LANGUAGE, json.optString("language", AppLanguage.ENGLISH.code))
        if (json.has("hasSelectedLanguage")) editor.putBoolean(KEY_LANGUAGE_SELECTED, json.optBoolean("hasSelectedLanguage", true))
        if (json.has("theme")) editor.putString(KEY_THEME, json.optString("theme", AppTheme.INDIGO.key))
        if (json.has("themeMode")) editor.putString(KEY_THEME_MODE, json.optString("themeMode", ThemeMode.SYSTEM.key))
        if (json.has("clipFontSizeSp")) editor.putFloat(KEY_CLIP_FONT_SIZE, json.optDouble("clipFontSizeSp", 15.0).toFloat().coerceIn(12f, 26f))
        if (json.has("fontOption")) editor.putString(KEY_FONT_OPTION, json.optString("fontOption", BuiltInFont.SYSTEM.key))
        if (json.has("customFontFileName")) {
            val file = json.optString("customFontFileName", "")
            if (file.isNotEmpty()) editor.putString(KEY_CUSTOM_FONT_FILE, file) else editor.remove(KEY_CUSTOM_FONT_FILE)
        }
        if (json.has("autoCaptureClipboard")) editor.putBoolean(KEY_AUTO_CAPTURE, json.optBoolean("autoCaptureClipboard", true))
        if (json.has("sortOrder")) editor.putString(KEY_SORT_ORDER, json.optString("sortOrder", SortOrder.NEWEST_FIRST.key))
        val pinHash = json.optString("pinHash", "")
        val pinSalt = json.optString("pinSalt", "")
        if (pinHash.isNotEmpty() && pinSalt.isNotEmpty()) {
            editor.putString(KEY_PIN_HASH, pinHash)
            editor.putString(KEY_PIN_SALT, pinSalt)
        }
        editor.apply()
    }

    companion object {
        private const val KEY_LANGUAGE = "language"
        private const val KEY_LANGUAGE_SELECTED = "language_selected"
        private const val KEY_THEME = "theme"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_CLIP_FONT_SIZE = "clip_font_size"
        private const val KEY_FONT_OPTION = "font_option"
        private const val KEY_CUSTOM_FONT_FILE = "custom_font_file"
        private const val KEY_AUTO_CAPTURE = "auto_capture"
        private const val KEY_SORT_ORDER = "sort_order"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_LAST_CLIP_HASH = "last_clip_hash"
    }
}
