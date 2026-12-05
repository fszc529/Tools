package cn.zhangchao.tools.ui.DeleteDataBackup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.BloodPressureRepository
import cn.zhangchao.tools.data.MedicineRecordRepository
import cn.zhangchao.tools.data.MedicineRepository
import cn.zhangchao.tools.data.NoteRepository
import cn.zhangchao.tools.data.TodoRepository
import cn.zhangchao.tools.data.UricAcidRepository
import cn.zhangchao.tools.data.entities.BloodPressureBackup
import cn.zhangchao.tools.data.entities.MedicineBackup
import cn.zhangchao.tools.data.entities.MedicineRecord
import cn.zhangchao.tools.data.entities.MedicineRecordBackup
import cn.zhangchao.tools.data.entities.NoteBackup
import cn.zhangchao.tools.data.entities.TodoBackup
import cn.zhangchao.tools.data.entities.UricAcidBackup
import cn.zhangchao.tools.ui.home.HomeUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class DeleteDataBackupViewModel(
    private val medicineRepository: MedicineRepository,
    private val medicineRecordRepository: MedicineRecordRepository,
    private val bloodPressureRepository: BloodPressureRepository,
    private val uricAcidRepository: UricAcidRepository,
    private val noteRepository: NoteRepository,
    private val todoRepository: TodoRepository
): ViewModel() {
    val medicineUiState: StateFlow<MedicineUiState> =
        medicineRepository.getAllMedicinesBackupStream().map { MedicineUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = MedicineUiState()
            )
    val medicineRecordUiState: StateFlow<MedicineRecordUiState> =
        medicineRecordRepository.getAllMedicineRecordsBackupStream().map { MedicineRecordUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = MedicineRecordUiState()
            )
    val bloodPressureUiState: StateFlow<BloodPressureUiState> =
        bloodPressureRepository.getAllBloodPressureDataBackupStream().map { BloodPressureUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = BloodPressureUiState()
            )
    val uricAcidUiState: StateFlow<UricAcidUiState> =
        uricAcidRepository.getAllUricAcidDataBackupStream().map { UricAcidUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = UricAcidUiState()
            )
    val noteUiState: StateFlow<NoteUiState> =
        noteRepository.getAllNotesBackupStream().map { NoteUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = NoteUiState()
            )
    val todoUiState: StateFlow<TodoUiState> =
        todoRepository.getAllTodosBackupStream().map { TodoUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = TodoUiState()
            )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class MedicineUiState(
    val medicineList: List<MedicineBackup> = listOf()
)

data class MedicineRecordUiState(
    val medicineRecordList: List<MedicineRecordBackup> = listOf()
)

data class BloodPressureUiState(
    val bloodPressureList: List<BloodPressureBackup> = listOf()
)

data class UricAcidUiState(
    val uricAcidList: List<UricAcidBackup> = listOf()
)

data class NoteUiState(
    val noteList: List<NoteBackup> = listOf()
)

data class TodoUiState(
    val todoList: List<TodoBackup> = listOf()
)