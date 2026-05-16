package com.example.ilactakip.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines")
    suspend fun getAllOnce(): List<Medicine>

    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getById(id: Int): Medicine?

    @Insert suspend fun insert(medicine: Medicine): Long
    @Update suspend fun update(medicine: Medicine)
    @Delete suspend fun delete(medicine: Medicine)
    @Query("DELETE FROM medicines") suspend fun deleteAll()

    @Query("UPDATE medicines SET stockCount = :count WHERE id = :id")
    suspend fun updateStock(id: Int, count: Int?)
}