package day06.part1

import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 06/12/2026
 */
fun day06Part1(input: BufferedReader): Any {
  val map = input.readGraph()
  val corners = map.corners()
  return map.findFarthestNode(corners)
}

fun BufferedReader.readGraph(): Map<Int, Set<Int>> {
  val map = lineSequence().associate { line ->
    val [key, value] = line.split("-")
    key.toInt() to value.split(",").map { it.toInt() }.toMutableSet()
  }.toMutableMap()
  map.keys.toList().forEach { key ->
    val connected = map[key]!!
    connected.forEach { value -> map.getOrPut(value) { mutableSetOf() }.add(key) }
  }
  return map
}

fun Map<Int, Set<Int>>.corners(): List<Int> =
  filterValues { it.size == 2 }.keys.toList().also {
    require(it.size == 4) { "can't find the corners, is this really a  square grid?" }
  }

fun Map<Int, Set<Int>>.findFarthestNode(starts: Iterable<Int>): Int {
  val distances = IntArray(keys.max() + 1) { -1 }
  val queue = ArrayDeque<Int>()

  starts.forEach {
    distances[it] = 0
    queue += it
  }

  var best = starts.first()

  while (queue.isNotEmpty()) {
    val current = queue.removeFirst()
    best = current

    val nextDistance = distances[current] + 1
    getValue(current).asSequence()
      .filter { distances[it] == -1 }
      .forEach {
        distances[it] = nextDistance
        queue += it
      }
  }
  return best
}
