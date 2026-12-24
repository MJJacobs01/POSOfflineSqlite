package pos

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for POSSQLite Android **library** modules (`:core:*`,
 * `:feature:*`).
 *
 * Same toolchain decisions as [PosAndroidApplicationConventionPlugin],
 * minus the application identity (namespace/applicationId stay per-module):
 * - AGP 9 built-in Kotlin.
 * - `compileSdk = release(37) { minorApiLevel = 1 }`, `minSdk = 26`,
 *   Java 11 bytecode.
 * - Shared unit-test stack (JUnit4, coroutines-test, Turbine) wired in.
 *
 * Compose is NOT enabled here: apply the `pos.android.compose` convention
 * in modules that actually use Compose (the compiler plugin needs Compose
 * runtime on the class path).
 */
class PosAndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")

            extensions.configure<LibraryExtension> {
                compileSdk {
                    version = release(37) { minorApiLevel = 1 }
                }
                defaultConfig.minSdk = 26
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
                // Android framework stubs (android.util.Log etc.) throw by
                // default in unit tests; returning defaults lets plain-JVM
                // tests exercise code that logs. Modules needing real
                // Android behaviour use Robolectric.
                testOptions.unitTests.isReturnDefaultValues = true
                // Generate BuildConfig so modules can branch on DEBUG
                // (AGP 9 disables it for libraries by default).
                buildFeatures {
                    buildConfig = true
                }
            }

            posTestDependencies()
        }
    }
}