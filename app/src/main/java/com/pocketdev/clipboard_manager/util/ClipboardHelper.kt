package com.pocketdev.clipboard_manager.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.pocketdev.clipboard_manager.model.ClipItem
import java.io.File

object ClipboardHelper {

    fun readSystemClipboardText(context: Context): String? {
        return try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
            if (!cm.hasPrimaryClip()) return null
            val clip = cm.primaryClip ?: return null
            if (clip.itemCount <= 0) return null
            val text = clip.getItemAt(0).coerceToText(context)?.toString()
            if (text.isNullOrBlank()) null else text
        } catch (_: Exception) {
            null
        }
    }

    fun copyToSystemClipboard(context: Context, text: String, label: String = "Clipboard Manager"): Boolean {
        return try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
            cm.setPrimaryClip(ClipData.newPlainText(label, text))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareItem(context: Context, item: ClipItem) {
        val shareText = buildString {
            if (item.title.isNotBlank()) {
                append(item.title)
                if (item.content.isNotBlank()) append("\n\n")
            }
            append(item.content)
            if (item.images.isNotEmpty()) {
                val descriptions = item.images.mapIndexedNotNull { index, img ->
                    if (img.description.isNotBlank()) "[${index + 1}] ${img.description}" else null
                }
                if (descriptions.isNotEmpty()) {
                    append("\n\n")
                    append(descriptions.joinToString("\n"))
                }
            }
        }.trim()

        val imageFiles = item.images.mapNotNull { img ->
            val file = ImageHelper.getImageFile(context, img.fileName)
            if (file.exists()) file else null
        }

        if (imageFiles.isEmpty()) {
            shareTextOnly(context, shareText, item.title)
            return
        }

        val uris = ArrayList<Uri>(imageFiles.mapNotNull { file ->
            try {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } catch (_: Exception) {
                null
            }
        })

        if (uris.isEmpty()) {
            shareTextOnly(context, shareText, item.title)
            return
        }

        val intent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, uris.first())
                if (shareText.isNotBlank()) putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/*"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                if (shareText.isNotBlank()) putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        context.startActivity(Intent.createChooser(intent, item.title.ifBlank { null }))
    }

    fun shareTextOnly(context: Context, text: String, subject: String = "") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            if (subject.isNotBlank()) putExtra(Intent.EXTRA_SUBJECT, subject)
        }
        context.startActivity(Intent.createChooser(intent, null))
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, null))
    }
}
