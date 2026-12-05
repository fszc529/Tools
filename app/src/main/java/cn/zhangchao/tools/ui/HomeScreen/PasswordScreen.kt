package cn.zhangchao.tools.ui.HomeScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.navigation.NavigationDestination

object PasswordScreenDestination: NavigationDestination{
    override val route: String = "password_screen"
    override val titleRes: Int = R.string.password_screen_title
}
// 测试页面，生产环境不引入
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordScreen(
    navigateToBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    // 添加状态管理
    var password by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "测试页面",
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
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(modifier).padding(it),
            verticalArrangement = Arrangement.spacedBy(30.dp, alignment = Alignment.Bottom),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(PasswordScreenDestination.titleRes),
                fontSize = 20.sp
            )

            // 密码显示区域
            PasswordTextField(
                value = password,
                onValueChange = { /* 可以通过其他方式更新 */ }
            )

            // 数字键盘
            NumberPad(
                onNumberClick = { number ->
                    if (password.length < 6) { // 假设密码长度限制
                        password += number
                    }
                },
                onBackspaceClick = {
                    if (password.isNotEmpty()) {
                        password = password.dropLast(1)
                    }
                },
                onDoneClick = {
                    // 处理密码验证逻辑
                    if (password.length == 6) {
                        // 导航到下一个界面或验证密码
                    }
                }
            )
            Spacer(Modifier.height(80.dp))
        }
    }


}

@Composable
fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // 用星号显示密码
    val displayValue = "*".repeat(value.length)

    OutlinedTextField(
        value = displayValue,
        onValueChange = onValueChange,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier,
        readOnly = true, // 禁止直接输入
        placeholder = { Text("请输入密码") }
    )
}

@Composable
fun NumberPad(
    onNumberClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 数字行
        listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        ).forEach { rowNumbers ->
            NumberPadRow(numbers = rowNumbers, onNumberClick = onNumberClick)
        }

        // 图标行
        IconPadRow(
            onBackspaceClick = onBackspaceClick,
            onZeroClick = { onNumberClick("0") },
            onDoneClick = onDoneClick
        )
    }
}

@Composable
fun NumberPadRow(
    numbers: List<String>,
    onNumberClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(30.dp, alignment = Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        numbers.forEach { number ->
            NumberButton(
                number = number,
                onClick = { onNumberClick(number) }
            )
        }
    }
}

@Composable
fun PasswordButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (RowScope.() -> Unit)
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .clip(shape = CircleShape)
            .size(65.dp),
        content = content
    )
}

@Composable
fun NumberButton(
    number: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PasswordButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(
            text = number,
            fontSize = 18.sp
        )
    }
}

@Composable
fun IconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    PasswordButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription
        )
    }
}

@Composable
fun IconPadRow(
    onBackspaceClick: () -> Unit,
    onZeroClick: () -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(30.dp, alignment = Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            icon = Icons.Default.Backspace,
            onClick = onBackspaceClick,
            contentDescription = "删除"
        )

        NumberButton(
            number = "0",
            onClick = onZeroClick
        )

        IconButton(
            icon = Icons.Default.Done,
            onClick = onDoneClick,
            contentDescription = "确认"
        )
    }
}

//@Preview(widthDp = 720, heightDp = 720)
@Preview
@Composable
fun PasswordScreenPreview() {
    PasswordScreen(navigateToBack = {})
}