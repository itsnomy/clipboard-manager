package com.pocketdev.clipboard_manager.util

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.pocketdev.clipboard_manager.model.BuiltInFont
import com.pocketdev.clipboard_manager.model.CustomFontInfo
import java.io.File

object FontHelper {

    fun getFontsDir(context: Context): File {
        val dir = File(context.filesDir, "fonts")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun listCustomFonts(context: Context): List<CustomFontInfo> {
        val dir = getFontsDir(context)
        return (dir.listFiles() ?: emptyArray())
            .filter { it.isFile && (it.name.endsWith(".ttf", true) || it.name.endsWith(".otf", true)) }
            .sortedBy { it.name.lowercase() }
            .map { file ->
                CustomFontInfo(
                    fileName = file.name,
                    displayName = file.name.substringBeforeLast('.')
                )
            }
    }

    fun importFont(context: Context, uri: Uri): CustomFontInfo? {
        val rawName = resolveFileName(context, uri) ?: "custom_font_${System.currentTimeMillis()}.ttf"
        val cleanName = rawName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val finalName = if (cleanName.endsWith(".ttf", true) || cleanName.endsWith(".otf", true)) {
            cleanName
        } else {
            "$cleanName.ttf"
        }

        val destFile = File(getFontsDir(context), finalName)
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            // Validate font file by creating an Android Typeface
            val tf = Typeface.createFromFile(destFile)
            if (tf == null) {
                destFile.delete()
                return null
            }
            CustomFontInfo(
                fileName = destFile.name,
                displayName = destFile.name.substringBeforeLast('.')
            )
        } catch (_: Exception) {
            if (destFile.exists()) destFile.delete()
            null
        }
    }

    fun deleteCustomFont(context: Context, fileName: String): Boolean {
        val file = File(getFontsDir(context), fileName)
        return file.exists() && file.delete()
    }

    @OptIn(ExperimentalTextApi::class)
    fun resolveFontFamily(context: Context, option: BuiltInFont, customFileName: String?): FontFamily {
        return when (option) {
            BuiltInFont.SYSTEM -> FontFamily.Default
            BuiltInFont.SANS_SERIF -> FontFamily.SansSerif
            BuiltInFont.SERIF -> FontFamily.Serif
            BuiltInFont.MONOSPACE -> FontFamily.Monospace
            BuiltInFont.CUSTOM -> {
                if (customFileName.isNullOrBlank()) {
                    FontFamily.Default
                } else {
                    val file = File(getFontsDir(context), customFileName)
                    if (file.exists()) {
                        try {
                            FontFamily(Font(file = file, weight = FontWeight.Normal))
                        } catch (_: Exception) {
                            FontFamily.Default
                        }
                    } else {
                        FontFamily.Default
                    }
                }
            }
        }
    }

    private fun resolveFileName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        } catch (_: Exception) {
            null
        }
    }
}
