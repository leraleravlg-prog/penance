package dev.veil.penance

/**
 * Распознаватель имён. Файл может называться как угодно:
 * "b_1 (1).png", "ChatGPT 22 дек, босс 1.webp", "B 1 копия.PNG" — всё сведётся к ключу.
 */
object SpriteMap {

    private val keys = listOf(
        "p_idle", "p_sheet", "p_parry", "p_guard", "p_stage2", "p_stage3",
        "w_claw", "w_katana", "w_ehammer", "w_thirteen",
        "e_checkpoint", "e_forge",
        "e_crawler", "e_warden", "e_leech", "e_censer", "e_cantor", "e_spitter",
        "e_nailwalker", "e_weeper", "e_hauler", "e_hanger", "e_communicant",
        "e_chorister", "e_examiner", "e_collector", "e_chaplain", "e_bellringer",
        "e_smoker", "e_seamstress", "e_mummy", "e_wailer", "e_ashurn", "e_deacon",
        "b_1", "b_2", "b_3", "b_4", "b_5", "b_6",
        "b_7", "b_8", "b_9", "b_a", "b_b", "b_c",
        "h_hp", "h_energy",
        "bg_porch", "bg_armory", "bg_choir", "bg_meat", "bg_tower", "bg_cells",
        "bg_remelt", "bg_heart", "bg_void", "bg_firstblade", "bg_thirteen",
        "menu_bg"
    )

    private val hints: Map<String, List<String>> = mapOf(
        "p_idle" to listOf("геро", "игрок", "монахиня", "стойка", "idle", "player"),
        "p_sheet" to listOf("удар", "замах", "атака", "sheet", "attack"),
        "p_parry" to listOf("парир", "исповедь", "parry"),
        "p_guard" to listOf("защит", "блок", "guard"),
        "p_stage2" to listOf("стадия2", "стадия 2", "stage2", "латы", "нимб"),
        "p_stage3" to listOf("стадия3", "стадия 3", "stage3", "невеста"),
        "w_claw" to listOf("коготь", "когти", "claw"),
        "w_katana" to listOf("катана", "katana"),
        "w_ehammer" to listOf("молот", "hammer"),
        "w_thirteen" to listOf("тринадцат", "thirteen"),
        "e_checkpoint" to listOf("терминал", "чекпоинт", "checkpoint"),
        "e_forge" to listOf("наковальня", "кузня", "forge"),
        "e_crawler" to listOf("ползун", "crawler"),
        "e_warden" to listOf("палач", "тюремщик", "warden"),
        "e_leech" to listOf("пиявка", "leech"),
        "e_censer" to listOf("кадило", "censer"),
        "e_cantor" to listOf("хоровой", "cantor"),
        "e_spitter" to listOf("плевун", "spitter"),
        "e_nailwalker" to listOf("гвоздеход", "nailwalker"),
        "e_weeper" to listOf("плакальщица", "weeper"),
        "e_hauler" to listOf("носильщик", "hauler"),
        "e_hanger" to listOf("вешатель", "hanger"),
        "e_communicant" to listOf("причастница", "communicant"),
        "e_chorister" to listOf("хористка", "chorister"),
        "e_examiner" to listOf("дознаватель", "examiner"),
        "e_collector" to listOf("сборщица", "collector"),
        "e_chaplain" to listOf("капеллан", "chaplain"),
        "e_bellringer" to listOf("звонарь", "bellringer"),
        "e_smoker" to listOf("дымарь", "smoker"),
        "e_seamstress" to listOf("швея", "seamstress"),
        "e_mummy" to listOf("мумия", "mummy"),
        "e_wailer" to listOf("вопящая", "wailer"),
        "e_ashurn" to listOf("пепельница", "ashurn"),
        "e_deacon" to listOf("дьякон", "deacon"),
        "h_hp" to listOf("жизн", "хп", "hp", "полоса жизни"),
        "h_energy" to listOf("энерг", "energy"),
        "bg_porch" to listOf("притвор", "porch"),
        "bg_armory" to listOf("арсенал", "armory"),
        "bg_choir" to listOf("хор", "choir"),
        "bg_meat" to listOf("мясо", "meat"),
        "bg_tower" to listOf("колокольн", "tower"),
        "bg_cells" to listOf("палат", "cells"),
        "bg_remelt" to listOf("переплав", "remelt"),
        "bg_heart" to listOf("сердце", "heart"),
        "bg_void" to listOf("пустот", "void"),
        "bg_firstblade" to listOf("первый клинок", "firstblade"),
        "bg_thirteen" to listOf("тринадцатый придел", "thirteen"),
        "menu_bg" to listOf("меню", "титул", "menu")
    )

    private val cyr = mapOf(
        'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d", 'е' to "e",
        'ё' to "e", 'ж' to "zh", 'з' to "z", 'и' to "i", 'й' to "i", 'к' to "k",
        'л' to "l", 'м' to "m", 'н' to "n", 'о' to "o", 'п' to "p", 'р' to "r",
        'с' to "s", 'т' to "t", 'у' to "u", 'ф' to "f", 'х' to "h", 'ц' to "c",
        'ч' to "ch", 'ш' to "sh", 'щ' to "sch", 'ъ' to "", 'ы' to "y", 'ь' to "",
        'э' to "e", 'ю' to "yu", 'я' to "ya"
    )

    private fun norm(s: String): String {
        val sb = StringBuilder()
        for (ch in s.lowercase()) {
            val lat = cyr[ch]
            if (lat != null) sb.append(lat)
            else if (ch in 'a'..'z' || ch in '0'..'9') sb.append(ch)
        }
        return sb.toString()
    }

    private fun score(key: String, file: String): Int {
        val kn = norm(key)
        val fn = norm(file.substringBeforeLast('.'))
        if (kn.isEmpty() || fn.isEmpty()) return 0
        var s = 0
        if (fn == kn) s += 1000
        if (fn.startsWith(kn) || kn.startsWith(fn)) s += 480
        if (fn.contains(kn)) s += 420
        if (kn.endsWith(fn) || fn.endsWith(kn)) s += 320
        val tokens = key.split('_').filter { it.length > 2 }
        if (tokens.isNotEmpty() && tokens.all { fn.contains(it) }) s += 400
        for (h in hints[key].orEmpty()) if (fn.contains(norm(h))) s += 600
        if (key.length >= 2 && key[0] == 'b') {
            val d = key.substring(1)
            if ((fn.contains("boss") || fn.contains("босс")) && fn.contains(d)) s += 950
        }
        return s
    }

    /** Возвращает реальное имя файла из assets или null. */
    fun resolve(key: String, files: List<String>): String? {
        if (key !in keys) return null
        var best: String? = null
        var bestScore = 300
        for (f in files) {
            val sc = score(key, f)
            if (sc > bestScore) {
                bestScore = sc
                best = f
            }
        }
        return best
    }

    private val zones = arrayOf(
        "bg_porch", "bg_armory", "bg_choir", "bg_meat", "bg_tower",
        "bg_cells", "bg_remelt", "bg_heart", "bg_void", "bg_firstblade",
        "bg_thirteen", "bg_choir", "bg_heart", "bg_void"
    )

    fun zoneBg(zone: Int): String = zones[zone % zones.size]
}
