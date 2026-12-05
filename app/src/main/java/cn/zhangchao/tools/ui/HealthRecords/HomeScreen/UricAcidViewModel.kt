package cn.zhangchao.tools.ui.HealthRecords.HomeScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.UricAcidRepository
import cn.zhangchao.tools.data.entities.UricAcid
import cn.zhangchao.tools.data.entities.UricAcidBackup
import cn.zhangchao.tools.ui.HealthRecords.EntryScreen.HomeUricAcidUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class UricAcidViewModel(private val repository: UricAcidRepository): ViewModel() {

    val homeUiState: StateFlow<HomeUricAcidUiState> =
        repository.getAllUricAcidDataStream()
            .filterNotNull()
            .map { HomeUricAcidUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = HomeUricAcidUiState()
            )

    fun deleteAllData() {
        viewModelScope.launch {
            val list: List<UricAcidBackup> = homeUiState.value.uricAcidList.map { it.toUricAcidBackup() }
            repository.insertUricAcidsBackup(list)
            repository.deleteAllUricAcidData()
        }
    }

    fun delete(uricAcid: UricAcid) {
        viewModelScope.launch {
            repository.insertUricAcidBackup(uricAcid.toUricAcidBackup())
            repository.deleteUricAcid(uricAcid)
        }
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    fun formatDate(timestamp: Long): String {
        val date = LocalDate.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
        val formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
        return date.format(formatter)
    }

}

fun UricAcid.toUricAcidBackup(): UricAcidBackup = UricAcidBackup(
    id = id,
    uricAcid = uricAcid,
    createDate = createDate
)