package dev.veil.penance

class Ui(private val g: Game, private val s: Settings) {

    fun tick(dt: Float) {
        g.toastT = (g.toastT - dt).coerceAtLeast(0f)
        if (g.dialog != null) g.dialogT += dt
    }

        fun draw() {
        hud()
        if (g.state == S.PLAY) questTag()
        if (g.breach.open) breachBox()
        if (g.breach.open) breachBox()
        g.dialog?.let { dialogBox(it) }
        toast()
        if (g.state == S.PLAY) controls()
        if (g.endingId.isNotEmpty()) endingCard()
    }

    private fun abilIcon(a: Abil): String = when (a) {
        Abil.DASH_SLASH -> "a_dash"
        Abil.SPIN -> "a_spin"
        Abil.POUND -> "a_pound"
        Abil.PULL -> "a_pull"
        Abil.BLINK -> "a_blink"
        Abil.EXECUTE -> "a_exec"
        Abil.FAN -> "a_fan"
        Abil.COMBO -> "a_combo"
        Abil.GUARD -> "a_guard"
        Abil.PARITY -> "a_parity"
        else -> "a_exec"
    }

    private fun hud() {
        val r = g.r
        val c = r.c
        val p = g.player

        r.sprite("h_hp", 92f, 36f, 168f, 32f)
        r.bar(c, 24f, 24f, 136f, 10f, p.hp / p.maxHp, 0xFFB03A3A.toInt())
        r.text("${p.hp.toInt()}", 172f, 33f, 1.1f, 0xFFD8C6A0.toInt(), 0)

        if (g.prog.jamT <= 0f) {
            r.sprite("h_energy", 92f, 60f, 168f, 24f)
            r.bar(c, 24f, 48f, 136f, 7f, p.energy / p.energyMax, 0xFF3A8AB0.toInt())
        }

        if (p.corrupt > 1f) {
            r.sprite("h_corrupt", 20f, 84f, 16f, 16f)
            r.bar(c, 34f, 74f, 120f, 5f, p.corrupt / p.corruptMax, 0xFF8A3AC0.toInt())
            if (p.corrupt > 60f) r.text("ПОРЧА", 34f, 92f, 0.85f, 0xFFB07AD8.toInt(), 0)
        }

        r.sprite("h_chrome", VW - 84f, 30f, 18f, 18f)
        r.text("${g.prog.chrome}", VW - 70f, 29f, 1.3f, 0xFFC08A3A.toInt(), 0)
        r.text("СТАДИЯ ${g.prog.stage}", VW - 12f, 46f, 1f, 0xFF9C8E74.toInt(), 2)

        if (p.comboLeft > 0) {
            r.sprite("h_combo", VW - 58f, 78f, 18f, 18f)
            r.text("x${p.comboLeft}", VW - 46f, 76f, 1.2f, 0xFFFFD98A.toInt(), 0)
        }

        val boss = g.world.foes.firstOrNull { it.boss && !it.dead }
        if (boss != null) {
            r.sprite(boss.s.sprite, VW / 2f - 128f, 118f, 36f, 36f)
            r.sprite("h_boss", VW / 2f, 114f, 224f, 18f)
            r.bar(c, VW / 2f - 100f, 106f, 200f, 7f, boss.hp / boss.maxHp, 0xFFB03A3A.toInt())
        }

        val w = p.weapon
        r.text(w.name, 152f, 224f, 1f, 0xFF9C8E74.toInt(), 0)
        for (i in w.abil.indices) {
            val x = 152f + i * 30f
            r.sprite("h_slot", x + 12f, VH - 14f, 26f, 26f)
            r.sprite(abilIcon(w.abil[i]), x + 12f, VH - 12f, 20f, 20f)
            if (p.energy < 10f || p.ab != null) r.rect(c, x - 1f, VH - 27f, 26f, 26f, 0x77000000)
            r.text("${i + 1}", x + 1f, VH - 2f, 0.8f, 0xFFC08A3A.toInt(), 0)
        }

        if (p.riposteT > 0f) r.text("РИПОСТ", VW / 2f, VH * 0.55f, 1.6f, 0xFFFFD98A.toInt(), 1)

        Tutorial.current(g)?.let { h ->
            val ww = h.text.length * 4.4f + 20f
            r.rect(c, VW / 2f - ww / 2f, VH - 74f, ww, 20f, 0xCC05070C.toInt())
            r.frame(c, VW / 2f - ww / 2f, VH - 74f, ww, 20f, 0xFF7A5A2E.toInt())
            r.text(h.text, VW / 2f, VH - 60f, 0.95f, 0xFFD8C6A0.toInt(), 1)
        }
        
    }
private fun questTag() {
        val id = g.prog.questsTaken.firstOrNull { it !in g.prog.questsDone } ?: return
        val q = Quests.byId(id) ?: return
        val r = g.r
        r.sprite("h_quest", 20f, 112f, 18f, 18f)
        r.text("ПОРУЧЕНИЕ: " + q.npc, 32f, 110f, 0.8f, 0xFFC08A3A.toInt(), 0)
}

