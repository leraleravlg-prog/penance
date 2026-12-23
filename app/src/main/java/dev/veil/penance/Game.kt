package dev.veil.penance

import android.content.Context
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.sign
import kotlin.random.Random

enum class S { TITLE, MENU, PLAY, MAP, TREE, FORGE, DIALOG, HERO, CODEX, DEAD, ENDING }

fun Bestiary.name(k: Char): String = when (k) {
    'E' -> "ПОЛЗУН"; 'W' -> "ПАЛАЧ-МЛАДШИЙ"; 'G' -> "ПЛЕВУН"; 'L' -> "ПИЯВКА"
    'H' -> "КАДИЛО"; 'C' -> "ХОРОВОЙ"; 'K' -> "ХОРИСТКА"; 'X' -> "ДОЗНАВАТЕЛЬНИЦА"
    'S' -> "СБОРЩИЦА"; 'N' -> "ГВОЗДЕХОД"; 'R' -> "ПЛАКАЛЬЩИЦА"; 'T' -> "НОСИЛЬЩИК"
    'V' -> "ВЕШАТЕЛЬ"; 'Q' -> "ПРИЧАСТНИЦА"; 'Y' -> "КАПЕЛЛАН"; 'Z' -> "ЗВОНАРЬ"
    'D' -> "ДЫМАРЬ"; 'F' -> "ШВЕЯ"; 'M' -> "МУМИЯ"; 'O' -> "ВОПЯЩАЯ"
    'U' -> "ПЕПЕЛЬНИЦА"; 'J' -> "ДЬЯКОН"; 'i' -> "ПРИСТАВ"; 'k' -> "ПРИСТАВ-СТАРШИЙ"
    'n' -> "ПРОКУРОР"; 'p' -> "ЩЕНОК"; 'r' -> "СТЕНОГРАФ"; 'u' -> "ТЯГАЧ"
    else -> Bosses.byId(k)?.name ?: "ТВАРЬ"
}

class Game(private val ctx: Context, val r: Renderer) {
    val input = Input()
    val settings = Settings(ctx)
    val save = Save(ctx)
    val prog = Progress(save)
    val rnd = Random(System.nanoTime())

    var player = Player(80f, 100f)
    lateinit var world: World
    lateinit var combat: Combat
    lateinit var ui: Ui
    val breach = BreachRun()
    val menu = Menu(this)
    val map = MapScreen(this)

    var state = S.TITLE
    var timer = 0f
    var hitstop = 0f
    var zone = 0
    var idx = 0
    var mobHpBonus = 0f
    var bossPaid = false
    var bossNoOc = false
    var breachDone = false
    var spikeMul = 1f
    var toast = ""
    var toastT = 0f
    var dialog: Quest? = null
    var dialogT = 0f
    var endingId = ""
    var codexTab = 0
    var treeSel = 0
    var forgeSel = 0
    var lightPulse = 0f
    var verdictX = 0f
    var verdictY = 0f
    var verdictT = 0f
    val fx = ArrayList<FloatArray>()
    val visited = HashSet<String>()
    private val graphs = HashMap<Int, ZoneGraph>()
    private var cpCool = 0f
    private var ambT = 4f
    private var deadT = 0f

    init {
        Sprites.init(ctx); Sfx.init(); Haptics.init(ctx)
        Sfx.on = settings.sound; Haptics.on = settings.haptics
        Layout.scale = settings.btnScale; Layout.lefty = settings.lefty
        world = World(this)
        combat = Combat(this)
        ui = Ui(this, settings)
        player = Player(80f, 100f)
        prog.recalc(this)
    }

    fun graph(z: Int) = graphs.getOrPut(z) { ZoneGraph(z, z * 31L + 7L) }
    fun gen(): Room = gen(this)

    fun say(s: String) {
        toast = s
        toastT = 1.6f
    }

    // ---------- переходы состояний ----------
    fun newRun() {
        state = S.PLAY
        startRun()
    }

    fun continueRun() {
        zone = save.i("zone", 0).coerceIn(0, Zone.all.lastIndex)
        idx = save.i("idx", 0).coerceIn(0, Zone.ROOMS - 1)
        state = S.PLAY
        world.room = gen()
        world.spawnAt(Dir.L)
        prog.recalc(this)
    }

    fun startRun() {
        zone = 0; idx = 0; mobHpBonus = 0f; bossPaid = false; endingId = ""
        prog.corrupt = 0f; prog.protocol = 0; prog.contract = 0; prog.stage = 1
        prog.deaths = 0; prog.flush()
        player = Player(80f, 100f)
        prog.recalc(this)
        visited.clear()
        SfxWatch.reset()
        world.room = gen()
        world.spawnAt(Dir.L)
        save.setI("zone", 0); save.setI("idx", 0)
    }

