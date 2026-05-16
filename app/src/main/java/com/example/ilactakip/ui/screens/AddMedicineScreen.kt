package com.example.ilactakip.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ilactakip.data.Medicine
import com.example.ilactakip.ui.theme.Crimson
import com.example.ilactakip.ui.theme.CrimsonLight
import com.example.ilactakip.ui.theme.Gold
import com.example.ilactakip.ui.theme.MedicineColors
import com.example.ilactakip.util.MedicineIcons
import com.example.ilactakip.util.iconForName
import com.example.ilactakip.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddMedicineScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context       = LocalContext.current
    var name          by remember { mutableStateOf("") }
    var dosage        by remember { mutableStateOf("") }
    var color         by remember { mutableStateOf(MedicineColors.first()) }
    var icon          by remember { mutableStateOf(MedicineIcons.first().first) }
    var frequency     by remember { mutableStateOf("Her gün") }
    var times         by remember { mutableStateOf(listOf("08:00")) }
    var days          by remember { mutableStateOf(listOf(1, 2, 3, 4, 5, 6, 7)) }
    var meal          by remember { mutableStateOf("Farketmez") }
    var notes         by remember { mutableStateOf("") }
    var stockCountStr by remember { mutableStateOf("") }
    var lowStockStr   by remember { mutableStateOf("5") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "İLAÇ EKLE",
                        fontWeight    = FontWeight.ExtraBold,
                        color         = Crimson,
                        letterSpacing = 1.5.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = Crimson)
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (name.isNotBlank()) {
                                viewModel.addMedicine(
                                    Medicine(
                                        name              = name.trim(),
                                        dosage            = dosage.trim(),
                                        colorArgb         = color.toArgb().toLong(),
                                        icon              = icon,
                                        frequency         = frequency,
                                        times             = times,
                                        daysOfWeek        = if (frequency == "Her gün") listOf(1,2,3,4,5,6,7) else days,
                                        mealRelation      = meal,
                                        notes             = notes.trim(),
                                        stockCount        = stockCountStr.toIntOrNull(),
                                        lowStockThreshold = lowStockStr.toIntOrNull() ?: 5
                                    )
                                )
                                onBack()
                            }
                        },
                        enabled = name.isNotBlank()
                    ) {
                        Text(
                            "KAYDET",
                            color         = if (name.isNotBlank()) Gold else Gold.copy(0.35f),
                            fontWeight    = FontWeight.ExtraBold,
                            fontSize      = 14.sp,
                            letterSpacing = 1.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .background(
                    Brush.radialGradient(
                        listOf(Crimson.copy(0.08f), Color.Transparent),
                        radius = 700f
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {

            // ── Önizleme kartı ──────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(24.dp),
                colors   = CardDefaults.cardColors(containerColor = color.copy(0.07f)),
                border   = BorderStroke(1.dp, color.copy(0.30f))
            ) {
                Column(
                    modifier            = Modifier.padding(28.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier            = Modifier
                            .size(76.dp)
                            .background(color.copy(0.20f), RoundedCornerShape(22.dp)),
                        contentAlignment    = Alignment.Center
                    ) {
                        Icon(iconForName(icon), null, tint = color, modifier = Modifier.size(38.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text       = name.ifBlank { "İlaç adı" },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize   = 20.sp,
                        color      = if (name.isBlank())
                            MaterialTheme.colorScheme.onSurface.copy(0.3f)
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                    if (dosage.isNotBlank()) {
                        Text(
                            dosage,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                    if (stockCountStr.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Gold.copy(0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "$stockCountStr tablet stok",
                                color      = Gold,
                                fontSize   = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // ── İlaç adı ────────────────────────────────────────────────
            FormSection("İLAÇ ADI") {
                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it },
                    placeholder   = { Text("Örn. Parol") },
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(16.dp),
                    colors        = crimsonFieldColors()
                )
            }

            // ── Dozaj ───────────────────────────────────────────────────
            FormSection("DOZAJ") {
                OutlinedTextField(
                    value         = dosage,
                    onValueChange = { dosage = it },
                    placeholder   = { Text("Örn. 1 tablet, 5 ml") },
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(16.dp),
                    colors        = crimsonFieldColors()
                )
            }

            // ── STOK BİLGİSİ ────────────────────────────────────────────
            FormSection("STOK BİLGİSİ") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Mevcut adet
                    Column(
                        modifier             = Modifier.weight(1f),
                        verticalArrangement  = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Mevcut Adet",
                            color    = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                        OutlinedTextField(
                            value           = stockCountStr,
                            onValueChange   = { v ->
                                if (v.all(Char::isDigit) && v.length <= 5) stockCountStr = v
                            },
                            placeholder     = { Text("Ör. 30") },
                            modifier        = Modifier.fillMaxWidth(),
                            shape           = RoundedCornerShape(16.dp),
                            colors          = crimsonFieldColors(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon     = {
                                Icon(
                                    Icons.Filled.Inventory2,
                                    contentDescription = null,
                                    tint     = Gold,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            singleLine = true
                        )
                    }
                    // Az stok uyarı limiti
                    Column(
                        modifier            = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Az Stok Uyarı Limiti",
                            color    = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                        OutlinedTextField(
                            value           = lowStockStr,
                            onValueChange   = { v ->
                                if (v.all(Char::isDigit) && v.length <= 3) lowStockStr = v
                            },
                            placeholder     = { Text("Ör. 5") },
                            modifier        = Modifier.fillMaxWidth(),
                            shape           = RoundedCornerShape(16.dp),
                            colors          = crimsonFieldColors(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine      = true
                        )
                    }
                }
            }

            // ── Renk ────────────────────────────────────────────────────
            FormSection("RENK") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MedicineColors.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(c)
                                .then(
                                    if (c == color)
                                        Modifier.border(3.dp, Gold, CircleShape)
                                    else Modifier
                                )
                                .clickable { color = c }
                        )
                    }
                }
            }

            // ── Simge ───────────────────────────────────────────────────
            FormSection("SİMGE") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement   = Arrangement.spacedBy(8.dp)
                ) {
                    MedicineIcons.forEach { (n, _) ->
                        val selected = n == icon
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(
                                    if (selected) Crimson.copy(0.20f)
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(14.dp)
                                )
                                .then(
                                    if (selected)
                                        Modifier.border(1.dp, Crimson.copy(0.50f), RoundedCornerShape(14.dp))
                                    else Modifier
                                )
                                .clickable { icon = n },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                iconForName(n), null,
                                tint     = if (selected) Crimson
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // ── Sıklık ──────────────────────────────────────────────────
            FormSection("SIKLIK") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement   = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Her gün", "Haftanın günleri", "İhtiyaç duyunca").forEach { f ->
                        FilterChip(
                            selected = frequency == f,
                            onClick  = { frequency = f },
                            label    = {
                                Text(
                                    f,
                                    fontWeight = if (frequency == f) FontWeight.Bold
                                    else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Crimson.copy(0.15f),
                                selectedLabelColor     = Crimson
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled             = true,
                                selected            = frequency == f,
                                selectedBorderColor = Crimson.copy(0.40f),
                                selectedBorderWidth = 1.dp
                            )
                        )
                    }
                }
            }

            // ── Gün seçimi (sıklık "Haftanın günleri" ise) ─────────────
            if (frequency == "Haftanın günleri") {
                FormSection("GÜNLER") {
                    val labels = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(8.dp)
                    ) {
                        labels.forEachIndexed { i, lbl ->
                            val dayNum   = i + 1
                            val selected = days.contains(dayNum)
                            FilterChip(
                                selected = selected,
                                onClick  = {
                                    days = if (selected) days - dayNum else days + dayNum
                                },
                                label = {
                                    Text(
                                        lbl,
                                        fontWeight = if (selected) FontWeight.Bold
                                        else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Gold.copy(0.15f),
                                    selectedLabelColor     = Gold
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled             = true,
                                    selected            = selected,
                                    selectedBorderColor = Gold.copy(0.40f),
                                    selectedBorderWidth = 1.dp
                                )
                            )
                        }
                    }
                }
            }

            // ── Saat seçimi ─────────────────────────────────────────────
            FormSection("HATIRLATMA SAATLERİ") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    times.forEachIndexed { idx, t ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val h = t.split(":").getOrNull(0)?.toIntOrNull() ?: 8
                                    val m = t.split(":").getOrNull(1)?.toIntOrNull() ?: 0
                                    TimePickerDialog(context, { _, hh, mm ->
                                        times = times.toMutableList()
                                            .also { it[idx] = "%02d:%02d".format(hh, mm) }
                                    }, h, m, true).show()
                                },
                            shape  = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, Crimson.copy(0.18f))
                        ) {
                            Row(
                                modifier             = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment    = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Schedule, null,
                                        tint     = Gold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        t,
                                        fontWeight = FontWeight.Bold,
                                        fontSize   = 16.sp,
                                        color      = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (times.size > 1) {
                                    IconButton(
                                        onClick  = { times = times - t },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete, null,
                                            tint     = Crimson.copy(0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick  = { times = times + "08:00" },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AddCircle, null, tint = Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Saat Ekle", color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ── Yemek ilişkisi ──────────────────────────────────────────
            FormSection("YEMEK İLİŞKİSİ") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement   = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Farketmez", "Aç karnına", "Tok karnına", "Yemekle").forEach { m ->
                        FilterChip(
                            selected = meal == m,
                            onClick  = { meal = m },
                            label    = {
                                Text(
                                    m,
                                    fontWeight = if (meal == m) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonLight.copy(0.12f),
                                selectedLabelColor     = CrimsonLight
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled             = true,
                                selected            = meal == m,
                                selectedBorderColor = CrimsonLight.copy(0.35f),
                                selectedBorderWidth = 1.dp
                            )
                        )
                    }
                }
            }

            // ── Notlar ──────────────────────────────────────────────────
            FormSection("NOTLAR (İSTEĞE BAĞLI)") {
                OutlinedTextField(
                    value         = notes,
                    onValueChange = { notes = it },
                    placeholder   = { Text("Ek bilgi veya hatırlatma...") },
                    modifier      = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape         = RoundedCornerShape(16.dp),
                    colors        = crimsonFieldColors(),
                    maxLines      = 4
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ── Yardımcı composable'lar ────────────────────────────────────────────────

@Composable
private fun FormSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            title,
            color         = Gold,
            fontSize      = 11.sp,
            fontWeight    = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp
        )
        content()
    }
}

@Composable
private fun crimsonFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = Crimson,
    focusedLabelColor    = Crimson,
    cursorColor          = Crimson,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline
)