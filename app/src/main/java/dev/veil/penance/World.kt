package dev.veil.penance

import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.sign

private val takenMap = HashMap<Int, MutableSet<String>>()

val Room.taken: MutableSet<String>
    get() = takenMap.getOrPut(System.identityHashCode(this)) { HashSet() }

fun Room.isTerminal(x: Int, y: Int) = at(x, y) == 'T'
fun Room.isForge(x: Int, y: Int) = at(x, y) == 'R'
fun Room.isShrine(x: Int, y: Int) = at(x, y) == 'Y'
fun Room.isSpike(x: Int, y: Int) = spike(x, y)

class World(private val g: Game) {
    var room: Room = g.gen()
    val foes = ArrayList<Foe>()
    val bolts = ArrayList<FloatArray>()
    val blades = ArrayList<Vec>()
    val planted = ArrayList<FloatArray>()
    val smoke = ArrayList<FloatArray>()
    var camX = 0f
    var camY = 0f
    var cleared = false

    fun spawnAt(from: Dir) {
        foes.clear(); bolts.clear(); blades.clear(); planted.clear(); smoke.clear()
        g.fx.clear()
        takenMap.clear()
        val hpK = if (g.settings.hard) 1.25f else 1f
        for (k in room.foes) {
            val f = Foe(k, (8 + g.rnd.nextInt(room.w - 14)) * TILE, (room.h - 4) * TILE)
            f.hp = f.maxHp * (1f + g.mobHpBonus) * hpK
            f.maxHp = f.hp
            foes.add(f)
        }
        if (room.kind == Kind.BOSS) {
            val b = Foe(Zone.all[g.zone].boss, room.w * TILE / 2f, (room.h - 6) * TILE)
            b.hp = b.maxHp * hpK
            b.maxHp = b.hp
            foes.add(b)
            g.bossNoOc = true
        }
        val p = g.player
        when (from) {
            Dir.L -> { p.x = room.w * TILE - 24f; p.y = (room.h - 4) * TILE }
            Dir.R -> { p.x = 24f; p.y = (room.h - 4) * TILE }
            Dir.U -> { p.x = room.w * TILE / 2f; p.y = (room.h - 5) * TILE }
            Dir.D -> { p.x = room.w * TILE / 2f + 96f; p.y = 48f }
        }
        p.vx = 0f; p.vy = 0f; p.invuln = 1f
        cleared = false
        camX = p.x - VW / 2f
        camY = p.y - VH / 2f
        g.visited.add("${g.zone}:${g.idx}")
        g.save.setI("zone", g.zone)
        g.save.setI("idx", g.idx)
    }

    fun respawn(bonus: Float) {
        foes.clear(); bolts.clear(); blades.clear(); planted.clear(); smoke.clear()
        for (k in room.foes) {
            val f = Foe(k, (8 + g.rnd.nextInt(room.w - 14)) * TILE, (room.h - 4) * TILE)
            f.hp = f.maxHp * (1f + bonus)
            f.maxHp = f.hp
            foes.add(f)
        }
        if (room.kind == Kind.BOSS && !g.bossPaid) {
            val b = Foe(Zone.all[g.zone].boss, room.w * TILE / 2f, (room.h - 6) * TILE)
            foes.add(b)
        }
        cleared = false
    }

    fun go(d: Dir) {
        val target = room.doors[d] ?: return
        if (target < 0) { prevZone(); return }
        g.idx = target
        room = g.gen()
        spawnAt(d)
        g.say(Zone.all[g.zone].name)
    }

    private fun nextZone() {
        if (g.zone >= Zone.all.lastIndex) return
        g.zone++
        g.idx = 0
        room = g.gen()
        spawnAt(Dir.R)
        g.say(Zone.all[g.zone].name)
    }

    private fun prevZone() {
        if (g.zone <= 0) return
        g.zone--
        g.idx = Zone.ROOMS - 1
        room = g.gen()
        spawnAt(Dir.L)
        g.say(Zone.all[g.zone].name)
    }

    fun step(dt: Float) {
        val p = g.player
        for (f in foes) {
            if (f.dead) continue
            f.stun = (f.stun - dt).coerceAtLeast(0f)
            f.cd = (f.cd - dt).coerceAtLeast(0f)
            f.flash = (f.flash - dt).coerceAtLeast(0f)
            if (f.stun > 0f) { f.vx = 0f; f.move(room, dt); continue }

            val dx = p.x - f.x
            val dy = p.y - f.y
            val dist = abs(dx) + abs(dy) * 0.6f
            if (dist < 220f) f.alert = 2f
            f.alert = (f.alert - dt).coerceAtLeast(0f)

            if (f.windup > 0f) {
                f.windup -= dt
                f.vx = 0f
                if (f.windup <= 0f) {
                    f.active = 0.12f
                    f.dealt = false
                    f.onActive(g)
                }
            } else if (f.active > 0f) {
                f.active -= dt
                f.vx = 0f
            } else if (f.recover > 0f) {
                f.recover -= dt
                f.vx *= 0.85f
            } else if (f.alert > 0f) {
                if (f.face.toFloat() * dx < 0f) f.face = -f.face
                if (dist < f.s.reach * 0.8f && f.cd <= 0f) {
                    f.startWindup(g, 0.26f, 1.2f)
                } else {
                    f.vx = sign(dx) * f.s.speed
                }
            } else {
                f.vx *= 0.9f
            }
            f.move(room, dt)
            if (f.y > room.h * TILE + 60f) f.y = 20f
        }

        val it = blades.iterator()
        while (it.hasNext()) {
            val v = it.next()
            v.x += (if (p.x > v.x) 170f else -170f) * dt
            if (abs(v.x - p.x) < 14f && abs(v.y - p.y) < 18f) {
                if (p.parryT <= 0f) g.combat.hurtPlayer(9f, 0)
                it.remove()
            }
            if (v.x < 0f || v.x > room.w * TILE) it.remove()
        }

        cam(dt)
        if (foes.all { it.dead } && !cleared) {
            cleared = true
            if (room.kind == Kind.BLACKOUT) g.prog.unlocked.add("black_${g.zone}")
        }
        if (cleared) doorsCheck()
    }

