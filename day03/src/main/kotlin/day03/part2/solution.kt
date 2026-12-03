package day03.part2

import Coordinate
import toCoordinateMap
import xRange
import yRange
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 03/12/2026
 */
fun day03Part2(input: BufferedReader): Any {
  val maze = input.toCoordinateMap().withDefault { '.' }
  val (xMin, xMax) = maze.xRange()
  val (yMin, yMax) = maze.yRange()
  var count = 0
  for (x in xMin..xMax) {
    for (y in yMin..yMax) {
      if (maze.getValue(Coordinate(x, y)) == '.') continue
      for (w in y downTo yMin) {
        for (z in x + 1..xMax) {
          if (maze.getValue(Coordinate(z, w)) == '.') continue

          val xDistance = z - x
          val yDistance = y - w
          if (maze.getValue(Coordinate(x + yDistance, y + xDistance)) == '#' && maze.getValue(
              Coordinate(
                z + yDistance,
                w + xDistance
              )
            ) == '#'
          ) {
            count++
          }
        }
      }


    }
  }
  return count
}
