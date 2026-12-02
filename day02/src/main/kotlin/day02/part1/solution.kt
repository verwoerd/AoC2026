package day02.part1

import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 02/12/2026
 */
const val order = "roygbvroygbv"

fun day02Part1(input: BufferedReader): Any {
  return input.readLine()
    .fold(0 to 0) { (position, distance), char ->
      val index  =  order.drop(position+1).indexOf(char) +1
      (position + index) % 6 to index + distance
    }.second
}
