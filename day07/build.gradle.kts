plugins {
  id("aoc.problem")
}
project.application.mainClass.set("MainKt")

application {
  applicationDefaultJvmArgs = listOf("-Xss512m")
}
