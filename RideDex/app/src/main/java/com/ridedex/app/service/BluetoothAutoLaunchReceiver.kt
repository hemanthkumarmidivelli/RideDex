package com.ridedex.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ridedex.app.MainActivity
import com.ridedex.app.data.TripRepository

class BluetoothAutoLaunchReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.bluetooth.device.action.ACL_CONNECTED") {
            val repo = TripRepository(context)
            if (repo.autoLaunchEnabled) {
                val launch = Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                context.startActivity(launch)
            }
        }
    }
}
