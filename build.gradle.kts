plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.googleGmsServices) apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}