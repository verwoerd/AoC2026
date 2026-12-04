package day04.part2

import day04.part1.getShortestPrefix
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 04/12/2026
 */
fun day04Part2(input: BufferedReader): Any {
  return input.lineSequence()
    .fold(StringBuilder()) { acc, string -> acc.append(string) }
    .toString()
    .getShortestPrefix()
}
