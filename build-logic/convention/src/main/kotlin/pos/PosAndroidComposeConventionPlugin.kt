package pos

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Convention plugin that turns on the Compose compiler for a module.
 *
 * Kept separate from the Android application/library conventions because the
 * Compose compiler plugin requires Compose runtime on the class path — modules
 * without Compose dependencies (e.g. :core:logging) must NOT apply it, or
 * compilation fails with IncompatibleComposeRuntimeVersionException.
 *
 * Apply **after** an Android convention plugin so the Android DSL exists.
 *
 * Applies:
 * - `org.jetbrains.kotlin.plugin.compose` (Compose compiler, Kotlin 2.x).
 * - `buildFeatures.compose = true` (AGP Compose build features).
 */
class PosAndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
            extensions.findByType(com.android.build.api.dsl.CommonExtension::class.java)
                ?.buildFeatures
                ?.compose = true
        }
    }
}