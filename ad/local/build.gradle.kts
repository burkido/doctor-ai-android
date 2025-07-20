plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
}

android {
    namespace = "com.medicineai.ad.local"
}

dependencies {
    implementation(libs.timber)

    implementation(projects.core.datastore)
    implementation(projects.core.domain)
}