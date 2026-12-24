package pos

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for POSSQLite Android **application** modules (`:app`).
 *
 * Centralises the SDK/toolchain decisions (phase-01 spec; proven on this
 * machine per the archived handoff) so every application module agrees:
 * - AGP 9 built-in Kotlin (no separate `kotlin-android` plugin — see the
 *   sdk-37-build skill).
 * - `compileSdk = release(37) { minorApiLevel = 1 }` via the AGP 9
 *   `release()` helper — the only supported way to target SDK 37 on AGP 9
 *   (plain `compileSdk = 37` fails; max supported API is 36.1).
 * - `minSdk = 26` / `targetSdk = 37`.
 * - Java 11 source/target compatibility.
 * - `testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"`.
 *
 * Also wires the shared unit-test stack (JUnit4, coroutines-test, Turbine)
 * into every application module.
 */
class PosAndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")

            extensions.configure<ApplicationExtension> {
                compileSdk {
                    version = release(37) { minorApiLevel = 1 }
                }
                defaultConfig.minSdk = 26
                defaultConfig.targetSdk = 37
                defaultConfig.testInstrumentationRunner =
                    "androidx.test.runner.AndroidJUnitRunner"
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
            }

            posTestDependencies()
        }
    }
}