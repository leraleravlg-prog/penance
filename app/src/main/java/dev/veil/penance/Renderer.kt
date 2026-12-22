package dev.veil.penance

import android.graphics.Canvas
import android.graphics.Paint
import android.view.MotionEvent

class Renderer {
    var c: Canvas = Canvas()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    var shake = 0f
    var glitch = 0f
    var vignette = 0f

    init {
        paint.textSize = 12f
        paint.typeface = android.graphics.Typeface.MONOSPACE
    }

    fun tick(dt: Float) {
        shake = (shake - dt * 20f).coerceAtLeast(0f)
        glitch = (glitch - dt * 3f).coerceAtLeast(0f)
    }

    fun resize(w: Int, h: Int) {
        paint.textSize = h / VH * 8f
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
        paint.textSize = c.height / VH * 7f * size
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

    fun touch(e: MotionEvent) {
        if (e.actionMasked == MotionEvent.ACTION_DOWN) glitch = 0.2f
    }
}
