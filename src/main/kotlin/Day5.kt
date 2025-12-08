import tools.contains
import tools.measure
import tools.merge
import tools.readDay
import java.math.BigInteger

class Day5 {
    init {
        println("Day 5")
        measure { println("result A: ${runA(readDay("5"))}") } // 681 (0.033692458 seconds)
        measure { println("result B: ${runB(readDay("5"))}") } // 348820208020395 (0.001865458 seconds)
        println()
    }

    private fun runA(lines: List<String>): String {
        val (rangesList, ids) = parse(lines)
        val totalRanges = rangesList.merge()
        return (ids.sumOf { id: Long -> if (totalRanges.contains(id)) 1 else 0 }).toString()
    }

    private fun runB(lines: List<String>): String {
        val (rangesList, _) = parse(lines)
        return rangesList.merge().countElementsInAllRanges().toString()
    }

    private fun parse(lines: List<String>): Pair<MutableList<LongRange>, MutableList<Long>> {
        val rangesList = mutableListOf<LongRange>()
        val idsList = mutableListOf<Long>()
        var parseRanges = true
        lines.forEach { line ->
            if (line.isBlank()) {
                parseRanges = false
            } else {
                if (parseRanges) {
                    line.split("-").let { range ->
                        rangesList.add(LongRange(range[0].toLong(), range[1].toLong()))
                    }
                } else {
                    idsList.add(line.toLong())
                }
            }
        }
        return rangesList to idsList
    }

    private fun List<LongRange>.countElementsInAllRanges(): Long {
        var total = BigInteger.ZERO
        for (range in this) {
            if (!range.isEmpty()) {
                val size = BigInteger.valueOf(range.last - range.first + 1)
                total += size
            }
        }
        return total.toLong()
    }
}