package cn.zhangchao.tools.ui.HomeScreen.TodoScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.TodoRepository
import cn.zhangchao.tools.data.entities.Todo
import cn.zhangchao.tools.data.entities.TodoBackup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(private val repository: TodoRepository): ViewModel() {

    private val _todoUiState = MutableStateFlow(TodoUiState())
    val todoUiState: StateFlow<TodoUiState> = _todoUiState.asStateFlow()

    fun updateUiState(todoDetails: TodoDetails) {
        _todoUiState.value = TodoUiState(todoDetails = todoDetails)
    }

    fun saveTodo(){
        viewModelScope.launch {
            val updateTodoDetails = todoUiState.value.todoDetails.copy(updateTime = System.currentTimeMillis())
            _todoUiState.value = todoUiState.value.copy(todoDetails = updateTodoDetails)
            repository.insertTodo(todoUiState.value.todoDetails.toTodo())
            resetUiState()
        }
    }

    fun deleteTodo() {
        viewModelScope.launch {
            val todo = _todoUiState.value.todoDetails.toTodo()
            repository.insertTodoBackup(todo.toTodoBackup())
            repository.deleteTodo(todo)
        }
        resetUiState()
    }

    fun deleteAllComplete(){
        viewModelScope.launch {
            val list = repository.getAllCompletedTodosStream().first()
            repository.insertTodosBackup(list.map { it.toTodoBackup() })
            repository.deleteAllCompletedTodosStream()
        }
    }

    fun updateTodo(todo: Todo){
        viewModelScope.launch {
            repository.updateTodo(todo)
        }
    }

    fun updateUiState(content: String){
        _todoUiState.value = _todoUiState.value.copy(
            todoDetails = _todoUiState.value.todoDetails.copy(content = content)
        )
    }

    fun updateUiState(todo: Todo){
        _todoUiState.value = todo.toTodoUiState()
    }

    fun resetUiState(){
        _todoUiState.value = TodoUiState()
    }

    val homeUiState: StateFlow<HomeUiState> =
        repository.getAllTodosStream().map { HomeUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = HomeUiState()
            )
    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class HomeUiState(
    val todoList: List<Todo> = listOf()
)

data class TodoUiState(
    val todoDetails: TodoDetails = TodoDetails()
)

data class TodoDetails(
    val id: Int = 0,
    val content: String = "",
    val updateTime: Long = 0,
    val isComplete: Boolean = false
)

fun Todo.toTodoDetails(): TodoDetails = TodoDetails(
    id = id,
    content = content,
    updateTime = updateTime,
    isComplete = isComplete
)

fun TodoDetails.toTodo(): Todo = Todo(
    id = id,
    content = content,
    updateTime = updateTime,
    isComplete = isComplete
)

fun Todo.toTodoUiState(): TodoUiState = TodoUiState(
    todoDetails = this.toTodoDetails()
)

fun Todo.toTodoBackup(): TodoBackup = TodoBackup(
    id = id,
    content = content,
    updateTime = updateTime,
    isComplete = isComplete
)