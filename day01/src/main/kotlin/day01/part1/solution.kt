package day01.part1

import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 01/12/2026
 */
fun day01Part1(input: BufferedReader): Any {
  val map = input.lines().map { it.toInt() }.toList().groupBy { it }.mapValues { it.value.size }
  return map.keys.sortedBy { map[it] }.takeLast(3).fold(1L) { acc, i -> acc * i }
}
