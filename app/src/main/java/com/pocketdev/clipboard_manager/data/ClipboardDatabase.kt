package com.pocketdev.clipboard_manager.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.pocketdev.clipboard_manager.model.ClipItem
import com.pocketdev.clipboard_manager.model.ItemType
import com.pocketdev.clipboard_manager.model.NoteImage
import org.json.JSONArray
import org.json.JSONObject

class ClipboardDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_ITEMS (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                item_type TEXT NOT NULL,
                folder TEXT NOT NULL,
                detected_urls TEXT NOT NULL,
                images_json TEXT NOT NULL,
                is_locked INTEGER NOT NULL DEFAULT 0,
                is_hidden INTEGER NOT NULL DEFAULT 0,
                is_draft INTEGER NOT NULL DEFAULT 0,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                is_pinned INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                deleted_at INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future migrations go here
    }

    fun getAllItems(): List<ClipItem> {
        val result = mutableListOf<ClipItem>()
        val db = readableDatabase
        db.query(
            TABLE_ITEMS,
            null,
            null,
            null,
            null,
            null,
            "is_pinned DESC, updated_at DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    ClipItem(
                        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        content = cursor.getString(cursor.getColumnIndexOrThrow("content")),
                        type = ItemType.fromKey(cursor.getString(cursor.getColumnIndexOrThrow("item_type"))),
                        folder = cursor.getString(cursor.getColumnIndexOrThrow("folder")),
                        detectedUrls = decodeUrls(cursor.getString(cursor.getColumnIndexOrThrow("detected_urls"))),
                        images = decodeImages(cursor.getString(cursor.getColumnIndexOrThrow("images_json"))),
                        isLocked = cursor.getInt(cursor.getColumnIndexOrThrow("is_locked")) == 1,
                        isHidden = cursor.getInt(cursor.getColumnIndexOrThrow("is_hidden")) == 1,
                        isDraft = cursor.getInt(cursor.getColumnIndexOrThrow("is_draft")) == 1,
                        isDeleted = cursor.getInt(cursor.getColumnIndexOrThrow("is_deleted")) == 1,
                        isPinned = cursor.getInt(cursor.getColumnIndexOrThrow("is_pinned")) == 1,
                        createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                        updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at")),
                        deletedAt = if (cursor.isNull(cursor.getColumnIndexOrThrow("deleted_at"))) null
                        else cursor.getLong(cursor.getColumnIndexOrThrow("deleted_at"))
                    )
                )
            }
        }
        return result
    }

    fun upsertItem(item: ClipItem) {
        val db = writableDatabase
        val values = toContentValues(item)
        db.insertWithOnConflict(TABLE_ITEMS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun upsertAll(items: List<ClipItem>, replaceExisting: Boolean = false) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (replaceExisting) {
                db.delete(TABLE_ITEMS, null, null)
            }
            for (item in items) {
                db.insertWithOnConflict(TABLE_ITEMS, null, toContentValues(item), SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun deletePermanently(id: String) {
        writableDatabase.delete(TABLE_ITEMS, "id = ?", arrayOf(id))
    }

    fun emptyRecycleBin() {
        writableDatabase.delete(TABLE_ITEMS, "is_deleted = 1", null)
    }

    private fun toContentValues(item: ClipItem): ContentValues {
        return ContentValues().apply {
            put("id", item.id)
            put("title", item.title)
            put("content", item.content)
            put("item_type", item.type.key)
            put("folder", item.folder)
            put("detected_urls", encodeUrls(item.detectedUrls))
            put("images_json", encodeImages(item.images))
            put("is_locked", if (item.isLocked) 1 else 0)
            put("is_hidden", if (item.isHidden) 1 else 0)
            put("is_draft", if (item.isDraft) 1 else 0)
            put("is_deleted", if (item.isDeleted) 1 else 0)
            put("is_pinned", if (item.isPinned) 1 else 0)
            put("created_at", item.createdAt)
            put("updated_at", item.updatedAt)
            if (item.deletedAt != null) put("deleted_at", item.deletedAt) else putNull("deleted_at")
        }
    }

    companion object {
        private const val DB_NAME = "clipboard_manager.db"
        private const val DB_VERSION = 1
        private const val TABLE_ITEMS = "clip_items"

        fun encodeUrls(urls: List<String>): String {
            val arr = JSONArray()
            urls.forEach { arr.put(it) }
            return arr.toString()
        }

        fun decodeUrls(raw: String?): List<String> {
            if (raw.isNullOrBlank()) return emptyList()
            return try {
                val arr = JSONArray(raw)
                List(arr.length()) { i -> arr.optString(i) }.filter { it.isNotBlank() }
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun encodeImages(images: List<NoteImage>): String {
            val arr = JSONArray()
            images.forEach { img ->
                arr.put(
                    JSONObject().apply {
                        put("id", img.id)
                        put("fileName", img.fileName)
                        put("description", img.description)
                        put("createdAt", img.createdAt)
                    }
                )
            }
            return arr.toString()
        }

        fun decodeImages(raw: String?): List<NoteImage> {
            if (raw.isNullOrBlank()) return emptyList()
            return try {
                val arr = JSONArray(raw)
                List(arr.length()) { i ->
                    val obj = arr.getJSONObject(i)
                    NoteImage(
                        id = obj.optString("id"),
                        fileName = obj.optString("fileName"),
                        description = obj.optString("description", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                }.filter { it.fileName.isNotBlank() }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
