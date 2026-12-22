package dev.veil.penance

/**
 * Автоозвучка. Читает состояние игры и сама вызывает нужный звук:
 * свой тембр на каждый замах, голос у каждого моба, рёв у каждого босса.
 */
object SfxWatch {
    private var atkPrev = 0
    private var dashPrev = 0f
    private var groundPrev = true
    private var hpPrev = 100f
    private var parryPrev = 0f
    private var ripPrev = 0f
    private var stagePrev = 1
    private var chromePrev = 0
    private var weaponPrev = ""
    private var breachPrev = false
    private var statePrev: S? = null
    private val seen = HashMap<Foe, Float>()
    private val dead = HashSet<Foe>()

    fun reset() {
        atkPrev = 0; dashPrev = 0f; groundPrev = true; hpPrev = 100f
        parryPrev = 0f; ripPrev = 0f; stagePrev = 1; chromePrev = 0
        weaponPrev = ""; breachPrev = false; statePrev = null
        seen.clear(); dead.clear()
    }

    fun tick(g: Game, dt: Float) {
        val p = g.player

        if (g.state != statePrev) {
            when (g.state) {
                S.MAP, S.CODEX -> Sfx.mapOpen()
                S.FORGE -> Sfx.forge()
                S.TREE, S.HERO -> Sfx.levelUp()
                S.DIALOG -> Sfx.questOk()
                else -> {}
            }
            statePrev = g.state
        }

        val play = g.state == S.PLAY
        if (!play) {
            atkPrev = p.atkPhase; dashPrev = p.dashT; groundPrev = p.grounded
            hpPrev = p.hp; parryPrev = p.parryT; ripPrev = p.riposteT
            stagePrev = g.prog.stage; chromePrev = g.prog.chrome
            weaponPrev = p.weapon.id; breachPrev = g.breach.open
            return
        }

        if (p.weapon.id != weaponPrev) {
            if (weaponPrev.isNotEmpty()) Sfx.drawWeapon()
            weaponPrev = p.weapon.id
        }

        if (p.atkPhase != 0 && atkPrev == 0) Sfx.swing(p.weapon.id)
        atkPrev = p.atkPhase

        if (p.dashT > dashPrev + 0.02f) Sfx.dash()
        dashPrev = p.dashT

        if (!p.grounded && groundPrev && p.vy < -80f) Sfx.jump()
        if (p.grounded && !groundPrev) Sfx.land()
        groundPrev = p.grounded

        if (p.parryT > parryPrev) Sfx.parry()
        parryPrev = p.parryT

        if (p.riposteT > ripPrev) Sfx.riposte()
        ripPrev = p.riposteT

        if (p.hp < hpPrev - 0.5f) Sfx.heroHurt()
        if (p.hp > hpPrev + 0.5f) Sfx.heal()
        if (p.hp <= 0f && hpPrev > 0f) Sfx.heroDeath()
        hpPrev = p.hp

        if (g.prog.stage > stagePrev) Sfx.stageUp()
        stagePrev = g.prog.stage

        if (g.prog.chrome > chromePrev) Sfx.chrome()
        chromePrev = g.prog.chrome

        if (g.breach.open && !breachPrev) Sfx.breachOpen()
        breachPrev = g.breach.open

        val live = g.world.foes
        if (live.isEmpty()) {
            seen.clear(); dead.clear()
        } else {
            for (f in live) {
                val pw = seen[f]
                if (f.boss && pw == null) Sfx.bossRoar(f.kind)
                if (pw != null && f.windup > pw) {
                    if (f.boss) Sfx.bossWind(f.kind) else Sfx.bark(f.kind)
                }
                seen[f] = f.windup
                if (f.dead && !dead.contains(f)) {
                    dead.add(f)
                    if (f.boss) Sfx.bossDeath(f.kind) else Sfx.foeDeath(f.kind)
                }
            }
        }
    }
}
