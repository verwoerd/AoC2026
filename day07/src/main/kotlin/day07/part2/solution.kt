package day07.part2

import Coordinate
import day07.part1.Line
import day07.part1.Type
import day07.part1.parseLine
import java.io.BufferedReader
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * @author verwoerd
 * @since 07/12/2026
 */
fun day07Part2(input: BufferedReader): Any {
  // note to self, using associate will remove data and make it unsolvable.
  val lines = input.lineSequence().map(String::parseLine).toList().findLocations()
  return lines["X"]!!.let { "${it.x},${it.y}" }
}

fun List<Line>.findLocations(): Map<String, Coordinate> {
  val locationNames = sortedSetOf<String>()
  forEach { line ->
    locationNames += line.label
    when (line.type) {
      Type.AT -> {}
      Type.BETWEEN -> locationNames += listOf(line.between.first, line.between.second)
      Type.FROM -> locationNames += line.from.first
    }
  }
  val columnIndexByName = locationNames.withIndex().associate { [index, name] -> name to index }
  val columnCount = locationNames.size
  val equationRows = mutableListOf<DoubleArray>()
  fun add(coefficients: Map<Int, Double>, rightHandSideX: Double, rightHandSideY: Double) {
    val row = DoubleArray(columnCount + 2)
    coefficients.forEach { [variableIndex, coefficient] -> row[variableIndex] = coefficient }
    row[columnCount] = rightHandSideX
    row[columnCount + 1] = rightHandSideY
    equationRows += row
  }
  forEach { line ->
    when (line.type) {
      Type.AT -> add(
        mapOf(columnIndexByName[line.label]!! to 1.0), line.at.x.toDouble(), line.at.y.toDouble()
      )

      Type.BETWEEN -> {
        val [firstEndpoint, secondEndpoint] = line.between
        add(
          mapOf(
            columnIndexByName[line.label]!! to 2.0,
            columnIndexByName[firstEndpoint]!! to -1.0,
            columnIndexByName[secondEndpoint]!! to -1.0
          ), 0.0, 0.0
        )
      }

      Type.FROM -> {
        val [target, offset] = line.from
        add(
          mapOf(
            columnIndexByName[line.label]!! to 1.0, columnIndexByName[target]!! to -1.0
          ), offset.x.toDouble(), offset.y.toDouble()
        )
      }
    }
  }

  val matrix = equationRows.toTypedArray()
  val pivotRowForColumn = IntArray(columnCount) { -1 }
  var rowCursor = 0
  for (column in 0 until columnCount) {
    var pivotCandidateRow = rowCursor
    for (candidateRow in rowCursor until matrix.size) {
      if (abs(matrix[candidateRow][column]) > abs(matrix[pivotCandidateRow][column])) {
        pivotCandidateRow = candidateRow
      }
    }
    if (abs(matrix[pivotCandidateRow][column]) < 1e-9) continue
    val swapTemp = matrix[rowCursor]
    matrix[rowCursor] = matrix[pivotCandidateRow]
    matrix[pivotCandidateRow] = swapTemp
    for (otherRow in matrix.indices) {
      if (otherRow != rowCursor && abs(matrix[otherRow][column]) > 1e-12) {
        val eliminationFactor = matrix[otherRow][column] / matrix[rowCursor][column]
        for (cellIndex in column..columnCount + 1) {
          matrix[otherRow][cellIndex] -= eliminationFactor * matrix[rowCursor][cellIndex]
        }
      }
    }
    pivotRowForColumn[column] = rowCursor
    rowCursor++
    if (rowCursor == matrix.size) break
  }

  return buildMap {
    for (name in locationNames) {
      val column = columnIndexByName[name]!!
      if (pivotRowForColumn[column] < 0) continue
      val pivotRow = matrix[pivotRowForColumn[column]]
      if ((0 until columnCount).any { it != column && abs(pivotRow[it]) > 1e-9 }) continue
      put(
        name, Coordinate(
          (pivotRow[columnCount] / pivotRow[column]).roundToInt(),
          (pivotRow[columnCount + 1] / pivotRow[column]).roundToInt()
        )
      )
    }
  }
}
