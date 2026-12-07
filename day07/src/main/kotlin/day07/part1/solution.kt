package day07.part1

import Coordinate
import origin
import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 07/12/2026
 */
fun day07Part1(input: BufferedReader): Any {
  val lines = input.parse()
  return lines.findLocation("SHOVEL").let { "${it.x},${it.y}" }
}

val found = mutableMapOf<String, Coordinate>()
fun Map<String, Line>.findLocation(target: String): Coordinate {
  return found.getOrPut(target) {
    val current = get(target) ?: error("No location found for $target")
    return when (current.type) {
      Type.AT -> current.at
      Type.BETWEEN -> {
        val [left, right] = current.between
        val leftC = findLocation(left)
        val rightC = findLocation(right)

        leftC + (rightC - leftC) / Coordinate(2, 2)
      }

      Type.FROM -> {
        val [from, distance] = current.from
        val start = findLocation(from)
        start + distance
      }
    }
  }
}


fun BufferedReader.parse(): Map<String, Line> = lineSequence().map(String::parseLine).associateBy { it.label }

val AT_REGEX = Regex("(\\w+) is at (\\d+),(\\d+)")
val BETWEEN_REGEX = Regex("(\\w+) is between (\\w+) and (\\w+)")
val FROM_REGEX = Regex("(\\w+) is ([+-]?\\d+),([+-]?\\d+) from (\\w+)")

enum class Type {
  AT, BETWEEN, FROM
}

value class Line(
  val label: String,
  val type: Type,
  val at: Coordinate = origin,
  val between: Pair<String, String> = "" to "",
  val from: Pair<String, Coordinate> = "" to origin
)

fun String.parseLine(): Line {
  return if (AT_REGEX.containsMatchIn(this)) {
    val [_, label, x, y] = AT_REGEX.matchEntire(this)!!.groupValues
    Line(label, Type.AT, at = Coordinate(x.toInt(), y.toInt()))
  } else if (BETWEEN_REGEX.containsMatchIn(this)) {
    val [_, label, start, end] = BETWEEN_REGEX.matchEntire(this)!!.groupValues
    Line(label, Type.BETWEEN, between = start to end)
  } else if (FROM_REGEX.containsMatchIn(this)) {
    val [_, label, dx, dy, start] = FROM_REGEX.matchEntire(this)!!.groupValues
    Line(label, Type.FROM, from = start to Coordinate(dx.toInt(), dy.toInt()))
  } else error("Can't match $this")

}
