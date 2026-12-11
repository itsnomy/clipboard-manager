package com.pocketdev.clipboard_manager.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import com.pocketdev.clipboard_manager.model.AppLanguage
import com.pocketdev.clipboard_manager.model.ClipItem
import com.pocketdev.clipboard_manager.model.ItemType
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Builds PDF documents out of one or more clips / notes using the platform
 * [PdfDocument] renderer (no external libraries required).
 *
 * The layout is A4 (595 x 842 points), text is automatically wrapped and
 * paginated, and attached images are embedded with their descriptions.
 */
object PdfExportHelper {

    const val MIME_TYPE = "application/pdf"

    /** What the user wants to include in the exported document. */
    data class PdfOptions(
        val includeContent: Boolean = true,
        val includeImages: Boolean = true,
        val includeImageCaptions: Boolean = true,
        val includeLinks: Boolean = true,
        val includeTimestamps: Boolean = true
    )

    /** Localized labels used inside the generated document. */
    data class PdfLabels(
        val documentTitle: String,
        val clipLabel: String,
        val noteLabel: String,
        val savedAtLabel: String,
        val linksLabel: String
    )

    // A4 page in PostScript points (1 pt = 1/72 inch)
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 44f
    private const val CONTENT_WIDTH = PAGE_WIDTH - 2 * MARGIN

    /** Writes the PDF straight into a user chosen document [uri]. */
    fun exportToUri(
        context: Context,
        uri: Uri,
        items: List<ClipItem>,
        options: PdfOptions,
        labels: PdfLabels,
        language: AppLanguage
    ): Boolean {
        val doc = try {
            buildDocument(context, items, options, labels, language)
        } catch (_: Exception) {
            return false
        }
        return try {
            val out = context.contentResolver.openOutputStream(uri, "w") ?: return false
            out.use { doc.writeTo(it) }
            true
        } catch (_: Exception) {
            false
        } finally {
            try {
                doc.close()
            } catch (_: Exception) {
                // ignore
            }
        }
    }

    /** Builds a PDF in the app cache so it can be shared through any app. */
    fun createShareFile(
        context: Context,
        items: List<ClipItem>,
        options: PdfOptions,
        labels: PdfLabels,
        language: AppLanguage
    ): File? {
        return try {
            val dir = File(context.cacheDir, "shared")
            if (!dir.exists()) dir.mkdirs()
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(dir, "clipboard_export_$stamp.pdf")
            FileOutputStream(file).use { out ->
                val doc = buildDocument(context, items, options, labels, language)
                try {
                    doc.writeTo(out)
                } finally {
                    doc.close()
                }
            }
            file
        } catch (_: Exception) {
            null
        }
    }

    private fun buildDocument(
        context: Context,
        items: List<ClipItem>,
        options: PdfOptions,
        labels: PdfLabels,
        language: AppLanguage
    ): PdfDocument {
        val doc = PdfDocument()
        val writer = PageWriter(doc, options, labels, language)

        writer.beginDocument()

        items.forEachIndexed { index, item ->
            if (index > 0) {
                writer.drawRule(spaceBefore = 10f, spaceAfter = 14f)
            } else {
                writer.addSpace(6f)
            }
            writer.writeItem(context, item)
        }

        writer.finishDocument()
        return doc
    }

    /**
     * Stateful page renderer: keeps the current page, cursor position and all
     * paints, and paginates content as it is written.
     */
    private class PageWriter(
        private val doc: PdfDocument,
        private val options: PdfOptions,
        private val labels: PdfLabels,
        private val language: AppLanguage
    ) {
        private var page: PdfDocument.Page? = null
        private var canvas: Canvas? = null
        private var pageIndex = 0
        private var y = MARGIN
        private var freshPage = false

        private val isRtl = language.isRtl

        private val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9f
            color = Color.rgb(130, 130, 130)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        private val documentTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 17f
            color = Color.rgb(28, 32, 44)
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }

