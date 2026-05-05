pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        id("com.android.application") version "8.1.0"
        id("org.jetbrains.kotlin.android") version "1.8.21"
        kotlin("kapt") version "1.8.21"
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS) // ✅ zakaz używania repositories w build.gradle.kts
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "CineMatch"
include(":app")
