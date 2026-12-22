package dev.veil.penance

class PNode(val id: String, val name: String, val desc: String, val cost: Int, val max: Int)

object PTree {
    val all = listOf(
        PNode("hp", "РЕЗЕРВ ПЛОТИ", "+20 к пределу жизни", 4, 4),
        PNode("dmg", "ЗАТОЧКА", "+10% урона", 5, 5),
        PNode("guard", "СТОЙКА", "-12% урона в защите", 5, 3),
        PNode("window", "ДОЛГАЯ ИСПОВЕДЬ", "+40 мс окна", 6, 2),
        PNode("vamp", "КРОВЯНОЙ КОНТРАКТ", "+1 HP за попадание", 6, 3),
        PNode("cool", "РАДИАТОР", "-20% перегрева", 5, 2),
        PNode("glitch", "ГЛУБИНА СКВЕРНЫ", "+2 к запасу порчи", 7, 2),
        PNode("dash", "ВТОРОЙ ЗАРЯД", "+1 рывок", 8, 1),
        PNode("spike", "ПОДОШВА", "шипы бьют вдвое слабее", 4, 1),
        PNode("energy", "НАКОПИТЕЛЬ", "+15 к пределу энергии", 5, 3)
    )
    fun byId(id: String): PNode? = all.firstOrNull { it.id == id }
}

class Progress(private val save: Save) {
    var chrome = 0
    var corrupt = 0f
    var protocol = 0
    var contract = 0
    var stage = 1
    var deaths = 0
    var checkpointAt = 0
    var jamT = 0f
    var endingId = ""

    val unlocked = HashSet<String>()
    val relics = HashSet<String>()
    val bosses = HashSet<String>()
    val tutorial = HashSet<String>()
    val nodes = HashMap<String, Int>()
    val wNodes = HashMap<String, Int>()
    val wStage = HashMap<String, Int>()
    val questsTaken = HashSet<String>()
    val questsDone = HashSet<String>()

    init {
        chrome = save.i("chrome", 0)
        corrupt = save.i("corrupt", 0) / 10f
        protocol = save.i("protocol", 0)
        contract = save.i("contract", 0)
        stage = save.i("stage", 1).coerceIn(1, 6)
        deaths = save.i("deaths", 0)
        unlocked.addAll(save.ss("unlocked"))
        relics.addAll(save.ss("relics"))
        bosses.addAll(save.ss("bosses"))
        tutorial.addAll(save.ss("tut"))
        questsTaken.addAll(save.ss("qtaken"))
        questsDone.addAll(save.ss("qdone"))
        for (s in save.ss("nodes")) {
            val p = s.split(':')
            if (p.size == 2) nodes[p[0]] = p[1].toIntOrNull() ?: 0
        }
        for (s in save.ss("wnodes")) {
            val p = s.split(':')
            if (p.size == 3) wNodes[p[0] + ":" + p[1]] = p[2].toIntOrNull() ?: 0
        }
        for (s in save.ss("wstage")) {
            val p = s.split(':')
            if (p.size == 2) wStage[p[0]] = p[1].toIntOrNull() ?: 1
        }
    }

    fun flush() {
        save.setI("chrome", chrome)
        save.setI("corrupt", (corrupt * 10f).toInt())
        save.setI("protocol", protocol)
        save.setI("contract", contract)
        save.setI("stage", stage)
        save.setI("deaths", deaths)
        save.setSS("unlocked", unlocked)
        save.setSS("relics", relics)
        save.setSS("bosses", bosses)
        save.setSS("tut", tutorial)
        save.setSS("qtaken", questsTaken)
        save.setSS("qdone", questsDone)
        save.setSS("nodes", nodes.entries.map { it.key + ":" + it.value }.toSet())
        save.setSS("wnodes", wNodes.entries.map { "${it.key}:${it.value}" }.toSet())
        save.setSS("wstage", wStage.entries.map { it.key + ":" + it.value }.toSet())
    }

    fun addChrome(n: Int) {
        chrome = (chrome + n).coerceAtLeast(0)
        flush()
    }

    fun addCorrupt(n: Float) {
        corrupt = (corrupt + n).coerceIn(0f, 100f)
    }

    fun lvl(id: String) = nodes[id] ?: 0
    fun wl(w: String, n: String) = wNodes[w + ":" + n] ?: 0
    fun wst(w: String) = wStage[w] ?: 1

    fun buyNode(id: String, tab: Int, w: String = ""): Boolean {
        if (tab == 0) {
            val n = PTree.byId(id) ?: return false
            val cur = lvl(id)
            if (cur >= n.max || chrome < n.cost) return false
            chrome -= n.cost
            nodes[id] = cur + 1
        } else {
            val n = WeaponTree.nodes(w).firstOrNull { it.id == id } ?: return false
            val key = w + ":" + id
            val cur = wNodes[key] ?: 0
            if (cur >= n.max || chrome < n.cost) return false
            chrome -= n.cost
            wNodes[key] = cur + 1
        }
        flush()
        return true
    }

    fun evolve(w: String): Boolean {
        val st = wst(w)
        if (st >= 3) return false
        val cost = 18 * st
        if (chrome < cost) return false
        chrome -= cost
        wStage[w] = st + 1
        flush()
        return true
    }

    fun stageUpOn(kind: String) {
        if (stage >= 6) return
        stage++
        protocol += 1
        flush()
    }

    fun recalc(g: Game) {
        val p = g.player
        val base = 100f + 20f * lvl("hp")
        p.maxHp = base
        if (p.hp > base) p.hp = base
        p.dmgMul = 1f + 0.10f * lvl("dmg") + 0.12f * (stage - 1)
        p.guardMul = (1f - 0.12f * lvl("guard")).coerceAtLeast(0.4f)
        p.windowBonus = 0.04f * lvl("window")
        p.vamp = lvl("vamp")
        p.coolMul = (1f - 0.2f * lvl("cool")).coerceAtLeast(0.3f)
        p.corruptMax = 100f + 2f * lvl("glitch")
        p.dashMax = 1 + lvl("dash") + if (stage >= 5) 1 else 0
        p.energyMax = 60f + 15f * lvl("energy")
    }

    fun contractParry() {
        contract++
    }

    fun protocolBreak() {
        if (protocol > 0) protocol--
    }

    fun questProgress(id: String, g: Game?) {
        val q = Quests.byId(id) ?: return
        if (id in questsDone) return
        val ok = when (q.need) {
            "kills" -> (g?.player?.kills ?: 0) >= q.count
            "parries" -> (g?.player?.parries ?: 0) >= q.count
            "chrome" -> chrome >= q.count
            "blackout" -> "black_${q.zone}" in unlocked
            "zone" -> (g?.zone ?: 0) >= q.count
            "boss" -> bosses.size >= q.count
            "oc" -> protocol >= q.count
            else -> if (q.need.startsWith("kind_")) {
                (g?.player?.kills ?: 0) >= q.count
            } else false
        }
        if (!ok) return
        questsDone.add(id)
        addChrome(q.reward)
        q.relic?.let { relics.add(it) }
        flush()
    }
}
