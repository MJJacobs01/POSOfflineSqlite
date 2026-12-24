// Android library: design system (shared Compose primitives + theme).
//
// Owns the app's visual identity so features never define colours of their
// own. Phase-01 keeps it an empty Material 3 placeholder — real theming and
// shared components land with the Compose phases.
//
// Note: the phase file names `pos.android.compose` alone, but the Compose
// convention only turns on the compiler — the module still needs
// `pos.android.library` for the Android library plugin itself (mirrors
// NotesPiQwen4's designsystem module).
plugins {
    alias(libs.plugins.pos.android.library)
    alias(libs.plugins.pos.android.compose)
}

android {
    namespace = "com.lupawktu.possqlite.core.designsystem"
}

dependencies {
    // Exposed as `api` so feature/app modules get Compose + Material3
    // transitively when they depend on this module.
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.material3)

    implementation(libs.androidx.compose.ui.tooling.preview)

    debugApi(libs.androidx.compose.ui.tooling)
}