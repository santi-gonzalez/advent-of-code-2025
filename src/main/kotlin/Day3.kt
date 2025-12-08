import tools.measure
import tools.readDay

class Day3 {
    init {
        println("Day 3")
        measure { println("result A: ${runA(readDay("3"))}") } // 17432 (0.021819583 seconds)
        measure { println("result B: ${runB(readDay("3"))}") } // 173065202451341 (0.023632125 seconds)
        println()
    }

    private fun runA(lines: List<String>): Long {
        return lines.sumOf { findMaxJoltage2(it, 2) }
    }

    private fun runB(lines: List<String>): Long {
        return lines.sumOf { findMaxJoltage2(it, 12) }
    }

    private fun findMaxJoltage2(batteryBank: String, targetBatteryCount: Int): Long {
        var maxJoltage = ""
        var remainingBatteries = batteryBank
        while (remainingBatteries.length >= targetBatteryCount - maxJoltage.length) {
            if (remainingBatteries.length == targetBatteryCount - maxJoltage.length) {
                maxJoltage += remainingBatteries
            } else {
                val batterySegment = remainingBatteries.take(
                    remainingBatteries.length - (targetBatteryCount - 1) + maxJoltage.length
                )
                val batterySegmentMax = batterySegment.max()
                val batterySegmentIndex = batterySegment.indexOfFirst { it == batterySegmentMax }
                maxJoltage += batterySegmentMax
                remainingBatteries = remainingBatteries.drop(batterySegmentIndex + 1)
            }
            if (maxJoltage.length == targetBatteryCount) {
                break
            }
        }
        return maxJoltage.toLong()
    }
}