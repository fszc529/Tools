package cn.zhangchao.tools.ui.note

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.AppViewModelProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cn.zhangchao.tools.ui.home.NoteTopAppBar
import cn.zhangchao.tools.ui.theme.ToolsTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Currency
import java.util.Locale

object NoteEntryDestination: NavigationDestination {
    override val route: String = "item_entry"
    override val titleRes: Int = R.string.note_entry_title
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEntryScreen(
    navigationBack: () -> Unit,
    onNavigationUp: () -> Unit,
    canNavigationBack: Boolean = true,
    viewModel: NoteEntryViewModel = viewModel(factory = AppViewModelProvider.Factory)
)
    {
        val uiState by viewModel.noteUiState.collectAsStateWithLifecycle()
        val configuration = LocalConfiguration.current
        val isTablet = configuration.screenWidthDp >= 600

        Scaffold(
            topBar = {
                NoteTopAppBar(
                    title = stringResource(NoteEntryDestination.titleRes),
                    canNavigationBack = canNavigationBack,
                    navigationUp = onNavigationUp,
                )
            },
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
                        viewModel.saveNote()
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

@Composable
fun NoteEntryBody(
    noteUiState: NoteUiState,
    onNoteValueChange: (NoteDetails) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
    isTablet: Boolean = false
) {
    Column(
        modifier = modifier.padding(if (isTablet) 24.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (isTablet) 32.dp else 24.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isTablet) 4.dp else 2.dp)
        ) {
            NoteInputForm(
                noteDetails = noteUiState.noteDetails,
                onValueChange = onNoteValueChange,
                modifier = Modifier.padding(if (isTablet) 24.dp else 16.dp),
                isTablet = isTablet
            )
        }

        if (!noteUiState.isEntryValid) {
            Text(
                text = stringResource(R.string.required_fields),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = if (isTablet) 24.dp else 16.dp)
            )
        }

        Button(
            onClick = onSaveClick,
            enabled = noteUiState.isEntryValid,
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = if (isTablet) 4.dp else 2.dp,
                pressedElevation = if (isTablet) 8.dp else 4.dp
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Save,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = stringResource(R.string.save_action),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun NoteInputForm(
    noteDetails: NoteDetails,
    modifier: Modifier = Modifier,
    onValueChange: (NoteDetails) -> Unit,
    enabled: Boolean = true,
    isTablet: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (isTablet) 24.dp else 20.dp)
    ) {
        OutlinedTextField(
            value = noteDetails.title,
            onValueChange = { onValueChange(noteDetails.copy(title = it)) },
            label = { Text(stringResource(R.string.note_name_req)) },
            textStyle = if (isTablet) MaterialTheme.typography.titleLarge
            else MaterialTheme.typography.titleMedium,
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next
            )
        )

        OutlinedTextField(
            value = noteDetails.content,
            onValueChange = { onValueChange(noteDetails.copy(content = it)) },
            label = { Text(stringResource(R.string.note_content_req)) },
            textStyle = if (isTablet) MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp)
            else MaterialTheme.typography.bodyLarge,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (isTablet) 200.dp else 150.dp),
            enabled = enabled,
            maxLines = if (isTablet) 15 else 10,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NoteEntryScreenPreview() {
    ToolsTheme {
        NoteEntryBody(noteUiState = NoteUiState(
            NoteDetails(
                title = "title", content = "content", createTime = 0
            )
        ), onNoteValueChange = {}, onSaveClick = {})
    }
}