package pos

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies

/**
 * Wires the shared unit-test stack into any module: JUnit4 for the runner,
 * kotlinx-coroutines-test for virtual-time control, and Turbine for Flow
 * assertions (no Mockito/MockK — project rule).
 *
 * Called from the Android application/library and JVM-library conventions
 * so every module gets the same test capabilities without repeating
 * dependency lines.
 */
internal fun Project.posTestDependencies() {
    val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
    dependencies {
        add("testImplementation", libs.findLibrary("junit").get())
        add("testImplementation", libs.findLibrary("kotlinx-coroutines-test").get())
        add("testImplementation", libs.findLibrary("turbine").get())
    }
}