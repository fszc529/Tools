package cn.zhangchao.tools

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.navigation.AppNavGraph
import cn.zhangchao.tools.ui.settings.SettingsViewModel
import cn.zhangchao.tools.ui.theme.ToolsTheme

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@RequiresPermission(value = "android.permission.POST_NOTIFICATIONS")
@Composable
fun ToolsApp(
    navController: NavHostController = rememberNavController(),
    viewModel: SettingsViewModel = viewModel (factory = AppViewModelProvider.Factory),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState.isDarkModeBySystem) viewModel.updateIsDarkMode(viewModel.isSystemInDarkTheme(context))

    ToolsTheme(uiState.isDarkMode) {
        AppNavGraph(
            navController = navController,
            isDarkMode = uiState.isDarkMode,
            isSystemDarkMode = uiState.isDarkModeBySystem,
            onDarkModeChange = {viewModel.updateIsDarkMode(it)},
            onSystemDarkModeChange = {viewModel.updateSystemIsDarkMode(it)}
        )
    }
}