package tools

import kotlin.math.sqrt

fun readTest(day: String): List<String> {
    val inputStream = {}.javaClass.getResourceAsStream("/test$day.txt")
    return inputStream!!.bufferedReader().readLines()
}

fun readDay(day: String): List<String> {
    val inputStream = {}.javaClass.getResourceAsStream("/day$day.txt")
    return inputStream!!.bufferedReader().readLines()
}

fun measure(block: () -> Unit) {
    val begin = System.nanoTime()
    block()
    println("took ${(System.nanoTime() - begin) / 1000000000.0} seconds")
}

data class Point2d(val x: Long, val y: Long) {
    constructor(x: Int, y: Int) : this(x.toLong(), y.toLong())
    constructor(x: String, y: String) : this(x.toLong(), y.toLong())

    inline fun forEachNeighbour(block: (x: Int, y: Int) -> Unit) {
        forEachNeighbour(x.toInt(), y.toInt()) { nX, nY ->
            block(nX, nY)
        }
    }
}

data class Point3d(val x: Double, val y: Double, val z: Double)

fun distance(box1: Point3d, box2: Point3d): Double {
    val dx = box1.x - box2.x
    val dy = box1.y - box2.y
    val dz = box1.z - box2.z
    return sqrt(dx * dx + dy * dy + dz * dz)
}

fun <T> Iterable<T>.getAllSubsets(): Set<List<T>> {
    val result = mutableSetOf<List<T>>()
    val items = toList()
    val n = items.size
    for (mask in 1 until (1 shl n)) {
        val subset = ArrayList<T>()
        for (i in 0 until n) {
            if (mask and (1 shl i) != 0) subset.add(items[i])
        }
        result.add(subset)
    }
    return result
}
