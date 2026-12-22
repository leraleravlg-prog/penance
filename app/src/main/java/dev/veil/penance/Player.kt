package dev.veil.penance

import kotlin.math.abs
import kotlin.math.sign

class Player(x: Float, y: Float) : Actor(x, y) {
    var weapon = Arsenal.all[0]
    var atkPhase = 0
    var atkT = 0f
    var parryT = 0f
    var parryCd = 0f
    var parryLock = 0f
    var dashT = 0f
    var dashCd = 0f
    var dashMax = 1
    var coyote = 0f
    var jumpBuf = 0f
    var energy = 60f
    var energyMax = 60f
    var corrupt = 0f
    var corruptMax = 100f
    var glitch = 0
    var glitchMax = 4
    var ocT = 0f
    var invuln = 0f
    var ab: Abil? = null
    var abT = 0f
    var abTick = 0f
    var abPower = 1f
    var cd1 = 0f
    var cd2 = 0f
    var cd3 = 0f
    var guardT = 0f
    var guardMul = 1f
    var dmgMul = 1f
    var windowBonus = 0f
    var vamp = 0
    var coolMul = 1f
    var comboLeft = 0
    var riposteT = 0f
    var rootT = 0f
    var kills = 0
    var parries = 0
    private var stepAcc = 0f
    val hit = HashSet<Foe>()

    init {
        hp = 100f
        maxHp = 100f
    }

    val busy get() = atkPhase != 0
    fun parryOpen() = parryT > 0.18f
    fun riposteOpen() = riposteT > 0f

