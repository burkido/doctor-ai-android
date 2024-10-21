plugins {
    alias(libs.plugins.medicineai.jvm.library)
    alias(libs.plugins.medicineai.hilt)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}