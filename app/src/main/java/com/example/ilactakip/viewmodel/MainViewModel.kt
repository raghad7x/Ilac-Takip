package com.example.ilactakip.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ilactakip.data.AppDatabase
import com.example.ilactakip.data.DoseLog
import com.example.ilactakip.data.Medicine
import com.example.ilactakip.data.SettingsRepository
import com.example.ilactakip.notification.ReminderScheduler
import com.example.ilactakip.ui.theme.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)
    private val medicineDao = db.medicineDao()
    private val doseLogDao = db.doseLogDao()
    private val settings = SettingsRepository(app)

    val medicines = medicineDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs = doseLogDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeMode = settings.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val lowStockMedicines = medicineDao.getAll().map { list ->
        list.filter { med ->
            val s = med.stockCount
            s != null && s <= med.lowStockThreshold
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addMedicine(m: Medicine) = viewModelScope.launch {
        val newId = medicineDao.insert(m).toInt()
        val saved = m.copy(id = newId)
        ReminderScheduler.scheduleAll(getApplication(), saved)
    }

    fun updateMedicine(m: Medicine) = viewModelScope.launch {
        medicineDao.update(m)
        ReminderScheduler.cancelAll(getApplication(), m)
        ReminderScheduler.scheduleAll(getApplication(), m)
    }

    fun deleteMedicine(m: Medicine) = viewModelScope.launch {
        ReminderScheduler.cancelAll(getApplication(), m)
        doseLogDao.deleteByMedicine(m.id)
        medicineDao.delete(m)
    }

    suspend fun getMedicine(id: Int) = medicineDao.getById(id)

    fun markTaken(medicineId: Int, scheduledAt: Long) = viewModelScope.launch {
        doseLogDao.insert(
            DoseLog(medicineId = medicineId, scheduledAt = scheduledAt, status = "taken")
        )
        val med = medicineDao.getById(medicineId) ?: return@launch
        val stock = med.stockCount ?: return@launch
        val newStock = (stock - 1).coerceAtLeast(0)
        medicineDao.updateStock(medicineId, newStock)
    }

    fun markMissed(medicineId: Int, scheduledAt: Long) = viewModelScope.launch {
        doseLogDao.insert(
            DoseLog(medicineId = medicineId, scheduledAt = scheduledAt, status = "missed")
        )
    }

    fun updateStock(medicineId: Int, count: Int?) = viewModelScope.launch {
        medicineDao.updateStock(medicineId, count)
    }

    fun setTheme(mode: ThemeMode) = viewModelScope.launch {
        settings.setTheme(mode)
    }

    fun clearAllData() = viewModelScope.launch {
        val all = medicineDao.getAllOnce()
        all.forEach { ReminderScheduler.cancelAll(getApplication(), it) }
        doseLogDao.deleteAll()
        medicineDao.deleteAll()
    }
}