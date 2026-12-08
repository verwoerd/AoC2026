package day08.part2

import java.io.BufferedReader
import kotlin.math.sqrt

/**
 * @author verwoerd
 * @since 08/12/2026
 */
fun day08Part2(input: BufferedReader): Any {
  val [_, seed] = input.readLine().split(": ")
  val start = input.readLine().split(": ").let { it[1].toInt() } + 100000000000000
  val lenght = input.readLine().split(": ").let { it[1].toInt() }

  fun charAt(position: Long): Char {
    var pointer = position
    while (pointer >= seed.length) {
      var step = ((sqrt(1.0 + 8.0 * (pointer - seed.length)) - 1.0) / 2.0).toLong() + 1
      while (seed.length + step * (step - 1) / 2 > pointer) step--
      while (seed.length + step * (step + 1) / 2 <= pointer) step++
      val offset = pointer - (seed.length + step * (step - 1) / 2)
      pointer = 2 * step - 2 - offset
    }
    return seed[pointer.toInt()]
  }

  val sb = StringBuilder(lenght)
  (0 until lenght).forEach { sb.append(charAt(start - 1 + it)) }
  return sb.toString()
}
