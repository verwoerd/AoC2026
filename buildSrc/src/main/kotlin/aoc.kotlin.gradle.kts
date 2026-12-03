plugins {
  kotlin("jvm")
}

repositories {
  mavenCentral()
}
val kotestVersion: String = project.property("kotestVersion") as String
val implementation= project.configurations.implementation

dependencies {
  implementation(kotlin("stdlib-jdk8"))
  implementation(kotlin("reflect"))
  implementation("io.kotest:kotest-runner-junit5:$kotestVersion")
  implementation("io.kotest:kotest-assertions-core:$kotestVersion")
  implementation("io.kotest:kotest-property:$kotestVersion")
}

kotlin {
  compilerOptions {
    freeCompilerArgs.add("-Xfull-value-classes")
  }
}
