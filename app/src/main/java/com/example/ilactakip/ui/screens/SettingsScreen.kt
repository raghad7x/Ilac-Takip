package com.example.ilactakip.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ilactakip.ui.theme.Crimson
import com.example.ilactakip.ui.theme.Destructive
import com.example.ilactakip.ui.theme.Gold
import com.example.ilactakip.ui.theme.ThemeMode
import com.example.ilactakip.viewmodel.MainViewModel

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val theme by viewModel.themeMode.collectAsStateWithLifecycle()
    var showConfirm by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(
                Brush.radialGradient(
                    colors = listOf(Crimson.copy(0.08f), Color.Transparent),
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
            Column {
                Text(
                    "AYARLAR",
                    fontSize      = 28.sp,
                    fontWeight    = FontWeight.ExtraBold,
                    color         = Crimson,
                    letterSpacing = 2.sp
                )
                Text(
                    "Görünüm ve veri tercihleri",
                    fontSize = 13.sp,
                    color    = MaterialTheme.colorScheme.onSurface.copy(0.45f)
                )
            }
        }

        Column(
            Modifier
                .padding(horizontal = 20.dp)
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SectionLabel("GÖRÜNÜM")

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(22.dp),
                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border   = BorderStroke(1.dp, Crimson.copy(0.18f))
            ) {
                Column {
                    ThemeRow(
                        icon     = Icons.Filled.LightMode,
                        label    = "Açık Tema",
                        selected = theme == ThemeMode.LIGHT,
                        onClick  = { viewModel.setTheme(ThemeMode.LIGHT) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(0.25f))
                    ThemeRow(
                        icon     = Icons.Filled.DarkMode,
                        label    = "Koyu Tema",
                        selected = theme == ThemeMode.DARK,
                        onClick  = { viewModel.setTheme(ThemeMode.DARK) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(0.25f))
                    ThemeRow(
                        icon     = Icons.Filled.PhoneAndroid,
                        label    = "Sistem Teması",
                        selected = theme == ThemeMode.SYSTEM,
                        onClick  = { viewModel.setTheme(ThemeMode.SYSTEM) }
                    )
                }
            }

            SectionLabel("VERİ YÖNETİMİ")

            Card(
                modifier = Modifier.fillMaxWidth().clickable { showConfirm = true },
                shape    = RoundedCornerShape(22.dp),
                colors   = CardDefaults.cardColors(containerColor = Destructive.copy(0.06f)),
                border   = BorderStroke(1.dp, Destructive.copy(0.22f))
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp).background(Destructive.copy(0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Delete, null,
                            tint     = Destructive,
                            modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Tüm Verileri Sil",
                            color      = Destructive,
                            fontWeight = FontWeight.Bold)
                        Text("İlaçlar ve geçmiş kalıcı olarak silinir",
                            color    = Destructive.copy(0.65f),
                            fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.weight(1f))
        }

        Text(
            "İlaç Takip v2.0  •  Bordo Edition",
            fontSize  = 12.sp,
            color     = Crimson.copy(0.4f),
            modifier  = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            textAlign = TextAlign.Center
        )
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title   = {
                Text("Tüm Verileri Sil",
                    color      = Destructive,
                    fontWeight = FontWeight.Bold)
            },
            text    = {
                Text("Tüm ilaçlarınız ve geçmişiniz kalıcı olarak silinecek. Bu işlem geri alınamaz.")
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearAllData(); showConfirm = false }) {
                    Text("Sil", color = Destructive, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("İptal") }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color         = Gold,
        fontSize      = 11.sp,
        fontWeight    = FontWeight.ExtraBold,
        letterSpacing = 1.5.sp,
        modifier      = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun ThemeRow(
    icon     : ImageVector,
    label    : String,
    selected : Boolean,
    onClick  : () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .background(
                    if (selected) Crimson.copy(0.18f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, null,
                tint     = if (selected) Crimson
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            label,
            Modifier.weight(1f),
            color      = if (selected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
        if (selected) {
            Icon(Icons.Filled.Check, null,
                tint     = Crimson,
                modifier = Modifier.size(20.dp))
        }
    }
}