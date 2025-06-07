# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

#--------------------
# General rules
#--------------------

# Preserve the line number information for debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you want to hide the source file name (obfuscate it further)
#-renamesourcefileattribute SourceFile

#--------------------
# Crashlytics rules
#--------------------

# Keep custom exceptions (critical for readable crash reports)
-keep public class * extends java.lang.Exception

-keep class com.adapty.** { *; }