import tools.measure
import tools.readDay

class Day6 {
    init {
        println("Day 6")
        measure { println("result A: ${runA(readDay("6"))}") } // 5552221122013 (0.028765042 seconds)
        measure { println("result B: ${runB(readDay("6"))}") } // 11371597126232 (0.008456167 seconds)
        println()
    }

    private fun runA(lines: List<String>): String {
        return calculateGrandTotal(parse(lines)).toString()
    }

    private fun runB(lines: List<String>): String {
        return calculateGrandTotal(parseColumns(lines)).toString()
    }

    private fun parse(lines: List<String>): List<Problem> {
        val problems: MutableList<Problem> = mutableListOf()
        lines.forEachIndexed { indexL, line ->
            if (indexL < lines.lastIndex) {
                val numbers = line.trim().split(Regex("\\s+")).map { it.toLong() }
                numbers.forEachIndexed { indexN, number ->
                    if (problems.size <= indexN) {
                        problems.add(Problem.empty())
                    }
                    problems[indexN].addNumber(number)
                }
            } else {
                val operations = line.trim().split(Regex("\\s+"))
                operations.forEachIndexed { indexO, operation ->
                    problems[indexO].operation = Problem.Operation.from(operation[0])
                }
            }
        }
        return problems
    }

    private fun parseColumns(lines: List<String>): List<Problem> {
        val problems = mutableListOf<Problem>()
        val operations = lines[lines.size - 1].trim().split(Regex("\\s+")).map { Problem.Operation.from(it[0]) }
        var numbers = mutableListOf<Long>()
        var number: String
        var operationIndex = 0
        for (columnIndex in 0..lines.maxOf { it.length }) {
            number = ""
            for (lineIndex in 0 until lines.size - 1) {
                if (columnIndex < lines[lineIndex].length) {
                    number += lines[lineIndex][columnIndex].toString()
                }
            }
            if (number.isNotBlank()) {
                numbers.add(number.trim().toLong())
            } else {
                problems.add(Problem(numbers, operations[operationIndex]))
                numbers = mutableListOf()
                operationIndex++
            }
        }
        return problems
    }

    private fun calculateGrandTotal(problems: List<Problem>): Long = problems.sumOf { problem ->
        var accum = problem.numbers[0]
        problem.numbers.drop(1).forEach { number ->
            when (problem.operation) {
                Problem.Operation.SUM -> accum += number
                Problem.Operation.MUL -> accum *= number
            }
        }
        accum
    }

    data class Problem(val numbers: MutableList<Long> = mutableListOf(), var operation: Operation) {
        fun addNumber(number: Long) {
            numbers.add(number)
        }

        enum class Operation {
            SUM, MUL;

            companion object {
                fun from(operation: Char): Operation = when (operation) {
                    '+' -> SUM
                    '*' -> MUL
                    else -> throw IllegalArgumentException()
                }
            }
        }

        companion object {
            fun empty() = Problem(mutableListOf(), Operation.SUM)
        }
    }
}