plugins {
    alias(libs.plugins.medicineai.android.feature.ui)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.medicineai.jvm.ktor)
}

android {
    namespace = "com.medicineai.paywall.presentation"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)
    implementation(platform(libs.adapty.bom))
    implementation(libs.adapty)
    implementation(libs.adapty.ui)

    implementation(projects.core.analytics)
    implementation(projects.core.datastore)
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.paywall.domain)
}