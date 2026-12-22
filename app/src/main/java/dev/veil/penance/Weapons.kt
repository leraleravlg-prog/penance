package dev.veil.penance

/** Оружие. Только холодное, всё переделано из инструмента. */
data class Weapon(
    val id: String,
    val name: String,
    val sprite: String,
    val dmg: Float,
    val windup: Float,
    val active: Float,
    val recover: Float,
    val reach: Float,
    val tall: Float,
    val drain: Float,
    val pierce: Boolean,
    val abil: List<Abil>
)

class WNode(val id: String, val name: String, val desc: String, val cost: Int, val max: Int)

object Arsenal {
    val claw = Weapon(
        "claw", "РИППЕР-КОГТИ", "w_claw",
        7f, 0.04f, 0.06f, 0.07f, 24f, 16f, 0f, false,
        listOf(Abil.DASH_SLASH, Abil.COMBO, Abil.FAN)
    )
    val katana = Weapon(
        "katana", "КАТАНА «ФИОЛЕТ»", "w_katana",
        14f, 0.07f, 0.09f, 0.12f, 34f, 20f, 1f, false,
        listOf(Abil.SPIN, Abil.BLINK, Abil.PARITY)
    )
    val ehammer = Weapon(
        "ehammer", "ЭНЕРГОМОЛОТ", "w_ehammer",
        30f, 0.19f, 0.10f, 0.28f, 32f, 28f, 2f, true,
        listOf(Abil.POUND, Abil.GUARD, Abil.EXECUTE)
    )
    val thirteen = Weapon(
        "thirteen", "ТРИНАДЦАТЫЙ", "w_thirteen",
        22f, 0.06f, 0.08f, 0.10f, 30f, 22f, 0f, true,
        listOf(Abil.EXECUTE, Abil.PULL, Abil.POUND)
    )

    val all = listOf(claw, katana, ehammer, thirteen)
    fun byId(id: String): Weapon = all.firstOrNull { it.id == id } ?: claw

    private val abilName = mapOf(
        Abil.DASH_SLASH to "РЕЗ С РАЗБЕГА",
        Abil.SPIN to "ВИХРЬ",
        Abil.POUND to "ЗАБОЙ",
        Abil.PULL to "ПРИТЯЖЕНИЕ",
        Abil.BLINK to "СМЕЩЕНИЕ",
        Abil.EXECUTE to "ПРИГОВОР",
        Abil.FAN to "ВЕЕР",
        Abil.COMBO to "СЕРИЯ",
        Abil.GUARD to "СТОЙКА",
        Abil.PARITY to "ЗЕРКАЛО"
    )

    fun nameOf(a: Abil): String = abilName[a] ?: "ПРИЁМ"
}

object WeaponTree {
    val trees: Map<String, List<WNode>> = mapOf(
        "claw" to listOf(
            WNode("wpower", "ЗАТОЧКА КОГТЕЙ", "+10% урона за уровень", 3, 5),
            WNode("wspeed", "ЛЁГКИЙ ХОД", "-8% замаха", 4, 3),
            WNode("wbleed", "РАЗРЫВ", "кровотечение 2/с", 5, 3),
            WNode("wdash", "СКОЛЬЖЕНИЕ", "+40 к рывку", 4, 2),
            WNode("wcrit", "ТОЧНЫЙ РЕЗ", "+6% крита", 6, 3)
        ),
        "katana" to listOf(
            WNode("wpower", "НАВАРКА КРОМКИ", "+10% урона за уровень", 4, 5),
            WNode("wreach", "ДЛИННАЯ РУКОЯТЬ", "+6 к вылету", 4, 3),
            WNode("wparry", "ЗЕРКАЛЬНАЯ ГРАНЬ", "+30 мс окна парирования", 6, 3),
            WNode("wneon", "ФИОЛЕТОВЫЙ РАЗРЯД", "+энергия за попадание", 5, 3),
            WNode("wcrit", "ГРАНЁНЫЙ РЕЗ", "+6% крита", 6, 3)
        ),
        "ehammer" to listOf(
            WNode("wpower", "УТЯЖЕЛЕНИЕ", "+12% урона за уровень", 5, 5),
            WNode("wbreak", "ПРОБОЙ БРОНИ", "игнор 1 брони", 6, 3),
            WNode("wslam", "УДАРНАЯ ВОЛНА", "урон по площади", 7, 2),
            WNode("wstun", "КОНТУЗИЯ", "+0.2 с оглушения", 5, 3),
            WNode("wdrain", "ГАСИТЕЛЬ", "-20% расхода энергии", 4, 2)
        ),
        "thirteen" to listOf(
            WNode("wpower", "ГОЛОД КЛИНКА", "+12% урона за уровень", 6, 5),
            WNode("wvoid", "ПУСТОЙ СЕРДЕЧНИК", "игнор брони", 8, 2),
            WNode("wfinish", "ДОБОР", "добивание ниже 25% HP", 7, 2),
            WNode("wleech", "ВЫПИВ", "+2 HP за убийство", 6, 3),
            WNode("wcrit", "ТРИНАДЦАТАЯ ГРАНЬ", "+8% крита", 7, 3)
        )
    )

    fun nodes(w: String): List<WNode> = trees[w] ?: emptyList()

    fun stage(w: String, lvl: Int): Int = when {
        lvl >= 16 -> 3
        lvl >= 7 -> 2
        else -> 1
    }
}
