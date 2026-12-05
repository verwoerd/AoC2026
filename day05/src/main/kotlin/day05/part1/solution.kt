package day05.part1

import java.io.BufferedReader

/**
 * @author verwoerd
 * @since 05/12/2026
 */
fun day05Part1(input: BufferedReader): Any {
  val buttons = input.readLine().split(" ").map { Button.parse(it) }
  return buttons.calculateOptions(0L, 3).sum()
}

val cache = mutableMapOf<Pair<Button, Long>, Long>()
fun List<Button>.calculateOptions(startValue: Long, iterations: Int): Set<Long> {
  if (iterations == 0) return setOf(startValue)
  return flatMap { button ->
    val result = cache.getOrPut(button to startValue) {
      button.execute(startValue)
    }
    calculateOptions(result, iterations - 1)
  }.toSet()
}


value class Button(val operation: ButtonOperation, val left: Int = -1, val right: Int = -1) {
  fun execute(input: Long): Long {
    val result = operation.execute(input, left, right)
    return if (result > 9999) input else result
  }

  companion object {
    fun parse(value: String): Button {
      val content = value.drop(1).dropLast(1)
      val operation = when {
        content.startsWith('*') -> ButtonOperation.MULTIPLY
        content.startsWith('/') -> ButtonOperation.DIVIDE
        content.contains("->") -> ButtonOperation.REPLACE
        content == "oct" -> ButtonOperation.OCTAL
        content == "bksp" -> ButtonOperation.BACKSPACE
        else -> ButtonOperation.APPEND
      }
      return when (operation) {
        ButtonOperation.APPEND -> Button(operation, content.toInt())
        ButtonOperation.MULTIPLY, ButtonOperation.DIVIDE -> Button(operation, content.drop(1).toInt())
        ButtonOperation.REPLACE -> {
          val [l, r] = content.split("->").map { it.toInt() }
          Button(operation, l, r)
        }

        else -> Button(operation)
      }
    }
  }
}

enum class ButtonOperation(val execute: (Long, Int, Int) -> Long) {
  APPEND({ input, value, _ -> "$input$value".toLong() }), MULTIPLY({ input, value, _ -> input * value }), DIVIDE({ input, value, _ -> input / value }), REPLACE(
    { input, left, right -> "$input".replace('0' + left, '0' + right).toLong() }),
  OCTAL({ input, _, _ -> input.toString(8).toLong() }),
  BACKSPACE({ input, _, _ ->
    if(input < 10) 0 else input.toString().dropLast(1).toLong()
  });
}
