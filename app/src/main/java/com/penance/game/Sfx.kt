package com.penance.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import kotlin.math.abs
import kotlin.math.sin

/**
 * Sfx.kt — синтезатор на AudioTrack, без ассетов.
 * Один поток-рендерер, 24 голоса, мягкий клип на выходе.
 */
object Sfx {
    var on = true

    private const val SR = 44100
    private const val CHUNK = 640
    private const val MAXV = 24

    private class V(
        @JvmField var wave: Int,
        @JvmField var f0: Float,
        @JvmField var f1: Float,
        @JvmField var dur: Int,
        @JvmField var amp: Float,
        @JvmField var atk: Int,
        @JvmField var vib: Float,
        @JvmField var vibR: Float,
        @JvmField var filt: Float
    ) {
        @JvmField var pos = 0
        @JvmField var ph = 0f
        @JvmField var ph2 = 0f
        @JvmField var lp = 0f
    }

    private val lock = Any()
    private val voices = ArrayList<V>(MAXV)
    private val rnd = java.util.Random()
    private val h = Handler(Looper.getMainLooper())
    private var track: AudioTrack? = null
    private var thread: Thread? = null

    @Volatile private var running = false

    fun start() {
        if (running) return
        val min = AudioTrack.getMinBufferSize(
            SR, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val size = if (min > 0) min * 2 else 16384
        val t = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SR)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(size)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        track = t
        t.play()
        running = true
        thread = Thread {
            val buf = ShortArray(CHUNK)
            while (running) {
                render(buf, CHUNK)
                try {
                    t.write(buf, 0, CHUNK)
                } catch (_: Exception) {
                    break
                }
            }
        }.also {
            it.priority = Thread.MAX_PRIORITY
            it.start()
        }
    }

    fun stop() {
        running = false
        thread?.let { runCatching { it.join(250) } }
        thread = null
        track?.let { t ->
            runCatching {
                t.pause()
                t.flush()
                t.release()
            }
        }
        track = null
        synchronized(lock) { voices.clear() }
    }

    private fun later(ms: Long, b: () -> Unit) {
        if (on) h.postDelayed(b, ms)
    }

    private fun push(v: V) {
        if (!on) return
        synchronized(lock) {
            if (voices.size >= MAXV) voices.removeAt(0)
            voices.add(v)
        }
    }

    private fun tone(
        wave: Int, f0: Float, f1: Float, ms: Int, amp: Float,
        atkMs: Int = 4, vib: Float = 0f, vibR: Float = 0f, filt: Float = 0.5f
    ) {
        if (!on || ms <= 0) return
        push(V(wave, f0, f1, ms * SR / 1000, amp, atkMs * SR / 1000, vib, vibR, filt))
    }

    private fun noiseHit(ms: Int, amp: Float, filt: Float) {
        if (!on || ms <= 0) return
        push(V(5, 0f, 0f, ms * SR / 1000, amp, 2 * SR / 1000, 0f, 0f, filt))
    }

    private fun render(out: ShortArray, n: Int) {
        val mix = FloatArray(n)
        synchronized(lock) {
            val it = voices.iterator()
            while (it.hasNext()) {
                val v = it.next()
                var i = 0
                while (i < n && v.pos < v.dur) {
                    val t = v.pos.toFloat() / v.dur
                    var f = v.f0 + (v.f1 - v.f0) * t
                    if (v.vib > 0f) f *= 1f + v.vib * sin(v.ph2)
                    v.ph += f / SR
                    if (v.ph >= 1f) v.ph -= 1f
                    v.ph2 += v.vibR / SR
                    if (v.ph2 >= 6.2832f) v.ph2 -= 6.2832f
                    var s = when (v.wave) {
                        0 -> sin(v.ph * 6.2832f)
                        1 -> if (v.ph < 0.5f) 1f else -1f
                        2 -> v.ph * 2f - 1f
                        3 -> rnd.nextFloat() * 2f - 1f
                        4 -> 1f - 4f * abs(v.ph - 0.5f)
                        else -> {
                            val w = rnd.nextFloat() * 2f - 1f
                            v.lp += (w - v.lp) * v.filt.coerceIn(0.01f, 1f)
                            v.lp
                        }
                    }
                    val env = if (v.atk > 0 && v.pos < v.atk) {
                        v.pos.toFloat() / v.atk
                    } else {
                        val d = (v.pos - v.atk).toFloat() / (v.dur - v.atk).coerceAtLeast(1)
                        val k = (1f - d).coerceIn(0f, 1f)
                        k * k
                    }
                    mix[i] += s * env * v.amp
                    v.pos++
                    i++
                }
                if (v.pos >= v.dur) it.remove()
            }
        }
        for (i in 0 until n) {
            var x = mix[i]
            x = (x / (1f + abs(x))).coerceIn(-1f, 1f)
            out[i] = (x * 30000f).toInt().toShort()
        }
    }

