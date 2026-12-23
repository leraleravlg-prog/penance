package dev.veil.penance

object SpriteMap {

    private val exact: Map<String, String> = mapOf(
        "VeniceAI_F99kC5A68ued94_0" to "btn_atk",
        "VeniceAI_F99kC5A68ued94_1" to "btn_parry",
        "VeniceAI_F99kC5A68ued94_2" to "btn_dash",
        "VeniceAI_F99kC5A68ued94_3" to "btn_jump",
        "VeniceAI_uav0jNiP_9mBGX_0" to "btn_act",
        "VeniceAI_uav0jNiP_9mBGX_1" to "btn_map",
        "VeniceAI_uav0jNiP_9mBGX_2" to "btn_pause",
        "VeniceAI_uav0jNiP_9mBGX_3" to "stick_base",
        "VeniceAI_XlBi7iukU7gGW8_0" to "t_spikes",
        "VeniceAI_XlBi7iukU7gGW8_1" to "t_saw",
        "VeniceAI_XlBi7iukU7gGW8_2" to "t_voltage",
        "VeniceAI_XlBi7iukU7gGW8_3" to "t_press",
        "VeniceAI_G3UON1wuxfFqBo_0" to "t_pendulum",
        "VeniceAI_G3UON1wuxfFqBo_1" to "t_flame",
        "VeniceAI_G3UON1wuxfFqBo_2" to "t_laser",
        "VeniceAI_G3UON1wuxfFqBo_3" to "t_debris",
        "VeniceAI_NBMo5LVIUTEoOp_0" to "t_crusher",
        "VeniceAI_NBMo5LVIUTEoOp_1" to "t_flame",
        "VeniceAI_NBMo5LVIUTEoOp_2" to "t_clamp",
        "VeniceAI_NBMo5LVIUTEoOp_3" to "t_ceiling",
        "VeniceAI_SE7dnuh-Y4g2Vn_0" to "t_hook",
        "VeniceAI_SE7dnuh-Y4g2Vn_1" to "t_acid",
        "VeniceAI_SE7dnuh-Y4g2Vn_2" to "t_bell",
        "VeniceAI_SE7dnuh-Y4g2Vn_3" to "t_fan",
        "VeniceAI_DRZUplIPIX9iS7_0" to "t_mine",
        "VeniceAI_DRZUplIPIX9iS7_1" to "t_coil",
        "VeniceAI_DRZUplIPIX9iS7_2" to "t_debris",
        "VeniceAI_DRZUplIPIX9iS7_3" to "t_blade",
        "VeniceAI_CY24rtKwXb8bXR_0" to "h_chrome",
        "VeniceAI_CY24rtKwXb8bXR_1" to "h_slot",
        "VeniceAI_CY24rtKwXb8bXR_2" to "h_boss",
        "VeniceAI_CY24rtKwXb8bXR_3" to "h_quest",
        "VeniceAI_oDYcpeRYC8GFYx_0" to "h_combo",
        "VeniceAI_oDYcpeRYC8GFYx_1" to "h_ending",
        "VeniceAI_oDYcpeRYC8GFYx_2" to "rel_reg",
        "VeniceAI_oDYcpeRYC8GFYx_3" to "rel_mute",
        "VeniceAI_RVh3CDTGg6AbGM_0" to "a_fan",
        "VeniceAI_RVh3CDTGg6AbGM_1" to "a_combo",
        "VeniceAI_RVh3CDTGg6AbGM_2" to "a_guard",
        "VeniceAI_RVh3CDTGg6AbGM_3" to "a_parity",
        "VeniceAI_k15OuIKz1JrDLp_0" to "a_blink",
        "VeniceAI_UYlsqsn4TnGl_j_0" to "h_corrupt",
        "VeniceAI_UYlsqsn4TnGl_j_1" to "bg_bypass",
        "VeniceAI_UYlsqsn4TnGl_j_2" to "bg_lower",
        "VeniceAI_UYlsqsn4TnGl_j_3" to "bg_tree",
        "VeniceAI__LnRzMCOZv-zu5_0" to "bg_forge",
        "VeniceAI__LnRzMCOZv-zu5_1" to "b_d",
        "VeniceAI__LnRzMCOZv-zu5_2" to "b_e",
        "VeniceAI__LnRzMCOZv-zu5_3" to "end_mute",
        "VeniceAI_SCQGR9tDOFhem1_0" to "end_mince",
        "VeniceAI_SCQGR9tDOFhem1_1" to "end_void",
        "VeniceAI_SCQGR9tDOFhem1_2" to "end_mirror",
        "VeniceAI_SCQGR9tDOFhem1_3" to "end_thirteen",
        "VeniceAI_S7PF0-ajCuaLOm_0" to "e_checkpoint",
        "VeniceAI_S7PF0-ajCuaLOm_1" to "e_forge",
        "VeniceAI_S7PF0-ajCuaLOm_2" to "e_crawler",
        "VeniceAI_S7PF0-ajCuaLOm_3" to "e_warden",
        "VeniceAI_bwbJ2PoOS2jeLV_0" to "e_checkpoint",
        "VeniceAI_0vSfnJkJPbWlKl_0" to "bg_armory",
        "VeniceAI_0vSfnJkJPbWlKl_1" to "bg_choir",
        "VeniceAI_0vSfnJkJPbWlKl_2" to "bg_meat",
        "VeniceAI_0vSfnJkJPbWlKl_3" to "bg_tower",
        "VeniceAI_H5kKz3IiM61BX5_0" to "bg_cells",
        "VeniceAI_H5kKz3IiM61BX5_1" to "bg_remelt",
        "VeniceAI_H5kKz3IiM61BX5_2" to "bg_heart",
        "VeniceAI_H5kKz3IiM61BX5_3" to "bg_void",
        "VeniceAI_iQnAazKymV8_rZ_0" to "bg_firstblade",
        "VeniceAI_iQnAazKymV8_rZ_1" to "bg_thirteen",
        "VeniceAI_iQnAazKymV8_rZ_2" to "menu_bg",
        "VeniceAI_iQnAazKymV8_rZ_3" to "p_stage2",
        "VeniceAI_i9u_MvOebKi4UM_0" to "p_stage3",
        "VeniceAI_4_dPThSQJtad2x_0" to "b_c",
        "VeniceAI_4_dPThSQJtad2x_1" to "h_hp",
        "VeniceAI_4_dPThSQJtad2x_2" to "h_energy",
        "VeniceAI_4_dPThSQJtad2x_3" to "bg_porch",
        "VeniceAI_l_Bs42npOMSi2g_0" to "b_4",
        "VeniceAI_l_Bs42npOMSi2g_1" to "b_5",
        "VeniceAI_l_Bs42npOMSi2g_2" to "b_6",
        "VeniceAI_l_Bs42npOMSi2g_3" to "b_7",
        "VeniceAI_pngljJMC1Sh6V-_0" to "b_8",
        "VeniceAI_pngljJMC1Sh6V-_1" to "b_9",
        "VeniceAI_pngljJMC1Sh6V-_2" to "b_a",
        "VeniceAI_pngljJMC1Sh6V-_3" to "b_b",
        "VeniceAI_cjIFkWmQqPvM-h_0" to "b_3",
        "VeniceAI_cjIFkWmQqPvM-h_1" to "h_hp",
        "VeniceAI_cjIFkWmQqPvM-h_2" to "h_energy",
        "VeniceAI_cjIFkWmQqPvM-h_3" to "bg_choir",
        "VeniceAI_5tnZZenonCDNS7_0" to "b_1",
        "VeniceAI_5tnZZenonCDNS7_1" to "b_2",
        "VeniceAI_5tnZZenonCDNS7_2" to "b_1",
        "VeniceAI_5tnZZenonCDNS7_3" to "b_2",
        "VeniceAI_AhuMtGr3lrdjl9_0" to "b_3",
        "VeniceAI_AhuMtGr3lrdjl9_1" to "b_4",
        "VeniceAI_AhuMtGr3lrdjl9_2" to "b_5",
        "VeniceAI_AhuMtGr3lrdjl9_3" to "b_6",
        "VeniceAI_ZdedlJ62IvwmXp_0" to "e_hauler",
        "VeniceAI_ZdedlJ62IvwmXp_1" to "e_hanger",
        "VeniceAI_ZdedlJ62IvwmXp_2" to "e_communicant",
        "VeniceAI_ZdedlJ62IvwmXp_3" to "e_chorister",
        "VeniceAI_cZWWkG_emOoin__0" to "e_examiner",
        "VeniceAI_cZWWkG_emOoin__1" to "e_collector",
        "VeniceAI_cZWWkG_emOoin__2" to "e_chaplain",
        "VeniceAI_cZWWkG_emOoin__3" to "e_bellringer",
        "VeniceAI_QFpOiJW4Enp0xM_0" to "e_smoker",
        "VeniceAI_QFpOiJW4Enp0xM_1" to "e_seamstress",
        "VeniceAI_QFpOiJW4Enp0xM_2" to "e_mummy",
        "VeniceAI_QFpOiJW4Enp0xM_3" to "e_wailer",
        "VeniceAI_fewspPZC-D9qbl_0" to "p_idle",
        "VeniceAI_fewspPZC-D9qbl_1" to "p_sheet",
        "VeniceAI_fewspPZC-D9qbl_2" to "p_parry",
        "VeniceAI_fewspPZC-D9qbl_3" to "p_guard",
        "VeniceAI_H_uPTW5mitNK_f_2" to "w_claw",
        "VeniceAI_H_uPTW5mitNK_f_3" to "w_katana",
        "VeniceAI_nTIlzFqpTvVNHR_0" to "w_ehammer",
        "VeniceAI_KiR35lIHe6M321_0" to "w_thirteen",
        "VeniceAI_OJy8KnAJPzKfHR_0" to "e_leech",
        "VeniceAI_OJy8KnAJPzKfHR_1" to "e_censer",
        "VeniceAI_8phS8jOjmSYEM6_0" to "e_cantor",
        "VeniceAI_8phS8jOjmSYEM6_1" to "e_spitter",
        "VeniceAI_8phS8jOjmSYEM6_2" to "e_nailwalker",
        "VeniceAI_8phS8jOjmSYEM6_3" to "e_weeper",
        "VeniceAI_v1rOsM6WYKwkV2_3" to "e_ashurn",
        "VeniceAI_8PLHDavXBU8HZ3_0" to "e_deacon",
    )

