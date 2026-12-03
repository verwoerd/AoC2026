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

  return (xMin..xMax).sumOf { x->
    (yMin..yMax).sumOf { y->
      if(!maze.hasTree(x,y)) return@sumOf 0
      (x+1..xMax).count {z->
        val distance = z-x
        maze.hasTree(z,y) && maze.hasTree(x, y+distance)&& maze.hasTree(z, y+distance)
      }
    }
  }
}

fun Map<Coordinate, Char>.hasTree(x:Int, y:Int) = getValue(Coordinate(x, y)) == '#'