    private fun doorsCheck() {
        val p = g.player
        if (p.x < 8f) {
            if (room.doors.containsKey(Dir.L)) go(Dir.L) else prevZone()
        } else if (p.x > room.w * TILE - 8f) {
            if (room.doors.containsKey(Dir.R)) go(Dir.R) else nextZone()
        } else if (p.y < 10f && room.doors.containsKey(Dir.U)) {
            go(Dir.U)
        } else if (p.y > room.h * TILE - 6f && room.doors.containsKey(Dir.D)) {
            go(Dir.D)
        }
    }

    private fun cam(dt: Float) {
        val p = g.player
        val tx = p.x - VW / 2f
        val ty = p.y - VH / 2f
        camX += (tx - camX) * (dt * 7f).coerceAtMost(1f)
        camY += (ty - camY) * (dt * 7f).coerceAtMost(1f)
        camX = camX.coerceIn(0f, (room.w * TILE - VW).coerceAtLeast(0f))
        camY = camY.coerceIn(0f, (room.h * TILE - VH).coerceAtLeast(0f))
    }

    fun draw() {
        val r = g.r
        val c = r.c
        val bg = SpriteMap.zoneBg(g.zone)
        val b = Sprites.get(bg)
        if (b != null) {
            c.drawBitmap(b, null, RectF(0f, 0f, c.width.toFloat(), c.height.toFloat()), r.paint)
        }
        for (y in 0 until room.h) {
            for (x in 0 until room.w) {
                val sx = x * TILE - camX
                val sy = y * TILE - camY
                if (sx < -TILE || sy < -TILE || sx > c.width || sy > c.height) continue
                when (room.at(x, y)) {
                    '#' -> r.rect(c, sx, sy, TILE, TILE, 0xFF1A1F28.toInt())
                    '=' -> r.rect(c, sx, sy, TILE, 4f, 0xFF2E3644.toInt())
                    'S' -> r.rect(c, sx + 2f, sy + TILE - 5f, TILE - 4f, 5f, 0xFFB03A3A.toInt())
                    'T' -> {
                        r.rect(c, sx + 1f, sy - 10f, TILE - 2f, TILE + 10f, 0xFF243040.toInt())
                        r.rect(c, sx + 4f, sy - 6f, TILE - 8f, 5f, 0xFF52E0C0.toInt())
                    }
                    'R' -> {
                        r.rect(c, sx, sy + TILE - 8f, TILE, 8f, 0xFF3A2E24.toInt())
                        r.rect(c, sx + 3f, sy + TILE - 14f, TILE - 6f, 6f, 0xFF8A6A3A.toInt())
                    }
                    'Y' -> {
                        r.rect(c, sx + 3f, sy + TILE - 14f, TILE - 6f, 14f, 0xFF3A2E44.toInt())
                        r.rect(c, sx + 5f, sy + TILE - 11f, TILE - 10f, 4f, 0xFFC08AD8.toInt())
                    }
                    'F' -> r.rect(c, sx, sy, TILE, TILE, 0xFF2A2028.toInt())
                    'A' -> r.rect(c, sx, sy, TILE, TILE, 0xFF232A24.toInt())
                }
            }
        }
        for (f in foes) {
            if (f.dead) continue
            val sx = f.x - camX
            val sy = f.y - camY
            if (f.windup > 0f) r.rect(c, sx - 10f, sy - 26f, 20f, 3f, 0xFFFFD98A.toInt())
            if (f.portT > 0f) r.frame(c, sx - 9f, sy - 22f, 18f, 22f, 0xFF52E0C0.toInt())
        }
        for (v in blades) {
            r.rect(c, v.x - camX - 4f, v.y - camY - 2f, 8f, 4f, 0xFFB0B8C0.toInt())
        }
        for (v in bolts) {
            r.rect(c, v[0] - camX - 3f, v[1] - camY - 3f, 6f, 6f, 0xFFFF8A5B.toInt())
        }
    }

    fun drawFx(list: List<FloatArray>) {
        val r = g.r
        for (f in list) {
            r.rect(r.c, f[0] - camX - 1f, f[1] - camY - 1f, 2.5f, 2.5f, 0xFFFFD98A.toInt())
        }
    }
}
