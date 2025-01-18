plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
}

android {
    namespace = "com.medicineai.chat.local"
}

dependencies {
    implementation(libs.timber)

    implementation(projects.core.database)
    implementation(projects.core.domain)

    implementation(projects.chat.domain)
}
