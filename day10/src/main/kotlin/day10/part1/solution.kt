package day10.part1

import Coordinate
import FourDirectionFlipped
import getRange
import printMap
import priorityQueueOf
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 10/12/2026
 */
fun day10Part1(input: BufferedReader): Any {
  val labyriths = input.getLabyrinths()

  return labyriths.map { l ->
    l.findPath().sumOf { it.size }
  }.fold(1L) { acc, i -> acc * i }
}


fun BufferedReader.getLabyrinths(): List<Map<Coordinate, Char>> {
  val lines = readAllLines()
  val splits = buildList {
    addAll(listOf(0))
    addAll(
      lines.asSequence().withIndex()
        .filter { it.value.isBlank() }
        .map { it.index }.toList()
    )
    add(lines.size - 1)
  }
  return splits.windowed(2).map { [to, from] ->
    lines.subList(to, from)
      .flatMapIndexed { y, line ->
        line.mapIndexed { x, char -> Coordinate(x, y) to char }
      }.toMap().withDefault { '#' }
  }
}

fun Map<Coordinate, Char>.findPath(): List<List<FourDirectionFlipped>> {
  val starts = filterValues { it == '@' }.keys
  val ends = filterValues { it == 'S' }.keys
  return starts.map {
    findPathFor(it, ends)
  }
}

fun Map<Coordinate, Char>.findPathFor(
  coordinate: Coordinate,
  destinations: Set<Coordinate>
): List<FourDirectionFlipped> {
  val seen = mutableSetOf<Coordinate>()
  val range = getRange()
  val queue = priorityQueueOf<Pair<Coordinate, List<FourDirectionFlipped>>>({ o1, o2 ->
    o1.second.size.compareTo(o2.second.size)
  })
  queue.add(coordinate to emptyList())
  while (queue.isNotEmpty()) {
    val [current, path] = queue.poll()
    if (!seen.add(current)) continue
    if (current in destinations) return path
    FourDirectionFlipped.entries.asSequence()
      .map { it + current to path + it }
      .filter { [c] -> c in range }
      .filter { [c] -> getValue(c) != '#' }
      .filter { [c] -> c !in seen }
      .toCollection(queue)
  }
  printMap { "$it" }
  error("no path found for maze $coordinate to $destinations")
}


