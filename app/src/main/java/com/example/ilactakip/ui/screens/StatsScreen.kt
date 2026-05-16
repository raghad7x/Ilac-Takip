package com.example.ilactakip.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ilactakip.ui.theme.Crimson
import com.example.ilactakip.ui.theme.CrimsonLight
import com.example.ilactakip.ui.theme.Destructive
import com.example.ilactakip.ui.theme.Gold
import com.example.ilactakip.ui.theme.Success
import com.example.ilactakip.viewmodel.MainViewModel

@Composable
fun StatsScreen(viewModel: MainViewModel) {
    val logs   by viewModel.logs.collectAsStateWithLifecycle()
    val taken  = logs.count { it.status == "taken" }
    val missed = logs.count { it.status == "missed" }
    val total  = taken + missed
    val rate   = if (total == 0) 0 else taken * 100 / total

    var ringTarget by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(rate) { ringTarget = rate / 100f }
    val ringAnim by animateFloatAsState(ringTarget, tween(1400), label = "ring")

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(
                Brush.radialGradient(
                    colors = listOf(Gold.copy(alpha = 0.07f), Color.Transparent),
                    radius = 850f
                )
            )
            .verticalScroll(rememberScrollState())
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
                        "İSTATİSTİK",
                        fontSize      = 28.sp,
                        fontWeight    = FontWeight.ExtraBold,
                        color         = Crimson,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "Uyum geçmişiniz",
                        fontSize = 13.sp,
                        color    = MaterialTheme.colorScheme.onSurface.copy(0.45f)
                    )
                }
                Box(
                    Modifier
                        .size(38.dp)
                        .background(Gold.copy(0.15f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.TrendingUp, null, tint = Gold, modifier = Modifier.size(20.dp))
                }
            }
        }

        Column(
            Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // ── Büyük uyum halkası ──────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(28.dp),
                colors   = CardDefaults.cardColors(containerColor = Crimson.copy(0.06f)),
                border   = BorderStroke(1.dp, Crimson.copy(0.22f))
            ) {
                Column(
                    Modifier.padding(28.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Genel Uyum",
                        color      = MaterialTheme.colorScheme.onSurface.copy(0.55f),
                        fontSize   = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(22.dp))

                    Box(
                        Modifier
                            .size(174.dp)
                            .drawBehind {
                                val stroke = Stroke(13.dp.toPx(), cap = StrokeCap.Round)
                                // Arka iz
                                drawArc(Crimson.copy(0.12f), -90f, 360f, false, style = stroke)
                                // Dolgu — sweep gradient (bordo → crimson → gold)
                                if (ringAnim > 0f) {
                                    drawArc(
                                        brush      = Brush.sweepGradient(
                                            listOf(CrimsonLight, Crimson, Gold, Gold)
                                        ),
                                        startAngle = -90f,
                                        sweepAngle = 360f * ringAnim,
                                        useCenter  = false,
                                        style      = stroke
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$rate%",
                                fontSize   = 46.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color      = if (rate >= 80) Gold else Crimson
                            )
                            Text(
                                "uyum",
                                fontSize = 13.sp,
                                color    = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                            )
                        }
                    }

                    if (rate >= 80 && total > 0) {
                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.EmojiEvents, null,
                                tint     = Gold,
                                modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Mükemmel performans!",
                                color      = Gold,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 14.sp
                            )
                        }
                    } else if (total == 0) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Henüz kayıt bulunmuyor",
                            color    = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // ── İki mini kart ───────────────────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniStatCard(
                    modifier = Modifier.weight(1f),
                    icon     = Icons.Filled.CheckCircle,
                    color    = Success,
                    value    = "$taken",
                    label    = "Alınan Doz"
                )
                MiniStatCard(
                    modifier = Modifier.weight(1f),
                    icon     = Icons.Filled.Cancel,
                    color    = Destructive,
                    value    = "$missed",
                    label    = "Kaçırılan"
                )
            }

            // ── Dağılım çubukları ───────────────────────────────────
            if (total > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(22.dp),
                    colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Dağılım",
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.onSurface
                        )
                        AnimBar("Alınan",    taken,  total, Success)
                        AnimBar("Kaçırılan", missed, total, Destructive)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MiniStatCard(
    modifier : Modifier,
    icon     : ImageVector,
    color    : Color,
    value    : String,
    label    : String
) {
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = color.copy(0.08f)),
        border   = BorderStroke(1.dp, color.copy(0.25f))
    ) {
        Column(Modifier.padding(18.dp)) {
            Box(
                Modifier.size(38.dp).background(color.copy(0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AnimBar(label: String, value: Int, total: Int, color: Color) {
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(value, total) { target = if (total == 0) 0f else value.toFloat() / total }
    val anim by animateFloatAsState(target, tween(900), label = "bar")

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(label,
                color      = MaterialTheme.colorScheme.onSurface,
                fontSize   = 13.sp,
                fontWeight = FontWeight.Medium)
            Text("$value / $total",
                color    = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color.copy(0.15f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(anim)
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}