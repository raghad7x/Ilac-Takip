package com.example.ilactakip.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

val MedicineIcons: List<Pair<String, ImageVector>> = listOf(
    "Medication" to Icons.Filled.Medication,
    "MedicalServices" to Icons.Filled.MedicalServices,
    "Vaccines" to Icons.Filled.Vaccines,
    "WaterDrop" to Icons.Filled.WaterDrop,
    "LocalPharmacy" to Icons.Filled.LocalPharmacy,
    "Healing" to Icons.Filled.Healing,
    "Spa" to Icons.Filled.Spa,
    "Favorite" to Icons.Filled.Favorite,
)

fun iconForName(name: String): ImageVector =
    MedicineIcons.firstOrNull { it.first == name }?.second ?: Icons.Filled.Medication
