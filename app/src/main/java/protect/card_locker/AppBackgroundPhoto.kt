package protect.card_locker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.core.graphics.ColorUtils
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object AppBackgroundPhoto {
    private const val FILE_NAME = "app_background.jpg"

    @JvmStatic
    fun file(context: Context): File = File(context.filesDir, FILE_NAME)

    @JvmStatic
    fun save(context: Context, uri: Uri): Boolean {
        val metrics = context.resources.displayMetrics
        val target = max(metrics.widthPixels, metrics.heightPixels)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val stream = context.contentResolver.openInputStream(uri) ?: return false
        stream.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= target) {
            sample *= 2
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return false
        val exif = context.contentResolver.openInputStream(uri)?.use { ExifInterface(it) }
        val bitmap = if (exif != null) Utils.rotateBitmap(decoded, exif) else decoded
        FileOutputStream(file(context)).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        if (bitmap !== decoded) decoded.recycle()
        bitmap.recycle()
        return true
    }

    @JvmStatic
    fun load(context: Context, dimPercent: Int, dimColor: Int): Drawable? {
        val f = file(context)
        if (!f.exists()) return null
        val bitmap = BitmapFactory.decodeFile(f.absolutePath) ?: return null
        return PhotoDrawable(bitmap, ColorUtils.setAlphaComponent(dimColor, (dimPercent.coerceIn(0, 100) * 255) / 100))
    }

    private class PhotoDrawable(private val bitmap: Bitmap, private val dim: Int) : Drawable() {
        private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        private val matrix = Matrix()

        override fun draw(canvas: Canvas) {
            val b = bounds
            if (b.isEmpty) return
            val scale = max(b.width().toFloat() / bitmap.width, b.height().toFloat() / bitmap.height)
            matrix.reset()
            matrix.setScale(scale, scale)
            matrix.postTranslate(b.left + (b.width() - bitmap.width * scale) / 2, b.top + (b.height() - bitmap.height * scale) / 2)
            canvas.save()
            canvas.clipRect(b)
            canvas.drawBitmap(bitmap, matrix, paint)
            canvas.drawColor(dim)
            canvas.restore()
        }

        override fun setAlpha(alpha: Int) {}

        override fun setColorFilter(colorFilter: ColorFilter?) {}

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.OPAQUE
    }
}
