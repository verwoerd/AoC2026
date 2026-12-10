package day10.part2

import Coordinate
import FourDirectionFlipped
import day10.part1.getLabyrinths
import printMap
import priorityQueueOf
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 10/12/2026
 */
fun day10Part2(input: BufferedReader): Any {
  val labyriths = input.getLabyrinths()
  return labyriths.map { l ->
    val r = l.findPath()
    r
  }.fold(1L) { acc, i -> acc * i }
}

fun Map<Coordinate, Char>.findPath(): Int {
  val starts = filterValues { it == '@' }.keys
  val ends = filterValues { it == 'S' }.keys
  return findPathFor(starts, ends)
}

fun Map<Coordinate, Char>.findPathFor(
  robots: Set<Coordinate>,
  destinations: Set<Coordinate>
): Int {
  val directions = FourDirectionFlipped.entries
  val robotList = robots.toList()
  // Every robot is locked inside its own submaze with exactly one reachable shelter
  // (verified for the puzzle input). Flood fill the submaze per robot; since submazes
  // are disjoint, robots can never collide and every robot has exactly one target
  val submazes = robotList.map { start ->
    val cells = mutableSetOf(start)
    val flood = ArrayDeque<Coordinate>()
    flood.add(start)
    while (flood.isNotEmpty()) {
      val current = flood.removeFirst()
      directions.forEach { d ->
        val next = d + current
        if (getValue(next) != '#' && cells.add(next)) flood.add(next)
      }
    }
    cells
  }
  require(submazes.all { maze -> maze.count { it in destinations } == 1 }) {
    "assumption wrong: a submaze without exactly one shelter"
  }

  val localOf = submazes.map { maze -> maze.withIndex().associate { [i, c] -> c to i } }
  val moves = submazes.mapIndexed { i, maze ->
    maze.map { cell ->
      directions.map { d ->
        val next = d + cell
        if (getValue(next) != '#') localOf[i].getValue(next) else localOf[i].getValue(cell)
      }.toIntArray()
    }.toTypedArray()
  }
  val shelterId = submazes.mapIndexed { i, maze ->
    localOf[i].getValue(maze.first { it in destinations })
  }
  val distanceToShelter = submazes.mapIndexed { i, maze ->
    val reverse = Array(maze.size) { mutableListOf<Int>() }
    maze.indices.forEach { cell ->
      directions.indices.forEach { direction ->
        val target = moves[i][cell][direction]
        if (target != cell) reverse[target].add(cell)
      }
    }
    val dist = IntArray(maze.size) { Int.MAX_VALUE }
    dist[shelterId[i]] = 0
    val flood = ArrayDeque<Int>()
    flood.add(shelterId[i])
    while (flood.isNotEmpty()) {
      val current = flood.removeFirst()
      reverse[current].forEach { prev ->
        if (dist[prev] == Int.MAX_VALUE) {
          dist[prev] = dist[current] + 1
          flood.add(prev)
        }
      }
    }
    dist
  }

  fun heuristic(state: List<Int>) = state.indices.maxOf { distanceToShelter[it][state[it]] }

  val start = robotList.mapIndexed { i, r -> localOf[i].getValue(r) }
  if (start == shelterId) return 0

  // A* over joint states
  val best = HashMap<List<Int>, Int>().withDefault { Int.MAX_VALUE }
  best[start] = 0
  val queue = priorityQueueOf<Triple<Int, Int, List<Int>>>({ o1, o2 -> o1.first.compareTo(o2.first) })
  queue.add(Triple(heuristic(start), 0, start))
  while (queue.isNotEmpty()) {
    val [_, distance, current] = queue.poll()
    if (distance > best.getValue(current)) continue
    if (current == shelterId) {
      return distance
    }
    directions.indices.asSequence()
      .map { d -> distance + 1 to current.indices.map { i -> moves[i][current[i]][d] } }
      .filter { [cost, next] -> cost < best.getValue(next) }
      .map { [cost, next] ->
        best[next] = cost
        Triple(cost + heuristic(next), cost, next)
      }.toCollection(queue)
  }
  printMap { "$it" }
  error("no path found for maze $robots to $destinations")
}

