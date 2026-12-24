// Pure Kotlin/JVM domain module.
//
// Must stay free of Android dependencies: domain models and (later) use cases
// live here so they are testable on any JVM. Phase-01 keeps it intentionally
// empty — the first model types arrive with the data phase.
plugins {
    alias(libs.plugins.pos.jvm.library)
}