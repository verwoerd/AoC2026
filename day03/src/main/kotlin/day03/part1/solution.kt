package day03.part1

import Coordinate
import toCoordinateMap
import xRange
import yRange
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 03/12/2026
 */
fun day03Part1(input: BufferedReader): Any {
  val maze = input.toCoordinateMap().withDefault { '.' }
  val (xMin, xMax) = maze.xRange()
  val (yMin, yMax) = maze.yRange()
  var count = 0
  for (x in xMin..xMax) {
    for (y in yMin..yMax) {
      if (maze.getValue(Coordinate(x, y)) == '.') continue
      for (z in x + 1..xMax) {
        if (maze.getValue(Coordinate(z, y)) == '.') continue
        val distance = z - x
        if (maze.getValue(Coordinate(x, y + distance)) == '#' && maze.getValue(Coordinate(z, y + distance)) == '#') {
          count++
        }
      }
    }
  }
  return count
}
