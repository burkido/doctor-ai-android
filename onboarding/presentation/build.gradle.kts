plugins {
    alias(libs.plugins.medicineai.android.feature.ui)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.medicineai.onboarding.presentation"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
}