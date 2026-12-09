package day09.part2

import Coordinate
import DisjointUnionSet
import FourDirectionFlipped
import FourDirectionFlipped.DOWN
import FourDirectionFlipped.LEFT
import FourDirectionFlipped.RIGHT
import FourDirectionFlipped.UP
import day09.part1.CLOSED
import day09.part1.FREE
import day09.part1.calculateCost
import day09.part1.deductMap
import getRange
import toCoordinateMap
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 09/12/2026
 */

private val CONNECTORS: Map<Char, Set<FourDirectionFlipped>> = mapOf(
  '|' to setOf(UP, DOWN),
  '-' to setOf(LEFT, RIGHT),
  'F' to setOf(DOWN, RIGHT),
  '7' to setOf(DOWN, LEFT),
  'L' to setOf(UP, RIGHT),
  'J' to setOf(UP, LEFT),
)

fun day09Part2(input: BufferedReader): Any {
  val map = fillInBlanks(input.toCoordinateMap().toMutableMap().withDefault { CLOSED }) ?: error("no solution found")
  return map.calculateCost()
}

fun fillInBlanks(map: MutableMap<Coordinate, Char>) : Map<Coordinate, Char>? {
  val current = HashMap(map).withDefault { CLOSED }
  return try {
    deductMap(current)
    val free = current.filterValues { it == FREE }.keys.toSet()
    when {
      free.isNotEmpty() && current.hasPrematureLoop() -> null
      free.isNotEmpty() -> guessAndRecurse(current, free)
      current.isSingleLoop() -> current
      else -> null
    }
  } catch (_: IllegalArgumentException) {
    // invalid combination found
    null
  }
}




private fun guessAndRecurse(
  map: MutableMap<Coordinate, Char>,
  free: Set<Coordinate>
): Map<Coordinate, Char>? {
  val cell = free.maxBy { c -> FourDirectionFlipped.entries.count { map.getValue(it + c) != FREE } }
  return candidates(cell, map).firstNotNullOfOrNull { candidate ->
    fillInBlanks(HashMap(map).withDefault { CLOSED }.also { it[cell] = candidate })
  }
}

private fun candidates(c: Coordinate, map: Map<Coordinate, Char>): List<Char> =
  CONNECTORS.keys.filter { ch ->
    val connectors = CONNECTORS.getValue(ch)
    FourDirectionFlipped.entries.all { dir ->
      when (val neighbor = map.getValue(dir + c)) {
        FREE -> true
        CLOSED -> dir !in connectors
        else -> (dir in connectors) == (dir.turnAround() in CONNECTORS.getValue(neighbor))
      }
    }
  }

val SEARCH_DIRECTIONS = listOf(RIGHT, DOWN)

private fun Map<Coordinate, Char>.hasPrematureLoop(): Boolean {
  val range = getRange()
  val dsu = DisjointUnionSet(size)
  forEach { [c, value] ->
    val options = CONNECTORS[value] ?: return@forEach
    SEARCH_DIRECTIONS.forEach { dir ->
      if (dir !in options) return@forEach
      val next = dir + c
      val connectors = CONNECTORS[getValue(next)] ?:return@forEach
      if (dir.turnAround() !in connectors) return true
      val [i, j] = listOf(range.getIndex(c), range.getIndex(next))
      if (dsu.connected(i, j)) return true
      dsu.union(i, j)
    }
  }
  return false
}

private fun Map<Coordinate, Char>.isSingleLoop(): Boolean {
  val cells = filterValues { it != CLOSED }
  val range = getRange()
  val dsu = DisjointUnionSet(size)
  forEach { [c, value] ->
    val options = CONNECTORS[value] ?: return@forEach
    SEARCH_DIRECTIONS.forEach { dir ->
      if (dir !in options) return@forEach
      val next = dir + c
      val connectors = CONNECTORS[getValue(next)] ?: return false
      if (dir.turnAround() !in connectors) return false
      dsu.union(range.getIndex(c), range.getIndex(next))
    }
  }
  val roots = cells.keys.map { dsu.find(range.getIndex(it)) }.toSet()
  return roots.size == 1
}
