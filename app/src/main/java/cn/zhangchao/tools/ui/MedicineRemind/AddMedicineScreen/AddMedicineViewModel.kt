package cn.zhangchao.tools.ui.AddMedicineScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.entities.Medicine
import cn.zhangchao.tools.data.MedicineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class AddMedicineViewModel(private val repository: MedicineRepository): ViewModel() {
    private var _uiState = MutableStateFlow(MedicineUiState())
    val uiState = _uiState.asStateFlow()

    fun updateUiState(medicineDetail: MedicineDetails) {
        _uiState.value = MedicineUiState(medicineDetail = medicineDetail)
    }

    private fun validateInput(details: MedicineDetails = _uiState.value.medicineDetail): Boolean {
        return with(details) {
            name.isNotBlank() && type.isNotBlank()
        }
    }

    fun saveMedicine(){
        viewModelScope.launch {
            val currentTime = System.currentTimeMillis()
            // 更新 noteDetails 的 createTime
            val updatedMedicineDetails = _uiState.value.medicineDetail.copy(startDate = currentTime)
            // 更新 UI 状态中的 noteDetails（可选）
            _uiState.value = _uiState.value.copy(medicineDetail = updatedMedicineDetails)
            if (validateInput()) {
                repository.insertMedicine(_uiState.value.medicineDetail.toMedicine())
            }
        }
    }
}

data class MedicineDetails(
    val id: Int = 0,
    val name: String = "",
    val type: String = "",
    val startDate: Long = 0, // 开始服药的日期
    val intervalDays: String = "", // 服药间隔天数
    val dosage: String = "",
    val unit: String = "",
    val eatenMedicineDate: Long = 0 // 最近一次服用日期
)

data class MedicineUiState(
    val medicineDetail: MedicineDetails = MedicineDetails()
)

fun MedicineDetails.toMedicine(): Medicine = Medicine(
    id = id,
    name = name,
    type = type,
    startDate = startDate,
    intervalDays = intervalDays,
    dosage = dosage,
    unit = unit,
    eatenMedicineDate = eatenMedicineDate
)

fun Medicine.toMedicineDetails(): MedicineDetails = MedicineDetails(
    id = id,
    name = name,
    type = type,
    startDate = startDate,
    intervalDays = intervalDays,
    dosage = dosage,
    unit = unit,
    eatenMedicineDate = eatenMedicineDate
)

fun Medicine.toMedicineUiState(): MedicineUiState = MedicineUiState(
    medicineDetail = this.toMedicineDetails()
)