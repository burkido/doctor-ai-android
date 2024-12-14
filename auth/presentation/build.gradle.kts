plugins {
    alias(libs.plugins.medicineai.android.feature.ui)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.medicineai.auth.presentation"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)

    implementation(projects.core.domain)
    implementation(projects.auth.domain)
}