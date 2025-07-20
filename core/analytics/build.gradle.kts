plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.android.library.compose)
    alias(libs.plugins.medicineai.hilt)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.medicineai.core.analytics"
}

dependencies {
    implementation(libs.androidx.lifecycle.runtime.compose)

//    prodImplementation(platform(libs.firebase.bom))
//    prodImplementation(libs.firebase.analytics)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
}
