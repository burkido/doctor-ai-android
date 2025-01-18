plugins {
    alias(libs.plugins.medicineai.jvm.library)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)

    implementation(projects.core.domain)
    //implementation(projects.core.model)
}