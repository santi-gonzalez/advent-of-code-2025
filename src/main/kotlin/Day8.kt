import tools.Point3d
import tools.measure
import tools.readDay
import tools.readTest
import kotlin.math.max

class Day8 {
    init {
        println("Day 8")
        measure { println("result A: ${run(isTest = false, a = true)}") } // 68112 (0.208136 seconds)
        measure { println("result B: ${run(isTest = false, a = false)}") } // 44543856 (0.193153292 seconds)
        println()
    }

    private fun run(isTest: Boolean, a: Boolean): String {
        val take: Int
        val lines: List<String>
        if (isTest) {
            lines = readTest("8"); take = 10
        } else {
            lines = readDay("8"); take = 1000
        }
        val (junctionBoxes, shortestConnectionsList) = prepareJunctionsAndConnections(lines)
        return if (a) runA(
            take,
            junctionBoxes,
            shortestConnectionsList,
        ) else runB(
            junctionBoxes,
            shortestConnectionsList,
        )
    }

    private fun prepareJunctionsAndConnections(lines: List<String>): Pair<Set<Point3d>, List<Triple<Point3d, Point3d, Double>>> {
        val junctionBoxes = mutableSetOf<Point3d>()
        lines.forEach { line ->
            line.split(",").let { boxCoordinates ->
                junctionBoxes.add(
                    Point3d(
                        x = boxCoordinates[0].toDouble(),
                        y = boxCoordinates[1].toDouble(),
                        z = boxCoordinates[2].toDouble()
                    )
                )
            }
        }
        val shortestConnectionsList = mutableListOf<Triple<Point3d, Point3d, Double>>()
        junctionBoxes.forEachIndexed { index, box1 ->
            junctionBoxes.drop(index + 1).forEach { box2 ->
                shortestConnectionsList.add(Triple(box1, box2, distance(box1, box2)))
            }
        }
        shortestConnectionsList.sortBy { triple -> triple.third }
        return junctionBoxes to shortestConnectionsList
    }

    private fun runA(
        take: Int,
        junctionBoxes: Set<Point3d>,
        shortestConnectionsList: List<Triple<Point3d, Point3d, Double>>,
    ): String {
        val circuits = initializeCircuits(junctionBoxes)
        var nextCircuitId = 0
        shortestConnectionsList.take(take).forEach { (box1, box2, _) ->
            if (registerCircuitConnection(circuits, box1, box2, nextCircuitId)) {
                ++nextCircuitId
            }
        }
        val count = sortByLargestCircuitsCount(nextCircuitId, circuits)
        val result = count[0] * count[1] * count[2]
        return result.toString()
    }

    private fun runB(
        junctionBoxes: Set<Point3d>,
        shortestConnectionsList: List<Triple<Point3d, Point3d, Double>>,
    ): String {
        val circuits = initializeCircuits(junctionBoxes)
        var nextCircuitId = 0
        var index = 0
        while (circuits.values.none { it == NOT_CONNECTED }.not()) {
            val connection = shortestConnectionsList[index]
            val box1 = connection.first
            val box2 = connection.second
            if (registerCircuitConnection(circuits, box1, box2, nextCircuitId)) {
                ++nextCircuitId
            }
            index++
        }
        val lastConnection = shortestConnectionsList[index - 1]
        return (lastConnection.first.x * lastConnection.second.x).toInt().toString()
    }

    private fun initializeCircuits(junctionBoxes: Set<Point3d>): MutableMap<Point3d, Int> =
        mutableMapOf<Point3d, Int>().apply { junctionBoxes.forEach { box -> this[box] = NOT_CONNECTED } }

    private fun registerCircuitConnection(
        circuits: MutableMap<Point3d, Int>,
        box1: Point3d,
        box2: Point3d,
        nextCircuitId: Int
    ): Boolean {
        val box1Id = circuits[box1]!!
        val box2Id = circuits[box2]!!
        when {
            // neither of the boxes are included in a connection, create a new one and add both
            box1Id == NOT_CONNECTED && box2Id == NOT_CONNECTED -> {
                circuits[box1] = nextCircuitId
                circuits[box2] = nextCircuitId
                return true // increate next circuit ID
            }

            // only one of the boxes is connected, add both to that connection
            box1Id == NOT_CONNECTED || box2Id == NOT_CONNECTED -> {
                val id = max(box1Id, box2Id)
                circuits[box1] = id
                circuits[box2] = id
            }

            // each box is currently in a different circuit, connect the boxes to circuit1 and replace all entries of circuit2 to be also circuit1
            box1Id != box2Id -> {
                circuits[box1] = box1Id
                circuits[box2] = box1Id
                circuits.entries.filter { it.value == box2Id }.forEach { entry ->
                    circuits[entry.key] = box1Id
                }
            }

            // else is both boxes are in the same connection already, do nothing
        }
        return false // do not increate next circuit ID
    }

    private fun sortByLargestCircuitsCount(nextCircuitId: Int, circuits: MutableMap<Point3d, Int>): List<Int> {
        val count = mutableListOf<Int>()
        for (index in 0 until nextCircuitId) {
            circuits.count { it.value == index }.takeIf { it > 0 }?.let {
                count.add(circuits.count { it.value == index })
            }
        }
        count.sortBy { -it }
        return count
    }

    private fun distance(box1: Point3d, box2: Point3d): Double {
        val dx = box1.x - box2.x
        val dy = box1.y - box2.y
        val dz = box1.z - box2.z
        return kotlin.math.sqrt(dx * dx + dy * dy + dz * dz)
    }

    private companion object {
        const val NOT_CONNECTED = -1
    }
}