package dev.veil.penance

/** Соответствие логических ключей и имён файлов в assets. */
object SpriteMap {
    val map: Map<String, String> = mapOf(
        "p_idle" to "p_idle.png", "p_sheet" to "p_sheet.png",
        "p_parry" to "p_parry.png", "p_guard" to "p_guard.png",
        "p_stage2" to "p_stage2.png", "p_stage3" to "p_stage3.png",
        "w_claw" to "w_claw.png", "w_katana" to "w_katana.png",
        "w_ehammer" to "w_ehammer.png", "w_thirteen" to "w_thirteen.png",
        "e_checkpoint" to "e_checkpoint.png", "e_forge" to "e_forge.png",
        "e_crawler" to "e_crawler.png", "e_warden" to "e_warden.png",
        "e_leech" to "e_leech.png", "e_censer" to "e_censer.png",
        "e_cantor" to "e_cantor.png", "e_spitter" to "e_spitter.png",
        "e_nailwalker" to "e_nailwalker.png", "e_weeper" to "e_weeper.png",
        "e_hauler" to "e_hauler.png", "e_hanger" to "e_hanger.png",
        "e_communicant" to "e_communicant.png", "e_chorister" to "e_chorister.png",
        "e_examiner" to "e_examiner.png", "e_collector" to "e_collector.png",
        "e_chaplain" to "e_chaplain.png", "e_bellringer" to "e_bellringer.png",
        "e_smoker" to "e_smoker.png", "e_seamstress" to "e_seamstress.png",
        "e_mummy" to "e_mummy.png", "e_wailer" to "e_wailer.png",
        "e_ashurn" to "e_ashurn.png", "e_deacon" to "e_deacon.png",
        "b_1" to "b_1.png", "b_2" to "b_2.png", "b_3" to "b_3.png",
        "b_4" to "b_4.png", "b_5" to "b_5.png", "b_6" to "b_6.png",
        "b_7" to "b_7.png", "b_8" to "b_8.png", "b_9" to "b_9.png",
        "b_a" to "b_a.png", "b_b" to "b_b.png", "b_c" to "b_c.png",
        "h_hp" to "h_hp.png", "h_energy" to "h_energy.png",
        "bg_porch" to "bg_porch.png", "bg_armory" to "bg_armory.png",
        "bg_choir" to "bg_choir.png", "bg_meat" to "bg_meat.png",
        "bg_tower" to "bg_tower.png", "bg_cells" to "bg_cells.png",
        "bg_remelt" to "bg_remelt.png", "bg_heart" to "bg_heart.png",
        "bg_void" to "bg_void.png", "bg_firstblade" to "bg_firstblade.png",
        "bg_thirteen" to "bg_thirteen.png", "menu_bg" to "menu_bg.png"
    )

    private val zones = arrayOf(
        "bg_porch", "bg_armory", "bg_choir", "bg_meat", "bg_tower",
        "bg_cells", "bg_remelt", "bg_heart", "bg_void", "bg_firstblade",
        "bg_thirteen", "bg_choir", "bg_heart", "bg_void"
    )

    fun find(key: String): String? = map[key]

    fun zoneBg(zone: Int): String = zones[zone % zones.size]
}
