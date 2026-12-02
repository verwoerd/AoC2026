package day02.part2

import day02.part1.ORDER
import toFrequencyMap
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 02/12/2026
 */
fun day02Part2(input: BufferedReader): Any {
  val remaining = input.readLine().asSequence().toFrequencyMap().toMutableMap()
  fun count(color: Char) = remaining[color] ?: 0
  fun has(color: Char) = count(color) > 0
  fun use(color: Char, amount: Int = 1) {
    val newCount = count(color) - amount
    if (newCount > 0) remaining[color] = newCount else remaining.remove(color)
  }

  var operationsLeft = remaining.values.sum()
  var moves = 0
  var current = 0

  while (operationsLeft > 0) {
    val nextColors = ORDER.drop(current + 1).take(6)
    val bestColor = nextColors.last()
    val bestCount = count(bestColor)
    if (bestCount > 0) {
      moves += 6 * bestCount
      operationsLeft -= bestCount
      use(bestColor, bestCount)
    }

    val next = (5 downTo 1).firstOrNull { has(nextColors[it - 1]) } ?: break
    use(nextColors[next - 1])
    current = (current + next) % 6
    moves += next
    operationsLeft--
  }
  return moves
}
