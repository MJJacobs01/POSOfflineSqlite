// Composite build for the POSSQLite convention plugins.
//
// Everything in here is build tooling, never app code. The root project pulls
// this build in via `pluginManagement { includeBuild("build-logic") }` in
// settings.gradle.kts, which lets module build scripts apply the
// `pos.*` plugin IDs registered in convention/build.gradle.kts.
pluginManagement {
    repositories {
        google {
            // AGP lives on Google Maven, not Maven Central.
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        // Reuse the same version catalog as the main build so versions are
        // pinned in exactly one place (gradle/libs.versions.toml).
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")