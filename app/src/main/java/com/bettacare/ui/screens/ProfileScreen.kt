package com.bettacare.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.bettacare.R
import com.bettacare.data.repository.BettaRepository
import com.bettacare.ui.theme.*
import com.bettacare.util.BettaNotificationHelper

@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val currentUser by BettaRepository.currentUser.collectAsState()
    val fishList by BettaRepository.fishList.collectAsState()

    val activeCount = remember(fishList) { fishList.count { it.inCollection } }
    val favoriteCount = remember(fishList) { fishList.count { it.isFavorite } }

    var showResetDialog by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf("") }

    // --- State & Konfigurasi Pengingat Pakan (Tersimpan di SharedPreferences) ---
    val initialFeeding = remember { BettaNotificationHelper.getFeedingConfig(context) }
    var notificationFeeding by remember { mutableStateOf(initialFeeding.enabled) }
    var showFeedingSettingsDialog by remember { mutableStateOf(false) }
    var feedingTimePagi by remember { mutableStateOf(initialFeeding.pagiTime) }
    var feedingTimeSore by remember { mutableStateOf(initialFeeding.soreTime) }
    var feedingPakanType by remember { mutableStateOf(initialFeeding.pakanType) }

    // --- State & Konfigurasi Pengingat Kuras / Ganti Air (Tersimpan di SharedPreferences) ---
    val initialWater = remember { BettaNotificationHelper.getWaterChangeConfig(context) }
    var notificationWaterChange by remember { mutableStateOf(initialWater.enabled) }
    var showWaterChangeSettingsDialog by remember { mutableStateOf(false) }
    var waterChangeIntervalDays by remember { mutableStateOf(initialWater.intervalDays) }
    var waterChangeHour by remember { mutableStateOf(initialWater.reminderHour) }

    // Handler Izin Notifikasi Android 13+
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingNotificationAction?.invoke()
        } else {
            Toast.makeText(
                context,
                "Izin notifikasi ditolak. Aktifkan di pengaturan HP agar notifikasi dapat muncul.",
                Toast.LENGTH_LONG
            ).show()
        }
        pendingNotificationAction = null
    }

    val runWithNotificationPermission: (() -> Unit) -> Unit = { action ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            if (status == PackageManager.PERMISSION_GRANTED) {
                action()
            } else {
                pendingNotificationAction = action
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            action()
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(bottom = 30.dp)
    ) {
        // --- 1. TOP BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .size(40.dp)
                    .background(CardDark, CircleShape)
                    .border(1.dp, CardBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = TextPrimary
                )
            }

            Text(
                text = "Profil Aquarist",
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.size(40.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- 2. USER PROFILE HERO CARD ---
        val user = currentUser
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CardDark)
                .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, AccentBlueLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_bettacare_logo),
                        contentDescription = "Logo BettaCare",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        tempName = user?.username ?: ""
                        showEditNameDialog = true
                    }
                ) {
                    Text(
                        text = user?.username ?: "Aquarist BettaCare",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified",
                        tint = AccentCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = "Ketuk nama untuk mengubah",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF103626))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "● ${user?.memberTier ?: "Aquarist Offline"}",
                        color = AccentGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProfileStatItem(label = "Koleksi Aktif", value = "$activeCount Ekor")
                    ProfileStatItem(label = "Wishlist", value = "$favoriteCount Galur")
                    ProfileStatItem(label = "Database", value = "40 Varietas")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- 3. INFORMASI MODE OFFLINE ---
        PaddingColumn(title = "Informasi Aplikasi") {
            InfoRow(label = "Mode Operasi", value = "100% Offline (Tanpa Internet)", valueColor = AccentGreen)
            InfoRow(label = "Penyimpanan Data", value = "Tersimpan Lokal di Perangkat")
            InfoRow(label = "Total Galur Cupang", value = "${fishList.size} Varietas Unik")
            InfoRow(label = "Standar Acuan", value = "IBC Official Standard")
            InfoRow(label = "Versi Aplikasi", value = "BettaCare v2.0")
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- 4. PENGATURAN & PREFERENSI NOTIFIKASI OTOMATIS ---
        PaddingColumn(title = "Pengaturan & Preferensi Notifikasi") {
            // Baris 1: Pengingat Pakan Harian
            NotificationConfigRow(
                icon = Icons.Default.Notifications,
                label = "Pengingat Jadwal Pakan Harian",
                subtitle = "Jadwal: $feedingTimePagi & $feedingTimeSore • $feedingPakanType",
                checked = notificationFeeding,
                onCheckedChange = { isChecked ->
                    notificationFeeding = isChecked
                    runWithNotificationPermission {
                        BettaNotificationHelper.saveFeedingConfig(
                            context = context,
                            config = BettaNotificationHelper.FeedingConfig(
                                enabled = isChecked,
                                pagiTime = feedingTimePagi,
                                soreTime = feedingTimeSore,
                                pakanType = feedingPakanType
                            )
                        )
                        if (isChecked) {
                            Toast.makeText(context, "Alarm pakan otomatis aktif ($feedingTimePagi & $feedingTimeSore)", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Pengingat pakan dinonaktifkan", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onOpenSettings = { showFeedingSettingsDialog = true }
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = CardBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Baris 2: Pengingat Pergantian / Kuras Air Berkala
            NotificationConfigRow(
                icon = Icons.Default.WaterDrop,
                label = "Pengingat Pergantian Air Soliter",
                subtitle = "Jadwal: Setiap $waterChangeIntervalDays Hari Sekali • Pukul $waterChangeHour",
                checked = notificationWaterChange,
                onCheckedChange = { isChecked ->
                    notificationWaterChange = isChecked
                    runWithNotificationPermission {
                        BettaNotificationHelper.saveWaterChangeConfig(
                            context = context,
                            config = BettaNotificationHelper.WaterChangeConfig(
                                enabled = isChecked,
                                intervalDays = waterChangeIntervalDays,
                                reminderHour = waterChangeHour
                            )
                        )
                        if (isChecked) {
                            Toast.makeText(context, "Pengingat ganti air otomatis aktif (tiap $waterChangeIntervalDays hari)", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Pengingat ganti air dinonaktifkan", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onOpenSettings = { showWaterChangeSettingsDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 5. MANAJEMEN KOLEKSI ---
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "Manajemen Koleksi",
                color = AccentRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(AccentRed.copy(alpha = 0.5f))
                ),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentRed)
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Reset", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Kosongkan Semua Koleksi Saya", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0D251A))
                    .border(1.dp, Color(0xFF1B4D36), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🌿", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Aplikasi Offline Mandiri",
                            color = AccentGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Semua foto dan materi edukasi cupang tersimpan langsung di dalam perangkat.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }

    // =========================================================================
    // DIALOG 1: PENGATURAN & UJI COBA PENGINGAT JADWAL PAKAN
    // =========================================================================
    if (showFeedingSettingsDialog) {
        var tempPagi by remember { mutableStateOf(feedingTimePagi) }
        var tempSore by remember { mutableStateOf(feedingTimeSore) }
        var tempPakan by remember { mutableStateOf(feedingPakanType) }

        AlertDialog(
            onDismissRequest = { showFeedingSettingsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Pengaturan Pengingat Pakan", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Alarm otomatis akan berbunyi di status bar setiap jam pakan yang ditentukan tanpa harus membuka aplikasi.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tempPagi,
                            onValueChange = { tempPagi = it },
                            label = { Text("Pakan Pagi (Format JJ:MM)", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = AccentBlueLight,
                                unfocusedBorderColor = CardBorder
                            )
                        )
                        OutlinedTextField(
                            value = tempSore,
                            onValueChange = { tempSore = it },
                            label = { Text("Pakan Sore (Format JJ:MM)", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = AccentBlueLight,
                                unfocusedBorderColor = CardBorder
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = tempPakan,
                        onValueChange = { tempPakan = it },
                        label = { Text("Jenis Pakan Cupang", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = AccentBlueLight,
                            unfocusedBorderColor = CardBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tombol Uji Coba Kirim Notifikasi Nyata Sekarang
                    Button(
                        onClick = {
                            runWithNotificationPermission {
                                BettaNotificationHelper.sendFeedingNotification(
                                    context = context,
                                    feedingTime = tempSore.ifBlank { "17:00" },
                                    pakanType = tempPakan.ifBlank { "Pelet Mikro & Kutu Air" }
                                )
                                Toast.makeText(context, "🔔 Notifikasi pakan berhasil dikirim ke status bar HP!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "🔔 Uji Coba Notifikasi Sekarang", color = Color(0xFF041824), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        feedingTimePagi = tempPagi.ifBlank { "08:00" }
                        feedingTimeSore = tempSore.ifBlank { "17:00" }
                        feedingPakanType = tempPakan.ifBlank { "Pelet Mikro & Kutu Air" }
                        BettaNotificationHelper.saveFeedingConfig(
                            context = context,
                            config = BettaNotificationHelper.FeedingConfig(
                                enabled = notificationFeeding,
                                pagiTime = feedingTimePagi,
                                soreTime = feedingTimeSore,
                                pakanType = feedingPakanType
                            )
                        )
                        showFeedingSettingsDialog = false
                        Toast.makeText(context, "Jadwal pakan disimpan & alarm otomatis diperbarui!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlueLight)
                ) {
                    Text(text = "Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFeedingSettingsDialog = false }) {
                    Text(text = "Batal", color = TextSecondary)
                }
            },
            containerColor = CardDark,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // =========================================================================
    // DIALOG 2: PENGATURAN & UJI COBA PENGINGAT PERGANTIAN / KURAS AIR
    // =========================================================================
    if (showWaterChangeSettingsDialog) {
        var tempInterval by remember { mutableStateOf(waterChangeIntervalDays.toString()) }
        var tempHour by remember { mutableStateOf(waterChangeHour) }
        val quickDays = listOf(1, 2, 3, 5, 7)

        AlertDialog(
            onDismissRequest = { showWaterChangeSettingsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Pengaturan Jadwal Kuras Air", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Atur berapa hari sekali air soliter harus diganti. Notifikasi otomatis akan muncul berkala di status bar HP Anda.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = "Pilih Cepat Frekuensi Kuras Air:", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickDays.forEach { days ->
                            val isSelected = tempInterval == days.toString()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) AccentBlueLight else CardBorder)
                                    .clickable { tempInterval = days.toString() }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$days Hari",
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tempInterval,
                            onValueChange = { tempInterval = it },
                            label = { Text("Interval (Hari)", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = AccentBlueLight,
                                unfocusedBorderColor = CardBorder
                            )
                        )
                        OutlinedTextField(
                            value = tempHour,
                            onValueChange = { tempHour = it },
                            label = { Text("Jam Notifikasi", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = AccentBlueLight,
                                unfocusedBorderColor = CardBorder
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tips Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F263E))
                            .border(1.dp, Color(0xFF1E466E), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "💡 Tips: Kuras 30%-50% air saja (jangan 100%). Selalu gunakan air yang sudah diendapkan dengan ekstrak ketapang.",
                            color = AccentCyan,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tombol Uji Coba Kuras Air Nyata Sekarang
                    Button(
                        onClick = {
                            val parsedDays = tempInterval.toIntOrNull() ?: 3
                            runWithNotificationPermission {
                                BettaNotificationHelper.sendWaterChangeNotification(
                                    context = context,
                                    intervalDays = parsedDays
                                )
                                Toast.makeText(context, "💧 Notifikasi pengingat kuras air berhasil dikirim ke status bar!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "💧 Uji Coba Notifikasi Sekarang", color = Color(0xFF041824), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedDays = tempInterval.toIntOrNull()?.coerceAtLeast(1) ?: 3
                        waterChangeIntervalDays = parsedDays
                        waterChangeHour = tempHour.ifBlank { "09:00" }
                        BettaNotificationHelper.saveWaterChangeConfig(
                            context = context,
                            config = BettaNotificationHelper.WaterChangeConfig(
                                enabled = notificationWaterChange,
                                intervalDays = waterChangeIntervalDays,
                                reminderHour = waterChangeHour
                            )
                        )
                        showWaterChangeSettingsDialog = false
                        Toast.makeText(context, "Jadwal kuras air disimpan & alarm otomatis aktif setiap $parsedDays hari!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlueLight)
                ) {
                    Text(text = "Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWaterChangeSettingsDialog = false }) {
                    Text(text = "Batal", color = TextSecondary)
                }
            },
            containerColor = CardDark,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // --- DIALOG EDIT NAMA AQUARIST ---
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = {
                Text(text = "Ubah Nama Aquarist", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("Nama Baru") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = AccentBlueLight,
                        unfocusedBorderColor = CardBorder
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tempName.isNotBlank()) {
                            BettaRepository.updateUsername(tempName)
                            Toast.makeText(context, "Nama berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        }
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlueLight)
                ) {
                    Text(text = "Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text(text = "Batal", color = TextSecondary)
                }
            },
            containerColor = CardDark,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // --- DIALOG KONFIRMASI RESET KOLEKSI ---
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(text = "Kosongkan Koleksi?", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Semua ikan di daftar koleksi dan wishlist Anda akan direset ke kondisi awal (kosong). Tindakan ini tidak dapat dibatalkan.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        BettaRepository.clearCollection()
                        showResetDialog = false
                        Toast.makeText(context, "Koleksi berhasil dikosongkan!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                ) {
                    Text(text = "Ya, Kosongkan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(text = "Batal", color = TextSecondary)
                }
            },
            containerColor = CardDark,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, color = TextSecondary, fontSize = 10.sp)
    }
}

@Composable
private fun PaddingColumn(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardDark)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = TextSecondary, fontSize = 11.sp)
        Text(text = value, color = valueColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun NotificationConfigRow(
    icon: ImageVector,
    label: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clickable { onOpenSettings() }
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF132840)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AccentCyan,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Tombol Setting Gear
        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Pengaturan",
                tint = AccentCyan,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentBlueLight,
                uncheckedTrackColor = CardBorder
            )
        )
    }
}
