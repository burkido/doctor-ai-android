plugins {
    alias(libs.plugins.medicineai.android.library.compose)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.medicineai.core.presentation.designsystem"
}

dependencies {
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.ui.text.google.fonts)
    debugImplementation(libs.androidx.compose.ui.tooling)
    api(libs.androidx.compose.material3)
}