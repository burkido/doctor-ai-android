plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.medicineai.core.datastore"
}

dependencies {
    implementation(libs.androidx.datastore.core.android)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.protobuf.kotlin.lite)

    implementation(projects.core.common)
    implementation(projects.core.datastoreproto)
}