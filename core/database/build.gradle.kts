plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.android.room)
    alias(libs.plugins.medicineai.hilt)
}

android {
    namespace = "com.medicineai.core.database"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.model)
}