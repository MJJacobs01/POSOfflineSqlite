// Application module — step-1 modernised build (specs/HANDOFF-20261213.md §3).
//
// SDK/toolchain decisions per the handoff: compileSdk 37 via AGP 9's release()
// helper (plain `compileSdk = 37` fails — max supported API 36.1; see
// sdk-37-build skill), minSdk 26, targetSdk 37, Java 11 source/target.
// Single module, Java sources, no Kotlin/Hilt/Room/Compose yet.
plugins {
    alias(libs.plugins.android.application)
}

android {
    // Normalised from the package/applicationId mismatch
    // (manifest `com.lupawktu.possqlite` vs applicationId
    // `com.lupawktu.poswithrealmdb`) — interview decision #2.
    namespace = "com.lupawktu.possqlite"

    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    defaultConfig {
        applicationId = "com.lupawktu.possqlite"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    // AndroidX UI (replaces support-v7/appcompat-v7 25.3.1 + design
    // 26.0.0-alpha1 + gridlayout-v7 — gridlayout dropped, nothing uses it).
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.material)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.viewpager)
    implementation(libs.androidx.drawerlayout)

    // Unit tests.
    testImplementation(libs.junit)

    // Instrumentation tests (androidx.test; espresso pinned 3.8.0-alpha04 —
    // 3.7.0 crashes on API 37 devices, android-test#2507).
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.espresso.core)
}