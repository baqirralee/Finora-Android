package com.finora.app

import android.app.Application
import android.os.StrictMode
import com.finora.app.core.logging.ReleaseSafetyTree
import com.google.crypto.tink.aead.AeadConfig
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class FinoraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AeadConfig.register()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectNetwork()
                    .penaltyLog()
                    .build(),
            )
        } else {
            Timber.plant(ReleaseSafetyTree())
        }
    }
}
