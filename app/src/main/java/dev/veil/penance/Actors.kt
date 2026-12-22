package dev.veil.penance

import kotlin.math.abs
import kotlin.math.sign

enum class Abil { DASH_SLASH, SPIN, POUND, PULL, BLINK, EXECUTE, FAN, COMBO, GUARD, PARITY }

abstract class Actor(var x: Float, var y: Float) {
    val w = 12f
    val h = 14f
    var vx = 0f
    var vy = 0f
    var face = 1
    var grounded = false
    var hp = 10f
    var maxHp = 10f
    var stun = 0f
    var flash = 0f

    val left get() = x - w / 2f
    val top get() = y - h / 2f

    fun overlaps(o: Actor) =
        left < o.left + o.w && left + w > o.left && top < o.top + o.h && top + h > o.top

    fun move(l: Room, dt: Float, drop: Boolean = false) {
        vx = vx.coerceIn(-380f, 380f)
        val nx = x + vx * dt
        if (blockX(l, nx, y)) vx = 0f else x = nx
        val ny = y + vy * dt
        grounded = false
        if (blockY(l, x, ny, drop)) {
            if (vy > 0f) grounded = true
            vy = 0f
        } else y = ny
    }

    private fun blockX(l: Room, nx: Float, yy: Float): Boolean {
        val t0 = ((nx - w / 2f) / TILE).toInt()
        val t1 = ((nx + w / 2f) / TILE).toInt()
        val r0 = ((yy - h / 2f) / TILE).toInt()
        val r1 = ((yy + h / 2f - 1f) / TILE).toInt()
        for (ty in r0..r1) for (tx in t0..t1) if (l.solid(tx, ty)) return true
        return false
    }

    private fun blockY(l: Room, xx: Float, ny: Float, drop: Boolean): Boolean {
        val t0 = ((xx - w / 2f) / TILE).toInt()
        val t1 = ((xx + w / 2f) / TILE).toInt()
        val r0 = ((ny - h / 2f) / TILE).toInt()
        val r1 = ((ny + h / 2f) / TILE).toInt()
        for (ty in r0..r1) for (tx in t0..t1) {
            if (l.solid(tx, ty)) return true
            if (!drop && vy > 0f && l.oneway(tx, ty) && y + h / 2f <= ty * TILE + 2f) return true
        }
        return false
    }
}

class FoeSpec(
    val hp: Float,
    val dmg: Float,
    val speed: Float,
    val reach: Float,
    val armor: Int,
    val fly: Boolean,
    val color: Int,
    val sprite: String,
    val boss: Boolean,
    val tint: Int = 255
)

