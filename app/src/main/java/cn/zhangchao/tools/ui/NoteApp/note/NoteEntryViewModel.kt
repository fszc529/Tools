package cn.zhangchao.tools.ui.note

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.entities.Note
import cn.zhangchao.tools.data.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class NoteEntryViewModel(private val repository: NoteRepository): ViewModel() {

    private var _noteUiState = MutableStateFlow(NoteUiState())
    val noteUiState: StateFlow<NoteUiState> = _noteUiState.asStateFlow()

    fun updateUiState(noteDetails: NoteDetails) {
        _noteUiState.value = NoteUiState(noteDetails = noteDetails, isEntryValid = validateInput(noteDetails))
    }

    private fun validateInput(uiState: NoteDetails = _noteUiState.value.noteDetails): Boolean {
        return with(uiState) {
            title.isNotBlank() && content.isNotBlank()
        }
    }

    fun saveNote(){
        viewModelScope.launch {
            if (validateInput()) {
                val currentTime = System.currentTimeMillis()
                // 更新 noteDetails 的 createTime
                val updatedNoteDetails = _noteUiState.value.noteDetails.copy(createTime = currentTime)
                // 更新 UI 状态中的 noteDetails（可选）
                _noteUiState.value = _noteUiState.value.copy(noteDetails = updatedNoteDetails)
                repository.insertNote(_noteUiState.value.noteDetails.toNote())
            }
        }
    }

    private fun resetState(){
        _noteUiState.value = NoteUiState()
    }
}

data class NoteUiState(
    val noteDetails: NoteDetails = NoteDetails(),
    val isEntryValid: Boolean = false
)

data class NoteDetails(
    val id: Int = 0,
    val title: String = "",
    val content: String = "",
    val createTime: Long = 0
)

fun NoteDetails.toNote(): Note = Note(
    id = id,
    title = title,
    content = content,
    createTime = createTime
)

fun Note.toNoteUiState(isEntryValid: Boolean = false): NoteUiState = NoteUiState(
    noteDetails = this.toNoteDetails(),
    isEntryValid = isEntryValid
)

fun Note.toNoteDetails(): NoteDetails = NoteDetails(
    id = id,
    title = title,
    content = content,
    createTime = createTime
)
