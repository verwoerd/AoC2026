package day01.part1

import extractIntList
import toFrequencyMap
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 01/12/2026
 */

fun BufferedReader.extractOrderedListByOccurrence() =
  lineSequence()
    .extractIntList()
    .toFrequencyMap()
    .entries
    .sortedBy { it.value }

fun day01Part1(input: BufferedReader): Any =
  input.extractOrderedListByOccurrence()
    .takeLast(3)
    .fold(1L) { acc, (i) -> acc * i }

