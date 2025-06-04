plugins {
    alias(libs.plugins.medicineai.android.feature.ui)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.medicineai.onboarding.presentation"
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.lottie.compose)

    implementation(projects.core.domain)
    implementation(projects.core.datastore)
    implementation(projects.auth.domain)
}