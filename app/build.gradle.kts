// Application module — phase-01: converted to the pos.android.application
// convention plugin (build-logic/). SDK/toolchain decisions (compileSdk 37
// via AGP 9's release() helper with minorApiLevel 1, minSdk 26, targetSdk 37,
// Java 11, instrumentation runner, shared unit-test stack) now live in the
// convention — this file keeps app identity, lint baseline, build types and
// dependencies. Still Java sources; Kotlin conversion is phase 02/03.
plugins {
    alias(libs.plugins.pos.android.application)
}

android {
    // Normalised from the package/applicationId mismatch
    // (manifest `com.lupawktu.possqlite` vs applicationId
    // `com.lupawktu.poswithrealmdb`) — interview decision #2.
    namespace = "com.lupawktu.possqlite"

    defaultConfig {
        applicationId = "com.lupawktu.possqlite"
        versionCode = 1
        versionName = "1.0"
    }

    lint {
        // Step 1: baseline pre-existing legacy issues (11 Range errors from
        // getColumnIndex()-can-be-(-1) in PCProses/StoreProses + ~135 legacy
        // warnings). AGP 2.2 never ran these checks, so they predate the
        // modernisation. The raw-SQLite Proses classes are replaced wholesale
        // by the Room migration phase (specs/plan phase files), so fixing
        // them now would be throw-away work. NEW issues still fail the build.
        baseline = file("lint-baseline.xml")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // AGP 9 removed getDefaultProguardFile("proguard-android.txt")
            // (it embeds -dontoptimize); minify is off, so the optimize
            // baseline is behaviour-identical here.
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

dependencies {
    // Core modules (phase-01 skeleton; type-safe project accessors).
    implementation(projects.core.model)
    implementation(projects.core.logging)
    implementation(projects.core.designsystem)

    // AndroidX UI (replaces support-v7/appcompat-v7 25.3.1 + design
    // 26.0.0-alpha1 + gridlayout-v7 — gridlayout dropped, nothing uses it).
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.material)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.viewpager)
    implementation(libs.androidx.drawerlayout)

    // Unit tests: JUnit4 + coroutines-test + Turbine come from the
    // pos.android.application convention's shared test stack. Phase-02 adds
    // Robolectric so the converted data/logic classes (SQLiteOpenHelper,
    // SharedPreferences, Intents) can be tested on the JVM — same pattern
    // and versions as :core:logging.
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)

    // Instrumentation tests (androidx.test; espresso pinned 3.8.0-alpha04 —
    // 3.7.0 crashes on API 37 devices, android-test#2507).
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.espresso.core)
    // UiAutomator: dismiss Android's system "Save password?" autofill prompt in
    // LegacyFlowInstrumentedTest (it steals focus and stalls Espresso). See the
    // catalog for why this is needed on API 35 devices.
    androidTestImplementation(libs.androidx.uiautomator)
}