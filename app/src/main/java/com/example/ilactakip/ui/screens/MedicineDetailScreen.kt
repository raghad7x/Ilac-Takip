package com.example.ilactakip.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ilactakip.data.Medicine
import com.example.ilactakip.ui.theme.Crimson
import com.example.ilactakip.ui.theme.Destructive
import com.example.ilactakip.ui.theme.Gold
import com.example.ilactakip.ui.theme.Success
import com.example.ilactakip.util.iconForName
import com.example.ilactakip.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(viewModel: MainViewModel, id: Int, onBack: () -> Unit) {
    var medicine   by remember { mutableStateOf<Medicine?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(id) { medicine = viewModel.getMedicine(id) }

    val med = medicine

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        med?.name?.uppercase() ?: "İLAÇ",
                        fontWeight    = FontWeight.ExtraBold,
                        color         = Crimson,
                        letterSpacing = 1.sp,
                        fontSize      = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = Crimson)
                    }
                },
                actions = {
                    if (med != null) {
                        IconButton(onClick = { showDelete = true }) {
                            Icon(Icons.Filled.Delete, "Sil", tint = Destructive)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (med == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Crimson)
            }
        } else {
            val color      = Color(med.colorArgb.toInt())
            val dayLabels  = listOf("Pzt","Sal","Çar","Per","Cum","Cmt","Paz")
            val daysText   = if (med.daysOfWeek.size == 7) "Her gün"
            else med.daysOfWeek.map { dayLabels.getOrElse(it - 1) { "?" } }.joinToString(", ")

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
                    .background(
                        Brush.radialGradient(listOf(color.copy(0.09f), Color.Transparent), radius = 700f)
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // ── Ana ilaç kartı ──────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(28.dp),
                    colors   = CardDefaults.cardColors(containerColor = color.copy(0.08f)),
                    border   = BorderStroke(1.dp, color.copy(0.30f))
                ) {
                    Column(
                        Modifier.padding(28.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(84.dp)
                                .background(color.copy(0.20f), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(iconForName(med.icon), null,
                                tint     = color,
                                modifier = Modifier.size(42.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(med.name,
                            fontSize   = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = MaterialTheme.colorScheme.onSurface)
                        if (med.dosage.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(med.dosage,
                                fontSize = 15.sp,
                                color    = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(16.dp))
                        // Sıklık chip
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(color.copy(0.15f))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(med.frequency,
                                color      = color,
                                fontWeight = FontWeight.Bold,
                                fontSize   = 13.sp)
                        }
                    }
                }

                // ── Detay bilgileri ─────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(22.dp),
                    colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border   = BorderStroke(1.dp, Crimson.copy(0.15f))
                ) {
                    Column(Modifier.padding(4.dp)) {
                        DetailRow(Icons.Filled.AccessTime, "Saatler", med.times.joinToString("  •  "), Gold)
                        DetailDivider()
                        DetailRow(Icons.Filled.Refresh, "Günler", daysText, Crimson)
                        if (med.mealRelation.isNotBlank() && med.mealRelation != "Farketmez") {
                            DetailDivider()
                            DetailRow(Icons.Filled.LocalDining, "Yemek", med.mealRelation, Success)
                        }
                        if (med.notes.isNotBlank()) {
                            DetailDivider()
                            DetailRow(Icons.Filled.Notes, "Notlar", med.notes,
                                MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // ── Stok kartı ──────────────────────────────────────
                med.stockCount?.let { stock ->
                    val stockColor = if (stock <= med.lowStockThreshold) Destructive else Gold
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(22.dp),
                        colors   = CardDefaults.cardColors(containerColor = stockColor.copy(0.07f)),
                        border   = BorderStroke(1.dp, stockColor.copy(0.25f))
                    ) {
                        Row(
                            Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(44.dp).background(stockColor.copy(0.18f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Inventory2, null,
                                    tint     = stockColor,
                                    modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text("Mevcut Stok",
                                    color      = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize   = 12.sp,
                                    fontWeight = FontWeight.SemiBold)
                                Text("$stock tablet",
                                    fontSize   = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color      = stockColor)
                                if (stock <= med.lowStockThreshold)
                                    Text("⚠ Stok azalıyor, yenileme zamanı",
                                        color    = Destructive.copy(0.8f),
                                        fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // ── Silme onayı ────────────────────────────────────────────────
    if (showDelete && med != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title   = {
                Text("İlacı Sil",
                    color      = Destructive,
                    fontWeight = FontWeight.Bold)
            },
            text    = {
                Text("\"${med.name}\" ilacını ve tüm kayıtlarını silmek istediğinize emin misiniz?")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteMedicine(med)
                    showDelete = false
                    onBack()
                }) {
                    Text("Sil", color = Destructive, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("İptal") }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String, iconTint: Color) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier.size(36.dp).background(iconTint.copy(0.14f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label,
                color         = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize      = 11.sp,
                fontWeight    = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp)
            Spacer(Modifier.height(3.dp))
            Text(value,
                color      = MaterialTheme.colorScheme.onSurface,
                fontSize   = 15.sp,
                fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DetailDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(0.25f))
    )
}