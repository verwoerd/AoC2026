package day04.part1

import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 04/12/2026
 */
fun day04Part1(input: BufferedReader): Any {
  return input.lineSequence().sumOf { it.getShortestPrefix() }
}

const val WILDCARD = '?'

fun String.getShortestPrefix(): Int =
  (1 .. length).first { prefix ->
    val mask = IntArray(prefix)
    var solution = true
    for (i in indices) {
      val char = get(i)
      if (char == WILDCARD) continue
      val index = i % prefix
      val bit = char.color()
      if (mask[index] != 0 && (mask[index] and bit) == 0) {
        solution = false
        break
      }
      mask[index] = mask[index] or bit
    }
    solution
  }

fun Char.color() = 1 shl when (this) {
  'r' -> 1
  'o' -> 2
  'y' -> 3
  'g' -> 4
  'b' -> 5
  'v' -> 6
  else -> error("Invalid character $this")
}