    // ================= ГЕРОЙ =================

    fun swing(w: String) {
        when (w) {
            "claw" -> {
                noiseHit(80, 0.16f, 0.9f)
                tone(0, 3400f, 900f, 85, 0.08f, 1)
            }
            "katana" -> {
                tone(2, 2400f, 1150f, 150, 0.13f, 1, 0.04f, 32f)
                noiseHit(110, 0.10f, 0.8f)
            }
            "ehammer" -> {
                tone(0, 92f, 38f, 260, 0.24f, 2)
                noiseHit(150, 0.14f, 0.22f)
                later(90) { tone(1, 620f, 240f, 90, 0.07f, 1) }
            }
            "thirteen" -> {
                tone(4, 700f, 290f, 320, 0.14f, 3, 0.05f, 14f)
                noiseHit(90, 0.07f, 0.5f)
            }
            else -> noiseHit(70, 0.12f, 0.7f)
        }
    }

    fun parry() {
        tone(0, 2600f, 2200f, 110, 0.16f, 1)
        noiseHit(50, 0.12f, 0.85f)
    }

    fun parryPerfect() {
        tone(0, 3400f, 3400f, 260, 0.15f, 1, 0.03f, 40f)
        later(60) { tone(0, 5100f, 5100f, 300, 0.11f, 1, 0.02f, 30f) }
        noiseHit(40, 0.08f, 0.95f)
    }

    fun riposte() {
        noiseHit(60, 0.2f, 0.75f)
        tone(2, 1200f, 420f, 130, 0.16f, 1)
    }

    fun dash() {
        noiseHit(160, 0.13f, 0.45f)
        tone(4, 260f, 780f, 150, 0.07f, 8)
    }

    fun jump() = tone(0, 400f, 720f, 110, 0.09f, 3)

    fun land() {
        tone(0, 220f, 90f, 120, 0.14f, 2)
        noiseHit(70, 0.09f, 0.3f)
    }

    fun heroHurt() {
        tone(1, 300f, 140f, 200, 0.18f, 2, 0.03f, 20f)
        noiseHit(90, 0.10f, 0.4f)
    }

    fun heroDeath() {
        tone(2, 400f, 55f, 900, 0.20f, 6, 0.02f, 9f)
        noiseHit(500, 0.12f, 0.25f)
    }

    fun heal() {
        tone(0, 520f, 520f, 90, 0.10f, 2)
        later(90) { tone(0, 660f, 660f, 90, 0.10f, 2) }
        later(180) { tone(0, 780f, 780f, 140, 0.09f, 2) }
    }

    fun chrome() {
        tone(1, 1100f, 1500f, 50, 0.09f, 1)
        later(50) { tone(1, 1500f, 1900f, 60, 0.07f, 1) }
    }

    fun stageUp() {
        tone(0, 220f, 220f, 700, 0.12f, 180, 0.02f, 5f)
        tone(0, 330f, 330f, 700, 0.10f, 200, 0.02f, 4f)
        tone(0, 440f, 440f, 700, 0.08f, 220, 0.03f, 6f)
        noiseHit(600, 0.05f, 0.15f)
    }

    fun drawWeapon(w: String) {
        tone(2, 1800f, 2600f, 90, 0.10f, 1, 0.02f, 18f)
        noiseHit(60, 0.06f, 0.9f)
    }

    fun breachOpen() {
        for (i in 0..5) {
            later(i * 45L) { tone(1, 700f + i * 180f, 700f + i * 180f, 40, 0.07f, 1) }
        }
    }

    // ================= МОБЫ =================

