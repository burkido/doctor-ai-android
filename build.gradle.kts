// Top-level build file where you can add configuration options common to all sub-projects/modules.
//buildscript {
//    dependencies {
//        classpath(libs.google.oss.licenses.plugin) {
//            exclude(group = "com.google.protobuf")
//        }
//    }
//
//}

//buildscript {
//    repositories {
//        google()
//        mavenCentral()
//
//        // Android Build Server
//        maven { url = uri("../nowinandroid-prebuilts/m2repository") }
//    }
//    dependencies {
//        classpath(libs.google.oss.licenses.plugin) {
//            exclude(group = "com.google.protobuf")
//        }
//    }
//
//}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
    //id("com.google.android.gms.oss-licenses-plugin")
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.org.jetbrains.kotlin.jvm) apply false
}