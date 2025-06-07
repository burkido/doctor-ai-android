package com.burkido.medicineai

import android.app.Application
import android.util.Log
import com.adapty.Adapty
import com.adapty.models.AdaptyConfig
import com.google.firebase.Firebase
import com.google.firebase.crashlytics.crashlytics
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class MedicineAIApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        initializeTimber()
        configureCrashlytics()
        configureAdapty()
    }

    private fun initializeTimber() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(CrashlyticsTree())
        }
    }
    
    private fun configureCrashlytics() {
        Firebase.crashlytics.isCrashlyticsCollectionEnabled = !BuildConfig.DEBUG
        
        Firebase.crashlytics.setCustomKey("app_version_name", BuildConfig.VERSION_NAME)
        Firebase.crashlytics.setCustomKey("app_version_code", BuildConfig.VERSION_CODE)
    }

    private fun configureAdapty() {
        Adapty.activate(
            applicationContext,
            AdaptyConfig.Builder("YOUR_ADAPTY_KEY_HERE")
                .build()
        )
    }
    
    /**
     * Custom Timber tree that forwards logs to Firebase Crashlytics
     */
    private class CrashlyticsTree : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            if (priority >= Log.ERROR) {
                if (t != null) {
                    Firebase.crashlytics.recordException(t)
                } else {
                    Firebase.crashlytics.log("$tag: $message")
                }
            }
        }
    }
}