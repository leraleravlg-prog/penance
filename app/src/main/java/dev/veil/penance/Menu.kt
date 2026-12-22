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
        val top = 120f
        val step = 34f
        val list = items()
        for (i in 0 until list.size) {
            val yy = top + i * step - scroll
            if (y > yy - 16f && y < yy + 16f && x > c.width * 0.2f && x < c.width * 0.8f) {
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
        r.rect(c, 0f, 0f, c.width.toFloat(), c.height.toFloat(), 0xE605070C.toInt())
        r.rect(c, c.width * 0.14f, 60f, c.width * 0.72f, c.height - 120f, 0x22000000)
        r.frame(c, c.width * 0.14f, 60f, c.width * 0.72f, c.height - 120f, 0xFF7A5A2E.toInt())

        val head = if (settingsMode) "НАСТРОЙКИ" else if (g.state == S.TITLE) "PENANCE FIRMWARE" else "ПАУЗА"
        r.text(head, c.width / 2f, 92f, 2f, 0xFFD8C6A0.toInt(), 1)

        val list = items()
        val top = 130f
        for (i in list.indices) {
            val yy = top + i * 34f - scroll
            if (yy < 110f || yy > c.height - 50f) continue
            val on = i == idx
            if (on) r.rect(c, c.width * 0.2f, yy - 15f, c.width * 0.6f, 30f, 0x33C08A3A)
            r.text(list[i], c.width / 2f, yy, 1.15f, if (on) 0xFFFFD98A.toInt() else 0xFF9C8E74.toInt(), 1)
            if (on) r.text("›", c.width * 0.2f - 14f, yy, 1.2f, 0xFFC08A3A.toInt(), 1)
        }

        if (settingsMode) {
            r.text("значение меняется нажатием", c.width / 2f, c.height - 74f, 0.9f, 0xFF6E6455.toInt(), 1)
        }
    }
}
