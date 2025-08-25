package com.yaoyue.smsforward.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.yaoyue.smsforward.service.ForwardService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val serviceIntent = Intent(context, ForwardService::class.java)
            context.startService(serviceIntent)
        }
    }
}