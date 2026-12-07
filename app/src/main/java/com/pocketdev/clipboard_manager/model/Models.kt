package com.pocketdev.clipboard_manager.model

import java.util.UUID

enum class ItemType(val key: String) {
    CLIP("clip"),
    NOTE("note");

    companion object {
        fun fromKey(key: String?): ItemType = values().firstOrNull { it.key == key } ?: CLIP
    }
}

data class NoteImage(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class ClipItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val type: ItemType = ItemType.CLIP,
    val folder: String = "",
    val detectedUrls: List<String> = emptyList(),
    val images: List<NoteImage> = emptyList(),
    val isLocked: Boolean = false,
    val isHidden: Boolean = false,
    val isDraft: Boolean = false,
    val isDeleted: Boolean = false,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null
) {
    val hasLinks: Boolean get() = detectedUrls.isNotEmpty()
    val hasImages: Boolean get() = images.isNotEmpty()
}

enum class AppSection {
    ALL,
    CLIPS,
    NOTES,
    LINKS,
    HIDDEN,
    RECYCLE_BIN,
    SETTINGS
}

enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean) {
    ENGLISH("en", "English", false),
    URDU("ur", "اردو", true),
    HINDI("hi", "हिन्दी", false),
    CHINESE("zh", "中文", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            values().firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class AppTheme(val key: String) {
    INDIGO("indigo"),
    EMERALD("emerald"),
    OCEAN("ocean"),
    SUNSET("sunset"),
    CRIMSON("crimson"),
    MIDNIGHT("midnight");

    companion object {
        fun fromKey(key: String?): AppTheme =
            values().firstOrNull { it.key == key } ?: INDIGO
    }
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            values().firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class BuiltInFont(val key: String) {
    SYSTEM("system"),
    SANS_SERIF("sans"),
    SERIF("serif"),
    MONOSPACE("mono"),
    CUSTOM("custom");

    companion object {
        fun fromKey(key: String?): BuiltInFont =
            values().firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class SortOrder(val key: String) {
    NEWEST_FIRST("newest"),
    OLDEST_FIRST("oldest"),
    TITLE_ASC("title_asc");

    companion object {
        fun fromKey(key: String?): SortOrder =
            values().firstOrNull { it.key == key } ?: NEWEST_FIRST
    }
}

data class CustomFontInfo(
    val fileName: String,
    val displayName: String
)

data class AppSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val hasSelectedLanguage: Boolean = false,
    val theme: AppTheme = AppTheme.INDIGO,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val clipFontSizeSp: Float = 15f,
    val fontOption: BuiltInFont = BuiltInFont.SYSTEM,
    val customFontFileName: String? = null,
    val autoCaptureClipboard: Boolean = true,
    val sortOrder: SortOrder = SortOrder.NEWEST_FIRST,
    val hasPinConfigured: Boolean = false
)
