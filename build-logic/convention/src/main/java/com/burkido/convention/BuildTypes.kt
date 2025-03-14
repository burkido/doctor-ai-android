package com.burkido.convention

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.BuildType
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal fun Project.configureBuildTypes(
    commonExtension: CommonExtension<*, *, *, *, *, *>,
    extensionType: ExtensionType
) {
    commonExtension.run {
        buildFeatures {
            buildConfig = true
        }

//        when (extensionType) {
//            ExtensionType.APPLICATION -> {
//                extensions.configure<ApplicationExtension> {
//                    buildTypes {
//                        debug {
//                            configureDebugBuildType()
//                            applicationIdSuffix = ".debug"
//                        }
//                        release {
//                            configureReleaseBuildType(commonExtension)
//                            signingConfig = signingConfigs.getByName("release")
//                        }
//                    }
//                }
//            }
//
//            ExtensionType.LIBRARY -> {
//                extensions.configure<LibraryExtension> {
//                    buildTypes {
//                        debug {
//                            configureDebugBuildType()
//                        }
//                        release {
//                            configureReleaseBuildType(commonExtension)
//                        }
//                    }
//                }
//            }
//        }
    }
}

private fun BuildType.configureDebugBuildType() {
    buildConfigField("String", "BASE_URL", "\"https://***REMOVED***/api/v1/\"")
}

private fun BuildType.configureReleaseBuildType(
    commonExtension: CommonExtension<*, *, *, *, *, *>
) {
    buildConfigField("String", "BASE_URL", "\"https://***REMOVED***/api/v1/\"")

    isMinifyEnabled = true
    proguardFiles(
        commonExtension.getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
    )
}