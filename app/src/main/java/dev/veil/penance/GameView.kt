package dev.veil.penance

import android.content.Context
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.abs

class GameView(ctx: Context) : SurfaceView(ctx), SurfaceHolder.Callback, Runnable {
    private val r = Renderer()
    private val g = Game(ctx, r)
    private var thread: Thread? = null

    @Volatile private var running = false

    init {
        holder.addCallback(this)
        isFocusable = true
        keepScreenOn = true
        r.c = Canvas()
    }

    override fun surfaceCreated(h: SurfaceHolder) {
        r.c = h.lockCanvas() ?: Canvas()
        h.unlockCanvasAndPost(r.c)
        running = true
        thread = Thread(this).also { it.isDaemon = true; it.start() }
    }

    override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, hh: Int) {
        r.resize(w, hh)
    }

    override fun surfaceDestroyed(h: SurfaceHolder) {
        running = false
        thread?.let { t -> runCatching { t.join(400) } }
        thread = null
    }

    override fun run() {
        var last = System.nanoTime()
        while (running) {
            val now = System.nanoTime()
            var dt = (now - last) / 1_000_000_000f
            last = now
            if (dt > 0.05f) dt = 0.05f

            runCatching { g.update(dt) }
            val c = holder.lockCanvas() ?: continue
            r.c = c
            runCatching { g.draw() }
            holder.unlockCanvasAndPost(c)

            val target = g.settings.frameNanos
            if (target > 0) {
                val spent = System.nanoTime() - now
                val left = target - spent
                if (left > 0) runCatching { Thread.sleep(left / 1_000_000L, (left % 1_000_000L).toInt()) }
            }
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        r.touch(e)
        g.input.handle(e, r.c.width.toFloat(), r.c.height.toFloat())
        if (e.actionMasked == MotionEvent.ACTION_DOWN || e.actionMasked == MotionEvent.ACTION_MOVE) {
            val v = if (g.input.edge("atk") || g.input.edge("parry")) 14L else 9L
            Haptics.tap(v)
        }
        return true
    }

    fun pause() {
        running = false
        Sfx.stop()
        g.prog.flush()
    }

    fun resume() {
        Sfx.init()
        if (!running) {
            running = true
            thread = Thread(this).also { it.isDaemon = true; it.start() }
        }
    }
}
