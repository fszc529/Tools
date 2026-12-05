package cn.zhangchao.tools.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.entities.Note
import cn.zhangchao.tools.data.NoteRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter


class SearchViewModel(private val repository: NoteRepository) : ViewModel() {
    // 搜索查询状态
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // 搜索结果状态
    private val _searchResults = MutableStateFlow<List<Note>>(emptyList())
    val searchResults: StateFlow<List<Note>> = _searchResults.asStateFlow()

    init {
        // 监听搜索查询变化并更新结果
        searchQuery
            .debounce(300) // 用户停止输入300毫秒后执行
            .distinctUntilChanged() // 只有查询变化时才触发
            .filter { it.isNotBlank() } // 过滤空查询
            .flatMapLatest { query -> // 取消之前的搜索，只处理最新查询
                repository.searchNotesStream(query)
                    .catch { emit(emptyList()) } // 出错时返回空列表
            }
            .onEach { results ->
                _searchResults.value = results // 更新搜索结果
            }
            .launchIn(viewModelScope) // 在ViewModel作用域启动
    }

    // 更新搜索查询
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    // 执行搜索
    fun onSearch(query: String) {
        viewModelScope.launch {
            _searchResults.value = repository.searchNotesStream(query).first()
        }
    }

    // 清除搜索
    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    fun formatDate(timestamp: Long): String {
        val date = LocalDate.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return date.format(formatter)
    }
}