    fun step(g: Game, dt: Float) {
        val inp = g.input
        parryCd = (parryCd - dt).coerceAtLeast(0f)
        dashCd = (dashCd - dt).coerceAtLeast(0f)
        invuln = (invuln - dt).coerceAtLeast(0f)
        rootT = (rootT - dt).coerceAtLeast(0f)
        parryLock = (parryLock - dt).coerceAtLeast(0f)
        if (parryT > 0f) parryT = (parryT - dt).coerceAtLeast(0f)
        if (guardT > 0f) guardT = (guardT - dt).coerceAtLeast(0f)
        if (riposteT > 0f) riposteT = (riposteT - dt).coerceAtLeast(0f)
        energy = (energy + 7f * dt).coerceAtMost(energyMax)
        corrupt = (corrupt - 0.5f * dt).coerceAtLeast(0f)

        if (rootT > 0f) {
            vx *= 0.8f
            vy = (vy + 900f * dt).coerceAtMost(420f)
            move(g.world.room, dt, inp.down("down"))
            return
        }

        if (inp.down("parry") && parryT <= 0f && guardT <= 0f && parryCd <= 0f) guardT = 0.12f

        if (inp.down("parry") && inp.edge("atk")) g.combat.cast(0)
        else if (inp.down("jump") && inp.edge("atk")) g.combat.cast(1)
        else if (inp.down("dash") && inp.edge("atk")) g.combat.cast(2)

        if (atkPhase == 0 && !inp.down("parry") && !inp.down("jump") && !inp.down("dash") && inp.edge("atk")) startAttack()

        if (inp.edge("parry") && parryCd <= 0f && parryLock <= 0f) {
            parryT = 0.34f + windowBonus
            parryCd = 0.55f
            parryLock = 0.2f
        }

        if (inp.edge("dash") && dashCd <= 0f) {
            dashT = 0.17f
            dashCd = 0.5f
            invuln = 0.14f
            vx = face * 340f
        }
        dashT = (dashT - dt).coerceAtLeast(0f)

        val dir = when {
            inp.down("right") -> 1
            inp.down("left") -> -1
            else -> 0
        }
        if (dir != 0 && atkPhase == 0 && dashT <= 0f) {
            face = dir
            vx = dir * 118f
        } else if (dashT <= 0f && atkPhase == 0) {
            vx *= 0.72f
        }

        if (inp.edge("jump")) jumpBuf = 0.14f
        jumpBuf = (jumpBuf - dt).coerceAtLeast(0f)
        if (grounded) coyote = 0.1f else coyote = (coyote - dt).coerceAtLeast(0f)

        val room = g.world.room
        val wall = room.solid(((x + 7f * face) / TILE).toInt(), (y / TILE).toInt())
        if (!grounded && wall && dir == face && vy > 0f) vy = (vy * 0.5f).coerceAtMost(62f)
        vy = (vy + 900f * dt).coerceAtMost(420f)

        if (jumpBuf > 0f) {
            if (grounded || coyote > 0f) {
                vy = -272f
                jumpBuf = 0f
                coyote = 0f
            } else if (wall && dir == face) {
                vy = -250f
                vx = -face * 150f
                jumpBuf = 0f
            }
        }
        if (!inp.down("jump") && vy < -90f) vy += 700f * dt

        val ax = (x / TILE).toInt()
        val ay = ((y - 8f) / TILE).toInt()
        if (inp.edge("jump") && room.anchor(ax, ay) && "hook" in g.prog.unlocked) {
            vy = -430f
            jumpBuf = 0f
        }

        if (atkPhase != 0) {
            atkT -= dt
            if (atkT <= 0f) {
                when (atkPhase) {
                    1 -> { atkPhase = 2; atkT = weapon.active }
                    2 -> { atkPhase = 3; atkT = weapon.recover }
                    else -> { atkPhase = 0; atkT = 0f }
                }
            }
        }

        if (ab != null) {
            abT -= dt
            abTick += dt
            when (ab) {
                Abil.SPIN -> if (abTick > 0.12f) { abTick = 0f; g.combat.abilHit(34f, 34f, weapon.dmg * 0.9f, true) }
                Abil.POUND -> if (abTick > 0.1f) { abTick = 0f; g.combat.abilHit(46f, 30f, weapon.dmg * 1.5f, true) }
                Abil.PULL -> if (abTick > 0.06f) { abTick = 0f; pull(g) }
                Abil.BLINK -> if (abTick > 0.06f) { abTick = 0f; blink(g) }
                Abil.EXECUTE -> if (abTick > 0.1f) { abTick = 0f; execute(g) }
                Abil.FAN -> if (abTick > 0.14f) { abTick = 0f; g.combat.abilHit(48f, 40f, weapon.dmg * 1.1f, true) }
                Abil.COMBO -> if (abTick > 0.07f && comboLeft > 0) {
                    abTick = 0f
                    comboLeft--
                    g.combat.abilHit(26f, 16f, weapon.dmg * 0.8f)
                }
                else -> {}
            }
            if (abT <= 0f) { ab = null; abTick = 0f }
        }

        move(room, dt, drop = inp.down("down"))

        if (grounded && abs(vx) > 20f) {
            stepAcc += abs(vx) * dt
            if (stepAcc > 24f) {
                stepAcc = 0f
                val c0 = room.at((x / TILE).toInt(), ((y + 8f) / TILE).toInt())
                Sfx.step(when (c0) {
                    'S' -> 3
                    'F', 'A' -> 1
                    else -> if (room.solid((x / TILE).toInt(), ((y + 9f) / TILE).toInt())) 0 else 2
                })
            }
        }
    }

    private fun startAttack() {
        atkPhase = 1
        atkT = weapon.windup
        hit.clear()
    }

    private fun pull(g: Game) {
        val f = g.world.foes.filter { !it.dead }.minByOrNull { abs(it.x - x) + abs(it.y - y) * 0.5f } ?: return
        if (abs(f.x - x) > 160f) return
        f.x = x + face * 16f
        f.y = y
        f.stun = 0.5f
        g.combat.hurtFoe(f, weapon.dmg * 0.6f)
    }

    private fun blink(g: Game) {
        val f = g.world.foes.filter { !it.dead }.minByOrNull { abs(it.x - x) } ?: return
        x = f.x + (if (f.x > x) -14f else 14f)
        y = f.y
        invuln = 0.2f
    }

    private fun execute(g: Game) {
        for (f in g.world.foes) {
            if (f.dead) continue
            if (abs(f.x - x) > 40f) continue
            val th = if (f.boss) 0.15f else 0.3f
            g.combat.hurtFoe(f, if (f.hp / f.maxHp <= th) f.hp else weapon.dmg * 1.2f)
        }
    }
}
