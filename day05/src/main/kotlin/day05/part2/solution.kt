package day05.part2

import day05.part1.Button
import day05.part1.calculateOptions
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 05/12/2026
 */
fun day05Part2(input: BufferedReader): Any {
  val buttons = input.readLine().split(" ").map { Button.parse(it) }
  val calculated= mutableSetOf<Long>()
  var response = buttons.calculateOptions(0L, 1)
  while (calculated.addAll(response)) {
    response = response.flatMap { buttons.calculateOptions(it, 1) }.toSet()
  }
  return calculated.sum()
}
