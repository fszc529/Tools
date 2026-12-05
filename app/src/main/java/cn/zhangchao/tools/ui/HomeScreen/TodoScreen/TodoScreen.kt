package cn.zhangchao.tools.ui.HomeScreen.TodoScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.R
import cn.zhangchao.tools.data.entities.Todo
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.CommonUi.DeleteConfirmationDialog

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun TodoScreen(
    viewModel: TodoViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val list by viewModel.homeUiState.collectAsStateWithLifecycle()
    val todoUiState by viewModel.todoUiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var showDialogDelete by remember { mutableStateOf(false) }
    var showDialogDeleteAllComplete by remember { mutableStateOf(false) }

    HomeBody(
        onClick = {
            viewModel.updateTodo(it.copy(isComplete = !it.isComplete))
        },
        onDelete = {
            showDialogDelete = true
            viewModel.updateUiState(it)
        },
        onDeleteAllComplete = { showDialogDeleteAllComplete = true },
        onSave = {
            viewModel.saveTodo()
            showDialog = false
        },
        onContentChange = { viewModel.updateUiState(it) },
        list = list.todoList,
        todoContent = todoUiState.todoDetails.content,
        onShowDialogValueChange = { showDialog = it },
        showDialog = showDialog,
    )
    if (showDialogDelete) {
        DeleteConfirmationDialog(
            onDeleteConfirm = {
                viewModel.deleteTodo()
                showDialogDelete = false
            },
            onDeleteCancel = {
                showDialogDelete = false
                viewModel.resetUiState()
            },
            tipsRes = R.string.TodoScreen_AlertDialog_delete
        )
    }
    if (showDialogDeleteAllComplete) {
        DeleteConfirmationDialog(
            onDeleteConfirm = {
                viewModel.deleteAllComplete()
                showDialogDeleteAllComplete = false
            },
            onDeleteCancel = {
                showDialogDeleteAllComplete = false
            },
            tipsRes = R.string.TodoScreen_AlertDialog_delete_all_complete
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeBody(
    modifier: Modifier = Modifier,
    onClick: (Todo) -> Unit,
    onDelete: (Todo) -> Unit,
    onDeleteAllComplete: () -> Unit,
    onSave: () -> Unit,
    onContentChange: (String) -> Unit,
    list: List<Todo>,
    todoContent: String,
    showDialog: Boolean,
    onShowDialogValueChange: (Boolean) -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize(),
    ){

        Button(
            onClick = {
                onShowDialogValueChange(true)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null
            )
        }
        Column(
            modifier = modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row (
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onDeleteAllComplete,
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null
                    )
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                items(items = list, key = { todo -> todo.id }) { item ->
                    TodoItem(
                        modifier = modifier,
                        todo = item,
                        onClick = onClick,
                        onDelete = onDelete,
                    )
                }
            }
        }
    }
    if (showDialog) {
        AddTodoDialog(
            onDismiss = { onShowDialogValueChange(false) },
            onConfirm = onSave,
            onContentChange = onContentChange,
            todoContent = todoContent
        )
    }
}

@Composable
fun TodoItem(
    modifier: Modifier = Modifier,
    todo: Todo,
    onClick: (Todo) -> Unit,
    onDelete: (Todo) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
    ) {
        Row (
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (todo.isComplete) Icons.Default.CheckCircleOutline else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                modifier = Modifier
                    .padding(vertical = 4.dp, horizontal = 8.dp)
                    .size(20.dp)
                    .clickable { onClick(todo) },
            )
            Text(
                text = todo.content,
                textDecoration = if (todo.isComplete) TextDecoration.LineThrough else null,
                modifier = Modifier.weight(1f),
                fontSize = 18.sp,
                color = if (todo.isComplete) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                modifier = Modifier
                    .padding(vertical = 4.dp, horizontal = 8.dp)
                    .size(20.dp)
                    .clickable { onDelete(todo) },
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTodoDialog(
    todoContent: String,
    onContentChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.TodoScreen_AlertDialog_title), fontSize = 16.sp)
        },
        text = {
            Column {
                TextField(
                    value = todoContent,
                    onValueChange = onContentChange,
                    placeholder = { Text(stringResource(R.string.TodoScreen_AlertDialog_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = todoContent.isNotBlank()
            ) {
                Text(stringResource(R.string.TodoScreen_AlertDialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.TodoScreen_AlertDialog_dismiss))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeBody(
        onClick = {},
        onDelete = {},
        onSave = {},
        onContentChange = {},
        list = listOf(),
        todoContent = "",
        onDeleteAllComplete = {},
        showDialog = false,
        onShowDialogValueChange = {}
    )
}

@Preview(showBackground = true)
@Composable
fun DialogPreview() {
    AddTodoDialog(
        onContentChange = {},
        onConfirm = {},
        onDismiss = {},
        todoContent = ""
    )
}