package dev.veil.penance

/** Карта: граф комнат по районам. Открывается только пройденное и соседнее. */
class MapScreen(private val g: Game) {
    var zone = 0
    var sel = 0

    fun open() {
        zone = g.zone
        sel = g.idx
    }

    fun moveX(d: Int) {
        sel = (sel + d).coerceIn(0, Zone.ROOMS - 1)
        Sfx.ui()
    }

    fun moveZone(d: Int) {
        zone = (zone + d).coerceIn(0, Zone.all.lastIndex)
        sel = 0
        Sfx.ui()
    }

    private fun seen(z: Int, i: Int): Boolean {
        val k = "$z:$i"
        if (k in g.visited) return true
        if (k == "$z:0") return true
        return false
    }

    fun draw() {
        val r = g.r
        val c = r.c
        r.rect(c, 0f, 0f, c.width.toFloat(), c.height.toFloat(), 0xEE05070C.toInt())

        val z = Zone.all[zone]
        r.text("КАРТА", c.width / 2f, 56f, 1.8f, 0xFFD8C6A0.toInt(), 1)
        r.text(z.name, c.width / 2f, 84f, 1.1f, 0xFFC08A3A.toInt(), 1)
        r.text("${zone + 1} / ${Zone.all.size}", c.width / 2f, 104f, 0.9f, 0xFF6E6455.toInt(), 1)

        val boxW = (c.width - 60f) / Zone.ROOMS
        val y = c.height * 0.42f
        for (i in 0 until Zone.ROOMS) {
            val x = 30f + i * boxW
            val k = "$zone:$i"
            val vis = seen(zone, i)
            val cur = zone == g.zone && i == g.idx
            val filled = when {
                cur -> 0xFFC08A3A.toInt()
                vis -> 0xFF2A3444.toInt()
                else -> 0x11FFFFFF
            }
            r.rect(c, x + 2f, y, boxW - 6f, 34f, filled)
            r.frame(c, x + 2f, y, boxW - 6f, 34f, if (vis) 0xFF7A5A2E.toInt() else 0x33FFFFFF)
            if (vis) {
                val kind = if (i == Zone.ROOMS - 1) "БОСС" else if (i == 0) "ВХОД" else ""
                if (kind.isNotEmpty()) r.text(kind, x + boxW / 2f, y + 12f, 0.62f, 0xFF0A0C12.toInt(), 1)
            }
            if (i < Zone.ROOMS - 1) {
                val nx = 30f + (i + 1) * boxW
                r.rect(c, x + boxW - 4f, y + 16f, 8f, 2f, if (vis) 0xFF7A5A2E.toInt() else 0x22FFFFFF)
            }
            if (i == sel) r.frame(c, x + 1f, y - 2f, boxW - 4f, 38f, 0xFFFFD98A.toInt())
        }

        val info = when {
            sel == Zone.ROOMS - 1 -> "ПРИДЕЛ: ${Bestiary.name(Zone.all[zone].boss)}"
            sel == 0 -> "ВХОД В РАЙОН"
            else -> "ПЕРЕХОД"
        }
        r.text(info, c.width / 2f, y + 60f, 0.95f, 0xFF9C8E74.toInt(), 1)
        r.text("◄ ►  комната      ▲ ▼  район      ACT  закрыть", c.width / 2f, c.height - 40f, 0.8f, 0xFF6E6455.toInt(), 1)
    }
}
