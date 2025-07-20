plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.android.room)
    alias(libs.plugins.medicineai.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.medicineai.core.database"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)

    implementation(projects.core.domain)
}