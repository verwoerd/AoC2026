package day06.part2

import Coordinate
import manhattanDistance
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 06/12/2026
 */
fun day06Part2(input: BufferedReader): Any {
  val map = input.lineSequence().associate { line ->
    val [key, value] = line.split("-")
    key.toInt() to value.split(",").map { it.toInt() }.toMutableSet()
  }.toMutableMap()
  map.keys.toList().forEach { key ->
    val connected = map[key]!!
    connected.forEach { value -> map.getOrPut(value) { mutableSetOf() }.add(key) }
  }
  val corners =  map.filter { it.value.size == 2 }.keys.toList()
  require(corners.size == 4) {"can't find the corners, is this really a  square grid?"}
  // first make a coordinate system based on the corners
  val distanceMap0 = map.bfsDistances(corners.first())
  val [corner1, corner2, _] = corners.drop(1).sortedBy { distanceMap0[it]!! }
  val distanceMap1 = map.bfsDistances(corner1)
  val distanceMap2 = map.bfsDistances(corner2)
  val width = distanceMap0[corner1]!!+1
  val height = distanceMap0[corner2]!!+1
  // calculate the coordinates on our own system
  fun x(n:Int):Int = (distanceMap0[n]!! - distanceMap1[n]!! + width - 1)/2
  fun y(n:Int):Int = (distanceMap0[n]!! - distanceMap2[n]!! + height - 1)/2

  // Anchors, don't make a typo here....
  val anchors = listOf(1 to Coordinate(47,30),
    2 to Coordinate(29,59),
    3 to Coordinate(56,35))

  val cornerCoordinate = anchors.first().first.let { it -> Coordinate(x(it),y(it) ) }
  val cornerBase = anchors.first().second

  // make all possible transformations to map the coordinate system and calculte the coordinate
  val transform = sequence {
    listOf(true,false).forEach { xAxisRight ->
      listOf(1,-1).forEach { xFactor ->
        listOf(1,-1).forEach { yFactor ->
          val bx = if (xAxisRight) xFactor*cornerCoordinate.x else yFactor*cornerCoordinate.y
          val by = if(xAxisRight) yFactor*cornerCoordinate.y else xFactor*cornerCoordinate.x
          yield { n: Int ->
            val [c, r] = x(n) to y(n)
            val [gx, gy] = if (xAxisRight) xFactor * c to yFactor * r else yFactor * r to xFactor * c
            Coordinate(cornerBase.x + gx - bx, cornerBase.y + gy - by)
          }
        }
      }
    }
  }.firstOrNull { f -> anchors.all { [n,expected] -> f(n) == expected }}!!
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
      distance[it] = distance.getValue(current)+1
      queue.add(it)
    }
  }
  return distance
}

//30,40 wrong
