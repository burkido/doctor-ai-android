plugins {
    alias(libs.plugins.medicineai.android.feature.ui)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.medicineai.inbox.presentation"
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.play.services.ads)
    implementation(libs.timber)

    implementation(projects.core.datastore)
    implementation(projects.core.domain)

    implementation(projects.ad.domain)

    implementation(projects.inbox.domain)
}
