import tools.measure
import tools.readDay
import java.util.*

class Day12 {
    // supersedes 'runRow'
    private val manualInput: Boolean = false

    // which row to test, -1 for all
    private val runRow = -1

    // how much info to show in the log
    private val detailedLog = Log.NONE


    init {
        println("Day 12")
        measure { println("result A: ${runA(readDay("12"))}") } // 492
//        measure { println("result B: ${runB(readTest("12"))}") } //
        println()
    }

    private fun runA(lines: List<String>): String = if (runRow < 0) {
        parse(lines).count { scenario -> scenario.fitsAllPresents(manualInput, detailedLog) }.toString()
    } else {
        parse(lines)[runRow].fitsAllPresents(manualInput, detailedLog).toString()
    }

    private fun runB(lines: List<String>): String = lines.toString()

    private fun parse(lines: List<String>): List<Scenario> {
        val shapes = mutableListOf<MutableList<Shape>>()
        val scenarios = mutableListOf<Scenario>()
        var line1 = ""
        var line2 = ""
        var line3 = ""
        lines.filter { !it.isEmpty() }.filter { it.length != 2 }.forEachIndexed { index, line ->
            if (index < 18) {
                if (index % 3 == 0) line1 = line
                if (index % 3 == 1) line2 = line
                if (index % 3 == 2) line3 = line
                if (index % 3 == 2) {
                    shapes.add(mutableListOf())
                    val shape = Shape(
                        listOf(
                            line1.map { it == '#' },
                            line2.map { it == '#' },
                            line3.map { it == '#' },
                        )
                    )
                    shapes.last().add(shape)
                    var rotated = shape
                    repeat(3) {
                        rotated = rotated.rotate()
                        if (!shapes.last().contains(rotated)) {
                            shapes.last().add(rotated)
                        }
                    }
                }
            } else {
                line.split(" ").let { segments ->
                    segments[0].replace(":", "").split("x").let { sizes ->
                        scenarios.add(
                            Scenario(
                                width = sizes[0].toInt(),
                                height = sizes[1].toInt(),
                                shapesTotal = listOf(
                                    segments[1].toInt(),
                                    segments[2].toInt(),
                                    segments[3].toInt(),
                                    segments[4].toInt(),
                                    segments[5].toInt(),
                                    segments[6].toInt(),
                                ),
                                shapes = shapes,
                            )
                        )
                    }
                }
            }
        }
        return scenarios
    }

