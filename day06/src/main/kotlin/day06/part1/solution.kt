package day06.part1

import priorityQueueOf
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 06/12/2026
 */
fun day06Part1(input: BufferedReader): Any {
  val map = input.lineSequence().associate { line ->
    val [key, value] = line.split("-")
    key.toLong() to value.split(",").map { it.toLong() }.toMutableSet()
  }.toMutableMap()
  map.keys.toList().forEach { key ->
    val connected = map[key]!!
    connected.forEach { value -> map.getOrPut(value) { mutableSetOf() }.add(key) }
  }

  val corners =  map.filter { it.value.size == 2 }
  require(corners.size == 4) {"can't find the corners, is this really a  square grid?"}
  val seen = mutableSetOf<Long>()
  val queue = priorityQueueOf(Comparator<Pair<Long, Int>>(){x,y -> x.second.compareTo(y.second)})
  corners.keys.map{it to 0}.toCollection(queue)
  var best = -1L
  var distance  = -1
  while (queue.isNotEmpty()) {
    val [current,dist] = queue.poll()
    if(!seen.add(current)) continue
    if(dist > distance) {
      best = current
      distance = dist
    }
    map[current]!!.filter { it !in seen }.map { it to dist+1 }.toCollection(queue)
  }
  return best
}
