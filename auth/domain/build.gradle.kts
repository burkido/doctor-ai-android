plugins {
    alias(libs.plugins.medicineai.jvm.library)
}

dependencies {
    implementation(projects.core.domain)
}