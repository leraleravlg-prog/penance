package dev.veil.penance

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory

object Sprites {
    private lateinit var assets: AssetManager
    private var files: List<String> = emptyList()
    private val cache = HashMap<String, Bitmap?>()
    private val resolved = HashMap<String, String?>()

    fun init(c: Context) {
        assets = c.assets
        cache.clear()
        resolved.clear()
        files = runCatching { assets.list("")?.filter { isImage(it) } ?: emptyList() }
            .getOrDefault(emptyList())
    }

    private fun isImage(n: String): Boolean {
        val e = n.substringAfterLast('.', "").lowercase()
        return e == "png" || e == "webp" || e == "jpg" || e == "jpeg"
    }

    fun get(key: String): Bitmap? {
        if (cache.containsKey(key)) return cache[key]
        val b = load(key)
        cache[key] = b
        return b
    }

    private const val MAXPX = 192

    private fun load(key: String): Bitmap? {
        if (files.isEmpty()) return null
        val name = resolved.getOrPut(key) { SpriteMap.resolve(key, files) } ?: return null
        val raw = runCatching {
            assets.open(name).use { decodeSmall(it) }
        }.getOrNull() ?: return null
        return runCatching { keyOut(raw) }.getOrDefault(raw)
    }

    private fun decodeSmall(input: java.io.InputStream): Bitmap? {
        val bytes = input.readBytes()
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val w = bmp.width
        val h = bmp.height
        val big = maxOf(w, h)
        if (big <= MAXPX) return bmp
        val k = MAXPX.toFloat() / big
        val nw = (w * k).toInt().coerceAtLeast(1)
        val nh = (h * k).toInt().coerceAtLeast(1)
        val out = Bitmap.createScaledBitmap(bmp, nw, nh, true)
        if (out !== bmp) bmp.recycle()
        return out
    }
    
    private fun keyOut(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        if (w < 3 || h < 3) return src
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        val bg = px[0]
        val br = (bg shr 16) and 0xFF
        val bgg = (bg shr 8) and 0xFF
        val bb = bg and 0xFF
        val stack = ArrayDeque<Int>()
        val done = BooleanArray(w * h)
        for (x in 0 until w) {
            stack.addLast(x)
            stack.addLast((h - 1) * w + x)
        }
        for (y in 0 until h) {
            stack.addLast(y * w)
            stack.addLast(y * w + w - 1)
        }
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
            if (x > 0) stack.addLast(i - 1)
            if (x < w - 1) stack.addLast(i + 1)
            if (i >= w) stack.addLast(i - w)
            if (i < w * (h - 1)) stack.addLast(i + w)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(px, 0, w, 0, 0, w, h)
        return out
    }
}
