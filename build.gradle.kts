// Top-level build file.
//
// Plugins are registered here with `apply false` so their versions come from
// gradle/libs.versions.toml and modules can apply them via aliases. The
// `pos.*` convention plugins live in build-logic/ and are wired through
// pluginManagement.includeBuild in settings.gradle.kts (no root registration
// needed for those — they carry no catalog version).
//
// Registering a versioned plugin at the root is required even when only some
// modules use it: Gradle configures all modules, so a module aliasing an
// unregistered plugin sinks the whole build (sdk-37-build skill).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
}