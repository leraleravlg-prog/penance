package dev.veil.penance

import android.view.MotionEvent
import kotlin.math.hypot
import kotlin.math.min

data class Btn(val id: String, val x: Float, val y: Float, val r: Float)

object Layout {
    var scale = 1f
    var lefty = false

    private val base = listOf(
        Btn("atk", 412f, 226f, 30f),
        Btn("parry", 356f, 240f, 24f),
        Btn("dash", 344f, 190f, 20f),
        Btn("jump", 404f, 168f, 22f),
        Btn("act", 448f, 250f, 18f),
        Btn("map", 448f, 200f, 16f),
        Btn("pause", 26f, 104f, 15f)
    )

    val buttons: List<Btn>
        get() = base.map {
            val x = if (lefty) VW - it.x else it.x
            Btn(it.id, x, it.y, it.r * scale)
        }

    val stickX get() = if (lefty) VW - 74f else 74f
    val stickY = 208f
    val stickR get() = 46f * scale
}

class Input {
    private var held = HashSet<String>()
    private var prev = HashSet<String>()
    private val pts = HashMap<Int, FloatArray>()
    private var stickPointer = -1
    var stickX = 0f
    var stickY = 0f

    fun edge(id: String) = id in held && id !in prev
    fun down(id: String) = id in held
    fun commit() { prev = HashSet(held) }

    fun handle(e: MotionEvent, w: Float, h: Float) {
        val s = min(w / VW, h / VH).coerceAtLeast(0.01f)
        val ox = (w - VW * s) / 2f
        val oy = (h - VH * s) / 2f
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_MOVE -> {
                for (i in 0 until e.pointerCount) {
                    pts[e.getPointerId(i)] =
                        floatArrayOf((e.getX(i) - ox) / s, (e.getY(i) - oy) / s)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP ->
                pts.remove(e.getPointerId(e.actionIndex))
            MotionEvent.ACTION_CANCEL -> pts.clear()
        }
        rebuild()
    }

    private fun rebuild() {
        val next = HashSet<String>()
        stickPointer = -1
        var sx = 0f
        var sy = 0f
        for ((id, p) in pts) {
            var isBtn = false
            for (b in Layout.buttons) {
                if (hypot(p[0] - b.x, p[1] - b.y) <= b.r * 1.35f) {
                    next.add(b.id)
                    isBtn = true
                }
            }
            if (isBtn) continue
            val onSide = if (Layout.lefty) p[0] > VW * 0.55f else p[0] < VW * 0.45f
            if (stickPointer == -1 && onSide) {
                stickPointer = id
                sx = p[0] - Layout.stickX
                sy = p[1] - Layout.stickY
            }
        }
        val len = hypot(sx, sy)
        if (len > 6f) {
            val k = min(1f, (len - 6f) / (Layout.stickR * 0.7f))
            stickX = sx / len * k
            stickY = sy / len * k
        } else {
            stickX = 0f
            stickY = 0f
        }
        if (stickX < -0.3f) next.add("left")
        if (stickX > 0.3f) next.add("right")
        if (stickY < -0.3f) next.add("up")
        if (stickY > 0.3f) next.add("down")
        held = next
    }

    fun clearAll() {
        held = HashSet()
        prev = HashSet()
        pts.clear()
        stickX = 0f
        stickY = 0f
    }
}
