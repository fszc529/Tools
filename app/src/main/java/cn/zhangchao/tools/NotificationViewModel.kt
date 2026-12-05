package cn.zhangchao.tools

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.MedicineRepository
import cn.zhangchao.tools.data.entities.Medicine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.text.toInt

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class NotificationViewModel(private val repository: MedicineRepository): ViewModel() {
    private var _totalUiState = MutableStateFlow(0)
    val totalUiState: StateFlow<Int> = _totalUiState.asStateFlow()

    private var _medicineNotEatenUiState = MutableStateFlow<List<Medicine>>(listOf())
    val medicineNotEatenUiState: StateFlow<List<Medicine>> = _medicineNotEatenUiState.asStateFlow()

    init {
        getNotEatenTodayCount()
        getMedicinesNotEatenToday()
    }

    fun getNotEatenTodayCount() {
        viewModelScope.launch {
            _totalUiState.value = filterMedicineNotEatenToday().size

        }
    }
    fun getMedicinesNotEatenToday() {
        viewModelScope.launch {
            _medicineNotEatenUiState.value = filterMedicineNotEatenToday()
        }
    }

    suspend fun filterMedicineNotEatenToday(): List<Medicine>{
        val medicines = repository.getAllMedicinesStream()
        val currentDate = getCurrentDateInLocalTimezone()
        //Log.d("TAG","filterMedicineNotEatenToday方法中currentDate的值为${currentDate}")
        return medicines.first().filter{ medicine ->
            val eatenMedicineDate = formatTimestampToDate(medicine.eatenMedicineDate)
            //Log.d("TAG","filterMedicineNotEatenToday方法中eatenMedicineDate的值为${eatenMedicineDate}")
            isNeedEatMedicine(medicine.startDate, medicine.intervalDays) && (eatenMedicineDate != currentDate)
        }
    }


    fun isNeedEatMedicine(startDate: Long, intervalDays: String): Boolean {
        val date = LocalDate.ofInstant(Instant.ofEpochMilli(startDate),ZoneId.systemDefault())
        //Log.d("TAG","isNeedEatMedicine方法中date的值为${date}")
        val daysSinceFirstDose = ChronoUnit.DAYS.between(date, LocalDate.now())
        //Log.d("TAG","isNeedEatMedicine方法中daysSinceFirstDose的值为${daysSinceFirstDose}")
        val completedCycles = daysSinceFirstDose % intervalDays.toInt()
        //Log.d("TAG","isNeedEatMedicine方法中completedCycles的值为${completedCycles}")
        return completedCycles.toInt() == 0
    }

    private fun getCurrentDateInLocalTimezone(): String {
        return LocalDate.now().toString()
    }
    private fun formatTimestampToDate(timestamp: Long): String {
        val instant = Instant.ofEpochMilli(timestamp)
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
            .toLocalDate()
            .toString()
    }
}