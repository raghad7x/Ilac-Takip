package com.example.ilactakip.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseLogDao {
    @Query("SELECT * FROM dose_logs ORDER BY scheduledAt DESC")
    fun getAll(): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs WHERE medicineId = :medicineId")
    fun getByMedicine(medicineId: Int): Flow<List<DoseLog>>

    @Insert suspend fun insert(log: DoseLog): Long
    @Query("DELETE FROM dose_logs WHERE medicineId = :medicineId")
    suspend fun deleteByMedicine(medicineId: Int)
    @Query("DELETE FROM dose_logs") suspend fun deleteAll()
}
