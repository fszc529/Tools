package cn.zhangchao.tools.ui.LogScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.zhangchao.tools.R
import cn.zhangchao.tools.data.UpdateLogList
import cn.zhangchao.tools.ui.navigation.NavigationDestination

object UpdateLogScreenDestination: NavigationDestination{
    override val route: String = "update_log_screen"
    override val titleRes: Int = R.string.update_log_title
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateLogScreen(
    navigateToBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(UpdateLogScreenDestination.titleRes),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(onClick = {navigateToBack()}) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack,contentDescription = null)
                    }
                }
            )
        }
    ) { it ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(it),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(UpdateLogList) { updateLog ->
                UpdateLogItem(
                    title = updateLog.title,
                    content = updateLog.content,
                    updateDate = updateLog.updateDate
                )
            }
        }
    }
}

@Composable
fun UpdateLogItem(
    title: String,
    content: String,
    updateDate: String
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp
            )
            Text(
                text = updateDate,
                fontSize = 12.sp
            )
            Text(
                text = content,
                fontSize = 12.sp
            )
        }
    }
}

@Preview
@Composable
fun UpdateLogScreenPreview() {
    UpdateLogScreen(
        navigateToBack = {}
    )
}

@Preview
@Composable
fun UpdateLogItemPreview() {
    UpdateLogItem(
        title = "更新标题",
        content = "更新内容",
        updateDate = "更新日期"
    )
}