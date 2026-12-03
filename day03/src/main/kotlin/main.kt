import day03.part1.day03Part1
import day03.part2.day03Part2
import day03.part2.day03Part2n4

/**
 * @author verwoerd
 * @since 03/12/2026
 */
fun main() {
  withResourceFile(::day03Part1)
  withResourceFile(::day03Part2)
  println("Original slow(ish) solution")
  withResourceFile(::day03Part2n4)
}
