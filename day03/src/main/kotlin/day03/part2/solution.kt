package day03.part2

import Coordinate
import day03.part1.hasTree
import toCoordinateMap
import xRange
import yRange
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 03/12/2026
 */
// O(k^2) Solution
fun day03Part2(input: BufferedReader): Any {
  // input n by n grid -> k=n^2 cells in grid
  val maze = input.toCoordinateMap()

  // O(k)
  val nodes = maze.filter { it.value == '#' }.keys.toSet()

  // O(k^2)
  return nodes.sumOf {  coordinate ->
    // only nodes that are to the right and above
    // x > current and y <= current
    nodes.asSequence()
      .filter { it.x > coordinate.x && it.y <= coordinate.y }
      .count { other ->
      val distance = coordinate - other
      // x negative, y positive
      Coordinate(coordinate.x +distance.y, coordinate.y - distance.x) in nodes &&
          Coordinate(other.x + distance.y, other.y - distance.x) in nodes
    }
  }
}

// O(k^4) solution
fun day03Part2n4(input: BufferedReader): Any {
  val maze = input.toCoordinateMap().withDefault { '.' }
  val [xMin, xMax] = maze.xRange()
  val [yMin, yMax] = maze.yRange()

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
