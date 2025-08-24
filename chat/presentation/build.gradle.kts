plugins {
    alias(libs.plugins.medicineai.android.feature.ui)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.medicineai.chat.presentation"
}

dependencies {
    implementation(libs.compose.cloudy)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.play.services.ads)
    implementation(libs.timber)
    implementation(libs.mlkit.text.recognition)
    implementation(libs.bundles.richtext)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.image.cropper)

    implementation(projects.core.datastore)
    implementation(projects.core.domain)

    implementation(projects.ad.domain)

    implementation(projects.chat.domain)
}