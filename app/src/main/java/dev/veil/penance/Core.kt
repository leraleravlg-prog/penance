package dev.veil.penance

import android.content.Context

const val TILE = 16f
const val VW = 480f
const val VH = 270f

enum class Dir { L, R, U, D }

fun opp(d: Dir): Dir = when (d) {
    Dir.L -> Dir.R
    Dir.R -> Dir.L
    Dir.U -> Dir.D
    Dir.D -> Dir.U
}

enum class Kind { FIGHT, TRAVERSE, HAZARD, TREASURE, BLACKOUT, BOSS }
enum class Style { CORRIDOR, TOWER, FOUNDRY, VOID }

class Vec(var x: Float, var y: Float)

class Save(c: Context) {
    private val p = c.getSharedPreferences("penance_save", Context.MODE_PRIVATE)
    fun i(k: String, d: Int) = p.getInt(k, d)
    fun b(k: String, d: Boolean) = p.getBoolean(k, d)
    fun f(k: String, d: Float) = p.getFloat(k, d)
    fun s(k: String, d: String) = p.getString(k, d) ?: d
    fun ss(k: String): Set<String> = p.getStringSet(k, emptySet()) ?: emptySet()
    fun setI(k: String, v: Int) { p.edit().putInt(k, v).apply() }
    fun setB(k: String, v: Boolean) { p.edit().putBoolean(k, v).apply() }
    fun setF(k: String, v: Float) { p.edit().putFloat(k, v).apply() }
    fun setS(k: String, v: String) { p.edit().putString(k, v).apply() }
    fun setSS(k: String, v: Set<String>) { p.edit().putStringSet(k, v).apply() }
    fun clear() { p.edit().clear().apply() }
}

class Settings(c: Context) {
    private val p = c.getSharedPreferences("penance_set", Context.MODE_PRIVATE)

    var sound: Boolean
        get() = p.getBoolean("snd", true)
        set(v) { p.edit().putBoolean("snd", v).apply(); Sfx.on = v }

    var haptics: Boolean
        get() = p.getBoolean("hapt", true)
        set(v) { p.edit().putBoolean("hapt", v).apply(); Haptics.on = v }

    var hudFx: Boolean
        get() = p.getBoolean("fx", true)
        set(v) { p.edit().putBoolean("fx", v).apply() }

    var hard: Boolean
        get() = p.getBoolean("hard", false)
        set(v) { p.edit().putBoolean("hard", v).apply() }

    var lefty: Boolean
        get() = p.getBoolean("lefty", false)
        set(v) { p.edit().putBoolean("lefty", v).apply() }

    var btnScale: Float
        get() = p.getFloat("btn", 1f)
        set(v) { p.edit().putFloat("btn", v).apply() }

    var fps: Int
        get() = p.getInt("fps", 60)
        set(v) { p.edit().putInt("fps", v).apply() }

    val frameNanos: Long get() = if (fps <= 0) 0L else 1_000_000_000L / fps
}
