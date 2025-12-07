package tools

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
