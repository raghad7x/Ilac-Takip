package com.example.ilactakip.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dosage: String,
    val colorArgb: Long,
    val icon: String,
    val frequency: String,
    val times: List<String>,
    val daysOfWeek: List<Int>,
    val mealRelation: String,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis(),
    val stockCount: Int? = null,          // null = takip etme
    val lowStockThreshold: Int = 7        // kaç kalınca uyarsın
)