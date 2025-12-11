import tools.measure
import tools.readDay
import kotlin.collections.orEmpty

class Day11 {
    private val memo = mutableMapOf<Key, Long>()
    private lateinit var inputs: Map<String, List<String>>

    init {
        println("Day 11")
        measure { println("result A: ${runA(readDay("11"))}") } // 508 (0.038283916 seconds)
        measure { println("result B: ${runB(readDay("11"))}") } // 315116216513280 (0.003081792 seconds) - got help from Chat GPT
        println()
    }

    private fun runA(lines: List<String>): String {
        inputs = parse(lines)
        memo.clear()
        return dfs(YOU, hasDAC = true, hasFFT = true).toString()
    }

    private fun runB(lines: List<String>): String {
        inputs = parse(lines)
        memo.clear()
        return dfs(node = SVR, hasDAC = false, hasFFT = false).toString()
    }

    private fun parse(lines: List<String>): Map<String, List<String>> {
        val outputs = mutableMapOf<String, MutableList<String>>()
        lines.forEach { line ->
            val segments = line.replace(":", "").split(" ")
            val sStart = segments[0]
            val sOutputs = segments.drop(1)
            outputs.getOrPut(sStart, { mutableListOf() }).addAll(sOutputs)
        }
        return outputs
    }

    private fun dfs(node: String, hasDAC: Boolean, hasFFT: Boolean): Long {
        if (node == OUT) return if (hasDAC && hasFFT) 1 else 0

        val key = Key(node, hasDAC, hasFFT)
        memo[key]?.let { return it }

        var total = 0L
        val newDAC = hasDAC || node == DAC
        val newFFT = hasFFT || node == FFT

        for (next in inputs[node].orEmpty()) {
            total += dfs(next, newDAC, newFFT)
        }

        memo[key] = total
        return total
    }

    private data class Key(val node: String, val hasDAC: Boolean, val hasFFT: Boolean)

    private companion object {
        const val YOU = "you"
        const val OUT = "out"
        const val SVR = "svr"
        const val DAC = "dac"
        const val FFT = "fft"
    }
}