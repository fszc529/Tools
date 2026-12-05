package cn.zhangchao.tools.ui.settings

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FolderDelete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Upcoming
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.CommonUi.CustomDialog
import java.io.File

object SettingsDestination: NavigationDestination {
    override val route: String = "settings"
    override val titleRes: Int = R.string.SettingsScreen_TopBar_String
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    isDarkMode: Boolean,
    isSystemDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onSystemDarkModeChange: (Boolean) -> Unit,
    navigateToAbout: () -> Unit,
    navigateToBackupScreen: () -> Unit,
    viewModel: BackupViewModel = viewModel(factory = AppViewModelProvider.Factory),
    navigateToUpdateLog: () -> Unit,
    navigateToDeletedScreen: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    // 平板设备使用更大的左右边距
    val horizontalPadding = if (isTablet) 48.dp else 0.dp

    Scaffold(
        topBar = {
            NoteTopAppBar(
                title = stringResource(SettingsDestination.titleRes),
                canNavigationBack = true,
                navigationUp = navigateBack,
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // 平板设备使用居中布局
            if (isTablet) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    SettingsContent(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .padding(horizontal = horizontalPadding),
                        navigateToAbout = navigateToAbout,
                        isDarkMode = isDarkMode,
                        isSystemDarkMode = isSystemDarkMode,
                        onDarkModeChange = onDarkModeChange,
                        onSystemDarkModeChange = onSystemDarkModeChange,
                        navigateToBackupScreen = navigateToBackupScreen,
                        navigateToUpdateLog = navigateToUpdateLog,
                        navigateToDeletedScreen = navigateToDeletedScreen
                    )
                }
            } else {
                SettingsContent(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = horizontalPadding),
                    navigateToAbout = navigateToAbout,
                    isDarkMode = isDarkMode,
                    isSystemDarkMode = isSystemDarkMode,
                    onDarkModeChange = onDarkModeChange,
                    onSystemDarkModeChange = onSystemDarkModeChange,
                    navigateToBackupScreen = navigateToBackupScreen,
                    navigateToUpdateLog = navigateToUpdateLog,
                    navigateToDeletedScreen = navigateToDeletedScreen
                )
            }
        }
    }
}

@Composable
private fun SettingsContent(
    modifier: Modifier = Modifier,
    navigateToAbout: () -> Unit,
    isDarkMode: Boolean,
    isSystemDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onSystemDarkModeChange: (Boolean) -> Unit,
    navigateToBackupScreen: () -> Unit,
    navigateToUpdateLog: () -> Unit,
    navigateToDeletedScreen: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        // 主题设置
        SettingsCategory(title = stringResource(R.string.New_SettingsScreen_Theme))

        SettingsItem(
            icon = Icons.Outlined.DarkMode,
            title = stringResource(R.string.New_SettingsScreen_darkmode),
            trailingContent = {
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = onDarkModeChange,
                    enabled = !isSystemDarkMode,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Settings,
            title = stringResource(R.string.New_SettingsScreen_darkmodebysystem),
            trailingContent = {
                Switch(
                    checked = isSystemDarkMode,
                    onCheckedChange = onSystemDarkModeChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        )

        SettingsDivider()

        // 数据设置
        SettingsCategory(title = stringResource(R.string.New_SettingsScreen_data))

        SettingsItem(
            icon = Icons.Outlined.Backup,
            title = stringResource(R.string.BackupScreen_backup_data),
            subtitle = stringResource(R.string.BackupScreen_backup_data_description),
            onClick = navigateToBackupScreen
        )

        SettingsDivider()

        // 关于
        SettingsCategory(title = stringResource(R.string.AboutScreen_TopBar_String))

        SettingsItem(
            icon = Icons.Outlined.Info,
            title = stringResource(R.string.New_SettingsScreen_about),
            onClick = navigateToAbout
        )

        SettingsItem(
            icon = Icons.Outlined.Code,
            title = stringResource(R.string.New_SettingsScreen_version),
            trailingContent = {
                Text(
                    text = stringResource(R.string.VersionNumber),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        )

        SettingsItem(
            icon = Icons.Outlined.Book,
            title = stringResource(R.string.New_SettingsScreen_update_log),
            onClick = navigateToUpdateLog
        )

        SettingsItem(
            icon = Icons.Outlined.FolderDelete,
            title = stringResource(R.string.DeleteDataBackup_title),
            onClick = navigateToDeletedScreen
        )
    }
}

// SettingsCategory, SettingsItem, SettingsDivider 和 CustomDialog 保持不变

@Composable
fun SettingsCategory(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .fillMaxWidth()
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val containerColor = if (onClick != null) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            trailingContent?.invoke()
        }
    }
}

@Composable
fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 8.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteTopAppBar(
    title: String,
    canNavigationBack: Boolean,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    navigationUp: () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = { Text(title) },
        modifier = modifier,
        scrollBehavior = scrollBehavior,
        navigationIcon = {
            if (canNavigationBack) {
                IconButton(onClick = navigationUp) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = null
                    )
                }
            }
        }
    )
}