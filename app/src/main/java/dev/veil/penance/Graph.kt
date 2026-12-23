package dev.veil.penance

class ZoneInfo(val name: String, val boss: Char, val style: Style)

object Zone {
    const val ROOMS = 9
    val all = listOf(
        ZoneInfo("ПРИТВОР", '1', Style.CORRIDOR),
        ZoneInfo("АРСЕНАЛ-ЧАСОВНЯ", '2', Style.CORRIDOR),
        ZoneInfo("ХОР-НЕФ", '3', Style.CORRIDOR),
        ZoneInfo("МЯСО-ЛИТЕЙНЯ", '4', Style.FOUNDRY),
        ZoneInfo("КОЛОКОЛЬНЯ", '5', Style.TOWER),
        ZoneInfo("ЗАПИРАЮЩИЕ ПАЛАТЫ", '6', Style.TOWER),
        ZoneInfo("ПЕРЕПЛАВ", '7', Style.FOUNDRY),
        ZoneInfo("СЕРДЦЕ ХОРА", '8', Style.VOID),
        ZoneInfo("ПУСТОТА", '9', Style.VOID),
        ZoneInfo("ПРИДЕЛ ПЕРВОГО КЛИНКА", 'a', Style.VOID),
        ZoneInfo("ЗЕРКАЛЬНЫЙ ПРИДЕЛ", 'b', Style.CORRIDOR),
        ZoneInfo("ТРИНАДЦАТЫЙ ПРИДЕЛ", 'c', Style.VOID),
        ZoneInfo("ЛИТЕЙНЫЙ ОБХОД", 'd', Style.FOUNDRY),
        ZoneInfo("НИЖНИЕ ПАЛАТЫ", 'e', Style.TOWER)
    )
}

class ZoneGraph(zone: Int, seed: Long) {
    private val links = Array(Zone.ROOMS) { HashMap<Dir, Int>() }
    private val rnd = kotlin.random.Random(seed)

    init {
        for (i in 0 until Zone.ROOMS - 1) links[i][Dir.R] = i + 1
        for (i in 1 until Zone.ROOMS) links[i][Dir.L] = i - 1
        for (i in 0 until Zone.ROOMS - 2) {
            if (rnd.nextFloat() < 0.45f) {
                val y = i + 2
                if (links[i].containsKey(Dir.U) || links[y].containsKey(Dir.D)) continue
                links[i][Dir.U] = y
                links[y][Dir.D] = i
            }
        }
        if (zone > 0 && links[0][Dir.L] == null) links[0][Dir.L] = -1
    }

    fun doors(room: Int): Map<Dir, Int> = links[room]
}
