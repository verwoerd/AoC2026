package day11.part2

import day11.part1.Instruction
import day11.part1.Operation
import day11.part1.parseProgram
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 11/12/2026
 */
fun day11Part2(input: BufferedReader): Any {
  val program = input.parseProgram()
  val result = program.foldRight(listOf(2026L..2026L)) { instruction, acc ->
    instruction.executeReverse(acc)
  }
  return result.sumOf { it.last - it.first + 1 }
}

operator fun LongRange.plus(acc: Long) = first + acc..last + acc
operator fun LongRange.minus(acc: Long) = acc - last..acc - first
fun LongRange.above(min: Long) = if (last < min) null else maxOf(first, min)..last
fun LongRange.below(max: Long) = if (first > max) null else first..minOf(last, max)
fun List<LongRange>.merge(): List<LongRange> {
  val result = mutableListOf<LongRange>()
  var current: LongRange? = null
  asSequence().sortedBy { it.first }.forEach { range ->
    val c = current
    if (c != null && range.first <= c.last + 1) {
      current = c.first..maxOf(c.last, range.last)
    } else {
      c?.let(result::add)
      current = range
    }
  }
  current?.let(result::add)
  return result
}

fun Instruction.executeReverse(acc: List<LongRange>): List<LongRange> = when (operation) {
  Operation.ADD -> acc.map { it + -value }
  Operation.MINUS -> acc.map { it - value }
  Operation.ADD_IF_LESS -> acc.mapNotNull { ((it + -value).below(condition!! - 1)) } + acc.mapNotNull {
    it.above(
      condition!!
    )
  }

  Operation.ADD_IF_MORE -> acc.mapNotNull { (it + -value).above(condition!! + 1) } + acc.mapNotNull { it.below(condition!!) }
  Operation.MINUS_IF_LESS -> acc.mapNotNull { (it - value).below(condition!! - 1) } + acc.mapNotNull {
    it.above(
      condition!!
    )
  }

  Operation.MINUS_IF_MORE -> acc.mapNotNull { (it - value).above(condition!! + 1) } + acc.mapNotNull {
    it.below(
      condition!!
    )
  }
}.merge()