    private val keys = listOf(
        "p_idle", "p_sheet", "p_parry", "p_guard", "p_stage2", "p_stage3",
        "w_claw", "w_katana", "w_ehammer", "w_thirteen",
        "e_checkpoint", "e_forge",
        "e_crawler", "e_warden", "e_leech", "e_censer", "e_cantor", "e_spitter",
        "e_nailwalker", "e_weeper", "e_hauler", "e_hanger", "e_communicant",
        "e_chorister", "e_examiner", "e_collector", "e_chaplain", "e_bellringer",
        "e_smoker", "e_seamstress", "e_mummy", "e_wailer", "e_ashurn", "e_deacon",
        "b_1", "b_2", "b_3", "b_4", "b_5", "b_6",
        "b_7", "b_8", "b_9", "b_a", "b_b", "b_c", "b_d", "b_e",
        "h_hp", "h_energy", "h_chrome", "h_slot", "h_boss", "h_quest",
        "h_combo", "h_ending", "h_corrupt",
        "bg_porch", "bg_armory", "bg_choir", "bg_meat", "bg_tower", "bg_cells",
        "bg_remelt", "bg_heart", "bg_void", "bg_firstblade", "bg_thirteen",
        "bg_bypass", "bg_lower", "bg_tree", "bg_forge",
        "menu_bg",
        "t_spikes", "t_saw", "t_voltage", "t_press", "t_clamp", "t_acid",
        "t_mine", "t_blade", "t_pendulum", "t_crusher", "t_ceiling", "t_hook",
        "t_debris", "t_laser", "t_flame", "t_coil", "t_fan", "t_bell",
        "a_dash", "a_spin", "a_pound", "a_pull", "a_blink", "a_exec",
        "a_fan", "a_combo", "a_guard", "a_parity",
        "rel_reg", "rel_mute", "rel_key", "rel_oc",
        "end_mince", "end_mute", "end_void", "end_mirror", "end_thirteen",
        "btn_atk", "btn_parry", "btn_dash", "btn_jump", "btn_act", "btn_map", "btn_pause", "stick_base",
    )

