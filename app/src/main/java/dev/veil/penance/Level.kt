package dev.veil.penance

class Room(
    val kind: Kind,
    val zone: Int,
    val seed: Long,
    val style: Style,
    val doors: Map<Dir, Int>,
    val idx: Int
) {
    val w = 44
    val h = 20
    val grid = Array(h) { CharArray(w) { '#' } }
    val fragile = HashSet<Int>()
    val foes = ArrayList<Char>()

    fun at(x: Int, y: Int): Char =
        if (x in 0 until w && y in 0 until h) grid[y][x] else '#'

    fun solid(x: Int, y: Int) = at(x, y) == '#'
    fun oneway(x: Int, y: Int) = at(x, y) == '='
    fun spike(x: Int, y: Int) = at(x, y) == 'S'
    fun anchor(x: Int, y: Int) = at(x, y) == 'H'
    fun isFragile(x: Int, y: Int) = fragile.contains(y * w + x)

    fun breakTile(x: Int, y: Int) {
        if (!isFragile(x, y)) return
        grid[y][x] = '.'
        fragile.remove(y * w + x)
    }

    fun carve(x: Int, y: Int, c: Char = '.') {
        if (x in 1 until w - 1 && y in 1 until h - 1) grid[y][x] = c
    }
}
