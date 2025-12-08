import tools.Board
import tools.forEachNeighbour
import tools.measure
import tools.readDay

class Day4 {
    init {
        println("Day 4")
        measure { println("result A: ${run(readDay("4"), false)}") } // 1395 (0.039228417 seconds)
        measure { println("result B: ${run(readDay("4"), true)}") } // 8451 (0.048392583 seconds)
        println()
    }

    private fun run(lines: List<String>, removeCrates: Boolean): String {
        val board: Board<PaperTile> = Board(lines) { char, _, _ -> PaperTile(isEmpty = char == '.') }
        var totalAccessible = 0
        var accessible: Int
        do {
            accessible = 0
            for (x in 0..lines.size) {
                for (y in 0..lines.size) {
                    if (board.getOrNull(x, y)?.isEmpty == false) {
                        if (checkNeighbours(board, x, y)) {
                            accessible++
                            if (removeCrates) {
                                board.replace(PaperTile(isEmpty = true), x, y)
                            }
                        }
                    }
                }
            }
            totalAccessible += accessible
        } while (accessible > 0 && removeCrates)
        return totalAccessible.toString()
    }

    private fun checkNeighbours(board: Board<PaperTile>, x: Int, y: Int): Boolean {
        var occupiedCount = 0
        (x to y).forEachNeighbour { x, y ->
            if (board.getOrNull(x, y)?.isEmpty?.not() ?: false) {
                occupiedCount++
                if (occupiedCount >= 4) {
                    return false
                }
            }
        }
        return true
    }

    private data class PaperTile(val isEmpty: Boolean)
}