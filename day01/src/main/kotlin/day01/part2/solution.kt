package day01.part2

import day01.part1.extractOrderedListByOccurrence
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 01/12/2026
 */
fun day01Part2(input: BufferedReader): Any =
  input.extractOrderedListByOccurrence()
    .take(3)
    .fold(1L) { acc, (i) -> acc * i }
