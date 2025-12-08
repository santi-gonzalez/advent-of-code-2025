import tools.measure
import tools.readDay
import tools.readTest
import kotlin.math.pow

class Day2 {
    init {
        println("Day 2")
        measure { a(true) } // 31000881061 (0.028076875 seconds)
        measure { b(true) } // 46769308485 (0.875247459 seconds)
        println()
    }

    private fun a(real: Boolean) {
        println("result A: ${run(real, true)}")
    }

    private fun b(real: Boolean) {
        println("result B: ${run(real, false)}")
    }

    private fun run(real: Boolean, a: Boolean): Long {
        val candidates = mutableListOf<Pair<Long, Long>>()
        if (real) {
            readDay("2")
        } else {
            readTest("2")
        }[0].split(",").forEach {
            val pair = it.split("-")
            candidates.add(pair[0].toLong() to pair[1].toLong())
        }
        val invalidIds = mutableSetOf<Long>()
        candidates.forEach { candidate ->
            val foundsIds = mutableSetOf<Long>()
            if (a) {
                findInvalidIdsA(foundsIds, candidate)
            } else {
                findInvalidIdsB(foundsIds, candidate)
            }
            invalidIds.addAll(foundsIds)
        }
        return invalidIds.sum()
    }

    private fun findInvalidIdsA(invalidIds: MutableSet<Long>, candidate: Pair<Long, Long>) {
        val current = candidate.first
        val last = candidate.second
        if (current > last) {
//            println(invalidIds)
            return
        }
        val currentString = current.toString()
        val length = currentString.length
        if (length % 2 == 0) {
            val firstHalf = currentString.dropLast(length / 2)
            "$firstHalf$firstHalf".toLong().let { target ->
                if (target in current..last) {
                    invalidIds.add(target)
                }
            }
            // 1234 -> 1300 ; 9999 -> 10000
            findInvalidIdsA(invalidIds, ((firstHalf.toLong() + 1).toString() + "0".repeat(length / 2)).toLong() to last)
        } else {
            // 123 -> 1000
            findInvalidIdsA(invalidIds, 10.toDouble().pow(length).toLong() to last)
        }
    }

    private fun findInvalidIdsB(invalidIds: MutableSet<Long>, candidate: Pair<Long, Long>) {
        var current = candidate.first
        val last = candidate.second
        while (current <= last) {
            val currentString = current.toString()
            var take = 1
            while (currentString.length > take) {
                val target = currentString.take(take).toLong()
                val targetString = target.toString()
                if (currentString.length % targetString.length == 0) {
                    if (currentString.chunked(targetString.length).all { it == targetString }) {
                        invalidIds.add(current)
                        break
                    }
                }
                take++
            }
            current++
        }
//        println(invalidIds)
    }
}