        private val itemTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 14f
            color = Color.rgb(20, 22, 30)
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }

        private val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9f
            color = Color.rgb(110, 114, 126)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        private val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 11f
            color = Color.rgb(24, 26, 32)
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }

        private val linkPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10f
            color = Color.rgb(22, 94, 176)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isUnderlineText = true
        }

        private val captionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9f
            color = Color.rgb(105, 108, 118)
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }

        private val rulePaint = Paint().apply {
            color = Color.rgb(212, 214, 220)
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }

        private val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        fun beginDocument() {
            newPage()
            drawText(labels.documentTitle, documentTitlePaint, spaceAfter = 3f)
            drawText(
                DateTimeHelper.formatDateTime(System.currentTimeMillis(), language),
                metaPaint,
                spaceAfter = 8f
            )
            drawRule(spaceAfter = 12f)
        }

        fun finishDocument() {
            finishCurrentPage()
        }

        fun writeItem(context: Context, item: ClipItem) {
            val title = item.title.trim()
            if (title.isNotEmpty()) {
                drawText(title, itemTitlePaint, spaceAfter = 4f)
            }

            val metaParts = buildList {
                add(if (item.type == ItemType.NOTE) labels.noteLabel else labels.clipLabel)
                if (item.folder.isNotBlank()) add(item.folder.trim())
                if (options.includeTimestamps) {
                    add("${labels.savedAtLabel}: " + DateTimeHelper.formatDateTime(item.createdAt, language))
                }
            }
            if (metaParts.isNotEmpty()) {
                drawText(metaParts.joinToString("   •   "), metaPaint, spaceAfter = 6f)
            }

            if (options.includeContent && item.content.isNotBlank()) {
                drawText(item.content.trim(), bodyPaint, spaceAfter = 8f)
            }

            if (options.includeLinks && item.detectedUrls.isNotEmpty()) {
                drawText(labels.linksLabel, metaPaint, spaceAfter = 2f)
                item.detectedUrls.forEach { url ->
                    drawText(url, linkPaint, spaceAfter = 2f)
                }
                addSpace(4f)
            }

            if (options.includeImages && item.images.isNotEmpty()) {
                item.images.forEach { image ->
                    val bitmap = ImageHelper.loadBitmap(context, image.fileName, 1400)
                    if (bitmap != null) {
                        try {
                            drawImage(bitmap)
                        } finally {
                            bitmap.recycle()
                        }
                        if (options.includeImageCaptions && image.description.isNotBlank()) {
                            drawText(image.description.trim(), captionPaint, spaceAfter = 8f)
                        }
                    }
                }
            }
        }

        fun addSpace(amount: Float) {
            ensurePage()
            y += amount
        }

        fun drawRule(spaceBefore: Float = 0f, spaceAfter: Float = 0f) {
            ensurePage()
            if (spaceBefore > 0f) {
                ensureSpaceFor(spaceBefore + 2f)
                y += spaceBefore
            }
            canvas?.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, rulePaint)
            y += spaceAfter
        }

        /** Draws wrapped text, splitting it over as many pages as needed. */
        fun drawText(
            text: String,
            paint: TextPaint,
            lineSpacingMultiplier: Float = 1.22f,
            spaceAfter: Float = 0f
        ) {
            val clean = text.trim()
            if (clean.isEmpty()) return
            ensurePage()

            var remaining = clean
            var guard = 0
            while (remaining.isNotEmpty() && guard < 5000) {
                guard++
                ensurePage()

                val available = PAGE_HEIGHT - MARGIN - y
                if (available <= paint.textSize) {
                    newPage()
                    continue
                }

                val layout = buildLayout(remaining, paint, lineSpacingMultiplier)

                if (layout.height <= available + 0.5f) {
                    drawLayout(layout, layout.height.toFloat())
                    y += layout.height + spaceAfter
                    freshPage = false
                    return
                }

                var fitCount = 0
                while (fitCount < layout.lineCount && layout.getLineBottom(fitCount) <= available) {
                    fitCount++
                }

                if (fitCount == 0) {
                    if (freshPage) {
                        // A single line taller than the whole page: draw it clipped and move on.
                        drawLayout(layout, available)
                        val endIndex = layout.getLineEnd(0)
                        remaining = if (endIndex >= remaining.length) "" else remaining.substring(endIndex)
                        newPage()
                        continue
                    }
                    newPage()
                    continue
                }

                val drawnHeight = layout.getLineBottom(fitCount - 1).toFloat()
                drawLayout(layout, drawnHeight)
                y += drawnHeight

                val endIndex = layout.getLineEnd(fitCount - 1)
                remaining = if (endIndex >= remaining.length) "" else remaining.substring(endIndex)
                remaining = remaining.trimStart('\n', '\r')
                freshPage = false
                if (remaining.isNotEmpty()) newPage()
            }
        }

        fun drawImage(bitmap: Bitmap) {
            ensurePage()
            if (bitmap.width <= 0 || bitmap.height <= 0) return

            var scale = 1f
            if (bitmap.width > CONTENT_WIDTH) scale = CONTENT_WIDTH / bitmap.width.toFloat()

            var w = bitmap.width * scale
            var h = bitmap.height * scale

            val maxHeight = PAGE_HEIGHT - 2 * MARGIN - 40f
            if (h > maxHeight) {
                val ratio = maxHeight / h
                w *= ratio
                h *= ratio
            }

            ensureSpaceFor(h + 8f)

            val left = MARGIN + (CONTENT_WIDTH - w) / 2f
            canvas?.drawBitmap(bitmap, null, RectF(left, y, left + w, y + h), imagePaint)
            y += h + 8f
            freshPage = false
        }

        private fun drawLayout(layout: StaticLayout, clipHeight: Float) {
            val c = canvas ?: return
            c.save()
            c.translate(MARGIN, y)
            c.clipRect(0f, 0f, CONTENT_WIDTH, clipHeight)
            layout.draw(c)
            c.restore()
        }

        private fun buildLayout(text: String, paint: TextPaint, spacing: Float): StaticLayout {
            val direction = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR
            return StaticLayout.Builder
                .obtain(text, 0, text.length, paint, CONTENT_WIDTH.toInt())
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(direction)
                .setLineSpacing(0f, spacing)
                .setIncludePad(false)
                .build()
        }

        private fun ensurePage() {
            if (page == null) newPage()
        }

        private fun ensureSpaceFor(needed: Float) {
            ensurePage()
            if (y + needed > PAGE_HEIGHT - MARGIN) newPage()
        }

        private fun newPage() {
            finishCurrentPage()
            pageIndex++
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex).create()
            val newPage = doc.startPage(info)
            val c = newPage.canvas
            c.drawColor(Color.WHITE)
            page = newPage
            canvas = c
            y = MARGIN
            freshPage = true
        }

        private fun finishCurrentPage() {
            val current = page ?: return
            val c = canvas ?: return
            val footer = pageIndex.toString()
            val footerWidth = footerPaint.measureText(footer)
            c.drawText(footer, (PAGE_WIDTH - footerWidth) / 2f, PAGE_HEIGHT - 22f, footerPaint)
            try {
                doc.finishPage(current)
            } catch (_: Exception) {
                // ignore, page already finished
            }
            page = null
            canvas = null
        }
    }
}
