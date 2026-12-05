package cn.zhangchao.tools.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.R
import cn.zhangchao.tools.data.entities.Note
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.navigation.NavigationDestination

object SearchDestination: NavigationDestination {
    override val route: String = "search"
    override val titleRes: Int = R.string.SearchScreen_title
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    onNoteClick: (Int) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = AppViewModelProvider.Factory)
){
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            NoteTopAppBar(
                title = stringResource(SearchDestination.titleRes),
                canNavigationBack = true,
                navigationUp = navigateBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        CenterTitleTopAppBar(
            modifier = modifier.padding(innerPadding),
            query = searchQuery,
            onQueryChange = viewModel::onSearchQueryChanged,
            onSearch = viewModel::onSearch,
            searchResultsTile = searchResults.map { it.title },
            searchResults = searchResults,
            onResultClick = { title ->
                // 点击搜索结果时找到对应笔记
                val note = searchResults.firstOrNull { it.title == title }
                note?.let { onNoteClick(it.id) }
            },
            formatDate = viewModel::formatDate,
            supportingContent = { title ->
                // 搜索结果预览内容
                val note = searchResults.firstOrNull { it.title == title }
                note?.let {
                    Text(
                        text = it.content.take(50) + if (it.content.length > 50) "..." else "",
                        maxLines = 1,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            },
            onNoteClick = onNoteClick
        )
    }
}

// 使用实验性 Material3 API 的注解
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenterTitleTopAppBar(
    onNoteClick: (Int) -> Unit,
    modifier: Modifier = Modifier,          // 修饰符
    query: String,                          // 当前搜索查询文本
    onQueryChange: (String) -> Unit,       // 查询文本变化时的回调
    onSearch: (String) -> Unit,            // 执行搜索时的回调
    searchResultsTile: List<String>,           // 搜索结果列表
    searchResults: List<Note>,
    onResultClick: (String) -> Unit,       // 点击搜索结果项的回调
    // 自定义选项
    placeholder: @Composable () -> Unit = { Text(stringResource(R.string.search)) },  // 占位符内容
    leadingIcon: @Composable (() -> Unit)? = { Icon(Icons.Default.Search, contentDescription = "搜索") },  // 前导图标
    trailingIcon: @Composable (() -> Unit)? = null,         // 尾部图标
    supportingContent: (@Composable (String) -> Unit)? = null,  // 搜索结果项的辅助内容
    leadingContent: (@Composable () -> Unit)? = null,       // 搜索结果项的前导内容
    formatDate: (Long) -> String
) {
    // 跟踪搜索栏的展开状态（使用 rememberSaveable 以便在配置更改时保存状态）
    var expanded by rememberSaveable { mutableStateOf(false) }

    // 使用 Box 布局作为容器
    Box(
        modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true }  // 语义属性，用于无障碍访问
    ) {
        // Material3 搜索栏组件
        SearchBar(
            modifier = Modifier
                .align(Alignment.TopCenter)  // 顶部居中对齐
                .semantics { traversalIndex = 0f },  // 设置遍历顺序
            inputField = {
                // 可定制的输入字段实现
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = {
                        onSearch(query)     // 执行搜索回调
                        expanded = false    // 收起搜索栏
                    },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },  // 展开状态变化回调
                    placeholder = placeholder,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon
                )
            },
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            if (searchResults.isNotEmpty()) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = searchResults, key = {it.id}) { note ->
                        NoteItem(
                            note = note,
                            onNoteClick = { onNoteClick(note.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            formatDate = formatDate
                        )
                    }
                }
            } else if (query.isNotEmpty()) {
                // 无结果提示
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.noResult), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

// 笔记项组件
@Composable
fun NoteItem(
    note: Note,
    onNoteClick: () -> Unit,
    formatDate: (Long) -> String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onNoteClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ){
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = note.content.take(100) + if (note.content.length > 100) "..." else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatDate(note.createTime),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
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
                        contentDescription = stringResource(R.string.back_button)
                    )
                }
            }
        }
    )
}