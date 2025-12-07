package tools

fun List<LongRange>.merge(): List<LongRange> {
    if (isEmpty()) return emptyList()
    val sorted = sortedBy { it.first }
    val result = mutableListOf<LongRange>()
    var current = sorted.first()
    for (range in sorted.drop(1)) {
        if (range.first <= current.last + 1) {
            current = current.first..maxOf(current.last, range.last)
        } else {
            result += current
            current = range
        }
    }
    result += current
    return result
}

fun List<LongRange>.contains(value: Long): Boolean {
    forEach { range ->
        if (value >= range.first() && value <= range.last()) return true
    }
    return false
}
