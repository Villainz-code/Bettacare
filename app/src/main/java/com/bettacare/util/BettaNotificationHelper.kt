package com.bettacare.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.bettacare.MainActivity
import com.bettacare.R
import java.util.Calendar

object BettaNotificationHelper {

    const val CHANNEL_FEEDING_ID = "betta_feeding_reminder"
    const val CHANNEL_WATER_CHANGE_ID = "betta_water_change_reminder"

    const val ACTION_FEEDING_REMINDER = "com.bettacare.ACTION_FEEDING_REMINDER"
    const val ACTION_WATER_CHANGE_REMINDER = "com.bettacare.ACTION_WATER_CHANGE_REMINDER"

    const val EXTRA_FEEDING_TIME = "extra_feeding_time"
    const val EXTRA_PAKAN_TYPE = "extra_pakan_type"
    const val EXTRA_INTERVAL_DAYS = "extra_interval_days"

    const val REQUEST_FEEDING_PAGI = 101
    const val REQUEST_FEEDING_SORE = 102
    const val REQUEST_WATER_CHANGE = 103

    private const val PREFS_NAME = "betta_notification_prefs"
    private const val KEY_FEEDING_ENABLED = "feeding_enabled"
    private const val KEY_FEEDING_PAGI = "feeding_pagi"
    private const val KEY_FEEDING_SORE = "feeding_sore"
    private const val KEY_FEEDING_TYPE = "feeding_type"

    private const val KEY_WATER_CHANGE_ENABLED = "water_change_enabled"
    private const val KEY_WATER_CHANGE_INTERVAL_DAYS = "water_change_interval_days"
    private const val KEY_WATER_CHANGE_HOUR = "water_change_hour"

    data class FeedingConfig(
        val enabled: Boolean = true,
        val pagiTime: String = "08:00",
        val soreTime: String = "17:00",
        val pakanType: String = "Pelet Mikro & Kutu Air"
    )

    data class WaterChangeConfig(
        val enabled: Boolean = true,
        val intervalDays: Int = 3,
        val reminderHour: String = "09:00"
    )

    fun initChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            // Channel 1: Pengingat Pakan
            val feedingChannel = NotificationChannel(
                CHANNEL_FEEDING_ID,
                "Jadwal Pakan Cupang Harian",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Pengingat berkala otomatis untuk jadwal pemberian pakan ikan cupang soliter."
                enableVibration(true)
            }

