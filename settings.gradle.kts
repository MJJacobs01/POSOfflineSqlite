// Settings — Kotlin DSL, version-catalog-driven (step-1 modernisation;
// specs/HANDOFF-20261213.md §3 "Step-1 approach").
//
// Single :app module on Java for now; the multi-module/Kotlin restructure with
// build-logic convention plugins lands in a later migration phase.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "POSOfflineSqlite"

include(":app")