plugins {
    alias(libs.plugins.medicineai.android.library)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
}

android {
    namespace = "com.medicineai.inbox.data"
}

dependencies {
    implementation(libs.timber)

    implementation(projects.core.database)
    implementation(projects.core.datastore)

    implementation(projects.inbox.domain)
}