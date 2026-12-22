package dev.veil.penance

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory

object Sprites {
    private lateinit var assets: AssetManager
    private val cache = HashMap<String, Bitmap?>()
    private val list = HashMap<String, String>()

    fun init(c: Context) {
        assets = c.assets
        cache.clear()
        list.clear()
        runCatching {
            for (n in assets.list("") ?: emptyArray()) {
                list[n.substringBeforeLast('.').lowercase()] = n
            }
        }
    }

    fun get(key: String): Bitmap? {
        if (cache.containsKey(key)) return cache[key]
        val b = load(key)
        cache[key] = b
        return b
    }

    private fun load(key: String): Bitmap? {
        val name = SpriteMap.find(key)
            ?: list[key.lowercase()]
            ?: list.entries.firstOrNull { it.key.startsWith(key.lowercase().take(4)) }?.value
            ?: return null
        val raw = runCatching { assets.open(name).use { BitmapFactory.decodeStream(it) } }.getOrNull() ?: return null
        return runCatching { keyOut(raw) }.getOrDefault(raw)
    }

    private fun keyOut(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        val bg = px[0]
        val br = (bg shr 16) and 0xFF
        val bgg = (bg shr 8) and 0xFF
        val bb = bg and 0xFF
        val stack = ArrayDeque<Int>()
        val done = BooleanArray(w * h)
        for (x in 0 until w) { stack.add(x); stack.add((h - 1) * w + x) }
        for (y in 0 until h) { stack.add(y * w); stack.add(y * w + w - 1) }
        while (stack.isNotEmpty()) {
            val i = stack.removeLast()
            if (i < 0 || i >= w * h || done[i]) continue
            val p = px[i]
            val r = (p shr 16) and 0xFF
            val g = (p shr 8) and 0xFF
            val b = p and 0xFF
            if (kotlin.math.abs(r - br) + kotlin.math.abs(g - bgg) + kotlin.math.abs(b - bb) > 78) continue
            done[i] = true
            px[i] = 0
            val x = i % w
            if (x > 0) stack.add(i - 1)
            if (x < w - 1) stack.add(i + 1)
            if (i >= w) stack.add(i - w)
            if (i < w * (h - 1)) stack.add(i + w)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(px, 0, w, 0, 0, w, h)
        return out
    }
}
