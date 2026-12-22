package dev.veil.penance

import kotlin.math.abs
import kotlin.random.Random

class Combat(private val g: Game) {
    private val rnd = Random(System.nanoTime())

    fun resolve(dt: Float) {
        val p = g.player
        hitPlayerAttack()
        for (f in g.world.foes) {
            if (f.dead) continue
            f.portT = (f.portT - dt).coerceAtLeast(0f)
            f.charmT = (f.charmT - dt).coerceAtLeast(0f)
            if (f.charmT > 0f) charmed(f, dt)
            if (!f.activeHit() || f.dealt) continue
            if (!f.overlaps(p)) continue
            f.dealt = true
            when {
                p.parryT > 0f && f.parryable -> perfectParry(f)
                p.guardT > 0f -> hurtPlayer(f.s.dmg * 0.45f, f.face)
                p.invuln > 0f -> {}
                else -> hurtPlayer(f.s.dmg, f.face)
            }
        }
        stepBolts(dt)
    }

    private fun perfectParry(f: Foe) {
        val p = g.player
        f.stun = 0.55f
        f.portT = 2.4f
        p.parries++
        p.riposteT = 0.65f
        p.energy = (p.energy + 14f).coerceAtMost(p.energyMax)
        p.hp = (p.hp + 4f).coerceAtMost(p.maxHp)
        p.corrupt = (p.corrupt + 1f).coerceAtMost(p.corruptMax)
        g.prog.contractParry()
        g.prog.questProgress("q_parry", g)
        g.breachDone = true
        g.lightPulse = 1f
        g.hitstop = 0.06f
        g.r.shake = 3f
        Sfx.parry()
    }

    private fun hitPlayerAttack() {
        val p = g.player
        if (p.atkPhase != 2) return
        val w = p.weapon
        val reach = w.reach * (1f + 0.06f * g.prog.wl(w.id, "wreach"))
        val bx = if (p.face > 0) p.x else p.x - reach
        for (f in g.world.foes) {
            if (f.dead || f in p.hit) continue
            if (bx < f.x + f.w / 2f && bx + reach > f.x - f.w / 2f &&
                p.y - w.tall / 2f < f.y + f.h / 2f && p.y + w.tall / 2f > f.y - f.h / 2f
            ) {
                p.hit.add(f)
                val rip = if (p.riposteT > 0f) 2.4f else 1f
                val crit = if (rnd.nextFloat() < 0.06f * g.prog.wl(w.id, "wcrit")) 1.8f else 1f
                hurtFoe(f, w.dmg * rip * crit)
                p.energy = (p.energy + 5f).coerceAtMost(p.energyMax)
                if (p.riposteT > 0f) Sfx.riposte()
                if (w.pierce) f.armor = (f.armor - 1).coerceAtLeast(0)
            }
        }
    }

    fun hurtFoe(f: Foe, raw: Float) {
        if (f.dead || f.invuln > 0f) return
        var dmg = raw * g.player.dmgMul * (1f + 0.10f * g.prog.wl(g.player.weapon.id, "wpower"))
        if (f.armor > 0) dmg *= 0.7f
        if (g.player.vamp > 0) g.player.hp = (g.player.hp + g.player.vamp).coerceAtMost(g.player.maxHp)
        f.hp -= dmg
        f.flash = 0.1f
        f.stun = (f.stun + 0.06f).coerceAtMost(0.7f)
        g.r.shake = 2f
        g.fx.add(floatArrayOf(f.x, f.y, (rnd.nextFloat() - 0.5f) * 90f, -70f, 0.4f))
        Sfx.hit()
        if (f.verdict) { g.verdictX = f.x; g.verdictY = f.y; g.verdictT = 3f }
        if (f.hp <= 0f) kill(f)
    }

    private fun kill(f: Foe) {
        f.dead = true
        g.player.kills++
        g.prog.addChrome(if (f.boss) 40 else 3 + rnd.nextInt(3))
        g.prog.questProgress("q_crawl", g)
        for (i in 0 until 6) g.fx.add(floatArrayOf(f.x, f.y,
            (rnd.nextFloat() - 0.5f) * 140f, -40f - rnd.nextFloat() * 90f, 0.6f))
        if (f.boss) g.onBossDead()
    }

