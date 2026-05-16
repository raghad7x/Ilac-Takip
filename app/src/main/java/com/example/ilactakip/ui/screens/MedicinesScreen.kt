package com.example.ilactakip.ui.screens

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ilactakip.ui.theme.Crimson
import com.example.ilactakip.ui.theme.Destructive
import com.example.ilactakip.ui.theme.Gold
import com.example.ilactakip.util.iconForName
import com.example.ilactakip.viewmodel.MainViewModel

@Composable
fun MedicinesScreen(viewModel: MainViewModel, onAdd: () -> Unit, onOpen: (Int) -> Unit) {
    val medicines by viewModel.medicines.collectAsStateWithLifecycle()

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue  = 0.8f,
        targetValue   = 1.05f,
        animationSpec = infiniteRepeatable(tween(1800, easing = EaseInOutSine), RepeatMode.Reverse),
        label         = "pulse"
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(
                Brush.radialGradient(
                    colors = listOf(Crimson.copy(alpha = 0.09f), Color.Transparent),
                    radius = 800f
                )
            )
    ) {
        // ── Başlık ─────────────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Crimson.copy(0.15f), MaterialTheme.colorScheme.background)
                    )
                )
                .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 24.dp)
        ) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column {
                    Text(
                        "İLAÇLARIM",
                        fontSize      = 28.sp,
                        fontWeight    = FontWeight.ExtraBold,
                        color         = Crimson,
                        letterSpacing = 2.sp
                    )
                    Text(
                        if (medicines.isEmpty()) "Henüz ilaç eklenmedi"
                        else "${medicines.size} ilaç kayıtlı",
                        fontSize = 13.sp,
                        color    = MaterialTheme.colorScheme.onSurface.copy(0.45f)
                    )
                }
                // Pulse ekle butonu
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size((50 * pulse).dp)
                            .background(Crimson.copy(0.12f * pulse), CircleShape)
                    )
                    Box(
                        Modifier
                            .size(46.dp)
                            .background(Crimson, CircleShape)
                            .clickable { onAdd() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Add, "Ekle", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }

        // ── Boş durum ──────────────────────────────────────────────
        if (medicines.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    Modifier.size(90.dp).background(Crimson.copy(0.10f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.MedicalServices, null, Modifier.size(44.dp), tint = Crimson)
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    "Henüz ilaç eklemediniz",
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Düzenli ilaçlarınızı takip etmek için\nilaç ekle butonuna basın.",
                    color     = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    fontSize  = 14.sp
                )
            }
        } else {
            // ── İlaç grid ──────────────────────────────────────────
            LazyVerticalGrid(
                columns               = GridCells.Fixed(2),
                contentPadding        = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement   = Arrangement.spacedBy(12.dp)
            ) {
                items(medicines, key = { it.id }) { med ->
                    val color = Color(med.colorArgb.toInt())
                    Card(
                        modifier = Modifier.clickable { onOpen(med.id) },
                        shape    = RoundedCornerShape(22.dp),
                        colors   = CardDefaults.cardColors(containerColor = color.copy(0.07f)),
                        border   = BorderStroke(1.dp, color.copy(0.28f))
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                Arrangement.SpaceBetween,
                                Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(46.dp)
                                        .background(color.copy(0.20f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        iconForName(med.icon), null,
                                        tint     = color,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Icon(
                                    Icons.Filled.ArrowForwardIos, null,
                                    tint     = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                med.name,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 15.sp,
                                color      = MaterialTheme.colorScheme.onSurface,
                                maxLines   = 1,
                                overflow   = TextOverflow.Ellipsis
                            )
                            if (med.dosage.isNotBlank()) {
                                Text(
                                    med.dosage,
                                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            // Sıklık chip
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(color.copy(0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    med.frequency,
                                    color      = color,
                                    fontSize   = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            // Stok göstergesi
                            med.stockCount?.let { stock ->
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        Modifier
                                            .size(6.dp)
                                            .background(
                                                if (stock <= med.lowStockThreshold) Destructive else Gold,
                                                CircleShape
                                            )
                                    )
                                    Text(
                                        "$stock tablet",
                                        fontSize = 11.sp,
                                        color    = if (stock <= med.lowStockThreshold) Destructive else Gold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}