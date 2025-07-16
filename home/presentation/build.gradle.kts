plugins {
    alias(libs.plugins.medicineai.android.feature.ui)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.medicineai.home.presentation"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)

    implementation(projects.core.domain)

    api(projects.paywall.presentation)

    implementation(projects.home.domain)
}