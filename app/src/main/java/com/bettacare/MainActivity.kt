package com.bettacare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bettacare.telemetry.BettaTelemetry
import com.bettacare.ui.BettaCareApp
import com.bettacare.ui.theme.BettaCareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inisialisasi Firebase Telemetry (Analytics & Crashlytics)
        BettaTelemetry.initialize(this)

        // Inisialisasi Channel Notifikasi & Alarm Otomatis
        com.bettacare.util.BettaNotificationHelper.initChannels(this)
        com.bettacare.util.BettaNotificationHelper.scheduleAllAlarms(this)

        // Load database lokal JSON jika tersedia di assets
        com.bettacare.data.repository.BettaRepository.loadFromJson(this)

        setContent {
            BettaCareTheme {
                BettaCareApp()
            }
        }
    }
}
