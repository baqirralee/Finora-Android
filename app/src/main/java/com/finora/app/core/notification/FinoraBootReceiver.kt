package com.finora.app.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class FinoraBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        // WorkManager schedule re-sync wired in Phase 6
    }
}
