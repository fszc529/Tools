package cn.zhangchao.tools.ui.HomeScreen

import android.database.sqlite.SQLiteConstraintException
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.MedicineRecordRepository
import cn.zhangchao.tools.data.entities.Medicine
import cn.zhangchao.tools.data.entities.MedicineRecord
import cn.zhangchao.tools.data.MedicineRepository
import cn.zhangchao.tools.data.entities.MedicineBackup
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class MedicineViewModel(
    private val repository: MedicineRepository,
    private val medicineRecordRepository: MedicineRecordRepository,
    ) : ViewModel() {
    val uiState: StateFlow<HomeUiState> =
        repository.getAllMedicinesStream()
            .filterNotNull()
            .map { HomeUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = HomeUiState()
            )

    private var _recordUiState = MutableStateFlow(MedicineRecordUiState())
    val recordUiState = _recordUiState.asStateFlow()

    fun deleteMedicine(medicine: Medicine){
        viewModelScope.launch {
            repository.insertMedicineBackup(medicine.toMedicineBackup())
            repository.deleteMedicine(medicine)
        }
    }

    // 新增一个定时更新的日期流
    private val currentDateFlow = flow {
        while (true) {
            emit(LocalDate.now())
            delay(1000) // 每秒检查一次
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = LocalDate.now()
    )

    // 将日期相关方法转换为 StateFlow
    val nextDoseDates: StateFlow<Map<Medicine, String>> =
        repository.getAllMedicinesStream()
            .filterNotNull()
            .combine(currentDateFlow) { medicines, currentDate ->
                medicines.associateWith { medicine ->
                    calculateNextDoseDate(medicine.startDate, medicine.intervalDays, currentDate)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyMap()
            )



    // 修改后的方法，接受当前日期作为参数
    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private fun calculateNextDoseDate(
        firstDoseMillis: Long,
        intervalDays: String,
        currentDate: LocalDate
    ): String {
        val firstDoseDate = LocalDate.ofInstant(
            Instant.ofEpochMilli(firstDoseMillis),
            ZoneId.systemDefault()
        )

        val daysSinceFirstDose = ChronoUnit.DAYS.between(firstDoseDate, currentDate)
        val completedCycles = daysSinceFirstDose / intervalDays.toInt()
        val nextDoseDate = firstDoseDate.plusDays((completedCycles + 1) * intervalDays.toLong())

        val formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")

        return if (daysSinceFirstDose % intervalDays.toInt() == 0L) {
            currentDate.format(formatter)
        } else {
            nextDoseDate.format(formatter)
        }
    }

    // 同样的方式处理 isIntervalDayMatchModern
    val medicineMatchStatus: StateFlow<Map<Medicine, Boolean>> =
        repository.getAllMedicinesStream()
            .filterNotNull()
            .combine(currentDateFlow) { medicines, currentDate ->
                medicines.associateWith { medicine ->
                    isIntervalDayMatchModern(
                        medicine.startDate,
                        medicine.intervalDays,
                        currentDate
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyMap()
            )

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private fun isIntervalDayMatchModern(
        fixedDateMillis: Long,
        intervalDays: String,
        currentDate: LocalDate
    ): Boolean {
        val fixedDate = LocalDate.ofInstant(
            Instant.ofEpochMilli(fixedDateMillis),
            ZoneId.systemDefault()
        )
        val daysDiff = ChronoUnit.DAYS.between(fixedDate, currentDate)

        return if (intervalDays.toInt() == 0) true
        else daysDiff % intervalDays.toInt() == 0L
    }

    fun isSameDate(date: Long) : StateFlow<Boolean>{
        val targetDate = MutableStateFlow<LocalDate?>(LocalDate.ofInstant( Instant.ofEpochMilli(date), ZoneId.systemDefault()))
        return combine(
            currentDateFlow,
            targetDate
        ) { currentDate, targetDate ->
            if (targetDate == null) false
            else currentDate == targetDate
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = false
        )
    }

    fun updateCurrentMedicineState(medicine: Medicine) {
        viewModelScope.launch {
            repository.updateMedicine(medicine)
        }

    }

    fun saveMedicineRecord(){
        viewModelScope.launch {
            medicineRecordRepository.insertMedicineRecord(_recordUiState.value.medicineRecordDetail.toMedicineRecord())
        }
    }

    fun updateRecordUiState(medicineRecordDetail: MedicineRecordDetails) {
        _recordUiState.value = MedicineRecordUiState(medicineRecordDetail = medicineRecordDetail)
    }

    fun saveRecord(medicineName: String, medicineId: Int){
        val currentTime = System.currentTimeMillis()
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
        val todayString = formatter.format(today)

        updateRecordUiState(MedicineRecordDetails().copy(
            record = "${todayString}已服药（${medicineName}）",
            createDate = currentTime,
            medicineId = medicineId
            ),
        )
        viewModelScope.launch {
            try {
                saveMedicineRecord()
            }catch (e: SQLiteConstraintException) {
                Log.e("Database", "插入失败，记录重复")
            }

        }
    }
}

data class HomeUiState(val medicineList: List<Medicine> = listOf())

data class MedicineRecordDetails(
    val id: Int = 0,
    val medicineId: Int = 0,
    val record: String = "",
    val createDate: Long = 0
)

data class MedicineRecordUiState(
    val medicineRecordDetail: MedicineRecordDetails = MedicineRecordDetails()
)

fun MedicineRecordDetails.toMedicineRecord(): MedicineRecord = MedicineRecord(
    id = id,
    record = record,
    medicineId = medicineId,
    createDate = createDate
)

fun MedicineRecord.toMedicineRecordDetails(): MedicineRecordDetails = MedicineRecordDetails(
    id = id,
    medicineId = medicineId,
    record = record,
    createDate = createDate
)

fun MedicineRecord.toMedicineRecordUiState(): MedicineRecordUiState = MedicineRecordUiState(
    medicineRecordDetail = this.toMedicineRecordDetails()
)

fun Medicine.toMedicineBackup(): MedicineBackup = MedicineBackup(
    id = id,
    name = name,
    type = type,
    startDate = startDate,
    intervalDays = intervalDays,
    dosage = dosage,
    unit = unit,
    eatenMedicineDate = eatenMedicineDate
)