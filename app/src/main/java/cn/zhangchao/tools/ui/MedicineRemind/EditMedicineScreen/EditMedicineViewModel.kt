package cn.zhangchao.tools.ui.EditMedicineScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.ui.AddMedicineScreen.MedicineDetails
import cn.zhangchao.tools.ui.AddMedicineScreen.MedicineUiState
import cn.zhangchao.tools.ui.AddMedicineScreen.toMedicine
import cn.zhangchao.tools.ui.AddMedicineScreen.toMedicineUiState
import cn.zhangchao.tools.data.MedicineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EditMedicineViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MedicineRepository
): ViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[EditMedicineScreenDestination.medicineIdArg])

    private var _uiState = MutableStateFlow(MedicineUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = repository.getMedicineStream(id)
                .filterNotNull()
                .first()
                .toMedicineUiState()
        }
    }
    fun updateMedicine(){
        viewModelScope.launch {
            if (validateInput()) repository.updateMedicine(_uiState.value.medicineDetail.toMedicine())
        }
    }
    fun updateUiState(medicineDetail: MedicineDetails) {
        _uiState.value =
            MedicineUiState(medicineDetail = medicineDetail)
    }
    private fun validateInput(UiState: MedicineDetails = _uiState.value.medicineDetail): Boolean {
        return with(UiState) {
            name.isNotBlank() && type.isNotBlank()
        }
    }
}