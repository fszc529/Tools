package cn.zhangchao.tools.ui.note

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NoteEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: NoteRepository
): ViewModel() {
    private var _noteUiState = MutableStateFlow(NoteUiState())
    val noteUiState = _noteUiState.asStateFlow()

    private val noteId: Int = checkNotNull(savedStateHandle[NoteEditDestination.itemIdArg])

    init {
        viewModelScope.launch {
            _noteUiState.value = repository.getNoteStream(noteId)
                .filterNotNull()
                .first()
                .toNoteUiState(true)
        }
    }

    fun updateNote() {
        viewModelScope.launch {
            if (validateInput(_noteUiState.value.noteDetails)) {
                repository.updateNote(_noteUiState.value.noteDetails.toNote())
            }
        }
    }

    fun updateUiState(noteDetails: NoteDetails) {
        _noteUiState.value =
            NoteUiState(noteDetails = noteDetails, isEntryValid = validateInput(noteDetails))
    }

    private fun validateInput(uiState: NoteDetails = _noteUiState.value.noteDetails): Boolean {
        return with(uiState) {
            title.isNotBlank() && content.isNotBlank()
        }
    }
}