package com.quiet.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Simple receiver so Quiet can re-connect after device reboot
 * if the user wants persistent quieting.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.i("QuietBoot", "Device booted – Quiet service will reconnect when needed")
            // The NotificationListenerService is bound by the system when enabled.
            // We just log for now. Real version could show a gentle reminder if desired.
        }
    }
}
