package protect.card_locker

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import protect.card_locker.shared.ForegroundColorHelper
import kotlin.math.PI
import kotlin.math.sin

class CardStyleDrawable(
    private val color: Int,
    private val style: String,
    private val pattern: String,
    private val density: Float,
    private val radiusDp: Float = 20f
) : Drawable() {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val overlay = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val patternPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val rect = RectF(b)
        val w = rect.width()
        val h = rect.height()

        fill.color = color
        canvas.drawRect(rect, fill)

        when (style) {
            STYLE_GRADIENT -> {
                overlay.shader = LinearGradient(
                    rect.left, rect.top, rect.left + w, rect.top + w,
                    Color.argb(71, 255, 255, 255), Color.argb(46, 0, 0, 0), Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, overlay)
            }
            STYLE_GLASS -> {
                overlay.shader = RadialGradient(
                    rect.left, rect.top, (w * 0.75f).coerceAtLeast(1f),
                    intArrayOf(Color.argb(89, 255, 255, 255), Color.TRANSPARENT),
                    floatArrayOf(0f, 1f), Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, overlay)
            }
        }

        drawPattern(canvas, rect, w, h)

        val inset: Float
        when (style) {
            STYLE_GLASS -> {
                stroke.strokeWidth = density
                stroke.color = Color.argb(89, 255, 255, 255)
                inset = density / 2
            }
            STYLE_OUTLINE -> {
                stroke.strokeWidth = 2 * density
                stroke.color = Color.argb(51, 0, 0, 0)
                inset = density
            }
            else -> return
        }
        val r = radiusDp * density
        canvas.drawRoundRect(RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset), r, r, stroke)
    }

    private fun drawPattern(canvas: Canvas, rect: RectF, w: Float, h: Float) {
        val foreground = if (ForegroundColorHelper.needsDarkForeground(color)) Color.BLACK else Color.WHITE
        patternPaint.color = foreground
        patternPaint.alpha = 38
        when (pattern) {
            PATTERN_DOTS -> {
                patternPaint.style = Paint.Style.FILL
                val step = 14 * density
                val radius = 1.6f * density
                var y = rect.top + step / 2
                while (y < rect.bottom) {
                    var x = rect.left + step / 2
                    while (x < rect.right) {
                        canvas.drawCircle(x, y, radius, patternPaint)
                        x += step
                    }
                    y += step
                }
            }
            PATTERN_LINES -> {
                patternPaint.style = Paint.Style.STROKE
                patternPaint.strokeWidth = 1.5f * density
                val step = 12 * density
                var x = rect.left - h
                while (x < rect.right) {
                    canvas.drawLine(x, rect.bottom, x + h, rect.top, patternPaint)
                    x += step
                }
            }
            PATTERN_WAVES -> {
                patternPaint.style = Paint.Style.STROKE
                patternPaint.strokeWidth = 1.5f * density
                val step = 18 * density
                val amplitude = 5 * density
                val length = 60 * density
                var y = rect.top + step / 2
                while (y < rect.bottom + amplitude) {
                    val path = Path()
                    var x = rect.left
                    path.moveTo(x, y)
                    while (x <= rect.right) {
                        x += 2 * density
                        path.lineTo(x, y + amplitude * sin(2 * PI * (x - rect.left) / length).toFloat())
                    }
                    canvas.drawPath(path, patternPaint)
                    y += step
                }
            }
        }
    }

    override fun setAlpha(alpha: Int) {}

    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE

    companion object {
        const val STYLE_GRADIENT = "gradient"
        const val STYLE_GLASS = "glass"
        const val STYLE_OUTLINE = "outline"
        const val PATTERN_DOTS = "dots"
        const val PATTERN_LINES = "lines"
        const val PATTERN_WAVES = "waves"
    }
}
