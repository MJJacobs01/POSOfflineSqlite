// Top-level build file.
//
// Plugins are registered here with `apply false` so their versions come from
// gradle/libs.versions.toml and modules can apply them via aliases. Step 1
// needs only the Android application plugin; Kotlin/Compose/Hilt/KSP plugin
// registrations are added in the migration phases that introduce them.
plugins {
    alias(libs.plugins.android.application) apply false
}