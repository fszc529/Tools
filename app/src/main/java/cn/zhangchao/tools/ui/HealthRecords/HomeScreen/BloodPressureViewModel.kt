package cn.zhangchao.tools.ui.HomeScreen

import android.os.Build
import androidx.annotation.RequiresApi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.entities.BloodPressure
import cn.zhangchao.tools.data.BloodPressureRepository
import cn.zhangchao.tools.data.entities.BloodPressureBackup
import cn.zhangchao.tools.ui.EntryScreen.HomeBloodPressureUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class BloodPressureViewModel(private val repository: BloodPressureRepository): ViewModel() {

    val homeUiState: StateFlow<HomeBloodPressureUiState> =
        repository.getAllBloodPressureDataStream()
            .filterNotNull()
            .map { HomeBloodPressureUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = HomeBloodPressureUiState()
            )

    fun deleteAllData() {
        viewModelScope.launch {
            val list: List<BloodPressureBackup> = homeUiState.value.bloodPressureList.map { it.toBloodPressureBackup() }
            repository.insertBloodPressuresBackup(list)
            repository.deleteAllBloodPressureData()
        }
    }

    fun delete(bloodPressure: BloodPressure) {
        viewModelScope.launch {
            repository.insertBloodPressureBackup(bloodPressure.toBloodPressureBackup())
            repository.deleteBloodPressure(bloodPressure)
        }
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    fun formatDate(timestamp: Long): String {
        val date = LocalDate.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
        val formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
        return date.format(formatter)
    }
}

fun BloodPressure.toBloodPressureBackup(): BloodPressureBackup = BloodPressureBackup(
    id = id,
    systolic = systolic,
    diastolic = diastolic,
    createDate = createDate
)

