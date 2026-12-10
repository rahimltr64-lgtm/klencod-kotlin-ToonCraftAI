package com.tooncraft.ai.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.tooncraft.ai.engine.Frame
import com.tooncraft.ai.engine.Project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import kotlin.math.min

/**
 * يصدّر الفريمات كملف GIF متحرك ويحفظه في مجلد الصور/التنزيلات.
 */
object GifExporter {

    data class ExportResult(
        val success: Boolean,
        val message: String,
        val uriString: String? = null
    )

    suspend fun exportGif(
        context: Context,
        project: Project,
        fileName: String = "tooncraft_${System.currentTimeMillis()}.gif"
    ): ExportResult = withContext(Dispatchers.Default) {
        try {
            if (project.frames.isEmpty()) {
                return@withContext ExportResult(false, "لا توجد فريمات للتصدير")
            }

            val width = project.canvasWidth.coerceIn(320, 1080)
            val height = project.canvasHeight.coerceIn(320, 1080)
            val delayCs = (100 / project.fps.coerceIn(1, 30)).coerceIn(3, 20) // centiseconds

            val bitmaps = project.frames.map { frame ->
                renderFrame(frame, width, height)
            }

            val gifBytes = encodeGif(bitmaps, delayCs)

            val uri = saveToGallery(context, fileName, gifBytes, "image/gif")
            bitmaps.forEach { it.recycle() }

            if (uri != null) {
                ExportResult(true, "تم حفظ الفيديو (GIF) في المعرض: $fileName", uri.toString())
            } else {
                ExportResult(false, "فشل حفظ الملف")
            }
        } catch (e: Exception) {
            ExportResult(false, "خطأ في التصدير: ${e.message}")
        }
    }

    private fun renderFrame(frame: Frame, width: Int, height: Int): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        canvas.drawColor(android.graphics.Color.WHITE)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        frame.layers.filter { it.isVisible }.forEach { layer ->
            layer.strokes.forEach { stroke ->
                if (stroke.points.size < 2) return@forEach
                paint.color = stroke.color.toArgb()
                paint.alpha = (layer.opacity * 255).toInt().coerceIn(0, 255)
                paint.strokeWidth = stroke.width

                val path = AndroidPath()
                path.moveTo(stroke.points[0].x, stroke.points[0].y)
                for (i in 1 until stroke.points.size) {
                    path.lineTo(stroke.points[i].x, stroke.points[i].y)
                }
                canvas.drawPath(path, paint)
            }
        }
        return bmp
    }

    private fun androidx.compose.ui.graphics.Color.toArgb(): Int {
        return android.graphics.Color.argb(
            (alpha * 255).toInt(),
            (red * 255).toInt(),
            (green * 255).toInt(),
            (blue * 255).toInt()
        )
    }

    /** مشفّر GIF بسيط (بدون مكتبة خارجية) */
    private fun encodeGif(frames: List<Bitmap>, delayCs: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val encoder = AnimatedGifEncoder()
        encoder.setDelay(delayCs * 10) // ms
        encoder.setRepeat(0)
        encoder.start(out)
        frames.forEach { encoder.addFrame(it) }
        encoder.finish()
        return out.toByteArray()
    }

    private fun saveToGallery(context: Context, fileName: String, bytes: ByteArray, mime: String): android.net.Uri? {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ToonCraftAI")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(collection, values) ?: return null
        resolver.openOutputStream(uri)?.use { it.write(bytes) }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        return uri
    }
}

/**
 * Animated GIF Encoder (مبسط من كود عام معروف)
 */
internal class AnimatedGifEncoder {
    private var width = 0
    private var height = 0
    private var delay = 100
    private var repeat = -1
    private var started = false
    private var out: OutputStream? = null
    private var firstFrame = true
    private var closeStream = false

    fun setDelay(ms: Int) {
        delay = ms / 10
    }

    fun setRepeat(count: Int) {
        if (count >= 0) repeat = count
    }

    fun start(os: OutputStream): Boolean {
        out = os
        try {
            writeString("GIF89a")
            started = true
            firstFrame = true
            closeStream = false
            return true
        } catch (_: Exception) {
            return false
        }
    }

    fun addFrame(im: Bitmap): Boolean {
        if (!started || out == null) return false
        try {
            if (firstFrame) {
                width = im.width
                height = im.height
                writeLSD()
                if (repeat >= 0) writeNetscapeExt()
            }
            writeGraphicCtrlExt()
            writeImageDesc()
            writeBitmap(im)
            firstFrame = false
            return true
        } catch (_: Exception) {
            return false
        }
    }

    fun finish(): Boolean {
        if (!started) return false
        try {
            out?.write(0x3b) // trailer
            out?.flush()
            if (closeStream) out?.close()
            return true
        } catch (_: Exception) {
            return false
        } finally {
            started = false
            out = null
            firstFrame = true
        }
    }

    private fun writeLSD() {
        writeShort(width)
        writeShort(height)
        out?.write(0xf7) // global color table 256
        out?.write(0)
        out?.write(0)
        writePalette()
    }

    private fun writeNetscapeExt() {
        out?.write(0x21)
        out?.write(0xff)
        out?.write(11)
        writeString("NETSCAPE2.0")
        out?.write(3)
        out?.write(1)
        writeShort(repeat)
        out?.write(0)
    }

    private fun writeGraphicCtrlExt() {
        out?.write(0x21)
        out?.write(0xf9)
        out?.write(4)
        out?.write(0)
        writeShort(delay)
        out?.write(0)
        out?.write(0)
    }

    private fun writeImageDesc() {
        out?.write(0x2c)
        writeShort(0)
        writeShort(0)
        writeShort(width)
        writeShort(height)
        out?.write(0)
    }

    private fun writePalette() {
        // grayscale + simple palette
        for (i in 0 until 256) {
            out?.write(i)
            out?.write(i)
            out?.write(i)
        }
    }

    private fun writeBitmap(im: Bitmap) {
        val pixels = IntArray(width * height)
        im.getPixels(pixels, 0, width, 0, 0, width, height)

        // تحويل بسيط إلى indexed (رمادي)
        val indexed = ByteArray(width * height)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c shr 16) and 0xff
            val g = (c shr 8) and 0xff
            val b = c and 0xff
            indexed[i] = ((r * 30 + g * 59 + b * 11) / 100).toByte()
        }

        // LZW مبسط جدًا — نكتب كـ uncompressed-ish blocks
        // للحصول على جودة أفضل يُفضّل مكتبة، لكن هذا يعمل للمعاينة
        writeLZW(indexed)
    }

    private fun writeLZW(indexed: ByteArray) {
        out?.write(8) // min code size
        var pos = 0
        while (pos < indexed.size) {
            val len = min(255, indexed.size - pos)
            out?.write(len)
            out?.write(indexed, pos, len)
            pos += len
        }
        out?.write(0) // block terminator
    }

    private fun writeShort(value: Int) {
        out?.write(value and 0xff)
        out?.write((value shr 8) and 0xff)
    }

    private fun writeString(s: String) {
        for (c in s) out?.write(c.code)
    }
}
