package day09.part1

import Coordinate
import FourDirectionFlipped
import FourDirectionFlipped.DOWN
import FourDirectionFlipped.LEFT
import FourDirectionFlipped.RIGHT
import FourDirectionFlipped.UP
import printMap
import toCoordinateMap
import xRange
import yRange
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 09/12/2026
 */
const val CLOSED = '#'
const val FREE = '.'


fun day09Part1(input: BufferedReader): Any {
  val map = deductMap(input.toCoordinateMap().toMutableMap().withDefault { CLOSED })
  return map.calculateCost()
}


fun Map<Coordinate, Char>.calculateCost() = map { [location, value] ->
  (location.y + 1000 * location.x + 1L) * when (value) {
    '|' -> 2
    '-' -> 3
    'F' -> 5
    '7' -> 7
    'L' -> 11
    'J' -> 13
    '#', '.' -> 0

    else -> error("Unhandled value $value at $location")
  }
}.sum()

fun deductMap(map: MutableMap<Coordinate, Char>): Map<Coordinate, Char> {
  var changed = 0
  val [xStart, xEnd] = map.xRange()
  val [yStart, yEnd] = map.yRange()
  do {
    changed = 0
    fun setValue(c: Coordinate, value: Char) {
      map[c] = value
      changed++
    }

    (yStart..yEnd).forEach { y ->
      (xStart..xEnd).forEach { x ->
        val c = Coordinate(x, y)
        val current = map[c]!!
        if (current != FREE) return@forEach
        val leftOpen = map.getValue(LEFT + c) in setOf('-', 'F', 'L')
        val rightOpen = map.getValue(RIGHT + c) in setOf('-', 'J', '7')
        val upOpen = map.getValue(UP + c) in setOf('|', 'F', '7')
        val downOpen = map.getValue(DOWN + c) in setOf('|', 'L', 'J')
        val leftClosed = map.getValue(LEFT + c) in setOf('#', 'J', '7', '|')
        val rightClosed = map.getValue(RIGHT + c) in setOf('#', 'F', 'L', '|')
        val upClosed = map.getValue(UP + c) in setOf('#', 'J', 'L', '-')
        val downClosed = map.getValue(DOWN + c) in setOf('#', 'F', '7', '-')
        val closed = FourDirectionFlipped.entries
          .filter { map.getValue(it + c) == CLOSED }
        if (closed.size >= 3) {
          // must be a obstruction
          error("Setting an obstruction should not be allowed according to part 2")
        } else if (closed.size == 2) {
          val direction =
            if (closed.contains(LEFT) && closed.contains(RIGHT) && !upClosed && !downClosed) '|'
            else if (closed.contains(LEFT) && closed.contains(UP) && !rightClosed && !downClosed) 'F'
            else if (closed.contains(LEFT) && closed.contains(DOWN) && !rightClosed && !upClosed) 'L'
            else if (closed.contains(RIGHT) && closed.contains(UP) && !leftClosed && !downClosed) '7'
            else if (closed.contains(RIGHT) && closed.contains(DOWN) && !leftClosed && !upClosed) 'J'
            else if (closed.contains(UP) && closed.contains(DOWN) && !leftClosed && !rightClosed) '-'
            else error("Blocked on three sides at $c")
          setValue(c, direction)
        } else {

          require(listOf(leftOpen, rightOpen, upOpen, downOpen).count { it } <= 2) {
            "Found illigal position at $c : left: $leftOpen(${map.getValue(LEFT + c)}), right: $rightOpen(${
              map.getValue(RIGHT + c)
            }), up: $upOpen(${map.getValue(UP + c)}), down: $downOpen(${map.getValue(DOWN + c)})"
          }
          if (leftOpen && rightOpen) {
            setValue(c, '-')
          } else if (leftOpen && upOpen) {
            setValue(c, 'J')
          } else if (leftOpen && downOpen) {
            setValue(c, '7')
          } else if (rightOpen && upOpen) {
            setValue(c, 'L')
          } else if (rightOpen && downOpen) {
            setValue(c, 'F')
          } else if (upOpen && downOpen) {
            setValue(c, '|')
          } else if (upOpen && downClosed && leftClosed) {
            setValue(c, 'L')
          } else if (upClosed && downOpen && leftClosed) {
            setValue(c, 'F')
          } else if (leftOpen && rightClosed && upClosed) {
            setValue(c, '7')
          } else if (leftOpen && rightClosed && downClosed) {
            setValue(c, 'J')
          } else if (upOpen && downClosed && rightClosed) {
            setValue(c, 'J')                       // NIEUW: up geforceerd, links enige over
          } else if (downOpen && upClosed && rightClosed) {
            setValue(c, '7')                       // NIEUW: down geforceerd, links enige over
          } else if (leftClosed && upClosed) {
            setValue(c, 'F')
          } else if (leftClosed && downClosed) {
            setValue(c, 'L')
          } else if (rightClosed && upClosed) {
            setValue(c, '7')
          } else if (rightClosed && downClosed) {
            setValue(c, 'J')
          } else if (leftClosed && rightClosed) {
            setValue(c, '|')
          } else if (upClosed && downClosed) {
            setValue(c, '-')
          }
        }
      }
    }

  } while (changed > 0)
  return map
}
