package dev.veil.penance

class Menu(private val g: Game) {
    var idx = 0
    var scroll = 0
    var settingsMode = false

    val titleItems = listOf("НОВАЯ ИСПОВЕДЬ", "ПРОДОЛЖИТЬ", "НАСТРОЙКИ", "КОДЕКС", "ДОСЬЕ")
    val pauseItems = listOf("ВЕРНУТЬСЯ", "ДЕРЕВО", "КУЗНЯ", "КАРТА", "НАСТРОЙКИ", "В ГЛАВНОЕ")

    fun items(): List<String> =
        if (settingsMode) g.settingsItems() else if (g.state == S.TITLE) titleItems else pauseItems

    fun move(d: Int) {
        val n = items().size
        if (n == 0) return
        idx = (idx + d + n) % n
        Sfx.ui()
    }

    fun tap(x: Float, y: Float) {
        val c = g.r.c
        val top = 146f
        val step = 40f
        val list = items()
        for (i in 0 until list.size) {
            val yy = top + i * step - scroll
            if (y > yy - 19f && y < yy + 19f && x > 60f && x < 420f) {
                idx = i
                pick()
                return
            }
        }
    }

    fun pick() {
        if (settingsMode) {
            g.settingsToggle(idx)
            Sfx.ui()
            return
        }
        if (g.state == S.TITLE) {
            when (idx) {
                0 -> g.newRun()
                1 -> g.continueRun()
                2 -> { settingsMode = true; idx = 0 }
                3 -> g.openCodex()
                4 -> g.openCast()
            }
        } else {
            when (idx) {
                0 -> g.resume()
                1 -> g.openTree()
                2 -> g.openForge()
                3 -> g.openMap()
                4 -> { settingsMode = true; idx = 0 }
                5 -> g.toTitle()
            }
        }
        Sfx.ui()
    }

    fun back() {
        if (settingsMode) {
            settingsMode = false
            idx = 0
        } else {
            g.resume()
        }
    }

    fun draw() {
        val r = g.r
        val c = r.c
        r.rect(c, 0f, 0f, VW, VH, 0xE605070C.toInt())
        r.rect(c, 62f, 54f, 356f, VH - 108f, 0x22000000)
        r.frame(c, 62f, 54f, 356f, VH - 108f, 0xFF7A5A2E.toInt())

        val head = if (settingsMode) "НАСТРОЙКИ"
        else if (g.state == S.TITLE) "PENANCE FIRMWARE" else "ПАУЗА"
        r.text(head, VW / 2f, 100f, 2.4f, 0xFFD8C6A0.toInt(), 1)

        val list = items()
        val top = 146f
        for (i in list.indices) {
            val yy = top + i * 40f - scroll
            if (yy < 118f || yy > VH - 46f) continue
            val on = i == idx
            if (on) r.rect(c, 74f, yy - 18f, 332f, 36f, 0x33C08A3A)
            r.text(list[i], VW / 2f, yy, 1.5f,
                if (on) 0xFFFFD98A.toInt() else 0xFF9C8E74.toInt(), 1)
            if (on) r.text("›", 88f, yy, 1.5f, 0xFFC08A3A.toInt(), 1)
        }

        if (settingsMode) {
            r.text("нажатие меняет значение", VW / 2f, VH - 62f, 1f, 0xFF6E6455.toInt(), 1)
        }
    }
}