    fun hurtPlayer(dmg: Float, kb: Int) {
        val p = g.player
        if (p.invuln > 0f) return
        val gd = if (p.guardT > 0f) dmg * p.guardMul else dmg
        p.hp -= gd
        p.invuln = 0.55f
        p.vx = kb * 130f
        p.vy = -110f
        p.corrupt = (p.corrupt + 1.5f).coerceAtMost(p.corruptMax)
        g.hitstop = 0.05f
        g.r.shake = 5f
        g.r.glitch = 1f
        g.r.vignette = (g.r.vignette + 0.6f).coerceAtMost(1f)
        if (p.hp <= 0f) g.die()
    }

    fun cast(slot: Int) {
        val p = g.player
        if (g.breach.open) { g.breach.mode = (g.breach.mode + 1) % 4; return }
        val a = p.weapon.abil.getOrNull(slot) ?: return
        if (p.energy < 10f || p.ab != null) return
        p.energy -= 10f * p.coolMul
        p.ab = a
        p.abT = 0.3f
        p.abTick = 0f
        p.abPower = 1f + 0.15f * g.prog.protocol + 0.2f * (g.prog.stage - 1)
        when (a) {
            Abil.DASH_SLASH -> { p.vx = 340f * p.face; p.invuln = 0.16f; abilHit(30f, 20f, p.weapon.dmg * 1.2f) }
            Abil.SPIN -> p.abT = 0.42f
            Abil.POUND -> { p.vy = -140f; p.abT = 0.4f }
            Abil.PULL -> p.abT = 0.2f
            Abil.BLINK -> p.abT = 0.18f
            Abil.EXECUTE -> p.abT = 0.25f
            Abil.FAN -> p.abT = 0.4f
            Abil.COMBO -> p.comboLeft = 4
            Abil.GUARD -> p.guardT = 0.7f
            Abil.PARITY -> p.parryT = 0.45f
        }
        g.say(Arsenal.nameOf(a))
        Sfx.breach()
    }

    fun abilHit(reach: Float, tall: Float, dmg: Float, both: Boolean = false) {
        val p = g.player
        val bx = if (p.face > 0) p.x else p.x - reach
        for (f in g.world.foes) {
            if (f.dead) continue
            if (f in p.hit && !both) continue
            if (bx < f.x + f.w / 2f && bx + reach > f.x - f.w / 2f &&
                p.y - tall / 2f < f.y + f.h / 2f && p.y + tall / 2f > f.y - f.h / 2f
            ) {
                p.hit.add(f)
                hurtFoe(f, dmg * p.abPower)
            }
        }
    }

    private fun stepBolts(dt: Float) {
        val p = g.player
        val it = g.world.bolts.iterator()
        while (it.hasNext()) {
            val b = it.next()
            b[0] += b[2] * dt
            b[1] += b[3] * dt
            b[3] += 300f * dt
            val hit = p.x - 8f < b[0] && p.x + 8f > b[0] && p.y - 12f < b[1] && p.y + 6f > b[1]
            if (hit) {
                if (p.parryT > 0f) {
                    p.energy = (p.energy + 8f).coerceAtMost(p.energyMax)
                    Sfx.parry()
                } else if (p.invuln <= 0f) {
                    hurtPlayer(b[4], if (b[2] > 0f) 1 else -1)
                }
                it.remove()
            } else if (b[1] > g.world.room.h * TILE + 40f) it.remove()
        }
    }

    fun charmed(f: Foe, dt: Float) {
        val ally = g.world.foes.filter { it !== f && !it.dead }
        for (a in ally) {
            if (abs(a.x - f.x) < 40f && a.cd <= 0f) {
                a.cd = 1.2f
                a.hp = (a.hp + 3f).coerceAtMost(a.maxHp)
            }
        }
    }
}
