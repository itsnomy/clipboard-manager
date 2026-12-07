package com.pocketdev.clipboard_manager.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.pocketdev.clipboard_manager.model.NoteImage
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageHelper {

    fun getImagesDir(context: Context): File {
        val dir = File(context.filesDir, "images")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getImageFile(context: Context, fileName: String): File {
        return File(getImagesDir(context), fileName)
    }

    fun importImage(context: Context, uri: Uri): NoteImage? {
        val id = UUID.randomUUID().toString()
        val fileName = "img_${System.currentTimeMillis()}_${id.take(8)}.jpg"
        val destFile = getImageFile(context, fileName)

        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null
            }

            val sampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, 1600, 1600)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return null

            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            bitmap.recycle()

            NoteImage(
                id = id,
                fileName = fileName,
                description = "",
                createdAt = System.currentTimeMillis()
            )
        } catch (_: Exception) {
            if (destFile.exists()) destFile.delete()
            null
        }
    }

    fun loadBitmap(context: Context, fileName: String, maxSizePx: Int = 800): Bitmap? {
        val file = getImageFile(context, fileName)
        if (!file.exists()) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val sampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, maxSizePx, maxSizePx)
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } catch (_: Exception) {
            null
        }
    }

    fun deleteImageFile(context: Context, fileName: String) {
        val file = getImageFile(context, fileName)
        if (file.exists()) file.delete()
    }

    private fun calculateSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