    fun resume() { state = S.PLAY; menu.settingsMode = false }
    fun toTitle() { state = S.TITLE; prog.flush() }
    fun openTree() { treeSel = 0; state = S.TREE }
    fun openForge() { forgeSel = 0; state = S.FORGE }
    fun openMap() { map.open(); state = S.MAP }
    fun openCodex() { codexTab = 0; state = S.CODEX }
    fun openCast() { codexTab = 1; state = S.CODEX }

    fun die() {
        state = S.DEAD
        deadT = 0f
        prog.deaths++
        r.shake = 9f
        Sfx.death()
        prog.flush()
    }

    fun respawn() {
        prog.corrupt *= 0.6f
        player.hp = player.maxHp
        player.energy = player.energyMax
        player.invuln = 1.5f
        mobHpBonus = (mobHpBonus + 0.15f).coerceAtMost(0.6f)
        world.respawn(mobHpBonus)
        bossPaid = false
        state = S.PLAY
        Sfx.parry()
        say("ТЕРМИНАЛ: ЗАПИСЬ")
    }

    fun checkpoint() {
        prog.checkpointAt++
        prog.corrupt *= 0.6f
        player.hp = player.maxHp
        player.energy = player.energyMax
        mobHpBonus = (mobHpBonus + 0.15f).coerceAtMost(0.6f)
        world.respawn(mobHpBonus)
        bossPaid = false
        save.setI("cpz", zone); save.setI("cpi", idx)
        r.shake = 3f
        say("ТЕРМИНАЛ: ЗАПИСЬ")
        prog.flush()
    }

    fun finish(id: String) {
        if (endingId.isNotEmpty()) return
        endingId = id
        prog.endingId = id
        state = S.ENDING
        prog.flush()
    }

    fun pickEnding(): String {
        val p = player
        if (p.weapon.id == "thirteen" && prog.wst("thirteen") >= 3 && "b_c" in prog.bosses) return "thirteen"
        if (prog.relics.containsAll(listOf("rel_mute", "rel_key", "rel_oc"))) return "void"
        if (prog.corrupt >= 80f) return "mince"
        if (prog.deaths == 0) return "mirror"
        return "mute"
    }

    // ---------- настройки ----------
    private fun onOff(b: Boolean) = if (b) "ВКЛ" else "ВЫКЛ"

    fun settingsItems() = listOf(
        "ЗВУК: ${onOff(settings.sound)}",
        "ТРЯСКА: ${onOff(settings.haptics)}",
        "ЭФФЕКТЫ: ${onOff(settings.hudFx)}",
        "СЛОЖНОСТЬ: ${if (settings.hard) "ТЯЖЁЛАЯ" else "ОБЫЧНАЯ"}",
        "КНОПКИ: ${if (settings.lefty) "СЛЕВА" else "СПРАВА"}",
        "РАЗМЕР: ${(settings.btnScale * 100).toInt()}%",
        "ПЛАВНОСТЬ: ${if (settings.fps == 0) "МАКС" else "${settings.fps}"}"
    )

    fun settingsToggle(i: Int) {
        when (i) {
            0 -> settings.sound = !settings.sound
            1 -> settings.haptics = !settings.haptics
            2 -> settings.hudFx = !settings.hudFx
            3 -> settings.hard = !settings.hard
            4 -> { settings.lefty = !settings.lefty; Layout.lefty = settings.lefty }
            5 -> { settings.btnScale = if (settings.btnScale >= 1.25f) 0.9f else settings.btnScale + 0.15f; Layout.scale = settings.btnScale }
            6 -> settings.fps = when (settings.fps) { 0 -> 30; 30 -> 60; 60 -> 120; else -> 0 }
        }
    }

    // ---------- диалог ----------
    fun talk() {
        val q = prog.let { Quests.forZone(zone).firstOrNull { it.id !in prog.questsTaken && it.id !in prog.questsDone } }
        if (q != null) {
            dialog = q
            dialogT = 0f
            state = S.DIALOG
        } else {
            say("ПОРУЧЕНИЙ НЕТ")
        }
    }

    fun acceptQuest() {
        val q = dialog ?: return
        if (q.id !in prog.questsTaken) {
            prog.questsTaken.add(q.id)
            prog.flush()
            say("ПРИНЯТО")
        }
        dialog = null
        state = S.PLAY
    }

