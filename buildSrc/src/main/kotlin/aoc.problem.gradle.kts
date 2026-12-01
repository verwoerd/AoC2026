plugins {
  id("aoc.kotlin")
  application
}

val year: String = project.property("year") as String
val day : String = project.name.takeLast(2).dropWhile { it == '0' }
val session: String = extra["aoc.session"]?.toString() ?: ""
val coroutineVersion: String = project.property("version") as String
val implementation= project.configurations.implementation
dependencies {
  implementation(project(":shared"))
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutineVersion")
}

tasks {
  withType<Test>() {
    useJUnitPlatform()
  }
  withType<JavaExec>() {
    environment("AOC_YEAR" to year,"AOC_DAY" to day, "AOC_SESSION" to session )
  }
}