    fun bark(k: Char) {
        when (k) {
            'c' -> { tone(1, 900f, 1300f, 60, 0.08f, 1); noiseHit(30, 0.05f, 0.9f) }
            'w' -> { tone(2, 130f, 110f, 180, 0.13f, 8, 0.03f, 14f); noiseHit(90, 0.06f, 0.3f) }
            'l' -> { noiseHit(90, 0.10f, 0.25f); tone(0, 300f, 210f, 90, 0.07f, 3) }
            'e' -> { tone(0, 700f, 690f, 220, 0.09f, 6, 0.04f, 22f) }
            'n' -> { tone(4, 180f, 175f, 240, 0.10f, 20, 0.02f, 6f) }
            's' -> { noiseHit(120, 0.11f, 0.85f) }
            'g' -> {
                noiseHit(25, 0.09f, 0.8f)
                later(45) { noiseHit(25, 0.09f, 0.8f) }
                later(90) { noiseHit(30, 0.08f, 0.75f) }
            }
            'p' -> { tone(0, 500f, 220f, 300, 0.09f, 6, 0.05f, 12f); noiseHit(120, 0.05f, 0.3f) }
            'h' -> { noiseHit(180, 0.10f, 0.2f) }
            'j' -> { tone(2, 260f, 180f, 280, 0.10f, 30, 0.02f, 5f) }
            'm' -> { noiseHit(200, 0.07f, 0.6f) }
            'o' -> { tone(0, 420f, 430f, 200, 0.10f, 10, 0.05f, 34f) }
            'x' -> { tone(1, 1300f, 1300f, 35, 0.08f, 1); later(50) { tone(1, 1600f, 1600f, 35, 0.07f, 1) } }
            'y' -> { tone(1, 480f, 470f, 70, 0.09f, 1); noiseHit(60, 0.06f, 0.7f) }
            'a' -> { tone(4, 200f, 340f, 260, 0.10f, 30, 0.02f, 8f) }
            'b' -> { tone(0, 520f, 520f, 260, 0.10f, 8, 0.02f, 3f) }
            'q' -> { noiseHit(140, 0.10f, 0.2f) }
            'z' -> { tone(0, 2600f, 900f, 70, 0.09f, 1); noiseHit(50, 0.05f, 0.9f) }
            'u' -> { noiseHit(170, 0.08f, 0.35f) }
            'i' -> { tone(2, 800f, 1400f, 320, 0.12f, 20, 0.05f, 24f) }
            'v' -> { tone(1, 120f, 120f, 200, 0.10f, 4); noiseHit(80, 0.05f, 0.5f) }
            'd' -> { tone(0, 220f, 220f, 220, 0.09f, 10); tone(0, 330f, 330f, 220, 0.07f, 10) }
            else -> tone(2, 400f, 300f, 150, 0.10f, 6)
        }
    }

    fun foeDeath(k: Char) {
        bark(k)
        later(40) {
            tone(2, 320f, 70f, 320, 0.12f, 4)
            noiseHit(220, 0.09f, 0.35f)
        }
    }

    // ================= БОССЫ =================

    fun bossRoar(k: Char) {
        when (k) {
            '1' -> {
                tone(2, 70f, 60f, 1100, 0.22f, 40, 0.06f, 7f)
                tone(2, 105f, 92f, 1000, 0.14f, 40, 0.05f, 11f)
                noiseHit(700, 0.08f, 0.3f)
            }
            '2' -> {
                tone(0, 110f, 110f, 1300, 0.16f, 120, 0.02f, 5f)
                tone(0, 165f, 165f, 1300, 0.12f, 140, 0.02f, 4f)
                tone(0, 220f, 220f, 1250, 0.09f, 160, 0.03f, 6f)
            }
            '3' -> {
                tone(2, 55f, 48f, 1200, 0.24f, 30, 0.05f, 9f)
                later(220) { noiseHit(400, 0.12f, 0.35f) }
            }
            '4' -> {
                tone(0, 35f, 33f, 1400, 0.26f, 60)
                tone(1, 1400f, 1300f, 900, 0.06f, 30)
            }
            '5' -> {
                tone(0, 190f, 186f, 1300, 0.20f, 20, 0.04f, 6f)
                noiseHit(300, 0.09f, 0.2f)
            }
            '6' -> {
                tone(0, 660f, 660f, 1200, 0.14f, 30, 0.01f, 3f)
                tone(0, 990f, 990f, 1200, 0.11f, 30, 0.01f, 4f)
            }
            '7' -> {
                tone(2, 300f, 292f, 1150, 0.13f, 40, 0.03f, 8f)
                tone(2, 315f, 308f, 1150, 0.13f, 40, 0.03f, 9f)
            }
            '8' -> {
                noiseHit(900, 0.14f, 0.15f)
                tone(0, 80f, 42f, 700, 0.20f, 20)
            }
            '9' -> {
                tone(0, 60f, 600f, 900, 0.16f, 300)
                later(900) { tone(0, 600f, 90f, 500, 0.10f, 10) }
            }
            'a' -> tone(2, 1600f, 1500f, 1100, 0.13f, 10, 0.02f, 5f)
            'b' -> {
                tone(2, 1594f, 1494f, 1100, 0.13f, 10, 0.02f, 5f)
                tone(0, 798f, 747f, 1100, 0.06f, 20, 0.03f, 4f)
            }
            'c' -> {
                tone(0, 500f, 500f, 260, 0.16f, 4)
                later(320) { tone(0, 500f, 500f, 260, 0.16f, 4) }
                later(640) { tone(0, 500f, 480f, 500, 0.14f, 4, 0.02f, 6f) }
            }
            else -> tone(2, 90f, 60f, 900, 0.18f, 30)
        }
    }