    // ---------- цикл ----------
    fun update(dt: Float) {
        r.tick(dt)
        if (state == S.TITLE || state == S.DEAD || state == S.ENDING) timer += dt

        when (state) {
            S.TITLE -> {
                if (input.edge("act") || input.edge("atk")) menu.pick()
                if (input.edge("up")) menu.move(-1)
                if (input.edge("down")) menu.move(1)
                input.commit()
                return
            }
            S.MENU -> {
                if (input.edge("up")) menu.move(-1)
                if (input.edge("down")) menu.move(1)
                if (input.edge("act") || input.edge("atk")) menu.pick()
                if (input.edge("parry")) menu.back()
                input.commit()
                return
            }
            S.MAP -> {
                if (input.edge("left")) map.moveX(-1)
                if (input.edge("right")) map.moveX(1)
                if (input.edge("up")) map.moveZone(-1)
                if (input.edge("down")) map.moveZone(1)
                if (input.edge("act") || input.edge("parry")) state = S.PLAY
                input.commit()
                return
            }
            S.CODEX, S.HERO -> {
                if (input.edge("down") || input.edge("right")) codexTab = (codexTab + 1) % 2
                if (input.edge("up") || input.edge("left")) codexTab = (codexTab + 1) % 2
                if (input.edge("act") || input.edge("parry")) state = if (save.i("started", 0) == 1) S.MENU else S.TITLE
                input.commit()
                return
            }
            S.TREE -> {
                if (input.edge("up")) { treeSel = (treeSel - 1 + PTree.all.size) % PTree.all.size; Sfx.ui() }
                if (input.edge("down")) { treeSel = (treeSel + 1) % PTree.all.size; Sfx.ui() }
                if (input.edge("act") || input.edge("atk")) {
                    val n = PTree.all[treeSel]
                    if (prog.lvl(n.id) >= n.max) say("МАКСИМУМ")
                    else if (prog.buyNode(n.id, 0)) { prog.recalc(this); Sfx.relic(); say("КУПЛЕНО") }
                    else say("НЕ ХВАТАЕТ ХРОМА")
                }
                if (input.edge("parry")) state = S.PLAY
                input.commit()
                return
            }
            S.FORGE -> {
                if (input.edge("up")) { forgeSel = (forgeSel - 1 + Arsenal.all.size) % Arsenal.all.size; Sfx.ui() }
                if (input.edge("down")) { forgeSel = (forgeSel + 1) % Arsenal.all.size; Sfx.ui() }
                if (input.edge("act") || input.edge("atk")) {
                    val w = Arsenal.all[forgeSel]
                    if (prog.wst(w.id) >= 3) say("ПРЕДЕЛ")
                    else if (prog.evolve(w.id)) { prog.recalc(this); Sfx.relic(); say("ПЕРЕПЛАВЛЕНО") }
                    else say("НЕ ХВАТАЕТ ХРОМА")
                }
                if (input.edge("parry")) state = S.PLAY
                input.commit()
                return
            }
            S.DIALOG -> {
                if (input.edge("act") || input.edge("atk")) acceptQuest()
                if (input.edge("parry")) { dialog = null; state = S.PLAY }
                input.commit()
                return
            }
            S.DEAD -> {
                if (timer > 1.2f && (input.edge("act") || input.edge("atk"))) respawn()
                input.commit()
                return
            }
            S.ENDING -> {
                if (timer > 1f && (input.edge("act") || input.edge("atk"))) { timer = 0f; toTitle() }
                input.commit()
                return
            }
            S.PLAY -> {}
        }

        if (input.edge("pause")) { state = S.MENU; menu.idx = 0; input.commit(); return }
        if (input.edge("map")) { openMap(); input.commit(); return }

        if (hitstop > 0f) { hitstop -= dt; input.commit(); return }

        val p = player
        p.step(this, dt)
        world.step(dt)
        combat.resolve(dt)
        ui.tick(dt)
        ui.breachTick(dt)
        SfxWatch.tick(this, dt)
        tutorialCheck()
        touchPoints(dt)

        cpCool = (cpCool - dt).cooldown()
        prog.jamT = (prog.jamT - dt).coerceAtLeast(0f)
        verdictT = (verdictT - dt).coerceAtLeast(0f)
        r.vignette = (r.vignette - dt * 0.8f).coerceAtLeast(if (p.hp < p.maxHp * 0.3f) 0.35f else 0f)
        ambT -= dt
        if (ambT <= 0f) { ambT = 7f + rnd.nextInt(5); Sfx.ambient(zone) }

        if (p.corrupt >= 60f) p.hp -= 1.5f * dt
        if (p.hp <= 0f) die()
        input.commit()
    }

