@file:Suppress("unused")

import Day1.Direction.LEFT
import Day1.Direction.RIGHT

class Day1 {
    private val dial = Dial()

    fun a(real: Boolean) { // 1097
        run(real)
        println(dial.zerosStepped)
    }

    fun b(real: Boolean) { // 7101
        run(real)
        println(dial.zerosVisited)
    }

    private fun run(real: Boolean) { // 7101
        getInstructions(real).forEach { instruction ->
            when (instruction.direction) {
                LEFT -> dial.left(instruction.times)
                RIGHT -> dial.right(instruction.times)
            }
        }
    }

    private fun getInstructions(real: Boolean): List<Instruction> {
        val instructions = mutableListOf<Instruction>()
        val rawInstructions = getRawInstructions(real)
        rawInstructions.forEach { instruction ->
            val direction = Direction.from(instruction[0])
            val times = instruction.drop(1).toInt()
            instructions.add(Instruction(direction, times))
        }
        return instructions
    }

    private fun getRawInstructions(real: Boolean) = if (real) readDay("1") else readTest("1")

    private class Dial {
        var position = 50
        var zerosVisited = 0
        var zerosStepped = 0

        fun left(times: Int) {
            val wholeTurns = times / 100
            val remainder = times % 100
            if (position == 0) {
                position = 100 - remainder
                zerosVisited += wholeTurns
            } else if (remainder < position) {
                position -= remainder
                zerosVisited += wholeTurns
            } else {
                position = 100 - (remainder - position)
                zerosVisited += wholeTurns + 1
            }
            if (position >= 100) position -= 100
            if (position == 0) zerosStepped++
        }

        fun right(times: Int) {
            val wholeTurns = times / 100
            val remainder = times % 100
            if (remainder < 100 - position) {
                position += remainder
                zerosVisited += wholeTurns
            } else {
                position += remainder
                zerosVisited += wholeTurns + 1
            }
            if (position >= 100) position -= 100
            if (position == 0) zerosStepped++
        }
    }

    private data class Instruction(val direction: Direction, val times: Int)

    private enum class Direction {
        LEFT, RIGHT;

        companion object {
            fun from(text: Char): Direction = when (text) {
                'L' -> LEFT
                'R' -> RIGHT
                else -> throw IllegalArgumentException()
            }
        }
    }
}