plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
}

android {
    namespace = "com.medicineai.run.network"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
}