object Bestiary {
    fun spec(k: Char): FoeSpec = when (k) {
        'E' -> FoeSpec(26f, 10f, 46f, 22f, 0, false, 0xFF8A5B6B.toInt(), "e_crawler", false)
        'W' -> FoeSpec(74f, 16f, 34f, 30f, 2, false, 0xFF5B6B8A.toInt(), "e_warden", false)
        'G' -> FoeSpec(34f, 12f, 20f, 170f, 0, true, 0xFF6E8A6B.toInt(), "e_spitter", false)
        'L' -> FoeSpec(22f, 9f, 78f, 20f, 0, false, 0xFF8A6E4A.toInt(), "e_leech", false)
        'H' -> FoeSpec(48f, 8f, 26f, 26f, 1, false, 0xFF8A7A9E.toInt(), "e_cantor", false)
        'C' -> FoeSpec(40f, 14f, 40f, 26f, 0, true, 0xFF7A6E8A.toInt(), "e_censer", false)
        'K' -> FoeSpec(44f, 13f, 52f, 26f, 0, false, 0xFFC9A6B4.toInt(), "e_chorister", false)
        'X' -> FoeSpec(88f, 19f, 40f, 34f, 1, false, 0xFF7A5B44.toInt(), "e_examiner", false)
        'S' -> FoeSpec(60f, 15f, 44f, 28f, 0, false, 0xFF8A7A55.toInt(), "e_collector", false)
        'N' -> FoeSpec(30f, 11f, 72f, 20f, 0, false, 0xFF8A4A4A.toInt(), "e_nailwalker", false)
        'R' -> FoeSpec(55f, 12f, 22f, 150f, 0, false, 0xFF6A6A72.toInt(), "e_weeper", false)
        'T' -> FoeSpec(115f, 22f, 30f, 34f, 3, false, 0xFF4A4A44.toInt(), "e_hauler", false)
        'V' -> FoeSpec(40f, 16f, 26f, 26f, 0, true, 0xFFA88A80.toInt(), "e_hanger", false)
        'Q' -> FoeSpec(35f, 10f, 46f, 70f, 0, true, 0xFFB8C4C8.toInt(), "e_communicant", false)
        'Y' -> FoeSpec(70f, 14f, 0f, 34f, 1, false, 0xFF5A5A62.toInt(), "e_chaplain", false)
        'Z' -> FoeSpec(80f, 20f, 26f, 200f, 1, false, 0xFF8A6A3A.toInt(), "e_bellringer", false)
        'D' -> FoeSpec(46f, 8f, 34f, 90f, 0, false, 0xFF4A4A4A.toInt(), "e_smoker", false)
        'F' -> FoeSpec(38f, 13f, 88f, 22f, 0, false, 0xFF3A3A44.toInt(), "e_seamstress", false)
        'M' -> FoeSpec(150f, 18f, 24f, 28f, 2, false, 0xFF7A6A4A.toInt(), "e_mummy", false)
        'O' -> FoeSpec(52f, 15f, 18f, 120f, 0, false, 0xFF6A5A70.toInt(), "e_wailer", false)
        'U' -> FoeSpec(28f, 0f, 40f, 20f, 0, false, 0xFF9A5A3A.toInt(), "e_ashurn", false)
        'J' -> FoeSpec(64f, 10f, 40f, 30f, 0, false, 0xFF8A7A4A.toInt(), "e_deacon", false)
        'i' -> FoeSpec(52f, 15f, 76f, 24f, 0, false, 0xFF7A8A9A.toInt(), "e_examiner", false)
        'k' -> FoeSpec(96f, 19f, 36f, 34f, 2, false, 0xFF6A5A44.toInt(), "e_warden", false)
        'n' -> FoeSpec(44f, 14f, 30f, 190f, 0, false, 0xFF8A7A5A.toInt(), "e_cantor", false)
        'p' -> FoeSpec(26f, 10f, 92f, 18f, 0, false, 0xFF7A6A5A.toInt(), "e_nailwalker", false)
        'r' -> FoeSpec(58f, 8f, 24f, 150f, 1, false, 0xFF5A7A7A.toInt(), "e_deacon", false)
        'u' -> FoeSpec(160f, 24f, 20f, 32f, 3, false, 0xFF6A5A5A.toInt(), "e_hauler", false)
        else -> Bosses.byId(k)?.let { b ->
            FoeSpec(b.hp, b.dmg, b.speed, 38f, if (b.secret) 3 else 2, false, 0xFFA33A3A.toInt(), b.sprite, true)
        } ?: FoeSpec(560f, 26f, 60f, 38f, 2, false, 0xFF52F2E0.toInt(), "b_4", true)
    }
}

class Boss(val id: Char, val name: String, val hp: Float, val dmg: Float, val speed: Float, val sprite: String, val secret: Boolean = false)

