tasks {
  register("generateNextDay") {
    group = "aoc"
    val baseDir = project.layout.projectDirectory.asFile
    val author = project.property("author") as String

    doLast { DayGenerator.createNextDay(baseDir, author) }
  }
}
