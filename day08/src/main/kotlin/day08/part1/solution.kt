package day08.part1

import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 08/12/2026
 */
fun day08Part1(input: BufferedReader): Any {
  val [_, seed]=  input.readLine().split(": ")
  val start= input.readLine().split(": ").let{it[1].toInt()}
  val lenght = input.readLine().split(": ").let{it[1].toInt()}
  var current = seed.toList()
  var counter = 1
  while (current.size < start+lenght) {
    current = current + current.drop(counter-1).take(counter).reversed()
    counter++
  }

  return current.drop(start-1).take(lenght).joinToString("")
}
