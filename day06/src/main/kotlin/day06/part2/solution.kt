package day06.part2

import Coordinate
import day06.part1.corners
import day06.part1.readGraph
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 06/12/2026
 */
fun day06Part2(input: BufferedReader): Any {
  val map = input.readGraph()
  val corners = map.corners()
  // first make a coordinate system based on the corners
  val distanceFromOrigin = map.bfsDistances(corners.first())
  val [cornerX, cornerY] = corners.drop(1).sortedBy { distanceFromOrigin.getValue(it) }
  val distanceFromX = map.bfsDistances(cornerX)
  val distanceFromY = map.bfsDistances(cornerY)
  val width = distanceFromOrigin.getValue(cornerX) + 1
  val height = distanceFromOrigin.getValue(cornerY) + 1

  // calculate the coordinates on our own system
  fun x(n: Int) = (distanceFromOrigin.getValue(n) - distanceFromX.getValue(n) + width - 1) / 2
  fun y(n: Int) = (distanceFromOrigin.getValue(n) - distanceFromY.getValue(n) + height - 1) / 2

  // Anchors, don't make a typo here....
  val anchors = listOf(
    1 to Coordinate(47, 30),
    2 to Coordinate(29, 59),
    3 to Coordinate(56, 35),
  )

  val anchorNode = anchors.first().first
  val anchorGrid = Coordinate(x(anchorNode), y(anchorNode))
  val anchorActual = anchors.first().second
  val transform = transformations(anchorGrid, anchorActual, ::x, ::y)
    .first { transform -> anchors.all { [node, expected] -> transform(node) == expected } }

  return transform(2026).let { "${it.x},${it.y}" }
}


fun Map<Int, Set<Int>>.bfsDistances(start: Int): Map<Int, Int> {
  val distance = HashMap<Int, Int>()
  distance[start] = 0
  val queue = ArrayDeque<Int>()
  queue += start
  while (queue.isNotEmpty()) {
    val current = queue.removeFirst()
    getValue(current).asSequence().filter { it !in distance }.forEach {
      distance[it] = distance.getValue(current) + 1
      queue.add(it)
    }
  }
  return distance
}

private fun transformations(
  anchorGrid: Coordinate,
  anchorActual: Coordinate,
  gridX: (Int) -> Int,
  gridY: (Int) -> Int,
): Sequence<(Int) -> Coordinate> =
  sequenceOf(false, true).flatMap { axesSwapped ->
    sequenceOf(1, -1).flatMap { xSign ->
      sequenceOf(1, -1).map { ySign ->
        val anchorOffset = anchorGrid.orient(axesSwapped, xSign, ySign)
        return@map { node ->
          val grid = Coordinate(gridX(node), gridY(node)).orient(axesSwapped, xSign, ySign)
          anchorActual + grid - anchorOffset
        }
      }
    }
  }

private fun Coordinate.orient(axesSwapped: Boolean, xSign: Int, ySign: Int): Coordinate =
  if (axesSwapped) {
    Coordinate(ySign * y, xSign * x)
  } else {
    Coordinate(xSign * x, ySign * y)
  }
