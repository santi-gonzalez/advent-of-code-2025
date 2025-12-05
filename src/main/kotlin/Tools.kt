import java.math.BigInteger

fun readTest(day: String): List<String> {
    val inputStream = {}.javaClass.getResourceAsStream("/test$day.txt")
    return inputStream!!.bufferedReader().readLines()
}

fun readDay(day: String): List<String> {
    val inputStream = {}.javaClass.getResourceAsStream("/day$day.txt")
    return inputStream!!.bufferedReader().readLines()
}

fun measure(block: () -> Unit) {
    val begin = System.nanoTime()
    block()
    println("took ${(System.nanoTime() - begin) / 1000000000.0} seconds")
}

inline fun Pair<Int, Int>.forEachNeighbour(block: (x: Int, y: Int) -> Unit) {
    forEachNeighbour(first, second, block)
}

inline fun forEachNeighbour(x: Int, y: Int, block: (x: Int, y: Int) -> Unit) {
    listOf(
        x - 1 to y - 1,
        x - 1 to y + 0,
        x - 1 to y + 1,
        x + 0 to y - 1,
        x + 0 to y + 1,
        x + 1 to y - 1,
        x + 1 to y + 0,
        x + 1 to y + 1,
    ).forEach { (x, y) ->
        block(x, y)
    }
}

data class Board<Tile>(val lines: List<String>, val transform: (char: Char) -> Tile) {

    private val rows: MutableList<MutableList<Tile>> =
        lines.map { line -> line.map { char -> transform(char) }.toMutableList() }.toMutableList()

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
}

fun List<LongRange>.merge(): List<LongRange> {
    if (isEmpty()) return emptyList()
    val sorted = sortedBy { it.first }
    val result = mutableListOf<LongRange>()
    var current = sorted.first()
    for (range in sorted.drop(1)) {
        if (range.first <= current.last + 1) {
            current = current.first..maxOf(current.last, range.last)
        } else {
            result += current
            current = range
        }
    }
    result += current
    return result
}

fun List<LongRange>.contains(value: Long): Boolean {
    forEach { range ->
        if (value >= range.first() && value <= range.last()) return true
    }
    return false
}
