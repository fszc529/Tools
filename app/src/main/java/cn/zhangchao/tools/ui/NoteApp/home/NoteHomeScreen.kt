package cn.zhangchao.tools.ui.home

import android.app.Activity
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.R
import cn.zhangchao.tools.data.entities.Note
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import cn.zhangchao.tools.ui.theme.ToolsTheme

object NoteHomeDestination: NavigationDestination {
    override val route: String = "note_home"
    override val titleRes: Int = R.string.NoteHome_Screen_title
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteHomeScreen(
    navigationToSearch: () -> Unit,
    navigationToBack: () -> Unit,
    navigationToNoteEntry: () -> Unit,
    navigationToNoteUpdate: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoteHomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val (expanded, setExpanded) = remember { mutableStateOf(false) }
    val (selectedIndex, setSelectedIndex) = remember { mutableIntStateOf(-1) }
    val homeUiState by viewModel.homeUiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current
    var dialog by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    // 检测是否为平板设备
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = colorScheme.surfaceContainerLowest,
        topBar = {
            TheTopBar(
                scrollBehavior = scrollBehavior,
                navigationToSearch = navigationToSearch,
                total = "${homeUiState.noteList.size}",
                navigationUp = navigationToBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigationToNoteEntry,
                shape = CircleShape,
                containerColor = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .padding(
                        end = WindowInsets.safeDrawing.asPaddingValues()
                            .calculateEndPadding(LocalLayoutDirection.current)
                    )
                    .shadow(8.dp, shape = CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.note_entry_title),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) { innerPadding ->
        HomeBody(
            formatDate = viewModel::formatDate,
            noteList = homeUiState.noteList,
            onNoteClick = navigationToNoteUpdate,
            modifier = modifier.fillMaxSize(),
            contentPadding = innerPadding,
            isTablet = isTablet
        )

        if (dialog) {
            ExitConfirmationDialog(
                onExitConfirm = { (context as? Activity)?.finish() },
                onExitCancel = { dialog = false }
            )
        }
    }
}

@Composable
private fun HomeBody(
    formatDate: (Long) -> String,
    noteList: List<Note>,
    onNoteClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    isTablet: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .background(colorScheme.surfaceContainerLowest)
    ) {
        if (noteList.isEmpty()) {
            EmptyNoteList(contentPadding, colorScheme)
        } else {
            if (isTablet) {
                TabletNoteList(
                    formatDate = formatDate,
                    noteList = noteList,
                    onNoteClick = { onNoteClick(it.id) },
                    contentPadding = contentPadding,
                    modifier = modifier
                )
            } else {
                PhoneNoteList(
                    formatDate = formatDate,
                    noteList = noteList,
                    onNoteClick = { onNoteClick(it.id) },
                    contentPadding = contentPadding,
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
private fun EmptyNoteList(
    contentPadding: PaddingValues,
    colorScheme: ColorScheme
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        Icon(
            imageVector = Icons.Outlined.NoteAdd,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.no_note_description),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge.copy(
                color = colorScheme.onSurface.copy(alpha = 0.8f)
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhoneNoteList(
    formatDate: (Long) -> String,
    noteList: List<Note>,
    onNoteClick: (Note) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding
    ) {
        items(items = noteList, key = { it.id }) { note ->
            NoteCard(
                formatDate = formatDate,
                note = note,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { onNoteClick(note) }
                    .animateItemPlacement()
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TabletNoteList(
    formatDate: (Long) -> String,
    noteList: List<Note>,
    onNoteClick: (Note) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val columns = when {
        configuration.screenWidthDp >= 1200 -> 3
        configuration.screenWidthDp >= 800 -> 2
        else -> 1
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = noteList, key = { it.id }) { note ->
            NoteCard(
                formatDate = formatDate,
                note = note,
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .clickable { onNoteClick(note) }
                    .animateItemPlacement()
                    .fillMaxWidth()
            )
        }
    }
}

// NoteCard 和 TheTopBar 保持不变

@Composable
fun NoteCard(
    formatDate: (Long) -> String,
    note: Note,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerHigh,
            contentColor = colorScheme.onSurface
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (note.content.isNotBlank()) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = formatDate(note.createTime),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TheTopBar(
    total: String,
    navigationToSearch: () -> Unit,
    navigationUp: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val colorScheme = MaterialTheme.colorScheme

    CenterAlignedTopAppBar(
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = colorScheme.primaryContainer,
            titleContentColor = colorScheme.onPrimaryContainer,
            actionIconContentColor = colorScheme.onPrimaryContainer,
            navigationIconContentColor = colorScheme.onPrimaryContainer
        ),
        title = {
            Text(
                text = stringResource(NoteHomeDestination.titleRes, total),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
            )
        },
        navigationIcon = {
            IconButton(onClick = navigationUp) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back_button)
                )
            }
        },
        actions = {
            IconButton(
                onClick = navigationToSearch,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "搜索",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    )
}

@Composable
fun ExitConfirmationDialog(
    onExitConfirm: () -> Unit,
    onExitCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = { /* Do nothing */ },
        title = {
            Text(
                stringResource(R.string.exit),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                stringResource(R.string.exit_question),
                style = MaterialTheme.typography.bodyLarge
            )
        },
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = colorScheme.surfaceContainerHigh,
        titleContentColor = colorScheme.onSurface,
        textContentColor = colorScheme.onSurface.copy(alpha = 0.8f),
        dismissButton = {
            TextButton(
                onClick = onExitCancel,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colorScheme.primary
                )
            ) {
                Text(
                    text = stringResource(R.string.cancel),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onExitConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colorScheme.error
                )
            ) {
                Text(
                    text = stringResource(R.string.confirm),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun HomeBodyPreview() {
    ToolsTheme {
        HomeBody(
            formatDate = { timestamp ->
                // 模拟一个格式化结果，不依赖真实时间逻辑
                "2025-01-01"
            },
            listOf(
                Note(1, "Title1", "Content1", 0), Note(2, "Title2", "Content2", 0), Note(3, "Title3", "Content3", 0)
            ), onNoteClick = {},
            isTablet = false)
    }
}

@Preview(showBackground = true)
@Composable
fun HomeBodyEmptyListPreview() {
    ToolsTheme {
        HomeBody(formatDate = { timestamp ->
            // 模拟一个格式化结果，不依赖真实时间逻辑
            "2025-01-01"
        },listOf(), onNoteClick = {},
            isTablet = false)
    }
}

@Preview(showBackground = true)
@Composable
fun NoteCardPreview() {
    ToolsTheme {
        NoteCard(formatDate = { timestamp ->
            // 模拟一个格式化结果，不依赖真实时间逻辑
            "2025-01-01"
        },
            Note(1, "Title", "Content", 0),
        )
    }
}