    private data class Scenario(
        val width: Int,
        val height: Int,
        val shapesTotal: List<Int>,
        val shapes: List<List<Shape>>,
    ) {
        val totalArea = width * height

        fun fitsAllPresents(manualInput: Boolean, detailedLog: Log): Boolean {
            fun getShapesLeft(state: State): List<Int> =
                shapesTotal.mapIndexed { index, total -> total - state.shapesUsed[index] }

            fun nextStates(state: State): List<State> {
                val nextStates = mutableListOf<State>()
                val currentCanvas = state.canvas
                val shapesLeft = getShapesLeft(state)
                for (shapeIndex in shapesLeft.indices) {
                    if (shapesLeft[shapeIndex] > 0) {
                        val nextShapesUsed = state.markShapeUsed(shapeIndex)
                        if (!state.isImpossible(shapes, shapesTotal, nextShapesUsed)) {
                            for (shape in shapes[shapeIndex]) {
                                for (y in 0 until currentCanvas.height - 2) {
                                    matrix_x@ for (x in 0 until currentCanvas.width - 2) {
                                        if (currentCanvas.fits(shape, x, y)) {
                                            nextStates.add(
                                                State(
                                                    canvas = currentCanvas.paint(shape, x, y),
                                                    shapesUsed = nextShapesUsed,
                                                )
                                            )
                                            break@matrix_x
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                return nextStates
            }

            val pendingStates = setup(manualInput)
            if ((width / 3) * (height / 3) >= pendingStates.first.getPendingShapes(shapesTotal).sum()) {
                return true
            }
            if (totalArea < getRequiredSpace(pendingStates.first)) {
                return false
            }
            // not quite working...
//            while (pendingStates.isNotEmpty()) {
//                val state = pendingStates.removeLast()
//                draw(state, pendingStates, detailedLog)
//                if (state.isDone(shapesTotal)) return true
//                pendingStates.addAll(nextStates(state))
//            }
            return false
        }

        private fun setup(manualInput: Boolean): ArrayDeque<State> {
            val pendingStates = ArrayDeque<State>()
            pendingStates.add(State(scenario = this))
            if (manualInput) {
                pendingStates.clear()
                pendingStates.add(State(string = MANUAL_CANVAS, shapesLeft = MANUAL_SHAPES_LEFT))
            }
            return pendingStates
        }

        private fun getRequiredSpace(state: State): Int {
            var requiredSpace = 0
            state.getPendingShapes(shapesTotal).forEachIndexed { shapeIndex, count ->
                requiredSpace += count * shapes[shapeIndex][0].size
            }
            return requiredSpace
        }

        private fun draw(state: State, pendingStates: Iterable<State>, detailedLog: Log) {
            when (detailedLog) {
                Log.NONE -> Unit
                Log.CURRENT -> state.draw(shapesTotal)
                Log.DETAILED -> {
                    println("CURRENT")
                    state.draw(shapesTotal)
                    println("PENDING")
                    for (pendingState in pendingStates) {
                        pendingState.draw(shapesTotal)
                    }
                }
            }
        }
    }

    private data class Shape(val lines: List<List<Boolean>>) {
        val size = lines.sumOf { line -> line.count { it } }

        inline fun forEach(fromX: Int = 0, fromY: Int = 0, block: (x: Int, y: Int, isFull: Boolean) -> Unit) {
            lines.forEachIndexed { y, line ->
                line.forEachIndexed { x, isFull ->
                    block(x + fromX, y + fromY, isFull)
                }
            }
        }

        inline fun forEachFull(fromX: Int = 0, fromY: Int = 0, block: (x: Int, y: Int) -> Unit) {
            forEach(fromX, fromY) { x, y, isFull ->
                if (isFull) block(x, y)
            }
        }

        fun rotate(): Shape = Shape(
            listOf(
                BooleanArray(3) { index -> lines[2 - index][0] }.toList(),
                BooleanArray(3) { index -> lines[2 - index][1] }.toList(),
                BooleanArray(3) { index -> lines[2 - index][2] }.toList(),
            )
        )

        @Suppress("unused")
        fun draw() {
            fun char(line: Int, pos: Int): Char = if (lines[line][pos]) '#' else '.'
            repeat(5) { print(". ") }.also { println() }
            print(". ")
                .also { repeat(3) { index -> print("${char(0, index)} ") } }
                .also { print(". ") }.also { println() }
            print(". ")
                .also { repeat(3) { index -> print("${char(1, index)} ") } }
                .also { print(". ") }.also { println() }
            print(". ")
                .also { repeat(3) { index -> print("${char(2, index)} ") } }
                .also { print(". ") }.also { println() }
            repeat(5) { print(". ") }.also { println() }
            println()
        }
    }

    private data class Canvas(val lines: MutableList<MutableList<Boolean>>) {

        constructor(scenario: Scenario) : this(scenario.width, scenario.height)

        constructor(width: Int, heigh: Int) : this(Array(heigh) {
            BooleanArray(width) { false }.toMutableList()
        }.toMutableList())

        constructor(string: String) : this(
            string
                .replace(" ", "")
                .lines()
                .map { line ->
                    line.map { char ->
                        char == '#'
                    }.toMutableList()
                }.toMutableList()
        )

        val width = lines[0].size
        val height = lines.size
        val filledTiles
            get() = lines.sumOf { line -> line.count { isFilled -> isFilled } }
        val emptyTiles
            get() = width * height - filledTiles
        val rowGaps
            get() = lines.sumOf { line ->
                line
                    .take(line.indexOfLast { it }.coerceAtLeast(0))
                    .count { isFilled -> !isFilled }
            }
        val score
            get() = filledTiles * 10000 - rowGaps * 100

        fun fits(shape: Shape, x: Int, y: Int): Boolean {
            shape.forEachFull(x, y) { x, y ->
                if (x < 0 || y < 0 || x >= width || y >= height) return false
                if (lines[y][x]) return false
            }
            return true
        }

        fun paint(shape: Shape, x: Int, y: Int): Canvas {
            val newCanvas = deepCopy()
            shape.forEachFull(x, y) { x, y ->
                newCanvas.lines[y][x] = true
            }
            return newCanvas
        }

        private fun deepCopy(): Canvas = Canvas(lines.map { y -> y.toMutableList() }.toMutableList())

        fun draw() {
            fun char(isFull: Boolean): Char = if (isFull) '#' else '.'
            lines.forEach { line ->
                line.forEach { isFull ->
                    print("${char(isFull)} ")
                }
                println()
            }
            println()
        }
    }

    private data class State(
        val canvas: Canvas,
        val shapesUsed: List<Int>,
        val score: Int = canvas.score,
    ) {
        constructor(scenario: Scenario) : this(
            canvas = Canvas(scenario),
            shapesUsed = IntArray(scenario.shapesTotal.size).toList(),
        )

        constructor(string: String, shapesLeft: String) : this(
            Canvas(string),
            shapesLeft
                .replace(" ", "")
                .replace("[", "")
                .replace("]", "")
                .split(",")
                .map { it.toInt() },
        )

        fun getPendingShapes(shapesTotal: List<Int>): List<Int> =
            shapesTotal.mapIndexed { shapeIndex, count -> count - shapesUsed[shapeIndex] }

        fun isImpossible(shapes: List<List<Shape>>, shapesTotal: List<Int>, nextShapesUsed: List<Int>): Boolean {
            var requiredSpace = 0
            shapes.forEachIndexed { shapeIndex, shapePack ->
                requiredSpace += shapePack[0].size * (shapesTotal[shapeIndex] - nextShapesUsed[shapeIndex])
            }
            return requiredSpace > canvas.emptyTiles
        }

        fun markShapeUsed(shapeIndex: Int) = shapesUsed.mapIndexed { index, count ->
            if (index == shapeIndex) count + 1 else count
        }

        fun isDone(shapesTotal: List<Int>): Boolean {
            for (index: Int in 0 until shapesTotal.size) {
                if (shapesTotal[index] != shapesUsed[index])
                    return false
            }
            return true
        }

        fun draw(shapesTotal: List<Int>) {
            println("left ${shapesUsed.mapIndexed { index, shapesUsed -> shapesTotal[index] - shapesUsed }}")
            println("score: $score")
            canvas.draw()
        }
    }

    private enum class Log {
        NONE, CURRENT, DETAILED
    }

    private companion object {
        const val MANUAL_CANVAS = """
            # . # # . # # . # # # #
            # # # # # # # . # # . #
            # . # # . # # # # # . #
            . . . . . . . . . . . .
            . . . . . . . . . . . .
        """
        const val MANUAL_SHAPES_LEFT = "[1, 0, 0, 0, 0, 0]"
    }
}