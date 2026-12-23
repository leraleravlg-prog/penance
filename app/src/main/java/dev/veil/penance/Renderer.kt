package dev.veil.penance

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import kotlin.math.min

class Renderer {
    var c: Canvas = Canvas()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    var shake = 0f
    var glitch = 0f
    var vignette = 0f

    private var scale = 1f
    private var offX = 0f
    private var offY = 0f

    init {
        paint.typeface = android.graphics.Typeface.MONOSPACE
        paint.textSize = 8f
    }

    fun resize(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        scale = min(w / VW, h / VH)
        offX = (w - VW * scale) / 2f
        offY = (h - VH * scale) / 2f
    }

    fun begin() {
        c.save()
        c.translate(offX, offY)
        c.scale(scale, scale)
        if (shake > 0.3f) {
            c.translate((Math.random() * shake - shake / 2f).toFloat(),
                (Math.random() * shake - shake / 2f).toFloat())
        }
    }

    fun end() = c.restore()

    fun tick(dt: Float) {
        shake = (shake - dt * 20f).coerceAtLeast(0f)
        glitch = (glitch - dt * 3f).coerceAtLeast(0f)
    }

    fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, col: Int) {
        paint.style = Paint.Style.FILL
        paint.color = col
        c.drawRect(x, y, x + w, y + h, paint)
    }

    fun frame(c: Canvas, x: Float, y: Float, w: Float, h: Float, col: Int) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = col
        c.drawRect(x, y, x + w, y + h, paint)
        paint.style = Paint.Style.FILL
    }

    fun text(s: String, x: Float, y: Float, size: Float, col: Int, align: Int) {
        if (s.isEmpty()) return
        paint.style = Paint.Style.FILL
        paint.color = col
        paint.textSize = 8f * size
        paint.textAlign = when (align) {
            1 -> Paint.Align.CENTER
            2 -> Paint.Align.RIGHT
            else -> Paint.Align.LEFT
        }
        c.drawText(s, x, y, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    fun bar(c: Canvas, x: Float, y: Float, w: Float, h: Float, fill: Float, col: Int) {
        rect(c, x, y, w, h, 0xFF1A1F28.toInt())
        frame(c, x, y, w, h, 0xFF2E3644.toInt())
        rect(c, x + 1f, y + 1f, (w - 2f) * fill.coerceIn(0f, 1f), h - 2f, col)
    }

    fun sprite(key: String, cx: Float, cy: Float, w: Float, h: Float) {
        val b = Sprites.get(key) ?: return
        c.drawBitmap(b, null, RectF(cx - w / 2f, cy - h, cx + w / 2f, cy), paint)
    }

    fun spriteSq(key: String, cx: Float, cy: Float, size: Float) {
        sprite(key, cx, cy + size / 2f, size, size)
    }

    fun touch(e: MotionEvent) {
        if (e.actionMasked == MotionEvent.ACTION_DOWN) glitch = 0.2f
    }
}
