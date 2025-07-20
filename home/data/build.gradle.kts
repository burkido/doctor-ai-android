plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.medicineai.home.data"
}

dependencies {
    implementation(libs.timber)

    implementation(projects.core.datastore)
    implementation(projects.core.domain)
    implementation(projects.core.network)

    implementation(projects.home.domain)
}