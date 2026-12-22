package dev.veil.penance

import kotlin.random.Random

private val POOL = arrayOf(
    "EWGL", "EWGH", "EWGCK", "GLCNK", "NXSRT", "KXSTV", "QRYVZ", "OFMDZ", "YJUMO", "npuik", "Znprs"
)

fun gen(g: Game): Room {
    val darkIdx = 3 + (g.zone * 7) % 4
    val k = when {
        g.idx == Zone.ROOMS - 1 -> Kind.BOSS
        g.idx == darkIdx && !g.save.b("dark_${g.zone}", false) -> Kind.BLACKOUT
        g.idx == 0 || g.idx == 4 || g.idx == 7 -> Kind.TRAVERSE
        g.idx == 2 || g.idx == 5 -> Kind.HAZARD
        g.idx == 6 -> Kind.TREASURE
        else -> Kind.FIGHT
    }
    val style = Zone.all[g.zone].style
    val room = Room(k, g.zone, g.zone * 1000L + g.idx * 77L + 13L, style, g.graph(g.zone).doors(g.idx), g.idx)
    val r = Random(room.seed)

    for (y in 1 until room.h - 1) for (x in 1 until room.w - 1) room.grid[y][x] = '.'

    if (k == Kind.BOSS) {
        room.carve(room.w / 2, room.h - 3, 'T')
        return room
    }

    room.carve(3, room.h - 3, 'T')

    var px = 6
    while (px < room.w - 6) {
        val len = 3 + r.nextInt(4)
        val y = room.h - 4 - r.nextInt(3)
        for (i in 0 until len) {
            if (px + i < room.w - 2) room.grid[y][px + i] = '='
        }
        if (k == Kind.TRAVERSE) {
            val bx = px + len / 2
            room.grid[y][bx] = '#'
            room.fragile.add(y * room.w + bx)
        }
        px += len + 2 + r.nextInt(3)
    }

    if (k == Kind.HAZARD) {
        for (i in 0 until 4) {
            val x = 8 + r.nextInt(room.w - 16)
            room.grid[room.h - 2][x] = 'S'
        }
    }

    if (k == Kind.TREASURE) {
        room.carve(room.w - 6, room.h - 3, 'Y')
        room.carve(room.w - 9, room.h - 3, 'R')
    }

    if (k == Kind.FIGHT || k == Kind.BLACKOUT) {
        val n = 2 + g.zone / 3 + r.nextInt(3)
        val pool = POOL[g.zone % POOL.size]
        for (i in 0 until n) room.foes.add(pool[r.nextInt(pool.length)])
    }

    if (k == Kind.BLACKOUT) g.save.setB("dark_${g.zone}", true)

    for (d in room.doors.keys) {
        when (d) {
            Dir.L -> { room.carve(0, room.h - 3, '.'); room.carve(1, room.h - 3, '.') }
            Dir.R -> { room.carve(room.w - 1, room.h - 3, '.'); room.carve(room.w - 2, room.h - 3, '.') }
            Dir.U -> for (x in room.w / 2 - 2..room.w / 2 + 2) room.carve(x, 0, '.')
            Dir.D -> for (x in room.w / 2 - 2..room.w / 2 + 2) room.carve(x, room.h - 1, '.')
        }
    }
    return room
}
