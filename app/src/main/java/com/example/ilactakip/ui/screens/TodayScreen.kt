package com.example.ilactakip.ui.screens

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ilactakip.data.Medicine
import com.example.ilactakip.ui.theme.Crimson
import com.example.ilactakip.ui.theme.CrimsonLight
import com.example.ilactakip.ui.theme.Destructive
import com.example.ilactakip.ui.theme.Gold
import com.example.ilactakip.ui.theme.GoldLight
import com.example.ilactakip.ui.theme.Success
import com.example.ilactakip.util.iconForName
import com.example.ilactakip.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class TodayDose(val medicine: Medicine, val scheduledAt: Long, val status: String)

private fun isoDay(date: Date): Int {
    val cal = Calendar.getInstance().apply { time = date }
    return if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) 7
    else cal.get(Calendar.DAY_OF_WEEK) - 1
}

private fun greetingFor(date: Date): String {
    val h = Calendar.getInstance().apply { time = date }.get(Calendar.HOUR_OF_DAY)
    return when { h < 12 -> "Günaydın"; h < 18 -> "İyi Günler"; else -> "İyi Akşamlar" }
}

@Composable
fun TodayScreen(viewModel: MainViewModel, onAdd: () -> Unit) {
    val medicines        by viewModel.medicines.collectAsStateWithLifecycle()
    val logs             by viewModel.logs.collectAsStateWithLifecycle()
    val lowStock         by viewModel.lowStockMedicines.collectAsStateWithLifecycle()
    val today            = remember { Date() }
    val dayOfWeek        = remember { isoDay(today) }
    val dateFmt          = remember { SimpleDateFormat("d MMMM  •  EEEE", Locale("tr", "TR")) }

    val todayDoses: List<TodayDose> = remember(medicines, logs) {
        val list = mutableListOf<TodayDose>()
        medicines.forEach { med ->
            if (med.daysOfWeek.contains(dayOfWeek)) {
                med.times.forEach { t ->
                    val parts = t.split(":")
                    if (parts.size == 2) {
                        val cal = Calendar.getInstance().apply {
                            time = today
                            set(Calendar.HOUR_OF_DAY, parts[0].toIntOrNull() ?: 0)
                            set(Calendar.MINUTE, parts[1].toIntOrNull() ?: 0)
                            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        }
                        val ts  = cal.timeInMillis
                        val log = logs.firstOrNull { it.medicineId == med.id && it.scheduledAt == ts }
                        list += TodayDose(med, ts, log?.status ?: "pending")
                    }
                }
            }
        }
        list.sortedBy { it.scheduledAt }
    }

    val taken  = todayDoses.count { it.status == "taken" }
    val total  = todayDoses.size

    // Pulse animasyonu
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue  = 0.85f, targetValue = 1.10f,
        animationSpec = infiniteRepeatable(tween(1600, easing = EaseInOutSine), RepeatMode.Reverse),
        label         = "pulse"
    )

    // Progress ring animasyonu
    var ringTarget by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(taken, total) { ringTarget = if (total == 0) 0f else taken.toFloat() / total }
    val ringProgress by animateFloatAsState(ringTarget, tween(1200), label = "ring")

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(
                Brush.radialGradient(
                    colors = listOf(Crimson.copy(alpha = 0.10f), Color.Transparent),
                    radius = 900f
                )
            )
            .verticalScroll(rememberScrollState())
    ) {
        // ── Başlık bölgesi ─────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Crimson.copy(0.16f), MaterialTheme.colorScheme.background)
                    )
                )
                .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 28.dp)
        ) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Top) {
                Column {
                    Text(
                        "İLAÇ TAKİP",
                        fontSize     = 30.sp,
                        fontWeight   = FontWeight.ExtraBold,
                        color        = Crimson,
                        letterSpacing = 3.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        dateFmt.format(today),
                        fontSize = 13.sp,
                        color    = MaterialTheme.colorScheme.onSurface.copy(0.45f)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        greetingFor(today),
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = MaterialTheme.colorScheme.onBackground.copy(0.8f)
                    )
                }
                // Küçük uyum rozeti
                Box(
                    Modifier
                        .size(56.dp)
                        .drawBehind {
                            val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(Crimson.copy(0.2f), -90f, 360f, false, style = stroke)
                            drawArc(Gold, -90f, 360f * ringProgress, false, style = stroke)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (total > 0) "$taken/$total" else "—",
                        color      = Gold,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 13.sp
                    )
                }
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {

            // ── Ana durum kartı ─────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(24.dp),
                colors   = CardDefaults.cardColors(containerColor = Crimson.copy(0.08f)),
                border   = BorderStroke(1.dp, Crimson.copy(0.25f))
            ) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Pulse çemberi + ikon
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .size((60 * pulse).dp)
                                .background(Crimson.copy(0.10f * pulse), CircleShape)
                        )
                        Box(
                            Modifier.size(54.dp).background(Crimson.copy(0.22f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.LocalHospital, null,
                                tint     = Crimson,
                                modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(Modifier.width(18.dp))
                    Column {
                        Text(
                            if (total == 0) "Bugün ilaç yok"
                            else if (taken == total) "Hepsi tamamlandı! ✓"
                            else "$taken / $total doz tamamlandı",
                            fontSize   = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Crimson
                        )
                        Text(
                            if (total == 0) "Yeni ilaç ekleyebilirsiniz"
                            else "${total - taken} doz bekliyor",
                            fontSize = 13.sp,
                            color    = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusChip(
                                text  = if (taken == total && total > 0) "Tamamlandı" else "$taken Alındı",
                                color = if (taken == total && total > 0) Gold else Success
                            )
                            if (total - taken > 0)
                                StatusChip("${total - taken} Bekliyor", Crimson)
                        }
                    }
                }
            }

            // ── Stok uyarısı ────────────────────────────────────────
            if (lowStock.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(20.dp),
                    colors   = CardDefaults.cardColors(containerColor = Gold.copy(0.08f)),
                    border   = BorderStroke(1.dp, Gold.copy(0.30f))
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            Modifier.size(36.dp)
                                .background(Gold.copy(0.15f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Filled.Warning, null, tint = Gold, modifier = Modifier.size(18.dp)) }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Stok Uyarısı",
                                fontWeight = FontWeight.Bold, color = Gold, fontSize = 14.sp)
                            lowStock.forEach { med ->
                                Text("• ${med.name}: ${med.stockCount ?: 0} tablet",
                                    color = MaterialTheme.colorScheme.onSurface.copy(0.7f), fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Doz listesi başlığı ─────────────────────────────────
            if (todayDoses.isNotEmpty()) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Bugünkü Dozlar",
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onBackground)
                    StatusChip("$total doz", Crimson)
                }
                Spacer(Modifier.height(12.dp))
            }

            // ── Doz kartları ────────────────────────────────────────
            if (todayDoses.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(80.dp)
                            .background(Crimson.copy(0.10f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.MedicalServices, null,
                            Modifier.size(40.dp), tint = Crimson)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Bugün için ilaç eklenmemiş",
                        fontSize   = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(8.dp))
                    Text("Düzenli ilaç takibi için aşağıdaki butona basın.",
                        color     = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        fontSize  = 14.sp)
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = onAdd,
                        shape   = RoundedCornerShape(16.dp),
                        colors  = ButtonDefaults.buttonColors(containerColor = Crimson)
                    ) {
                        Icon(Icons.Filled.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("İlaç Ekle", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                todayDoses.forEach { dose ->
                    DoseCard(
                        dose   = dose,
                        onTake = { viewModel.markTaken(dose.medicine.id, dose.scheduledAt) },
                        onMiss = { viewModel.markMissed(dose.medicine.id, dose.scheduledAt) }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatusChip(text: String, color: Color) {
    Surface(
        shape  = RoundedCornerShape(8.dp),
        color  = color.copy(0.12f),
        border = BorderStroke(1.dp, color.copy(0.30f))
    ) {
        Text(text,
            fontSize   = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color      = color,
            modifier   = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

@Composable
private fun DoseCard(dose: TodayDose, onTake: () -> Unit, onMiss: () -> Unit) {
    val isTaken  = dose.status == "taken"
    val isMissed = dose.status == "missed"
    val timeFmt  = remember { SimpleDateFormat("HH:mm", Locale("tr", "TR")) }
    val medColor = Color(dose.medicine.colorArgb.toInt())
    val cardColor = when {
        isTaken  -> Success.copy(0.06f)
        isMissed -> Destructive.copy(0.06f)
        else     -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isTaken  -> Success.copy(0.25f)
        isMissed -> Destructive.copy(0.20f)
        else     -> MaterialTheme.colorScheme.outline
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = cardColor),
        border   = BorderStroke(1.dp, borderColor)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Saat
            Text(
                timeFmt.format(Date(dose.scheduledAt)),
                fontWeight = FontWeight.Bold,
                fontSize   = 16.sp,
                color      = if (isTaken || isMissed)
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f)
                else Gold,
                modifier   = Modifier.width(54.dp)
            )
            // İlaç ikonu
            Box(
                Modifier.size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(medColor.copy(if (isTaken || isMissed) 0.07f else 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(iconForName(dose.medicine.icon), null,
                    tint     = medColor.copy(if (isTaken || isMissed) 0.4f else 1f),
                    modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            // İsim + dozaj
            Column(Modifier.weight(1f)) {
                Text(
                    dose.medicine.name,
                    fontWeight      = FontWeight.SemiBold,
                    fontSize        = 15.sp,
                    color           = MaterialTheme.colorScheme.onSurface.copy(if (isTaken || isMissed) 0.45f else 1f),
                    textDecoration  = if (isTaken) TextDecoration.LineThrough else TextDecoration.None
                )
                if (dose.medicine.dosage.isNotBlank())
                    Text(dose.medicine.dosage,
                        fontSize = 13.sp,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant.copy(if (isTaken || isMissed) 0.5f else 1f))
            }
            // Durum / butonlar
            when {
                isTaken  -> Icon(Icons.Filled.CheckCircle, null,
                    tint = Success, modifier = Modifier.size(28.dp))
                isMissed -> Icon(Icons.Filled.Cancel, null,
                    tint = Destructive.copy(0.6f), modifier = Modifier.size(28.dp))
                else -> Row {
                    IconButton(onClick = onMiss, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Filled.Close, "Atla",
                            tint = Destructive, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        Modifier.size(40.dp)
                            .background(Crimson, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = onTake, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Filled.Check, "Aldım",
                                tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}