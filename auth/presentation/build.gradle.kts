plugins {
    alias(libs.plugins.medicineai.android.feature.ui)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.gms)
}

android {
    namespace = "com.medicineai.auth.presentation"
}

// TODO: Fix the unused dependencies
dependencies {
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.firebase.auth.ktx)
    implementation(libs.googleid)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)

    implementation(projects.core.domain)
    implementation(projects.auth.domain)
}