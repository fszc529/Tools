package cn.zhangchao.tools.ui.note


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.home.NoteTopAppBar
import cn.zhangchao.tools.ui.theme.ToolsTheme
import kotlinx.coroutines.launch

object NoteEditDestination: NavigationDestination {
    override val route: String = "item_edit"
    override val titleRes: Int = R.string.edit_note_title
    const val itemIdArg = "itemId"
    val routeWithArgs = "$route/{$itemIdArg}"

}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditScreen(
    navigationBack: () -> Unit,
    onNavigationUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoteEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
){
    val uiState by viewModel.noteUiState.collectAsStateWithLifecycle()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    Scaffold(
        topBar = {
            NoteTopAppBar(
                title = stringResource(NoteEditDestination.titleRes),
                canNavigationBack = true,
                navigationUp = onNavigationUp,
            )
        },
        modifier = modifier
    ) { innerPadding ->
        // 平板设备使用更大的边距和居中布局
        val contentPadding = if (isTablet) {
            PaddingValues(
                start = 48.dp,
                end = 48.dp,
                top = innerPadding.calculateTopPadding() + 24.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp
            )
        } else {
            innerPadding
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = if (isTablet) Alignment.TopCenter else Alignment.TopStart
        ) {
            NoteEntryBody(
                noteUiState = uiState,
                onNoteValueChange = viewModel::updateUiState,
                onSaveClick = {
                    viewModel.updateNote()
                    navigationBack()
                },
                modifier = Modifier
                    .padding(contentPadding)
                    .verticalScroll(rememberScrollState())
                    .widthIn(max = if (isTablet) 800.dp else Dp.Unspecified),
                isTablet = isTablet
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Preview(showBackground = true)
@Composable
fun NtoeEditScreenPreview() {
    ToolsTheme {
        NoteEditScreen(navigationBack = { /*Do nothing*/ }, onNavigationUp = { /*Do nothing*/ })
    }
}