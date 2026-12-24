// Settings — Kotlin DSL, version-catalog-driven.
//
// Phase-01: multi-module skeleton. The `pos.*` convention plugins live in
// build-logic/ and are wired in via pluginManagement.includeBuild (mirrors
// the proven NotesPiQwen4 setup). :app stays on Java sources — the Kotlin
// conversion lands in the phases that introduce it.
pluginManagement {
    includeBuild("build-logic")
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
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Type-safe accessors for project dependencies (e.g. projects.core.logging) —
// keeps inter-module wiring compile-checked (mirrors NotesPiQwen4).
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "POSOfflineSqlite"

include(":app")

// Core layer — shared building blocks (phase-01 skeleton).
include(":core:model")
include(":core:logging")
include(":core:designsystem")