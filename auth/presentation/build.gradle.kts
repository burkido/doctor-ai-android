plugins {
    alias(libs.plugins.medicineai.android.feature.ui)
}

android {
    namespace = "com.medicineai.auth.presentation"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.auth.domain)
}