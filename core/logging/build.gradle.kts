// Android library: shared logging helper.
//
// Lives in its own module (instead of inside :core:model) because it needs
// android.util.Log, which only exists on Android — :core:model must stay pure
// JVM. Everything that logs (activities, later ViewModels/repositories)
// depends on this module.
plugins {
    alias(libs.plugins.pos.android.library)
}

android {
    namespace = "com.lupawktu.possqlite.core.logging"
}

dependencies {
    // Robolectric hosts android.util.Log on the JVM so unit tests can assert
    // the real tag/message via ShadowLog (phase-01 test spec).
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}