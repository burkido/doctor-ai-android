import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension

plugins {
    alias(libs.plugins.medicineai.android.application)
    alias(libs.plugins.medicineai.android.application.compose)
    alias(libs.plugins.medicineai.jvm.ktor)
    alias(libs.plugins.medicineai.hilt)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.medicineai.android.application.firebase)
}

android {
    namespace = "com.burkido.medicineai"

    signingConfigs {
        create("release") {
            // For testing purposes - hardcoded values
            // In production, use environment variables or a more secure approach
            storeFile = file("/path/to/keystore.jks")
            storePassword = "YOUR_KEYSTORE_PASSWORD"
            keyAlias = "key0"
            keyPassword = "YOUR_KEY_PASSWORD"
        }
    }

    buildTypes {
        debug {
            //applicationIdSuffix = ".debug"
            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = false
            }
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = true
            }
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    @Suppress("UnstableApiUsage")
    androidResources {
        generateLocaleConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {

    implementation(projects.core.analytics)
    implementation(projects.core.common)
    implementation(projects.core.data)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.presentation.designsystem)
    implementation(projects.core.presentation.ui)

    implementation(projects.onboarding.presentation)

    implementation(projects.ad.data)
    implementation(projects.ad.local)
    implementation(projects.ad.remote)

    implementation(projects.auth.presentation)
    implementation(projects.auth.domain)
    implementation(projects.auth.data)

    implementation(projects.home.presentation)
    implementation(projects.home.data)

    implementation(projects.paywall.presentation)
    implementation(projects.paywall.data)

    implementation(projects.inbox.presentation)
    implementation(projects.inbox.data)

    implementation(projects.chat.presentation)
    implementation(projects.chat.data)
    implementation(projects.chat.remote)

    implementation(projects.legal.presentation)

    implementation(projects.help.presentation)
    implementation(projects.help.data)

    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Compose
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)

    // Crypto
    implementation(libs.androidx.security.crypto.ktx)

    // Splash screen
    implementation(libs.androidx.core.splashscreen)

    // Mobile Ads
    implementation(libs.play.services.ads)

    // Adapty
    implementation(platform(libs.adapty.bom))
    implementation(libs.adapty)
    implementation(libs.adapty.ui)

    // Timber
    implementation(libs.timber)

    // Dagger Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}