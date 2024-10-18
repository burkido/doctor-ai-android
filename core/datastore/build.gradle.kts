plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.hilt)
}

android {
    namespace = "com.medicineai.core.datastore"
}

dependencies {

    implementation(projects.core.domain)
    implementation(libs.androidx.datastore.core.android)
}