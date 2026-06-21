// Top-level build file where you can add configuration options common to all sub-projects/modules.

buildscript {
    val kotlin_version by extra("2.2.10")
    repositories {
        mavenCentral()
        google()
    }
    dependencies {
        classpath (libs.gradle)
        classpath(libs.compose.compiler.gradle.plugin)
        classpath(libs.kotlin.gradle.plugin)
        //  kotlinx-serialization Gradle plugin on the classpath so modules can apply it by id,
        //  mirroring how the Compose compiler plugin is applied. (Hilt is applied via the plugins
        //  DSL instead – see the modules – so it shares KSP's class loader; see google/dagger#3965.)
        classpath(libs.kotlin.serialization.gradle.plugin)
        // NOTE: Do not place your application dependencies here; they belong
        // in the individual module build.gradle files
    }
}

allprojects {
    repositories {
        mavenCentral()
        google()
    }
}
