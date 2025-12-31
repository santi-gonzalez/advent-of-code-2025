import tools.getAllSubsets
import tools.measure
import tools.readDay

class Day10 {
    init {
        println("Day 10")
        measure { println("result A: ${runA(readDay("10"))}") } // 500 (0.199521792 seconds)
        measure { println("result B: ${runB(readDay("10"))}") } // 19763 (0.195310333 seconds)
        println()
    }

    private fun runA(lines: List<String>): String = parse(lines).sumOf { machine ->
        configButtons(machine.buttons.combinations, machine.jLights).minBy { it.size }.size
    }.toString()

    private fun runB(lines: List<String>): String = parse(lines).sumOf { machine ->
        joltageCost(machine.buttons.combinations, machine.jConfig)
    }.toString()

    private fun configButtons(combinations: Set<List<Button>>, joltage: Joltage): Set<List<Button>> = joltage
        .let { joltageLights: Joltage ->
            mutableSetOf<List<Button>>().apply {
                combinations.forEach { buttons ->
                    if (buttons.toJoltage(joltageLights.size).toLights() == joltageLights) {
                        add(buttons)
                    }
                }
            }
        }

    // thanks this Reddit post! https://old.reddit.com/r/adventofcode/comments/1pk87hl/2025_day_10_part_2_bifurcate_your_way_to_victory/
    fun joltageCost(buttonCombinations: Set<List<Button>>, joltage: Joltage): Int {

        fun subHalve(minuend: Joltage, subtrahend: Joltage): Joltage = minuend.zip(subtrahend) { x, y -> (x - y) / 2 }

        fun press(buttons: List<Button>): Joltage = List(joltage.size) { i -> buttons.count { i in it } }

        fun pattern(joltage: Joltage): Joltage = joltage.map { it % 2 }

        val pressPatterns: Map<Joltage, List<List<Button>>> = buttonCombinations.groupBy { buttons ->
            pattern(press(buttons))
        }

        val memo = mutableMapOf<Joltage, Int>()

        fun cost(jolts: Joltage): Int = memo.getOrPut(jolts) {
            when {
                jolts.all { it == 0 } -> 0
                jolts.any { it < 0 } || pattern(jolts) !in pressPatterns -> joltage.sum()
                else -> pressPatterns.getValue(pattern(jolts)).minOf { buttons ->
                    buttons.size + 2 * cost(subHalve(jolts, press(buttons)))
                }
            }
        }

        return cost(joltage)
    }

    private fun parse(lines: List<String>): List<Machine> {
        val machines: MutableList<Machine> = mutableListOf()
        lines.forEach { line ->
            val segments = line
                .split(" ")
            val target = segments
                .first()
                .replace("[", "")
                .replace("]", "")
            segments
                .dropLast(1)
                .drop(1)
                .map { button ->
                    button
                        .replace("(", "")
                        .replace(")", "")
                        .split(",")
                        .map { it.toInt() }
                }.toSet()
            machines.add(
                Machine(
                    jLights = target
                        .map { if (it == '#') 1 else 0 },
                    jConfig = segments
                        .last()
                        .replace("{", "")
                        .replace("}", "")
                        .split(",")
                        .map { it.toInt() },
                    buttons = Buttons(
                        segments
                            .dropLast(1)
                            .drop(1)
                            .map { button ->
                                button
                                    .replace("(", "")
                                    .replace(")", "")
                                    .split(",")
                                    .map { it.toInt() }
                                    .toSet()
                            }
                            .toSet()
                    )
                ),
            )
        }
        return machines
    }

    private class Machine(
        val jLights: Joltage,
        val jConfig: Joltage,
        val buttons: Buttons,
    )

    private class Buttons(buttons: Set<Button>) {
        val sortedButtons: List<Button> = buttons.sortedByDescending { it.size }
        val combinations: Set<List<Button>> = sortedButtons.getAllSubsets() + setOf(emptyList())
    }
}

private typealias Button = Set<Int>
private typealias Joltage = List<Int>

private fun Joltage.toLights(): Joltage = map { if (it % 2 == 0) 0 else 1 }

private fun List<Button>.toJoltage(size: Int): Joltage {
    return IntArray(size) { index ->
        count { it.contains(index) }
    }.toList()
}