    private fun Float.cooldown() = this

    private fun tutorialCheck() {
        Tutorial.current(this)?.let { h ->
            if (h.done(this)) {
                Tutorial.mark(this, h)
                Sfx.ui()
            }
        }
    }

    private fun touchPoints(dt: Float) {
        val p = player
        val tx = (p.x / TILE).toInt()
        val ty = ((p.y + 8f) / TILE).toInt()
        if (input.edge("act")) {
            if (world.room.isTerminal(tx, ty)) { checkpoint(); return }
            if (world.room.isForge(tx, ty)) { openForge(); return }
            if (world.room.isShrine(tx, ty)) {
                if ("rel" !in world.room.taken) {
                    world.room.taken.add("rel")
                    prog.addChrome(12)
                    Sfx.relic()
                    say("РЕЛИКВИЯ")
                }
                return
            }
            if (breach.open) return
            val t = world.foes.filter { it.portT > 0f && !it.dead }
                .minByOrNull { abs(it.x - p.x) }
            if (t != null && p.corrupt < 95f) {
                breach.start(t)
                p.corrupt += 8f
                Sfx.breach()
            } else talk()
            return
        }
        if (breach.open) {
            if (input.edge("left")) breach.press(0)
            if (input.edge("up")) breach.press(1)
            if (input.edge("down")) breach.press(2)
            if (input.edge("right")) breach.press(3)
            if (input.edge("atk")) breach.press(3)
        }
        if (world.room.isSpike(tx, ty) && cpCool <= 0f) {
            combat.hurtPlayer(12f * spikeMul, 0)
            cpCool = 0.6f
        }
    }

    fun onBossDead() {
        val kind = Zone.all[zone].boss
        prog.bosses.add("b_$kind")
        prog.flush()
        prog.addChrome(40)
        bossPaid = true
        if (zone == Zone.all.lastIndex) finish(pickEnding())
        else say("ПРИДЕЛ ВСКРЫТ")
    }

    // ---------- отрисовка ----------
    fun draw() {
        r.c.drawColor(0xFF05070C.toInt())
        r.begin()

        when (state) {
            S.TITLE -> {
                sprite("menu_bg", VW / 2f, VH.toFloat(), VW, VH)
                menu.draw()
                r.end()
                return
            }
            S.MENU -> { menu.draw(); r.end(); return }
            S.MAP -> { map.draw(); r.end(); return }
            S.TREE -> { treeScreen(); r.end(); return }
            S.FORGE -> { forgeScreen(); r.end(); return }
            S.CODEX -> { codexScreen(); r.end(); return }
            S.DIALOG -> {}
            else -> {}
        }

        world.draw()
        drawActors()
        world.drawFx(fx)
        ui.draw()
        if (verdictT > 0f) r.text("МЕТКА", verdictX, verdictY - 20f, 0.9f, 0xFFC08A3A.toInt(), 1)

        if (state == S.DEAD) {
            r.rect(r.c, 0f, 0f, VW, VH, 0xB005070C.toInt())
            r.text("ИСПОВЕДЬ ОБОРВАНА", VW / 2f, VH * 0.45f, 2f, 0xFFB03A3A.toInt(), 1)
            if (timer > 1.2f) r.text("ACT — встать", VW / 2f, VH * 0.55f, 1.2f, 0xFFD8C6A0.toInt(), 1)
        }

        r.end()
    }

    private fun drawActors() {
        for (f in world.foes) {
            if (f.dead) continue
            val bob = if (f.grounded) 0f else -2f
            sprite(f.s.sprite, f.x, f.y + 8f + bob, f.w * 3.2f, f.h * 3.2f)
        }
        val p = player
        if (p.invuln <= 0f || (p.invuln * 12f).toInt() % 2 == 0) {
            val key = when {
                p.parryT > 0f -> "p_parry"
                p.guardT > 0f -> "p_guard"
                p.atkPhase != 0 -> "p_sheet"
                p.weapon.id == "thirteen" -> "p_stage3"
                prog.stage >= 2 -> "p_stage2"
                else -> "p_idle"
            }
            sprite(key, p.x, p.y + 8f, p.w * 3.4f, p.h * 3.4f)
        }
    }

    private fun sprite(key: String, cx: Float, cy: Float, w: Float, h: Float) {
        val b = Sprites.get(key) ?: return
        r.c.drawBitmap(b, null, RectF(cx - w / 2f, cy - h, cx + w / 2f, cy), r.paint)
    }

