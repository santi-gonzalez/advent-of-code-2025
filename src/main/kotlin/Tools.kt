fun readTest(day: String): List<String> {
    val inputStream = {}.javaClass.getResourceAsStream("/test$day.txt")
    return inputStream!!.bufferedReader().readLines()
}

fun readDay(day: String): List<String> {
    val inputStream = {}.javaClass.getResourceAsStream("/day$day.txt")
    return inputStream!!.bufferedReader().readLines()
}