    private val hints: Map<String, List<String>> = mapOf(
        "p_idle" to listOf("геро", "игрок", "монахиня", "idle"),
        "p_sheet" to listOf("удар", "замах", "sheet"),
        "p_parry" to listOf("парир", "parry"),
        "p_guard" to listOf("защит", "guard"),
        "w_claw" to listOf("коготь", "claw"),
        "w_katana" to listOf("катана", "katana"),
        "w_ehammer" to listOf("молот", "hammer"),
        "w_thirteen" to listOf("тринадцат", "thirteen"),
        "e_checkpoint" to listOf("терминал", "checkpoint"),
        "e_forge" to listOf("наковальня", "forge"),
        "e_crawler" to listOf("ползун", "crawler"),
        "e_warden" to listOf("палач", "warden"),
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
        "b_d" to listOf("обходчик", "inspector"),
        "b_e" to listOf("смотритель", "jailer"),
        "h_hp" to listOf("жизн", "хп", "hp"),
        "h_energy" to listOf("энерг", "energy"),
        "h_corrupt" to listOf("порча", "corrupt"),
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
        "bg_bypass" to listOf("обход", "bypass"),
        "bg_lower" to listOf("нижние", "lower"),
        "bg_tree" to listOf("дерево", "tree"),
        "bg_forge" to listOf("кузня", "forge"),
        "menu_bg" to listOf("меню", "menu"),
        "t_spikes" to listOf("шипы", "spikes"),
        "t_saw" to listOf("циркулярк", "saw"),
        "t_voltage" to listOf("решёт", "grate"),
        "t_press" to listOf("пресс", "press"),
        "t_clamp" to listOf("тиски", "clamp"),
        "t_acid" to listOf("кислот", "acid"),
        "t_mine" to listOf("мина", "mine"),
        "t_blade" to listOf("клинк", "blade"),
        "t_pendulum" to listOf("маятник", "pendulum"),
        "t_crusher" to listOf("дробил", "crusher"),
        "t_ceiling" to listOf("потолочные", "ceiling"),
        "t_hook" to listOf("крюк", "hook"),
        "t_debris" to listOf("обрушение", "debris"),
        "t_laser" to listOf("растяжка", "laser"),
        "t_flame" to listOf("огнемёт", "flame"),
        "t_coil" to listOf("катушк", "coil"),
        "t_fan" to listOf("вентилятор", "fan"),
        "t_bell" to listOf("колокол", "bell"),
        "a_dash" to listOf("разбег", "dash"),
        "a_spin" to listOf("вихрь", "spin"),
        "a_pound" to listOf("забой", "pound"),
        "a_pull" to listOf("притяжение", "pull"),
        "a_blink" to listOf("смещение", "blink"),
        "a_exec" to listOf("приговор", "exec"),
        "a_fan" to listOf("веер", "fan"),
        "a_combo" to listOf("серия", "combo"),
        "a_guard" to listOf("стойка", "guard"),
        "a_parity" to listOf("зеркало", "parity"),
        "rel_reg" to listOf("регулятор", "reg"),
        "rel_mute" to listOf("глушилк", "mute"),
        "rel_key" to listOf("ключ", "key"),
        "rel_oc" to listOf("охлажд", "coolant"),
        "end_mince" to listOf("фарш", "mince"),
        "end_mute" to listOf("немая", "mute"),
        "end_void" to listOf("пустота", "void"),
        "end_mirror" to listOf("зеркало", "mirror"),
        "end_thirteen" to listOf("тринадцатый конец", "thirteen"),
        "btn_atk" to listOf("кнопка удар", "atk"),
        "btn_parry" to listOf("кнопка парир", "parry"),
        "btn_dash" to listOf("кнопка рывок", "dash"),
        "btn_jump" to listOf("кнопка прыжок", "jump"),
        "btn_act" to listOf("кнопка действие", "act"),
        "btn_map" to listOf("кнопка карта", "map"),
        "btn_pause" to listOf("кнопка пауза", "pause"),
        "stick_base" to listOf("стик", "stick")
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

    fun resolve(key: String, files: List<String>): String? {
        if (key !in keys) return null
        for (f in files) if (exact[f.substringBeforeLast('.')] == key) return f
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
        "bg_thirteen", "bg_bypass", "bg_lower", "bg_void"
    )

    fun zoneBg(zone: Int): String = zones[zone % zones.size]
}
