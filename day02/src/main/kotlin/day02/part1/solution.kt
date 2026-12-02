package day02.part1

import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 02/12/2026
 */
const val ORDER = "roygbvroygbv"

fun day02Part1(input: BufferedReader): Any {
  return input.readLine()
    .fold(0 to 0) { (position, distance), char ->
      val step = ORDER.drop(position + 1).indexOf(char) + 1
      (position + step) % 6 to distance + step
    }.second
}
