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
    implementation(libs.play.services.ads)

    implementation(projects.core.domain)

    implementation(projects.paywall)

    implementation(projects.ad.domain)
    implementation(projects.home.domain)
}