plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
}

android {
    namespace = "com.medicineai.chat.data"
}

dependencies {
    implementation(libs.timber)
    implementation(libs.mlkit.language.id)

    implementation(projects.core.data)
    implementation(projects.core.domain)
    implementation(projects.core.database)
    implementation(projects.core.datastore)

    implementation(projects.chat.domain)
    implementation(projects.chat.remote)
}