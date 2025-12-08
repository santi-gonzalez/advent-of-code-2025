package tools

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

data class Point3d(val x: Double, val y: Double, val z: Double)
