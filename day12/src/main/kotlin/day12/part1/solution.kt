package day12.part1

import Coordinate
import FourDirectionFlipped
import FourDirectionFlipped.DOWN
import FourDirectionFlipped.LEFT
import FourDirectionFlipped.RIGHT
import FourDirectionFlipped.UP
import getRange
import toCoordinateMap
import java.io.BufferedReader
import java.util.ArrayDeque
import java.util.PriorityQueue

/**
 * @author verwoerd
 * @since 12/12/2026
 */
fun day12Part1(input: BufferedReader): Any {
  val rooms = input.readPieces()
  val roomByName = rooms.associateBy { it.name }

  val range = rooms.first().mundane.getRange()
  val width = range.width
  require(width == range.height) { "We are not properly square! $range" }
  val center = width / 2

  fun sideCell(side: FourDirectionFlipped, index: Int) = when (side) {
    UP -> Coordinate(index, 0)
    DOWN -> Coordinate(index, width - 1)
    LEFT -> Coordinate(0, index)
    RIGHT -> Coordinate(width - 1, index)
  }

  rooms.forEach { [name, mundane] ->
    FourDirectionFlipped.entries.forEach { side ->
      require(mundane.getValue(sideCell(side, center)) == '.') {
        "Room $name has a blocked door on side $side"
      }
    }
  }

  fun Map<Coordinate, Char>.mundanePaths(): DoorDistance {
    fun findPaths(from: FourDirectionFlipped): Map<FourDirectionFlipped, Long> {
      val start = sideCell(from, center)
      val queue = ArrayDeque<Pair<Coordinate, Long>>()
      val seen = mutableSetOf(start)
      queue.add(start to 0L)
      val endpoints = mutableMapOf<FourDirectionFlipped, Long>()
      while (queue.isNotEmpty()) {
        val [current, steps] = queue.removeFirst()
        if (current != start) {
          FourDirectionFlipped.entries.asSequence()
            .filter { sideCell(it, center) == current }
            .forEach { endpoints.putIfAbsent(it, steps) }
        }
        FourDirectionFlipped.entries.asSequence().map { it + current to steps + 1 }
          .filter { getOrDefault(it.first, '#') == '.' }
          .filter { seen.add(it.first) }
          .toCollection(queue)
      }
      return endpoints
    }
    return FourDirectionFlipped.entries.associateWith { findPaths(it) }
  }


  fun buildDoors(room: Room, previous: Map<String, DoorDistance>): DoorDistance {
    fun childName(position: Coordinate) = room.recursive.getValue(position).toString()

    fun findPaths(from: FourDirectionFlipped): Map<FourDirectionFlipped, Long> {
      val start = sideCell(from, center) to from
      val dist = mutableMapOf(start to 0L)
      val queue = PriorityQueue<Pair<Pair<Coordinate, FourDirectionFlipped>, Long>>(compareBy { it.second })
      queue.add(start to 0L)
      val endpoints = mutableMapOf<FourDirectionFlipped, Long>()
      while (queue.isNotEmpty()) {
        val [node, steps] = queue.poll()
        if (steps > dist.getValue(node)) continue
        val [position, side] = node
        if (node != start && position == sideCell(side, center)) {
          endpoints.putIfAbsent(side, steps)
        }

        previous.getValue(childName(position)).getValue(side).forEach { [exit, cost] ->
          val next = position to exit
          val total = steps + cost
          if (total < dist.getOrDefault(next, Long.MAX_VALUE)) {
            dist[next] = total
            queue.add(next to total)
          }
        }
        val neighbour = side + position
        if (neighbour in room.recursive) {
          val next = neighbour to side.turnAround()
          if (steps + 1 < dist.getOrDefault(next, Long.MAX_VALUE)) {
            dist[next] = steps + 1
            queue.add(next to steps + 1)
          }
        }
      }
      return endpoints
    }
    return FourDirectionFlipped.entries.associateWith { findPaths(it) }
  }

  var levels = rooms.associate { [name, mundane] -> name to mundane.mundanePaths() }
  repeat(9) {
    levels = roomByName.mapValues { [_, room] -> buildDoors(room, levels) }
  }
  return levels.getValue("T").getValue(LEFT).getValue(RIGHT)
}

fun BufferedReader.readPieces(): MutableList<Room> {
  val result = mutableListOf<Room>()
  val input = readLines()
  var pointer = 0
  while (pointer < input.size) {
    val name = input[pointer].split("\"")[1]
    pointer++
    pointer++
    val recursive = mutableListOf<String>()
    while (input[pointer].isNotEmpty()) {
      recursive.add(input[pointer])
      pointer++
    }
    pointer++
    val mundane = mutableListOf<String>()
    while (pointer < input.size && input[pointer].isNotEmpty()) {
      mundane.add(input[pointer])
      pointer++
    }
    pointer++
    pointer++
    result.add(
      Room(
        name, mundane.asSequence().toCoordinateMap(), recursive.asSequence().toCoordinateMap()
      )
    )
  }
  return result
}

typealias DoorDistance = Map<FourDirectionFlipped, Map<FourDirectionFlipped, Long>>

data class Room(
  val name: String, val mundane: Map<Coordinate, Char>, val recursive: Map<Coordinate, Char>
)
