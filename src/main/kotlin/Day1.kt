@file:Suppress("unused")

import Day1.Direction.LEFT
import Day1.Direction.RIGHT
import tools.measure
import tools.readDay
import tools.readTest

class Day1 {
    private val dial = Dial()

    init {
        println("Day 1")
        measure { a(true) } // 1097 (0.026467208 seconds)
        measure { b(true) } // 7101 (0.00255375 seconds)
        println()
    }

    private fun a(real: Boolean) {
        run(real)
        println("result A: ${dial.zerosStepped}")
    }

    private fun b(real: Boolean) {
        run(real)
        println("result B: ${dial.zerosVisited}")
    }

    private fun run(real: Boolean) {
        dial.reset()
        getInstructions(real).forEach { instruction ->
            dial.input(instruction)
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
        var position = 0
        var zerosVisited = 0
        var zerosStepped = 0

        fun reset(start: Int = 50) {
            position = start
            zerosVisited = 0
            zerosStepped = 0
        }

        fun input(instruction: Instruction) {
            val wholeTurns = instruction.times / 100
            val remainder = instruction.times % 100
            when (instruction.direction) {
                LEFT -> turnLeft(wholeTurns, remainder)
                RIGHT -> turnRight(wholeTurns, remainder)
            }
            if (position >= 100) position -= 100
            if (position == 0) zerosStepped++
        }

        fun turnLeft(wholeTurns: Int, remainder: Int) {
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
        }

        fun turnRight(wholeTurns: Int, remainder: Int) {
            if (remainder < 100 - position) {
                position += remainder
                zerosVisited += wholeTurns
            } else {
                position += remainder
                zerosVisited += wholeTurns + 1
            }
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
