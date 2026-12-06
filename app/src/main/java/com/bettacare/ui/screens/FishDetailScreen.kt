package com.bettacare.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bettacare.data.repository.BettaRepository
import com.bettacare.telemetry.BettaTelemetry
import com.bettacare.ui.theme.*

@Composable
fun FishDetailScreen(
    fishId: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val fishList by BettaRepository.fishList.collectAsState()
    val fish = fishList.find { it.id == fishId } ?: fishList.first()
    val scrollState = rememberScrollState()

    LaunchedEffect(fish.id) {
        BettaTelemetry.logFishDetailViewed(fish.id, fish.name, fish.category, fish.grade)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(bottom = 90.dp)
        ) {
            // --- TOP APP BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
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
                    Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                }

                Text(
                    text = "Detail Cupang",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Cupang ${fish.name} (${fish.category}) — pH Ideal ${fish.phIdeal}, Suhu ${fish.tempIdeal}. Dipantau via aplikasi BettaCare."
                                )
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Bagikan Info Cupang"))
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(CardDark, CircleShape)
                            .border(1.dp, CardBorder, CircleShape)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Bagikan", tint = TextPrimary)
                    }

                    IconButton(
                        onClick = {
                            val newFav = !fish.isFavorite
                            BettaRepository.toggleFavorite(fish.id)
                            BettaTelemetry.logFavoriteToggled(fish.id, fish.name, newFav)
                            Toast.makeText(
                                context,
                                if (newFav) "Ditambahkan ke Wishlist" else "Dihapus dari Wishlist",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(CardDark, CircleShape)
                            .border(1.dp, CardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (fish.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = if (fish.isFavorite) AccentRed else TextPrimary
                        )
                    }
                }
            }

            // --- HERO IMAGE BANNER ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .height(250.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0A121E))
                    .border(1.dp, CardBorder, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (fish.imageRes != null) {
                    Image(
                        painter = painterResource(id = fish.imageRes),
                        contentDescription = fish.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(text = "🐠", fontSize = 90.sp)
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xCC000000))
                        .border(1.dp, AccentCyan, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "✓ Standar IBC",
                        color = AccentCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- HEADER & TAGS ---
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = fish.name,
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                if (fish.scientificName.isNotBlank()) {
                    Text(
                        text = fish.scientificName,
                        color = AccentBlueLight,
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF13362A))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = fish.grade, color = AccentGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF122842))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = fish.category, color = AccentBlueLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF281C38))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = fish.difficulty, color = Color(0xFFC084FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF16253A))
                            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = fish.volumeReq,
                            color = AccentCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- IDEAL WATER PARAMETERS ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = "Kebutuhan Parameter Soliter",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ParamPill(modifier = Modifier.weight(1f), label = "pH Ideal", value = fish.phIdeal)
                        ParamPill(modifier = Modifier.weight(1f), label = "Suhu Ideal", value = fish.tempIdeal)
                        ParamPill(modifier = Modifier.weight(1f), label = "Volume", value = fish.volumeReq)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- INFORMATIONAL CARDS ---
            DetailCard(
                icon = "🧬",
                title = "Asal Usul & Karakter Galur",
                desc = fish.originDesc
            )

            DetailCard(
                icon = "📐",
                title = "Ciri Fisik & Bentuk Sirip (${fish.category})",
                desc = fish.physicalTraits
            )

            DetailCard(
                icon = "🎨",
                title = "Corak & Pola Warna",
                desc = fish.colorPattern
            )

            DetailCard(
                icon = "⚡",
                title = "Karakter & Temperamen",
                desc = fish.temperament
            )

            // Genetic & Diet Info Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E2818))
                    .border(1.dp, AccentGreen.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = "🌿 REKOMENDASI PAKAN & GENETIKA",
                        color = AccentGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pakan Anjuran: ${fish.dietIdeal}\n${fish.geneticDiagnosis}",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- STICKY BOTTOM BAR ---
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(CardDark)
                .border(1.dp, CardBorder, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val newFav = !fish.isFavorite
                    BettaRepository.toggleFavorite(fish.id)
                    BettaTelemetry.logFavoriteToggled(fish.id, fish.name, newFav)
                    Toast.makeText(
                        context,
                        if (newFav) "Ditambahkan ke Wishlist" else "Dihapus dari Wishlist",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = if (fish.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorit",
                    tint = if (fish.isFavorite) AccentRed else TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Button(
                onClick = {
                    if (fish.inCollection) {
                        BettaRepository.removeFromCollection(fish.id)
                        Toast.makeText(context, "${fish.name} dihapus dari koleksi Anda.", Toast.LENGTH_SHORT).show()
                    } else {
                        BettaRepository.addToCollection(fish.id)
                        Toast.makeText(context, "${fish.name} berhasil ditambahkan ke koleksi Anda!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (fish.inCollection) Color(0xFF103626) else AccentBlueLight
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (fish.inCollection) "✓ Tersimpan di Koleksi (Ketuk Lepas)" else "+ Tambahkan ke Koleksi",
                    color = if (fish.inCollection) AccentGreen else Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ParamPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgDark)
            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Column {
            Text(text = label, color = TextSecondary, fontSize = 9.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = AccentBlueLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DetailCard(icon: String, title: String, desc: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = icon, fontSize = 15.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = desc,
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}
