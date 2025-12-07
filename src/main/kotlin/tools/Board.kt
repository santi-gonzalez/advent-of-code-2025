package tools

data class Board<Tile>(val lines: List<String>, val transform: (char: Char, x: Int, y: Int) -> Tile) {

    private val rows: MutableList<MutableList<Tile>> =
        lines.mapIndexed { indexL, line ->
            line.mapIndexed { indexC, char ->
                transform(char, indexC, indexL)
            }.toMutableList()
        }.toMutableList()

    fun size() = rows.size

    operator fun get(x: Int, y: Int): Tile = rows[y][x]

    fun getOrNull(x: Int, y: Int): Tile? = try {
        rows[y][x]
    } catch (_: IndexOutOfBoundsException) {
        null
    }

    fun row(y: Int): List<Tile> = rows[y]

    fun column(x: Int): List<Tile> = rows.map { it[x] }

    fun replace(new: Tile, x: Int, y: Int) {
        rows[y][x] = new
    }

    fun forEachTile(block: (tile: Tile, x: Int, y: Int) -> Unit) {
        rows.forEachIndexed { y, row ->
            row.forEachIndexed { x, tile ->
                block(tile, x, y)
            }
        }
    }

    fun print() {
        rows.forEach { row -> row.forEach { char -> print("$char ") }; println() }; println()
    }
}
