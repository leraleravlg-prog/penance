package dev.veil.penance

import android.view.MotionEvent
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

data class Btn(val id: String, val x: Float, val y: Float, val r: Float)

object Layout {
    var scale = 1f
    var lefty = false

    private val base = listOf(
        Btn("jump", 432f, 196f, 24f),
        Btn("atk", 396f, 240f, 26f),
        Btn("parry", 342f, 244f, 20f),
        Btn("dash", 306f, 206f, 18f),
        Btn("act", 268f, 240f, 16f),
        Btn("map", 452f, 150f, 14f),
        Btn("pause", 26f, 20f, 14f)
    )

    val buttons: List<Btn>
        get() = base.map {
            val x = if (lefty) VW - it.x else it.x
            Btn(it.id, x, it.y, it.r * scale)
        }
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
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = e.actionIndex
                pts[e.getPointerId(i)] = floatArrayOf(e.getX(i), e.getY(i))
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until e.pointerCount) {
                    pts[e.getPointerId(i)] = floatArrayOf(e.getX(i), e.getY(i))
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                pts.remove(e.getPointerId(e.actionIndex))
            }
            MotionEvent.ACTION_CANCEL -> pts.clear()
        }
        rebuild()
    }

    private fun rebuild() {
        val next = HashSet<String>()
        stickPointer = -1
        var sx = 0f
        var sy = 0f
        val originX = 90f
        val originY = VH - 70f
        for ((id, p) in pts) {
            var isBtn = false
            for (b in Layout.buttons) {
                if (hypot(p[0] - b.x, p[1] - b.y) <= b.r * 1.3f) {
                    next.add(b.id)
                    isBtn = true
                }
            }
            if (isBtn) continue
            if (stickPointer == -1 && p[0] < VW * 0.45f) {
                stickPointer = id
                sx = p[0] - originX
                sy = p[1] - originY
            }
        }
        val len = hypot(sx, sy)
        if (len > 8f) {
            val k = min(1f, (len - 8f) / 40f)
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

    fun clearAll() { held = HashSet(); prev = HashSet(); pts.clear(); stickX = 0f; stickY = 0f }
}
