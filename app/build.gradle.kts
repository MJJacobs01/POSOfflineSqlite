plugins {
    id("com.android.application")
    alias(libs.plugins.ksp)
    id("org.jetbrains.kotlin.plugin.compose")
    //  Hilt via the plugins DSL (same scope as KSP) so they share a class loader; see google/dagger#3965.
    alias(libs.plugins.hilt)
    //  Required for type-safe Jetpack Navigation Compose routes (@Serializable NavKeys)
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    compileSdk = 37
    namespace = "com.lupawktu.possqlite"
    
    defaultConfig {
        applicationId = "com.lupawktu.poswithrealmdb"
        minSdk = 23
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        vectorDrawables {
            useSupportLibrary = true
        }
    }
    
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
    
    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

hilt {
    //  Perform Hilt's component aggregation inside the KSP step instead of a separate JavaCompile
    //  task. Hilt 2.57.2's aggregating JavaCompile bundles an older kotlin-metadata-jvm that cannot
    //  read Kotlin 2.4 metadata ("max supported version 2.2.0"); KSP reads it natively, so routing
    //  aggregation through KSP avoids that crash.
    enableAggregatingTask = false
}

dependencies {
    implementation(project(":database"))

    implementation(libs.androidx.core.ktx)

    //  Jetpack Compose
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)

    //  Navigation Compose (type-safe routes) + Hilt integration for hiltViewModel()
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.hilt.navigation.compose)

    //  Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    //  Coroutines
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
