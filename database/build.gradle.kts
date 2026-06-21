plugins {
    id("com.android.library")
    alias(libs.plugins.ksp)
    //  Hilt via the plugins DSL (same scope as KSP) so they share a class loader; see google/dagger#3965.
    alias(libs.plugins.hilt)
}

android {
    namespace = "za.co.jacobs.mj.database"
    compileSdk = 37
    
    defaultConfig {
        minSdk = 23
        
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
}

dependencies {

    //  Room. Exposed with `api` so types appearing in this module's public surface and in its Hilt
    //  @Provides signatures (DAOs, the database, Flow, DataStore) are visible to :app, where Hilt's
    //  component aggregation runs (see :app `hilt { enableAggregatingTask = false }`).
    api(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)

    //  Coroutines (Flow appears in repository/DAO return types)
    api(libs.kotlinx.coroutines.android)

    //  DataStore (Preferences) – backs the session / selected-store storage
    api(libs.androidx.datastore.preferences)

    //  Hilt – this module declares DI modules (@Provides/@Binds) for the data layer
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    //  Unit testing (in-memory Room + coroutine/Flow helpers)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.androidx.room.testing)
}
