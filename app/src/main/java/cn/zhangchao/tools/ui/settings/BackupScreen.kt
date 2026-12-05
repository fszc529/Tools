package cn.zhangchao.tools.ui.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupScreenDestination: NavigationDestination {
    override val route: String = "backup_data"
    override val titleRes: Int = R.string.BackupScreen_backup_data
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    viewModel: BackupViewModel = viewModel(factory = AppViewModelProvider.Factory),
    navigateToBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    // SAF 启动器, 选择保存的目录
    val backupDirLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
        onResult = { uri ->
            uri?.let { viewModel.processIntent(BackupIntent.ExportToLocation(it)) }
        }
    )

    // 恢复：选择具体的备份文件
    val restoreFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let { viewModel.processIntent(BackupIntent.ImportFromLocation(it)) }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.BackupScreen_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = {navigateToBack()}) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack,contentDescription = null)
                    }

                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // 导出部分
            ExportSection(
                state = state,
                onExportWithSAF = {
                    backupDirLauncher.launch(null)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 导入部分
            ImportSection(
                state = state,
                onImportWithSAF = {
                    restoreFileLauncher.launch(arrayOf("application/json"))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 状态显示部分
            StateSection(
                state = state,
                onReset = {
                    viewModel.processIntent(BackupIntent.ResetState)
                }
            )
        }
    }
}

@Composable
fun ExportSection(
    state: BackupState,
    onExportWithSAF: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.BackupScreen_export_data),
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.BackupScreen_export_data_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // SAF 导出方式
            Button(
                onClick = onExportWithSAF,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(stringResource(R.string.BackupScreen_select_backup_position))
            }
        }
    }
}

@Composable
fun ImportSection(
    state: BackupState,
    onImportWithSAF: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.BackupScreen_recovery_data),
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.BackupScreen_recovery_data_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // SAF 导入方式
            Button(
                onClick = onImportWithSAF,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(stringResource(R.string.BackupScreen_by_file_selector_import))
            }
        }
    }
}


@Composable
fun StateSection(
    state: BackupState,
    onReset: () -> Unit
) {
    // 显示加载状态
    if (state.isLoading) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(stringResource(R.string.BackupScreen_processing))
            }
        }
    }

    // 显示导出成功
    if (state.exportSuccess) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.BackupScreen_export_successful),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                state.backupInfo?.let { info ->
                    Spacer(modifier = Modifier.height(8.dp))
                    BackupInfoCard(info)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onReset) {
                    Text(stringResource(R.string.TodoScreen_AlertDialog_confirm))
                }
            }
        }
    }

    // 显示导入成功
    if (state.importSuccess) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.BackupScreen_import_successful),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )

                state.importDetails?.let { details ->
                    Spacer(modifier = Modifier.height(8.dp))
                    ImportDetailsCard(details)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onReset) {
                    Text(stringResource(R.string.TodoScreen_AlertDialog_confirm))
                }
            }
        }
    }

    // 显示错误信息
    state.error?.let { error ->
        ErrorMessage(error, onReset)
    }
}

@Composable
fun BackupInfoCard(backupInfo: BackupInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = stringResource(R.string.BackupScreen_backup_info),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 时间信息
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.BackupScreen_backup_datetime), style = MaterialTheme.typography.bodyMedium)
                Text(
                    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                        .format(Date(backupInfo.timestamp)),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 文件大小
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.BackupScreen_file_size), style = MaterialTheme.typography.bodyMedium)
                Text(backupInfo.fileSize, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 记录数量
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.BackupScreen_record_quantity), style = MaterialTheme.typography.bodyMedium)
                Text(text = backupInfo.recordCount.toString() + stringResource(R.string.BackupScreen_piece) , style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun ImportDetailsCard(importDetails: ImportDetails) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = stringResource(R.string.BackupScreen_import_details),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 用户数量
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.BackupScreen_import_user), style = MaterialTheme.typography.bodyMedium)
                Text(importDetails.importedUsers.toString() + stringResource(R.string.BackupScreen_piece), style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 笔记数量
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.BackupScreen_import_note), style = MaterialTheme.typography.bodyMedium)
                Text(importDetails.importedNotes.toString() + stringResource(R.string.BackupScreen_piece), style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 总计
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.BackupScreen_total), style = MaterialTheme.typography.bodyMedium)
                Text(importDetails.totalRecords.toString() + stringResource(R.string.BackupScreen_picec_record), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun ErrorMessage(
    error: String,
    onReset: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.BackupScreen_operation_fail),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onReset,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(stringResource(R.string.TodoScreen_AlertDialog_confirm))
            }
        }
    }
}