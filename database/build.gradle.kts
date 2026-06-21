plugins {
    id("com.android.library")
    alias(libs.plugins.ksp)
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
    
    //  Room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    
    //  Coroutines
    implementation(libs.kotlinx.coroutines.android)
}