    private fun controls() 
        val r = g.r
        val c = r.c
        val l = Layout

        r.spriteSq("stick_base", l.stickX, l.stickY, l.stickR * 2f)
        val kx = l.stickX + g.input.stickX * l.stickR * 0.65f
        val ky = l.stickY + g.input.stickY * l.stickR * 0.65f
        r.rect(c, kx - 12f, ky - 12f, 24f, 24f, 0xCCD8C6A0.toInt())
        r.frame(c, kx - 12f, ky - 12f, 24f, 24f, 0xFF0A0C12.toInt())

        for (b in l.buttons) {
            val key = when (b.id) {
                "atk" -> "btn_atk"
                "parry" -> "btn_parry"
                "dash" -> "btn_dash"
                "jump" -> "btn_jump"
                "act" -> "btn_act"
                "map" -> "btn_map"
                "pause" -> "btn_pause"
                else -> continue
            }
            val on = g.input.down(b.id)
            val size = b.r * 2f * (if (on) 0.88f else 1f)
            r.spriteSq(key, b.x, b.y, size)
            if (on) r.frame(c, b.x - b.r, b.y - b.r, b.r * 2f, b.r * 2f, 0xFFFFD98A.toInt())
        }
    }

    private fun breachBox() {
        val r = g.r
        val c = r.c
        val b = g.breach
        val w = 40f * b.seq.size + 20f
        val x = VW / 2f - w / 2f
        val y = VH * 0.28f
        r.rect(c, x, y, w, 52f, 0xE60A0C12.toInt())
        r.frame(c, x, y, w, 52f, 0xFF3A8AB0.toInt())
        r.text("ПОРТ", VW / 2f, y + 16f, 1f, 0xFF3A8AB0.toInt(), 1)

        val glyph = arrayOf("◄", "▲", "▼", "►")
        for (i in b.seq.indices) {
            val gx = x + 16f + i * 40f
            val ok = i < b.pos
            r.frame(c, gx, y + 24f, 30f, 20f, if (ok) 0xFF3AB07A.toInt() else 0xFF3A4450.toInt())
            r.text(glyph[b.seq[i]], gx + 10f, y + 40f, 1.4f,
                if (ok) 0xFF9CE8C0.toInt() else 0xFF6E8090.toInt(), 0)
        }
        r.bar(c, x, y + 48f, w, 3f, 1f - (b.t / b.limit).coerceIn(0f, 1f), 0xFF3A8AB0.toInt())
    }

    private fun dialogBox(q: Quest) {
        val r = g.r
        val c = r.c
        val y = VH - 140f
        r.rect(c, 14f, y, VW - 28f, 84f, 0xEE05070C.toInt())
        r.frame(c, 14f, y, VW - 28f, 84f, 0xFF7A5A2E.toInt())
        r.text(q.npc, 24f, y + 18f, 1.2f, 0xFFC08A3A.toInt(), 0)
        var ty = y + 34f
        var line = ""
        var n = 0
        for (word in q.text.split(" ")) {
            if ((line + word).length > 44) {
                r.text(line, 24f, ty, 1f, 0xFFD8C6A0.toInt(), 0)
                ty += 13f
                n++
                line = ""
                if (n >= 3) break
            }
            line += "$word "
        }
        if (line.isNotEmpty() && n < 3) r.text(line, 24f, ty, 1f, 0xFFD8C6A0.toInt(), 0)
        r.text("ACT — принять", 24f, y + 74f, 0.9f, 0xFF6E6455.toInt(), 0)
    }

    private fun toast() {
        if (g.toastT <= 0f || g.toast.isEmpty()) return
        val r = g.r
        val c = r.c
        val a = (g.toastT / 0.6f).coerceIn(0f, 1f)
        val w = g.toast.length * 5.4f + 20f
        r.rect(c, VW / 2f - w / 2f, 74f, w, 20f, ((0xCC * a).toInt() shl 24) or 0x05070C)
        r.text(g.toast, VW / 2f, 88f, 1.1f, 0xFFD8C6A0.toInt(), 1)
    {
            
 private fun endingCard() {
        val r = g.r
        val c = r.c
        val e = Endings.byId(g.endingId) ?: return
        r.rect(c, 0f, 0f, VW, VH, 0xF205070C.toInt())
        r.sprite("end_" + g.endingId, VW / 2f, 104f, 144f, 92f)
        r.frame(c, VW / 2f - 72f, 12f, 144f, 92f, 0xFF7A5A2E.toInt())
        r.text(e.title, VW / 2f, 126f, 2.2f, 0xFFFFD98A.toInt(), 1)
        var ty = 146f
        for (line in e.text.split("\n")) {
            r.text(line, VW / 2f, ty, 1f, 0xFF9C8E74.toInt(), 1)
            ty += 13f
        }
        r.text("ACT — в главное", VW / 2f, VH - 16f, 1f, 0xFF6E6455.toInt(), 1)
    }

    fun breachTick(dt: Float) = g.breach.tick(g, dt)
}
