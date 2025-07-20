plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.medicineai.help.data"
}

dependencies {
    implementation(libs.timber)

    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.help.domain)
}