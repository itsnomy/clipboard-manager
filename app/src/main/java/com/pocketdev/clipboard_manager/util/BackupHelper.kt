package com.pocketdev.clipboard_manager.util

import android.content.Context
import android.net.Uri
import com.pocketdev.clipboard_manager.data.AppPreferences
import com.pocketdev.clipboard_manager.data.ClipboardDatabase
import com.pocketdev.clipboard_manager.model.ClipItem
import com.pocketdev.clipboard_manager.model.ItemType
import com.pocketdev.clipboard_manager.model.NoteImage
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class RestoreResult(
    val restoredItemsCount: Int,
    val restoredImagesCount: Int,
    val restoredFontsCount: Int
)

object BackupHelper {

    private const val BACKUP_JSON_ENTRY = "backup.json"
    private const val IMAGES_PREFIX = "images/"
    private const val FONTS_PREFIX = "fonts/"

    fun exportBackupToUri(
        context: Context,
        uri: Uri,
        items: List<ClipItem>,
        prefs: AppPreferences
    ): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { os ->
                ZipOutputStream(BufferedOutputStream(os)).use { zos ->
                    val rootJson = JSONObject().apply {
                        put("version", 1)
                        put("exportedAt", System.currentTimeMillis())
                        put("settings", prefs.exportToJson())
                        put("items", itemsToJsonArray(items))
                    }
                    zos.putNextEntry(ZipEntry(BACKUP_JSON_ENTRY))
                    zos.write(rootJson.toString(2).toByteArray(Charsets.UTF_8))
                    zos.closeEntry()

                    // Export all referenced images (and any in images dir)
                    val imagesDir = ImageHelper.getImagesDir(context)
                    imagesDir.listFiles()?.forEach { file ->
                        if (file.isFile) {
                            zos.putNextEntry(ZipEntry("$IMAGES_PREFIX${file.name}"))
                            file.inputStream().use { it.copyTo(zos) }
                            zos.closeEntry()
                        }
                    }

                    // Export custom fonts
                    val fontsDir = FontHelper.getFontsDir(context)
                    fontsDir.listFiles()?.forEach { file ->
                        if (file.isFile) {
                            zos.putNextEntry(ZipEntry("$FONTS_PREFIX${file.name}"))
                            file.inputStream().use { it.copyTo(zos) }
                            zos.closeEntry()
                        }
                    }
                }
            } ?: return false
            true
        } catch (_: Exception) {
            false
        }
    }

    fun restoreBackupFromUri(
        context: Context,
        uri: Uri,
        db: ClipboardDatabase,
        prefs: AppPreferences,
        replaceExisting: Boolean
    ): RestoreResult? {
        return try {
            var jsonContent: String? = null
            var restoredImages = 0
            var restoredFonts = 0

            val imagesDir = ImageHelper.getImagesDir(context)
            val fontsDir = FontHelper.getFontsDir(context)

            if (replaceExisting) {
                imagesDir.listFiles()?.forEach { if (it.isFile) it.delete() }
            }

            context.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(BufferedInputStream(input)).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val name = entry.name
                        if (!entry.isDirectory) {
                            when {
                                name == BACKUP_JSON_ENTRY -> {
                                    jsonContent = zis.readBytes().toString(Charsets.UTF_8)
                                }
                                name.startsWith(IMAGES_PREFIX) -> {
                                    val fileName = File(name).name
                                    if (fileName.isNotBlank()) {
                                        val outFile = File(imagesDir, fileName)
                                        outFile.outputStream().use { zis.copyTo(it) }
                                        restoredImages++
                                    }
                                }
                                name.startsWith(FONTS_PREFIX) -> {
                                    val fileName = File(name).name
                                    if (fileName.isNotBlank()) {
                                        val outFile = File(fontsDir, fileName)
                                        outFile.outputStream().use { zis.copyTo(it) }
                                        restoredFonts++
                                    }
                                }
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            } ?: return null

            val rawJson = jsonContent ?: return null
            val root = JSONObject(rawJson)
            val itemsArray = root.optJSONArray("items") ?: JSONArray()
            val parsedItems = jsonArrayToItems(itemsArray)

            db.upsertAll(parsedItems, replaceExisting = replaceExisting)
            root.optJSONObject("settings")?.let { settingsJson ->
                prefs.restoreFromJson(settingsJson)
            }

            RestoreResult(
                restoredItemsCount = parsedItems.size,
                restoredImagesCount = restoredImages,
                restoredFontsCount = restoredFonts
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun itemsToJsonArray(items: List<ClipItem>): JSONArray {
        val array = JSONArray()
        for (item in items) {
            val urlsArr = JSONArray().apply { item.detectedUrls.forEach { put(it) } }
            val imagesArr = JSONArray().apply {
                item.images.forEach { img ->
                    put(
                        JSONObject().apply {
                            put("id", img.id)
                            put("fileName", img.fileName)
                            put("description", img.description)
                            put("createdAt", img.createdAt)
                        }
                    )
                }
            }
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("content", item.content)
                    put("type", item.type.key)
                    put("folder", item.folder)
                    put("detectedUrls", urlsArr)
                    put("images", imagesArr)
                    put("isLocked", item.isLocked)
                    put("isHidden", item.isHidden)
                    put("isDraft", item.isDraft)
                    put("isDeleted", item.isDeleted)
                    put("isPinned", item.isPinned)
                    put("createdAt", item.createdAt)
                    put("updatedAt", item.updatedAt)
                    if (item.deletedAt != null) put("deletedAt", item.deletedAt)
                }
            )
        }
        return array
    }

    private fun jsonArrayToItems(arr: JSONArray): List<ClipItem> {
        val result = mutableListOf<ClipItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val urlsArr = obj.optJSONArray("detectedUrls") ?: JSONArray()
            val urls = List(urlsArr.length()) { idx -> urlsArr.optString(idx) }.filter { it.isNotBlank() }

            val imagesArr = obj.optJSONArray("images") ?: JSONArray()
            val images = List(imagesArr.length()) { idx ->
                val imgObj = imagesArr.optJSONObject(idx)
                if (imgObj != null) {
                    NoteImage(
                        id = imgObj.optString("id"),
                        fileName = imgObj.optString("fileName"),
                        description = imgObj.optString("description", ""),
                        createdAt = imgObj.optLong("createdAt", System.currentTimeMillis())
                    )
                } else null
            }.filterNotNull().filter { it.fileName.isNotBlank() }

            val title = obj.optString("title", "")
            val content = obj.optString("content", "")
            val detected = if (urls.isNotEmpty()) urls else UrlDetector.extractUrls(title, content)

            result.add(
                ClipItem(
                    id = obj.optString("id"),
                    title = title,
                    content = content,
                    type = ItemType.fromKey(obj.optString("type")),
                    folder = obj.optString("folder", ""),
                    detectedUrls = detected,
                    images = images,
                    isLocked = obj.optBoolean("isLocked", false),
                    isHidden = obj.optBoolean("isHidden", false),
                    isDraft = obj.optBoolean("isDraft", false),
                    isDeleted = obj.optBoolean("isDeleted", false),
                    isPinned = obj.optBoolean("isPinned", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                    deletedAt = if (obj.has("deletedAt") && !obj.isNull("deletedAt")) obj.optLong("deletedAt") else null
                )
            )
        }
        return result
    }
}