object Bosses {
    val all = listOf(
        Boss('1', "ПАЛАЧ-СЕРВО", 320f, 20f, 58f, "b_1"),
        Boss('2', "ХОР-МАТЬ", 380f, 18f, 44f, "b_2"),
        Boss('3', "МЯСНИК-РЕГЕНТ", 440f, 24f, 66f, "b_3"),
        Boss('4', "ХОР", 560f, 26f, 60f, "b_4"),
        Boss('5', "ПЕНИТЕЛЬ-КАДИЛЬЩИК", 400f, 22f, 40f, "b_5"),
        Boss('6', "СЛЕПАЯ ХОРОВАЯ", 360f, 21f, 34f, "b_6"),
        Boss('7', "БЛИЗНЕЦЫ-ЗАПИРАЮЩИЕ", 420f, 19f, 52f, "b_7"),
        Boss('8', "ЛИТЕЙЩИК", 480f, 25f, 38f, "b_8"),
        Boss('9', "ПРЕЛАТ ПУСТОТЫ", 500f, 24f, 44f, "b_9"),
        Boss('a', "ПЕРВЫЙ КЛИНОК", 620f, 28f, 70f, "b_a", true),
        Boss('b', "ЗЕРКАЛЬНАЯ СЕСТРА", 540f, 26f, 66f, "b_b", true),
        Boss('c', "ТРИНАДЦАТЫЙ", 760f, 30f, 74f, "b_c", true)
    )
    fun byId(k: Char): Boss? = all.firstOrNull { it.id == k }
}

class Foe(k: Char, x: Float, y: Float) : Actor(x, y) {
    val kind = k
    val s = Bestiary.spec(k)
    var armor = s.armor
    var windup = 0f
    var active = 0f
    var recover = 0f
    var parryable = true
    var dealt = false
    var dead = false
    var cd = 0f
    var portT = 0f
    var invuln = 0f
    var alert = 0f
    var charmT = 0f
    var verdict = false
    var phase2 = false
    var bark = ""
    var barkT = 0f

    init {
        hp = s.hp
        maxHp = s.hp
    }

    val boss get() = s.boss
    fun tell() = windup > 0f
    fun activeHit() = active > 0f

    fun startWindup(g: Game, dur: Float, cdv: Float) {
        windup = dur
        cd = cdv
        parryable = kind != 'U' && kind != 'D'
        Sfx.hit()
    }

    fun onActive(g: Game) {
        when (kind) {
            'G', 'H' -> g.world.blades.add(Vec(x, y))
            'N' -> g.world.bolts.add(floatArrayOf(x, y, sign(g.player.x - x) * 120f, -60f, 12f))
            'J' -> for (o in g.world.foes) {
                if (o !== this && abs(o.x - x) < 130f) {
                    o.hp = (o.hp + 18f).coerceAtMost(o.maxHp)
                    o.cd = 0f
                }
            }
            'n' -> g.world.bolts.add(floatArrayOf(x, y - 8f, sign(g.player.x - x) * 170f, -70f, s.dmg))
            'r' -> { g.prog.jamT = 6f; g.say("ПОМЕХИ") }
            'T' -> { g.r.shake = 6f; g.world.smoke.add(floatArrayOf(x, y, 1.4f)) }
            'Y' -> for (i in 0 until 3) g.world.planted.add(floatArrayOf(x + i * 14f - 14f, y, 3f))
            'O' -> g.world.bolts.add(floatArrayOf(x, y - 8f, sign(g.player.x - x) * 210f, 0f, s.dmg))
            'U' -> {
                for (f in g.world.foes) if (f !== this && abs(f.x - x) < 60f) f.cd = 0f
            }
            else -> if (boss) {
                when ((g.idx + kind.code) % 3) {
                    0 -> repeat(3) { i ->
                        g.world.bolts.add(floatArrayOf(x, y - 10f + i * 10f, sign(g.player.x - x) * 160f, 0f, s.dmg * 0.6f))
                    }
                    1 -> g.world.bolts.add(floatArrayOf(x, y, sign(g.player.x - x) * 300f, 0f, s.dmg))
                    else -> repeat(2) { g.world.foes.add(Foe('E', x + g.rnd.nextInt(60) - 30f, y - 20f)) }
                }
            }
        }
    }
}
