package cn.zhangchao.tools.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.zhangchao.tools.data.BackupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class BackupViewModel(
    private val backupRepository: BackupRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BackupState())
    val state: StateFlow<BackupState> = _state.asStateFlow()

    fun processIntent(intent: BackupIntent) {
        when (intent) {
            is BackupIntent.ExportData -> exportData()
            is BackupIntent.ImportData -> importData(intent.file)
            is BackupIntent.ExportToLocation -> exportDataViaSAF(intent.directoryUri) // 新增
            is BackupIntent.ImportFromLocation -> importDataViaSAF(intent.fileUri) // 新增
            BackupIntent.ResetState -> resetState()
        }
    }

    private fun exportDataViaSAF(directoryUri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val success = backupRepository.exportDataViaSAF(directoryUri)
            _state.update {
                it.copy(
                    isLoading = false,
                    exportSuccess = success,
                    error = if (!success) "通过SAF导出失败" else null
                )
            }
        }
    }

    private fun importDataViaSAF(fileUri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val success = backupRepository.importDataViaSAF(fileUri)
            _state.update {
                it.copy(
                    isLoading = false,
                    importSuccess = success,
                    error = if (!success) "通过SAF导入失败" else null
                )
            }
        }
    }

    private fun exportData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                val exportedFile = backupRepository.exportData()
                val backupInfo = BackupInfo(
                    timestamp = System.currentTimeMillis(),
                    recordCount = 0, // 可以实际计算
                    fileSize = "${exportedFile.length() / 1024} KB"
                )

                _state.update {
                    it.copy(
                        isLoading = false,
                        exportSuccess = true,
                        exportedFile = exportedFile,
                        backupInfo = backupInfo
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "导出失败: ${e.message}"
                    )
                }
            }
        }
    }

    private fun importData(file: File) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                val success = backupRepository.importData(file)
                _state.update {
                    it.copy(
                        isLoading = false,
                        importSuccess = success,
                        error = if (!success) "导入失败：文件格式不正确" else null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "导入失败: ${e.message}"
                    )
                }
            }
        }
    }

    private fun resetState() {
        _state.update { BackupState() }
    }
}

data class BackupState(
    // 加载状态
    val isLoading: Boolean = false,

    // 操作结果状态
    val exportSuccess: Boolean = false,
    val importSuccess: Boolean = false,

    // 错误信息
    val error: String? = null,

    // 导出文件信息
    val exportedFile: File? = null,

    // 备份信息
    val backupInfo: BackupInfo? = null,

    // 导入详情
    val importDetails: ImportDetails? = null
)

data class BackupInfo(
    val timestamp: Long,
    val recordCount: Int,
    val fileSize: String
)

data class ImportDetails(
    val importedUsers: Int,
    val importedNotes: Int,
    val totalRecords: Int
) {
    val hasData: Boolean
        get() = totalRecords > 0
}

sealed interface BackupIntent {
    object ExportData : BackupIntent
    data class ImportData(val file: File) : BackupIntent
    data class ExportToLocation(val directoryUri: Uri) : BackupIntent
    data class ImportFromLocation(val fileUri: Uri) : BackupIntent
    object ResetState : BackupIntent
}

data class ImportResult(
    val success: Boolean,
    val error: String?,
    val importedUsers: Int,
    val importedNotes: Int,
    val warnings: List<String>? = null
)