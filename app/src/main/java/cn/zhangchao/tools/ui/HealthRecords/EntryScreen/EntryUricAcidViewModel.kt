package cn.zhangchao.tools.ui.HealthRecords.EntryScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.UricAcidRepository
import cn.zhangchao.tools.data.entities.UricAcid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EntryUricAcidViewModel(private val repository: UricAcidRepository): ViewModel() {
    private var _uricAcidUiState = MutableStateFlow(UricAcidUiState())
    val uricAcidUiState = _uricAcidUiState.asStateFlow()

    fun saveUricAcid(){
        viewModelScope.launch {
            val currentTime = System.currentTimeMillis()
            val updateUricAcid = _uricAcidUiState.value.uricAcidDetails.copy(createDate = currentTime)
            _uricAcidUiState.value = uricAcidUiState.value.copy(uricAcidDetails = updateUricAcid)
            repository.insertUricAcid(_uricAcidUiState.value.uricAcidDetails.toUricAcid())
        }
    }

    fun updateUricAcid(uricAcidDetails: UricAcidDetails) {
        _uricAcidUiState.value = UricAcidUiState(uricAcidDetails = uricAcidDetails)
    }
}

data class HomeUricAcidUiState(
    val uricAcidList: List<UricAcid> = listOf()
)

data class UricAcidUiState(
    val uricAcidDetails: UricAcidDetails = UricAcidDetails()
)

data class UricAcidDetails(
    val id: Int = 0,
    val uricAcid: String = "",
    val createDate: Long = 0
)

fun UricAcidDetails.toUricAcid() = UricAcid (
    id = id,
    uricAcid = uricAcid,
    createDate = createDate
)

fun UricAcid.toUricAcidDetails() = UricAcidDetails (
    id = id,
    uricAcid = uricAcid,
    createDate = createDate
)