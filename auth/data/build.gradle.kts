plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
}

android {
    namespace = "com.medicineai.auth.data"
}

dependencies {
    implementation(platform(libs.adapty.bom))
    implementation(libs.adapty)
    implementation(libs.firebase.auth.ktx)
    implementation(libs.googleid)
    implementation(libs.timber)

    implementation(projects.core.analytics)
    implementation(projects.auth.domain)
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.network)
    implementation(projects.core.datastore)
}