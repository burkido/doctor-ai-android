plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
}

android {
    namespace = "com.medicineai.paywall.data"
}

dependencies {
    implementation(libs.timber)

    implementation(platform(libs.adapty.bom))
    implementation(libs.adapty)

    implementation(projects.paywall.domain)
    implementation(projects.core.common)
    implementation(projects.core.domain)
}
