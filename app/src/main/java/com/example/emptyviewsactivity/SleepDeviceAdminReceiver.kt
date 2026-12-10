package com.example.emptyviewsactivity

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context

class SleepDeviceAdminReceiver : DeviceAdminReceiver()

internal fun Context.lockScreen(): Boolean {
    val manager = getSystemService(DevicePolicyManager::class.java) ?: return false
    if (!manager.isAdminActive(ComponentName(this, SleepDeviceAdminReceiver::class.java))) {
        return false
    }
    return try {
        manager.lockNow()
        true
    } catch (_: SecurityException) {
        false
    }
}
