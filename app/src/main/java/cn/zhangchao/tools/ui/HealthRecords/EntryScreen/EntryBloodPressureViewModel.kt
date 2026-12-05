package cn.zhangchao.tools.ui.EntryScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.BloodPressureRepository
import cn.zhangchao.tools.data.entities.BloodPressure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

import kotlinx.coroutines.launch

class EntryBloodPressureViewModel(private val repository: BloodPressureRepository): ViewModel() {
    private var _bloodPressureUiState = MutableStateFlow(BloodPressureUiState())
    val bloodPressureUiState = _bloodPressureUiState.asStateFlow()

    fun saveBloodPressure(){
        viewModelScope.launch {
            val currentTime = System.currentTimeMillis()
            val updateBloodPressure = _bloodPressureUiState.value.bloodPressureDetails.copy(createDate = currentTime)
            _bloodPressureUiState.value = _bloodPressureUiState.value.copy(bloodPressureDetails = updateBloodPressure)
            repository.insertBloodPressure(_bloodPressureUiState.value.bloodPressureDetails.toBloodPressure())
        }
    }

    fun updateBloodPressure(bloodPressureDetails: BloodPressureDetails) {
        _bloodPressureUiState.value = BloodPressureUiState(bloodPressureDetails = bloodPressureDetails)
    }
}
data class HomeBloodPressureUiState(
    val bloodPressureList: List<BloodPressure> = listOf()
)

data class BloodPressureUiState(
    val bloodPressureDetails: BloodPressureDetails = BloodPressureDetails()
)

data class BloodPressureDetails(
    val id: Int = 0,
    val systolic: String = "",
    val diastolic: String = "",
    val createDate: Long = 0
)

fun BloodPressureDetails.toBloodPressure() = BloodPressure (
    id = id,
    systolic = systolic,
    diastolic = diastolic,
    createDate = createDate
)

fun BloodPressure.toBloodPressureDetails() = BloodPressureDetails (
    id = id,
    systolic = systolic,
    diastolic = diastolic,
    createDate = createDate
)