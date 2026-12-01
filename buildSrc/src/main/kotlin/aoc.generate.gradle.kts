val author = project.property("author") as String

tasks {
  register("generateNextDay") {
    group = "aoc"
    actions = listOf(Action { DayGenerator.createNextDay(project.projectDir, author) })
  }
}
