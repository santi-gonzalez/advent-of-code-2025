import tools.Point2d
import tools.forEachNeighbour
import tools.measure
import tools.readDay
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class Day9 {
    init {
        println("Day 9")
        measure { println("result A: ${runA(readDay("9"))}") } // 4740155680 (0.046148542 seconds)
        measure { println("result B: ${runB(readDay("9"))}") } // 1543501936 (50.265738416 seconds) !!!!
        println()
    }

    private fun runA(lines: List<String>): String = getAreasList(getCornersList(lines)).max().toString()

    private fun runB(lines: List<String>): String = getLargestInnerArea(getCornersList(lines).toList()).toString()

    private fun getCornersList(lines: List<String>): Set<Point2d> {
        val points = mutableSetOf<Point2d>()
        lines.forEach { line ->
            line.split(",").let { split ->
                points.add(Point2d(split[0], split[1]))
            }
        }
        return points
    }

    private fun buildPolygon(corners: List<Point2d>): MutableSet<Point2d> {
        val polygon = mutableSetOf<Point2d>()
        var index = 0
        while (index < corners.size) {
            val point1 = corners[index]
            val point2 = if (index + 1 < corners.size) corners[index + 1] else corners[0]
            if (point1.x == point2.x) {
                (min(point1.y, point2.y)..max(point1.y, point2.y)).forEach { y ->
                    polygon.add(Point2d(point1.x, y))
                }
            } else {
                (min(point1.x, point2.x)..max(point1.x, point2.x)).forEach { x ->
                    polygon.add(Point2d(x, point1.y))
                }
            }
            index++
        }
        return polygon
    }

    private fun buildWall(polygon: Set<Point2d>): Set<Point2d> {
        val wallsList = mutableListOf<MutableSet<Point2d>>()
        polygon.first().run {
            forEachNeighbour(x.toInt(), y.toInt()) { x, y ->
                Point2d(x, y).let { current ->
                    if (!polygon.contains(current) && wallsList.none { it.contains(current) }) {
                        wallsList.add(mutableSetOf()).also { wallsList.last().addAll(buildWallFrom(current, polygon)) }
                    }
                }
            }
        }
        val wall = wallsList.maxBy { it.size }
        return wall
    }

    private fun buildWallFrom(tile: Point2d, polygon: Set<Point2d>): Set<Point2d> {
        val wall = mutableSetOf<Point2d>()
        val pending = mutableListOf(tile)
        mutableSetOf<Point2d>()
        while (pending.isNotEmpty()) {
            val current = pending.removeFirst()
            wall.add(current)
            current.forEachNeighbour { x, y ->
                val neighbour = Point2d(x, y)
                if (!polygon.contains(neighbour) && !wall.contains(neighbour)) {
                    val neighbourNeighbours = listOf(
                        Point2d(neighbour.x - 1, neighbour.y - 1),
                        Point2d(neighbour.x, neighbour.y - 1),
                        Point2d(neighbour.x + 1, neighbour.y - 1),
                        Point2d(neighbour.x - 1, neighbour.y),
                        Point2d(neighbour.x + 1, neighbour.y),
                        Point2d(neighbour.x - 1, neighbour.y + 1),
                        Point2d(neighbour.x, neighbour.y + 1),
                        Point2d(neighbour.x + 1, neighbour.y + 1),
                    )
                    if (!neighbourNeighbours.none { polygon.contains(it) }) {
                        pending.add(neighbour)
                    }
                }
            }
        }
        return wall
    }

    private fun getAreasList(points: Set<Point2d>): List<Long> {
        val areas = mutableListOf<Long>()
        points.forEachIndexed { index, point1 ->
            points.drop(index + 1).forEach { point2 ->
                areas.add(getArea(point1, point2))
            }
        }
        return areas
    }

    private fun getAreasMap(points: Set<Point2d>): Map<Pair<Point2d, Point2d>, Long> {
        val areas = mutableMapOf<Pair<Point2d, Point2d>, Long>()
        points.forEachIndexed { index, point1 ->
            points.drop(index + 1).forEach { point2 ->
                areas[point1 to point2] = (getArea(point1, point2))
            }
        }
        return areas
    }

    private fun getArea(point1: Point2d, point2: Point2d): Long {
        val width = abs(point1.x - point2.x) + 1
        val height = abs(point1.y - point2.y) + 1
        return width * height
    }

    private fun getLargestInnerArea(corners: List<Point2d>): Long {
        val polygon = buildPolygon(corners)
        val wall = buildWall(polygon)
        var result = 0L
        for (entry in getAreasMap(corners.toSet()).entries.sortedByDescending { it.value }) {
            if (isRectangleInside(entry.key.first, entry.key.second, wall)) {
                result = entry.value
                break
            }
        }
        return result
    }

    fun isRectangleInside(
        p1: Point2d,
        p2: Point2d,
        wall: Set<Point2d>
    ): Boolean {
        val topLeft = Point2d(minOf(p1.x, p2.x), minOf(p1.y, p2.y))
        val bottomRight = Point2d(maxOf(p1.x, p2.x), maxOf(p1.y, p2.y))
        for (x in topLeft.x..bottomRight.x) {
            if (Point2d(x, topLeft.y) in wall) return false
            if (Point2d(x, bottomRight.y) in wall) return false
        }
        for (y in (topLeft.y + 1) until bottomRight.y) {
            if (Point2d(topLeft.x, y) in wall) return false
            if (Point2d(bottomRight.x, y) in wall) return false
        }
        return true
    }
}