            // Channel 2: Pengingat Kuras / Pergantian Air
            val waterChannel = NotificationChannel(
                CHANNEL_WATER_CHANGE_ID,
                "Pengingat Pergantian Air Soliter",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Pengingat berkala otomatis untuk jadwal kuras dan pergantian air soliter cupang."
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(feedingChannel)
            notificationManager.createNotificationChannel(waterChannel)
        }
    }

    // --- PENGATURAN PREFERENSI MAKAN ---
    fun getFeedingConfig(context: Context): FeedingConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return FeedingConfig(
            enabled = prefs.getBoolean(KEY_FEEDING_ENABLED, true),
            pagiTime = prefs.getString(KEY_FEEDING_PAGI, "08:00") ?: "08:00",
            soreTime = prefs.getString(KEY_FEEDING_SORE, "17:00") ?: "17:00",
            pakanType = prefs.getString(KEY_FEEDING_TYPE, "Pelet Mikro & Kutu Air") ?: "Pelet Mikro & Kutu Air"
        )
    }

    fun saveFeedingConfig(context: Context, config: FeedingConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_FEEDING_ENABLED, config.enabled)
            .putString(KEY_FEEDING_PAGI, config.pagiTime)
            .putString(KEY_FEEDING_SORE, config.soreTime)
            .putString(KEY_FEEDING_TYPE, config.pakanType)
            .apply()

        if (config.enabled) {
            scheduleFeedingAlarms(context, config)
        } else {
            cancelFeedingAlarms(context)
        }
    }

    // --- PENGATURAN PREFERENSI KURAS AIR ---
    fun getWaterChangeConfig(context: Context): WaterChangeConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return WaterChangeConfig(
            enabled = prefs.getBoolean(KEY_WATER_CHANGE_ENABLED, true),
            intervalDays = prefs.getInt(KEY_WATER_CHANGE_INTERVAL_DAYS, 3),
            reminderHour = prefs.getString(KEY_WATER_CHANGE_HOUR, "09:00") ?: "09:00"
        )
    }

    fun saveWaterChangeConfig(context: Context, config: WaterChangeConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_WATER_CHANGE_ENABLED, config.enabled)
            .putInt(KEY_WATER_CHANGE_INTERVAL_DAYS, config.intervalDays)
            .putString(KEY_WATER_CHANGE_HOUR, config.reminderHour)
            .apply()

        if (config.enabled) {
            scheduleWaterChangeAlarm(context, config)
        } else {
            cancelWaterChangeAlarm(context)
        }
    }

    // --- AKTIFKAN SEMUA PENJADWALAN OTOMATIS ---
    fun scheduleAllAlarms(context: Context) {
        initChannels(context)
        val feeding = getFeedingConfig(context)
        if (feeding.enabled) {
            scheduleFeedingAlarms(context, feeding)
        }
        val water = getWaterChangeConfig(context)
        if (water.enabled) {
            scheduleWaterChangeAlarm(context, water)
        }
    }

    // --- LOGIKA PENJADWALAN ALARM PAKAN OTOMATIS ---
    private fun scheduleFeedingAlarms(context: Context, config: FeedingConfig) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        scheduleSingleDailyAlarm(
            context = context,
            alarmManager = alarmManager,
            requestCode = REQUEST_FEEDING_PAGI,
            timeStr = config.pagiTime,
            feedingTime = config.pagiTime,
            pakanType = config.pakanType
        )

        scheduleSingleDailyAlarm(
            context = context,
            alarmManager = alarmManager,
            requestCode = REQUEST_FEEDING_SORE,
            timeStr = config.soreTime,
            feedingTime = config.soreTime,
            pakanType = config.pakanType
        )
    }

    private fun scheduleSingleDailyAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        timeStr: String,
        feedingTime: String,
        pakanType: String
    ) {
        val intent = Intent(context, BettaAlarmReceiver::class.java).apply {
            action = ACTION_FEEDING_REMINDER
            putExtra(EXTRA_FEEDING_TIME, feedingTime)
            putExtra(EXTRA_PAKAN_TYPE, pakanType)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val parts = timeStr.split(":")
        val hour = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: 8
        val minute = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun cancelFeedingAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, BettaAlarmReceiver::class.java).apply {
            action = ACTION_FEEDING_REMINDER
        }
        val pi1 = PendingIntent.getBroadcast(context, REQUEST_FEEDING_PAGI, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val pi2 = PendingIntent.getBroadcast(context, REQUEST_FEEDING_SORE, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.cancel(pi1)
        alarmManager.cancel(pi2)
    }

    // --- LOGIKA PENJADWALAN ALARM KURAS AIR OTOMATIS ---
    private fun scheduleWaterChangeAlarm(context: Context, config: WaterChangeConfig) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, BettaAlarmReceiver::class.java).apply {
            action = ACTION_WATER_CHANGE_REMINDER
            putExtra(EXTRA_INTERVAL_DAYS, config.intervalDays)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_WATER_CHANGE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val parts = config.reminderHour.split(":")
        val hour = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: 9
        val minute = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // Tambahkan interval hari yang dipilih pengguna
            add(Calendar.DAY_OF_YEAR, config.intervalDays.coerceAtLeast(1))
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    config.intervalDays.toLong() * AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun cancelWaterChangeAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, BettaAlarmReceiver::class.java).apply {
            action = ACTION_WATER_CHANGE_REMINDER
        }
        val pi = PendingIntent.getBroadcast(context, REQUEST_WATER_CHANGE, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.cancel(pi)
    }

    // --- TAMPILKAN NOTIFIKASI MAKAN ---
    fun sendFeedingNotification(
        context: Context,
        feedingTime: String = "17:00",
        pakanType: String = "Pelet Mikro & Kutu Air"
    ) {
        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_FEEDING_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("🍽️ Waktunya Beri Makan Cupang! ($feedingTime)")
            .setContentText("Jadwal pakan: $pakanType. Berikan pakan secukupnya agar air soliter tetap jernih.")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "Jadwal pakan: $pakanType.\n\nTips Aquarist: Berikan pakan secukupnya (2-3 butir atau secuil kutu air) agar tidak menyisakan amonia di dasar wadah soliter."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(2001, notification)
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    // --- TAMPILKAN NOTIFIKASI KURAS AIR ---
    fun sendWaterChangeNotification(
        context: Context,
        intervalDays: Int = 3
    ) {
        initChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_WATER_CHANGE_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("💧 Waktunya Kuras Air Soliter! (Rutin $intervalDays Hari Sekali)")
            .setContentText("Jadwal kuras air soliter cupang tiba. Ganti 30-50% air agar air tetap segar.")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "Jadwal Kuras Air: Setiap $intervalDays Hari Sekali.\n\n" +
                    "Panduan Perawatan Air Soliter:\n" +
                    "• Kuras 30% - 50% air lama secara perlahan (jangan buang 100% agar bakteri baik pengurai amonia tidak hilang).\n" +
                    "• Masukkan air baru yang telah diendapkan minimal 24 jam dengan ekstrak daun ketapang tua olahan.\n" +
                    "• Tambahkan sedikit garam ikan khusus akuatik untuk mencegah infeksi jamur dan sirip kuncup."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(2002, notification)
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}
