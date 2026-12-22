package dev.veil.penance

import kotlin.math.abs

/** HUD, диалоги, окно взлома, тосты, подсказки. */
class Ui(private val g: Game, private val s: Settings) {

    fun tick(dt: Float) {
        g.toastT = (g.toastT - dt).coerceAtLeast(0f)
        if (g.dialog != null) g.dialogT += dt
    }

    fun draw() {
        val r = g.r
        val c = r.c
        hud()
        if (g.breach.open) breachBox()
        g.dialog?.let { dialogBox(it) }
        toast()
        if (g.endingId.isNotEmpty()) endingCard()
    }

    private fun hud() {
        val r = g.r
        val c = r.c
        val p = g.player

        r.text("HP", 12f, 18f, 0.8f, 0xFF6E6455.toInt(), 0)
        r.bar(c, 12f, 24f, 132f, 8f, p.hp / p.maxHp, 0xFFB03A3A.toInt())
        r.text("${p.hp.toInt()}", 150f, 26f, 0.8f, 0xFFD8C6A0.toInt(), 0)

        if (!g.jamT.let { it > 0f }) {
            r.text("ЭН", 12f, 42f, 0.8f, 0xFF6E6455.toInt(), 0)
            r.bar(c, 12f, 48f, 132f, 6f, p.energy / p.energyMax, 0xFF3A8AB0.toInt())
        }

        r.text("ХРОМ ${g.prog.chrome}", c.width - 12f, 18f, 0.9f, 0xFFC08A3A.toInt(), 2)

        val st = g.prog.stage
        r.text("СТАДИЯ $st", c.width - 12f, 34f, 0.8f, 0xFF9C8E74.toInt(), 2)

        if (g.prog.corrupt > 1f) {
            r.bar(c, 12f, 60f, 132f, 4f, g.prog.corrupt / 100f, 0xFF8A3AC0.toInt())
            if (g.prog.corrupt > 60f) r.text("ПОРЧА", 150f, 62f, 0.7f, 0xFFB07AD8.toInt(), 0)
        }

        val w = p.weapon
        r.text(w.name, 12f, c.height - 16f, 0.85f, 0xFF9C8E74.toInt(), 0)
        for (i in w.abil.indices) {
            val x = 12f + i * 26f
            r.frame(c, x, c.height - 40f, 22f, 18f, 0xFF7A5A2E.toInt())
            r.text("${i + 1}", x + 8f, c.height - 34f, 0.7f, 0xFFC08A3A.toInt(), 0)
        }

        if (p.riposteT > 0f) {
            r.text("РИПОСТ", c.width / 2f, c.height * 0.6f, 1.4f, 0xFFFFD98A.toInt(), 1)
        }

        Tutorial.current(g)?.let { h ->
            val ww = h.text.length * 5.2f + 24f
            r.rect(c, c.width / 2f - ww / 2f, c.height - 78f, ww, 22f, 0xCC05070C.toInt())
            r.frame(c, c.width / 2f - ww / 2f, c.height - 78f, ww, 22f, 0xFF7A5A2E.toInt())
            r.text(h.text, c.width / 2f, c.height - 68f, 0.85f, 0xFFD8C6A0.toInt(), 1)
        }
    }

    private fun breachBox() {
        val r = g.r
        val c = r.c
        val b = g.breach
        val w = 46f * b.seq.size + 24f
        val x = c.width / 2f - w / 2f
        val y = c.height * 0.3f
        r.rect(c, x, y, w, 56f, 0xE60A0C12.toInt())
        r.frame(c, x, y, w, 56f, 0xFF3A8AB0.toInt())
        r.text("ПОРТ", c.width / 2f, y + 14f, 0.8f, 0xFF3A8AB0.toInt(), 1)

        val glyph = arrayOf("◄", "▲", "▼", "►")
        for (i in b.seq.indices) {
            val gx = x + 18f + i * 46f
            val ok = i < b.pos
            r.frame(c, gx, y + 24f, 34f, 24f, if (ok) 0xFF3AB07A.toInt() else 0xFF3A4450.toInt())
            r.text(glyph[b.seq[i]], gx + 12f, y + 30f, 1.2f, if (ok) 0xFF9CE8C0.toInt() else 0xFF6E8090.toInt(), 0)
        }
        r.bar(c, x, y + 52f, w, 3f, 1f - (b.t / b.limit).coerceIn(0f, 1f), 0xFF3A8AB0.toInt())
    }

    private fun dialogBox(q: Quest) {
        val r = g.r
        val c = r.c
        val y = c.height - 150f
        r.rect(c, 16f, y, c.width - 32f, 92f, 0xEE05070C.toInt())
        r.frame(c, 16f, y, c.width - 32f, 92f, 0xFF7A5A2E.toInt())
        r.text(q.npc, 28f, y + 16f, 1f, 0xFFC08A3A.toInt(), 0)
        var ty = y + 34f
        var line = ""
        var n = 0
        for (word in q.text.split(" ")) {
            if ((line + word).length > 42) {
                r.text(line, 28f, ty, 0.85f, 0xFFD8C6A0.toInt(), 0)
                ty += 14f
                n++
                line = ""
                if (n >= 3) break
            }
            line += "$word "
        }
        if (line.isNotEmpty() && n < 3) r.text(line, 28f, ty, 0.85f, 0xFFD8C6A0.toInt(), 0)
        r.text("ACT — принять", 28f, y + 78f, 0.75f, 0xFF6E6455.toInt(), 0)
    }

    private fun toast() {
        if (g.toastT <= 0f || g.toast.isEmpty()) return
        val r = g.r
        val c = r.c
        val a = (g.toastT / 0.6f).coerceIn(0f, 1f)
        val w = g.toast.length * 6f + 24f
        r.rect(c, c.width / 2f - w / 2f, 78f, w, 22f, ((0xCC * a).toInt() shl 24) or 0x05070C)
        r.text(g.toast, c.width / 2f, 88f, 0.9f, 0xFFD8C6A0.toInt(), 1)
    }

    private fun endingCard() {
        val r = g.r
        val c = r.c
        val e = Endings.byId(g.endingId) ?: return
        r.rect(c, 0f, 0f, c.width.toFloat(), c.height.toFloat(), 0xF205070C.toInt())
        r.text(e.title, c.width / 2f, c.height * 0.3f, 2.2f, 0xFFFFD98A.toInt(), 1)
        var ty = c.height * 0.42f
        for (line in e.text.split("\n")) {
            r.text(line, c.width / 2f, ty, 0.9f, 0xFF9C8E74.toInt(), 1)
            ty += 16f
        }
        r.text("ACT — в главное", c.width / 2f, c.height - 40f, 0.85f, 0xFF6E6455.toInt(), 1)
    }

    fun breachTick(dt: Float) = g.breach.tick(g, dt)
}
