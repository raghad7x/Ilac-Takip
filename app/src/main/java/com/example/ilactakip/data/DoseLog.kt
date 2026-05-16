package com.example.ilactakip.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dose_logs")
data class DoseLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicineId: Int,
    val scheduledAt: Long,
    val status: String,
    val recordedAt: Long = System.currentTimeMillis()
)
