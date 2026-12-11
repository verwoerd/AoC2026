package day11.part1

import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 11/12/2026
 */
fun day11Part1(input: BufferedReader): Any {
  val program = input.parseProgram()
  return program.fold(2026L) { acc, instruction -> instruction.execute(acc) }
}


enum class Operation(val regex: Regex) {
  ADD(Regex("acc = acc \\+ (-?\\d+)")),
  MINUS(Regex("acc = (-?\\d+) - acc")),
  ADD_IF_LESS(Regex("acc = acc \\+ (-?\\d+) if acc < (-?\\d+)")),
  ADD_IF_MORE(Regex("acc = acc \\+ (-?\\d+) if acc > (-?\\d+)")),
  MINUS_IF_LESS(Regex("acc = (-?\\d+) - acc if acc < (-?\\d+)")),
  MINUS_IF_MORE(Regex("acc = (-?\\d+) - acc if acc > (-?\\d+)"));

  fun toOperation(line: String): Instruction {
    val values = regex.matchEntire(line) ?: error("regex $this does not match $line")
    return when (this) {
      ADD, MINUS -> Instruction(this, values.groupValues[1].toLong())
      else -> Instruction(this, values.groupValues[1].toLong(), values.groupValues[2].toLong())
    }
  }
}

value class Instruction(val operation: Operation, val value: Long, val condition: Long? = null) {
  fun execute(acc: Long): Long = when (operation) {
    Operation.ADD -> acc + value
    Operation.MINUS -> value - acc
    Operation.ADD_IF_LESS -> if (acc < condition!!) acc + value else acc
    Operation.ADD_IF_MORE -> if (acc > condition!!) acc + value else acc
    Operation.MINUS_IF_LESS -> if (acc < condition!!) value - acc else acc
    Operation.MINUS_IF_MORE -> if (acc > condition!!) value - acc else acc
  }

  fun executeReverse(acc: Long): List<Long> = when (operation) {
    Operation.ADD -> listOf(acc - value)
    Operation.MINUS -> listOf(-1 * (acc - value))
    Operation.ADD_IF_LESS -> listOf(acc - value, acc)
    Operation.ADD_IF_MORE -> listOf(acc - value, acc)
    Operation.MINUS_IF_LESS -> listOf(-1 * (acc - value), acc)
    Operation.MINUS_IF_MORE -> listOf(-1 * (acc - value), acc)
  }
}


fun BufferedReader.parseProgram() = lineSequence().map { line ->
  val operation =
    Operation.entries.firstOrNull { it.regex.matchEntire(line) != null } ?: error("no regex matches $line")
  operation.toOperation(line)
}.toList()


