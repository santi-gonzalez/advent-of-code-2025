import tools.Board
import tools.measure
import tools.readDay

class Day7 {
    init {
        println("Day 7")
        measure { println("result A: ${runA(readDay("7"))}") } // 1687 (0.025489542 seconds)
        measure { println("result B: ${runB(readDay("7"))}") } // 390684413472684 (0.009588375 seconds)
        println()
    }

    private fun runA(lines: List<String>): String = run(lines).first.toString()

    private fun runB(lines: List<String>): String = run(lines).second.toString()

    private fun run(lines: List<String>): Pair<Int, Long> {
        val (board, start) = parse(lines)
        var beams = mapOf(start to 1L)
        var totalSplits = 0
        while (beams.keys.first().second < board.size() - 1) {
            val (newBeams, splits) = nextStep(beams, board)
            beams = newBeams
            totalSplits += splits
        }
        return totalSplits to beams.values.sum()
    }

    private fun nextStep(beams: Map<Pair<Int, Int>, Long>, board: Board<Tile>): Pair<Map<Pair<Int, Int>, Long>, Int> {
        val newBeams = mutableMapOf<Pair<Int, Int>, Long>()
        var splits = 0
        beams.keys.forEach { beam ->
            if (board[beam.first, beam.second + 1].isSplitter) {
                newBeams[beam.first + 1 to beam.second + 1] =
                    newBeams.getOrDefault(beam.first + 1 to beam.second + 1, 0) + beams.getOrDefault(beam, 1)
                newBeams[beam.first - 1 to beam.second + 1] =
                    newBeams.getOrDefault(beam.first - 1 to beam.second + 1, 0) + beams.getOrDefault(beam, 1)
                splits++
            } else {
                newBeams[beam.first to beam.second + 1] =
                    newBeams.getOrDefault(beam.first to beam.second + 1, 0) + beams.getOrDefault(beam, 1)
            }
        }
        return newBeams to splits
    }

    private fun parse(lines: List<String>): Pair<Board<Tile>, Pair<Int, Int>> {
        var start: Pair<Int, Int> = 0 to 0
        val board = Board(lines) { char, x, y ->
            if (char == 'S') start = x to y
            Tile(char == '^')
        }
        return board to start
    }

    private data class Tile(val isSplitter: Boolean) {
        override fun toString(): String = if (isSplitter) "^" else "."
    }
}