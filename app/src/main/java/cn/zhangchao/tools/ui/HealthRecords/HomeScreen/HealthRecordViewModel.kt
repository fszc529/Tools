package cn.zhangchao.tools.ui.HealthRecords.HomeScreen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.ui.HomeScreen.HealthRecord
import cn.zhangchao.tools.ui.HomeScreen.HealthRecordDestination
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HealthRecordViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    // 响应式处理参数变化（可选）
    val currentScreenState: StateFlow<HealthRecord> = savedStateHandle.getStateFlow(
        HealthRecordDestination.screenStateArg,
        HealthRecord.BLOOD_PRESSURE.name
    ).map { parseScreenState(it) }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = parseScreenState(savedStateHandle[HealthRecordDestination.screenStateArg])
    )

    // 安全的枚举解析函数
    private fun parseScreenState(screenStateString: String?): HealthRecord {
        return try {
            // 方法1: 直接转换，提供默认值
            enumValueOf<HealthRecord>(screenStateString ?: HealthRecord.BLOOD_PRESSURE.name)
        } catch (e: IllegalArgumentException) {
            // 方法2: 安全转换，遍历枚举值
            HealthRecord.entries.find { it.name == screenStateString }
                ?: HealthRecord.BLOOD_PRESSURE // 默认值
        }
    }
}