    private fun treeScreen() {
        r.rect(r.c, 0f, 0f, VW, VH, 0xF205070C.toInt())
        r.text("ДЕРЕВО", VW / 2f, 30f, 1.5f, 0xFFD8C6A0.toInt(), 1)
        r.text("ХРОМ ${prog.chrome}", VW - 12f, 30f, 0.9f, 0xFFC08A3A.toInt(), 2)
        var y = 50f
        for (i in PTree.all.indices) {
            val n = PTree.all[i]
            val lv = prog.lvl(n.id)
            val on = i == treeSel
            if (on) r.rect(r.c, 10f, y - 10f, VW - 20f, 17f, 0x33C08A3A)
            val col = if (lv >= n.max) 0xFF3AB07A.toInt() else if (prog.chrome >= n.cost) 0xFFC08A3A.toInt() else 0xFF5A5040.toInt()
            r.text("${n.name}  $lv/${n.max}", 22f, y, 0.82f, col, 0)
            if (on) r.text("›", 13f, y, 0.9f, 0xFFFFD98A.toInt(), 0)
            y += 17f
        }
        val sel = PTree.all[treeSel]
        r.rect(r.c, 10f, VH - 44f, VW - 20f, 24f, 0xCC05070C.toInt())
        r.text(sel.desc, 20f, VH - 34f, 0.8f, 0xFF9C8E74.toInt(), 0)
        r.text("цена ${sel.cost} хрома", VW - 20f, VH - 34f, 0.8f, 0xFFC08A3A.toInt(), 2)
        r.text("▲▼ выбор · ACT купить · PARRY назад", VW / 2f, VH - 10f, 0.8f, 0xFF6E6455.toInt(), 1)
    }

    private fun forgeScreen() {
        r.rect(r.c, 0f, 0f, VW, VH, 0xF205070C.toInt())
        r.text("КУЗНЯ", VW / 2f, 34f, 1.5f, 0xFFD8C6A0.toInt(), 1)
        r.text("ХРОМ ${prog.chrome}", VW - 12f, 34f, 0.9f, 0xFFC08A3A.toInt(), 2)
        var y = 72f
        for (i in Arsenal.all.indices) {
            val w = Arsenal.all[i]
            val st = prog.wst(w.id)
            val cost = 18 * st
            val on = i == forgeSel
            if (on) r.rect(r.c, 10f, y - 13f, VW - 20f, 38f, 0x33C08A3A)
            val col = if (st >= 3) 0xFF3AB07A.toInt() else if (prog.chrome >= cost) 0xFFC08A3A.toInt() else 0xFF5A5040.toInt()
            r.text("${w.name}  стадия $st/3", 22f, y, 0.9f, col, 0)
            if (st < 3) r.text("переплав: $cost", 22f, y + 12f, 0.7f, 0xFF6E6455.toInt(), 0)
            if (on) r.text("›", 13f, y, 0.9f, 0xFFFFD98A.toInt(), 0)
            y += 44f
        }
        r.text("▲▼ выбор · ACT ковать · PARRY назад", VW / 2f, VH - 10f, 0.8f, 0xFF6E6455.toInt(), 1)
    }

    private fun codexScreen() {
        r.rect(r.c, 0f, 0f, VW, VH, 0xF205070C.toInt())
        r.text(if (codexTab == 0) "КОДЕКС" else "ДОСЬЕ", VW / 2f, 36f, 1.4f, 0xFFD8C6A0.toInt(), 1)
        var y = 62f
        if (codexTab == 0) {
            for (e in Lore.entries) {
                if (y > VH - 40f) break
                r.text(e.first, 16f, y, 0.8f, 0xFFC08A3A.toInt(), 0)
                for (ln in e.second.split("\n")) {
                    y += 11f
                    if (y > VH - 40f) break
                    r.text(ln, 16f, y, 0.66f, 0xFF8A8070.toInt(), 0)
                }
                y += 18f
            }
        } else {
            for (a in Cast.all) {
                if (y > VH - 40f) break
                r.text(a.name + " — " + a.role, 16f, y, 0.78f, 0xFFC08A3A.toInt(), 0)
                y += 12f
                for (ln in a.bio.split("\n")) {
                    if (y > VH - 40f) break
                    r.text(ln, 16f, y, 0.64f, 0xFF8A8070.toInt(), 0)
                    y += 10f
                }
                r.text(a.quote, 16f, y, 0.64f, 0xFF9C8E74.toInt(), 0)
                y += 20f
            }
        }
        r.text("ACT — назад", VW / 2f, VH - 22f, 0.8f, 0xFF6E6455.toInt(), 1)
    }
}
