// Convention-plugin module: one Kotlin class per `pos.*` plugin ID.
//
// The plugin jars are compileOnly against AGP/Kotlin/KSP/Hilt because those
// plugins are applied to the consuming project's own build script classpath;
// bundling them here would cause duplicate-class conflicts.
plugins {
    `kotlin-dsl`
}

gradlePlugin {
    plugins {
        register("posAndroidApplication") {
            id = "pos.android.application"
            implementationClass = "pos.PosAndroidApplicationConventionPlugin"
        }
        register("posAndroidLibrary") {
            id = "pos.android.library"
            implementationClass = "pos.PosAndroidLibraryConventionPlugin"
        }
        register("posAndroidCompose") {
            id = "pos.android.compose"
            implementationClass = "pos.PosAndroidComposeConventionPlugin"
        }
        register("posAndroidHilt") {
            id = "pos.android.hilt"
            implementationClass = "pos.PosAndroidHiltConventionPlugin"
        }
        register("posJvmLibrary") {
            id = "pos.jvm.library"
            implementationClass = "pos.PosJvmLibraryConventionPlugin"
        }
    }
}

dependencies {
    compileOnly(libs.agp)
    compileOnly(libs.kotlin.gradle)
    compileOnly(libs.ksp.gradle)
    compileOnly(libs.hilt.gradle)
}