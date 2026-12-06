package com.bettacare.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BettaAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            BettaNotificationHelper.ACTION_FEEDING_REMINDER -> {
                val feedingTime = intent.getStringExtra(BettaNotificationHelper.EXTRA_FEEDING_TIME) ?: "17:00"
                val pakanType = intent.getStringExtra(BettaNotificationHelper.EXTRA_PAKAN_TYPE) ?: "Pelet Mikro & Kutu Air"
                BettaNotificationHelper.sendFeedingNotification(context, feedingTime, pakanType)
                // Jadwalkan ulang siklus alarm berikutnya secara otomatis
                BettaNotificationHelper.scheduleAllAlarms(context)
            }
            BettaNotificationHelper.ACTION_WATER_CHANGE_REMINDER -> {
                val intervalDays = intent.getIntExtra(BettaNotificationHelper.EXTRA_INTERVAL_DAYS, 3)
                BettaNotificationHelper.sendWaterChangeNotification(context, intervalDays)
                // Jadwalkan ulang siklus alarm berikutnya secara otomatis
                BettaNotificationHelper.scheduleAllAlarms(context)
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                // Saat HP baru menyala (reboot), aktifkan kembali semua alarm yang tersimpan
                BettaNotificationHelper.scheduleAllAlarms(context)
            }
        }
    }
}
