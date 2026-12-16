// Top-level build file.
// AGP 9 has built-in Kotlin support, so the org.jetbrains.kotlin.android plugin is
// intentionally NOT applied anywhere in this project.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.5.0" apply false
}
