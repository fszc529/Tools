package cn.zhangchao.tools.ui.note

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.NoteRepository
import cn.zhangchao.tools.data.entities.Note
import cn.zhangchao.tools.data.entities.NoteBackup
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: NoteRepository
): ViewModel() {
    private val noteId: Int = checkNotNull(savedStateHandle[NoteDetailsDestination.noteIdArg])

    val uiState: StateFlow<NoteDetailsUiState> =
        repository.getNoteStream(noteId)
            .filterNotNull()
            .map { NoteDetailsUiState(noteDetails = it.toNoteDetails()) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = NoteDetailsUiState()
            )

    fun deleteNote() {
        viewModelScope.launch {
            val note = uiState.value.noteDetails.toNote()
            repository.insertNoteBackup(note.toNoteBackup())
            repository.deleteNote(note)
        }

    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class NoteDetailsUiState(
    val noteDetails: NoteDetails = NoteDetails()
)

fun Note.toNoteBackup(): NoteBackup = NoteBackup(
    id = id,
    title = title,
    content = content,
    createTime = createTime
)
