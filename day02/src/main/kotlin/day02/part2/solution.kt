package day02.part2

import day02.part1.order
import toFrequencyMap
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 02/12/2026
 */
fun day02Part2(input: BufferedReader): Any {
  val orders = input.readLine().asSequence().toFrequencyMap().toMutableMap()
  var operationsLeft = orders.values.sum()
  // red
  var moves = 0
  var current = 0

  while (operationsLeft > 0) {
    val distances =order.drop(current +1).take(6).withIndex().associate {it.index+1 to it.value}
    val nextBest = distances[6]!!
    if (orders.getOrDefault(nextBest, 0) > 0) {
      moves += 6 * orders[nextBest]!!
      operationsLeft -= orders[nextBest]!!
      orders.remove(nextBest)
    }
    val next = (5 downTo 1).firstOrNull { orders.getOrDefault(distances[it]!!, 0) > 0 } ?: break
    orders[distances[next]!!] = orders[distances[next]!!]!! - 1
    current = (current + next) % 6
    moves += next
    operationsLeft--
  }
  return moves

}