    fun bossWind(k: Char) {
        val base = when (k) {
            '1' -> 300f
            '2' -> 200f
            '3' -> 150f
            '4' -> 420f
            '5' -> 240f
            '6' -> 700f
            '7' -> 360f
            '8' -> 260f
            '9' -> 130f
            'a' -> 900f
            'b' -> 880f
            'c' -> 520f
            else -> 400f
        }
        tone(4, base, base * 2.1f, 200, 0.10f, 12, 0.02f, 26f)
        noiseHit(160, 0.06f, 0.6f)
    }

    fun bossDeath(k: Char) {
        bossRoar(k)
        later(300) {
            tone(2, 300f, 40f, 1400, 0.18f, 10, 0.03f, 7f)
            noiseHit(1100, 0.14f, 0.2f)
        }
    }

    // ================= МИР =================

    fun step(surface: Int) {
        when (surface) {
            0 -> {
                tone(1, 160f, 120f, 45, 0.07f, 1)
                noiseHit(35, 0.06f, 0.85f)
            }
            1 -> {
                noiseHit(60, 0.09f, 0.22f)
                tone(0, 140f, 90f, 60, 0.06f, 2)
            }
            2 -> {
                tone(4, 110f, 80f, 55, 0.07f, 1)
                noiseHit(45, 0.05f, 0.55f)
            }
            3 -> {
                tone(1, 240f, 180f, 40, 0.06f, 1)
                noiseHit(50, 0.05f, 0.7f)
            }
            else -> noiseHit(45, 0.06f, 0.5f)
        }
    }

    fun ambient(zone: Int) {
        val base = when (zone % 14) {
            0 -> 78f
            1 -> 62f
            2 -> 96f
            3 -> 54f
            4 -> 118f
            5 -> 70f
            6 -> 44f
            7 -> 88f
            8 -> 36f
            9 -> 30f
            10 -> 104f
            11 -> 66f
            12 -> 50f
            else -> 42f
        }
        tone(0, base, base * 0.97f, 2600, 0.035f, 500, 0.008f, 2f)
        tone(5, 0f, 0f, 2600, 0.018f, 700, 0f, 0f, 0.06f)
    }

    fun checkpoint() {
        tone(0, 520f, 520f, 120, 0.10f, 4)
        later(140) { tone(0, 780f, 780f, 260, 0.09f, 6, 0.02f, 6f) }
    }

    fun forge() {
        tone(0, 180f, 60f, 200, 0.20f, 1)
        noiseHit(160, 0.12f, 0.7f)
        later(220) { noiseHit(420, 0.06f, 0.4f) }
    }

    fun relic() {
        tone(0, 660f, 660f, 200, 0.11f, 6, 0.03f, 12f)
        later(120) { tone(0, 990f, 990f, 340, 0.09f, 8, 0.03f, 9f) }
    }

    fun questOk() {
        tone(1, 700f, 900f, 60, 0.08f, 1)
        later(70) { tone(1, 900f, 1100f, 90, 0.08f, 1) }
    }

    fun questDone() {
        tone(0, 520f, 520f, 90, 0.09f, 2)
        later(90) { tone(0, 780f, 780f, 90, 0.09f, 2) }
        later(180) { tone(0, 1040f, 1040f, 260, 0.08f, 2) }
    }

    fun mapOpen() {
        tone(1, 400f, 600f, 70, 0.07f, 1)
        noiseHit(90, 0.05f, 0.6f)
    }

    fun levelUp() {
        tone(0, 330f, 330f, 120, 0.10f, 4)
        later(120) { tone(0, 440f, 440f, 120, 0.10f, 4) }
        later(240) { tone(0, 660f, 660f, 380, 0.10f, 6, 0.02f, 8f) }
    }

    // ================= старые вызовы =================

    fun ui() = tone(1, 900f, 1200f, 45, 0.09f, 1)

    fun alert() = tone(2, 520f, 780f, 220, 0.15f, 6, 0.03f, 18f)

    fun hit() {
        noiseHit(70, 0.20f, 0.55f)
        tone(2, 300f, 120f, 90, 0.13f, 1)
    }

    fun parryLegacy() = parry()

    fun death() = heroDeath()

    fun breach() {
        noiseHit(120, 0.10f, 0.5f)
        tone(1, 240f, 1800f, 200, 0.09f, 2)
    }
}
