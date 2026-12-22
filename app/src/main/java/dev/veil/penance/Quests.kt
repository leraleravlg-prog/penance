package dev.veil.penance

class Quest(
    val id: String,
    val npc: String,
    val zone: Int,
    val text: String,
    val need: String,
    val count: Int,
    val reward: Int,
    val relic: String? = null
)

object Quests {
    val all = listOf(
        Quest("q_crawl", "СБОРЩИЦА", 0, "Срежь четырёх ползунов — нужны лапы на продажу.", "kills", 4, 14),
        Quest("q_parry", "ДОЗНАВАТЕЛЬНИЦА", 1, "Покажи восемь исповедей. Не щитом — клинком.", "parries", 8, 18),
        Quest("q_forge", "КУЗНЕЦ", 2, "Принеси 40 хрома. Уголь в литейне не бесплатный.", "chrome", 40, 0),
        Quest("q_black", "ПРИХОЖАНКА", 3, "Пройди тёмную палату и вернись живой.", "blackout", 1, 22, "rel_key"),
        Quest("q_wail", "ХОРИСТКА", 4, "Заставь трёх вопящих замолчать навсегда.", "kind_O", 3, 20),
        Quest("q_bell", "ЗВОНАРЬ", 5, "Сбей двух звонарей. Колокол мешает службе.", "kind_Z", 2, 24),
        Quest("q_heavy", "КАПЕЛЛАН", 6, "Убей носильщика. Он унёс больше, чем поднимет.", "kind_T", 1, 26),
        Quest("q_void", "ПРЕЛАТ", 8, "Дойди до пустоты и не умри в ней.", "zone", 8, 30, "rel_mute"),
        Quest("q_boss4", "ПАЛАЧ", 10, "Вскрой ХОР. Пункт первый должен замолчать.", "boss", 1, 40, "rel_reg"),
        Quest("q_oc", "РЕГЕНТ", 11, "Перегрейся десять раз. Порча — тоже топливо.", "oc", 10, 28, "rel_oc"),
        Quest("q_thirteen", "ТРИНАДЦАТЫЙ", 12, "Докажи, что достоин клинка вне счёта.", "boss", 3, 60)
    )

    fun forZone(z: Int): List<Quest> = all.filter { it.zone == z }
    fun byId(id: String): Quest? = all.firstOrNull { it.id == id }
}
