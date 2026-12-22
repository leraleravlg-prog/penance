package dev.veil.penance

class Hint(val id: String, val text: String, val done: (Game) -> Boolean)

object Tutorial {
    private val steps = listOf(
        Hint("move", "Стик слева — идти. Кнопка JUMP — прыгать.", { g -> g.player.x > 120f }),
        Hint("atk", "ATK — удар. Держи — серия.", { g -> g.player.kills >= 1 }),
        Hint("parry", "PARRY — исповедь. Окно узкое, но удар возвращается.", { g -> g.player.parries >= 1 }),
        Hint("riposte", "Сразу после парижа ATK — ответный укол.", { g -> g.player.kills >= 2 }),
        Hint("dash", "DASH — рывок. Пробивает слабые стены.", { g -> g.player.dashT > 0f }),
        Hint("breach", "После парижа у врага открыт порт. ACT — взлом.", { g -> g.breachDone }),
        Hint("term", "Терминал: запись, лечение, возврат врагов.", { g -> g.prog.checkpointAt >= 1 }),
        Hint("tree", "TREE — дерево. Хром тратится там, а не в кармане.", { g -> g.state == S.TREE }),
        Hint("forge", "FORGE — ковка. Стадия оружия растёт только здесь.", { g -> g.state == S.FORGE }),
        Hint("map", "MAP — карта. Развилки открываются по мере прохода.", { g -> g.state == S.MAP })
    )

    fun current(g: Game): Hint? =
        steps.firstOrNull { !g.prog.tutorial.contains(it.id) && !it.done(g) }

    fun mark(g: Game, h: Hint) {
        g.prog.tutorial.add(h.id)
        g.save.setSS("tut", g.prog.tutorial)
    }
}
