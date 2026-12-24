package pos

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies

/**
 * Convention plugin that turns on Hilt dependency injection for a module.
 *
 * Applies KSP (never kapt) plus the Hilt Gradle plugin, and adds the
 * `hilt-android` runtime and `hilt-android-compiler` codegen dependencies
 * at the versions pinned in gradle/libs.versions.toml.
 *
 * Apply **after** an Android convention plugin so the `ksp`/`implementation`
 * configurations exist. (Not used by any phase-01 module — Hilt lands with
 * the DI phase — but registered now so later phases just apply the alias.)
 */
class PosAndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")

            pluginManager.apply("com.google.devtools.ksp")
            pluginManager.apply("com.google.dagger.hilt.android")

            dependencies {
                add("implementation", libs.findLibrary("hilt-android").get())
                add("ksp", libs.findLibrary("hilt-android-compiler").get())
            }
        }
    }
}