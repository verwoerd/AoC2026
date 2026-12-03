package day03.part2

import day03.part1.hasTree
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

  return (xMin..xMax).sumOf { x ->
    (yMin..yMax).sumOf { y ->
      if (!maze.hasTree(x, y)) return@sumOf 0
      (y downTo yMin).sumOf { w ->
        (x + 1..xMax).count { z ->
          val dx = z - x
          val dy = y - w
          maze.hasTree(z, w) && maze.hasTree(x + dy, y + dx) && maze.hasTree(z + dy, w + dx)
        }
      }
    }
  }
}
