package dev.veil.penance

/**
 * Взлом. Открывается только по порту после исповеди.
 * Надо повторить последовательность, пока не истекло время.
 */
class BreachRun {
    var open = false
    var mode = 0
    var t = 0f
    var limit = 3.2f
    var seq = IntArray(0)
    var pos = 0
    var miss = 0
    private var target: Foe? = null

    fun start(f: Foe) {
        target = f
        open = true
        t = 0f
        pos = 0
        miss = 0
        mode = 0
        limit = 2.8f + f.s.armor * 0.4f
        seq = IntArray(3 + f.s.armor) { (Math.random() * 4).toInt() }
    }

    fun press(dir: Int) {
        if (!open) return
        if (seq.getOrNull(pos) == dir) {
            pos++
        } else {
            miss++
            t += 0.22f
        }
    }

    fun tick(g: Game, dt: Float) {
        if (!open) return
        t += dt
        if (pos >= seq.size) {
            hit(g)
            return
        }
        if (t > limit) close()
    }

    private fun hit(g: Game) {
        val f = target
        if (f != null && !f.dead) {
            g.combat.hurtFoe(f, f.maxHp * 0.15f + 10f)
            f.stun = 1.1f
            f.portT = 0f
            g.prog.addCorrupt(-2f)
            g.say("СЕРВО ОТКАЗ")
            g.r.shake = 5f
        }
        close()
    }

    fun close() {
        open = false
        target = null
        seq = IntArray(0)
        pos = 0
        t = 0f
    }
}
