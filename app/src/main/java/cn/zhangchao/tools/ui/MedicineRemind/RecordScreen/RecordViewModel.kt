package cn.zhangchao.tools.ui.RecordScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.entities.MedicineRecord
import cn.zhangchao.tools.data.MedicineRecordRepository
import cn.zhangchao.tools.data.entities.MedicineRecordBackup
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecordViewModel(private val repository: MedicineRecordRepository): ViewModel() {
    val uiState: StateFlow<RecordUiState> =
        repository.getAllMedicineRecordsStream()
            .filterNotNull()
            .map { RecordUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = RecordUiState()
            )

    fun deleteRecord(medicineRecord: MedicineRecord) {
        viewModelScope.launch {
            repository.insertMedicineRecordBackup(medicineRecord.toMedicineRecordBackup())
            repository.deleteMedicineRecord(medicineRecord)
        }
    }

    fun deleteAllRecords() {
        viewModelScope.launch {
            val list = uiState.value.medicineRecordList.map { it.toMedicineRecordBackup() }
            repository.insertMedicineRecordsBackup(list)
            repository.deleteAllRecords()
        }
    }

}

data class RecordUiState(val medicineRecordList: List<MedicineRecord> = listOf())

fun MedicineRecord.toMedicineRecordBackup(): MedicineRecordBackup = MedicineRecordBackup(
    id = id,
    medicineId = medicineId,
    record = record,
    createDate = createDate
)