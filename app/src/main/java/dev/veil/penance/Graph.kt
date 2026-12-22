package dev.veil.penance

class Zone(val name: String, val boss: Char, val style: Style)

object Zone {
    const val ROOMS = 9
    val all = listOf(
        Zone("ПРИТВОР", '1', Style.CORRIDOR),
        Zone("АРСЕНАЛ-ЧАСОВНЯ", '2', Style.CORRIDOR),
        Zone("ХОР-НЕФ", '3', Style.CORRIDOR),
        Zone("МЯСО-ЛИТЕЙНЯ", '4', Style.FOUNDRY),
        Zone("КОЛОКОЛЬНЯ", '5', Style.TOWER),
        Zone("ЗАПИРАЮЩИЕ ПАЛАТЫ", '6', Style.TOWER),
        Zone("ПЕРЕПЛАВ", '7', Style.FOUNDRY),
        Zone("СЕРДЦЕ ХОРА", '8', Style.VOID),
        Zone("ПУСТОТА", '9', Style.VOID),
        Zone("ПРИДЕЛ ПЕРВОГО КЛИНКА", 'a', Style.VOID),
        Zone("ЗЕРКАЛЬНЫЙ ПРИДЕЛ", 'b', Style.CORRIDOR),
        Zone("ТРИНАДЦАТЫЙ ПРИДЕЛ", 'c', Style.VOID),
        Zone("ЛИТЕЙНЫЙ ОБХОД", 'd', Style.FOUNDRY),
        Zone("НИЖНИЕ ПАЛАТЫ", 'e', Style.TOWER)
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
