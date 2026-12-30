rootProject.name = "NativeTextInputTouchRepro"

include(":shared")

pluginManagement {
  repositories {
    gradlePluginPortal()
    mavenCentral()
    google()
    // Only needed for "+dev" builds of Compose Multiplatform
    maven("https://packages.jetbrains.team/maven/p/cmp/dev") {
      content { includeGroupByRegex("org\\.jetbrains\\.(compose|skiko|androidx).*") }
    }
  }

  plugins {
    val kotlinVersion = extra["kotlin.version"] as String
    val composeVersion = extra["compose.version"] as String

    kotlin("multiplatform").version(kotlinVersion)
    id("org.jetbrains.kotlin.plugin.compose").version(kotlinVersion)
    id("org.jetbrains.compose").version(composeVersion)
  }
}

dependencyResolutionManagement {
  repositories {
    mavenCentral()
    google()
    // Only needed for "+dev" builds of Compose Multiplatform
    maven("https://packages.jetbrains.team/maven/p/cmp/dev") {
      content { includeGroupByRegex("org\\.jetbrains\\.(compose|skiko|androidx).*") }
    }
  }
}
