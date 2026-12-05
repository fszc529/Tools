package cn.zhangchao.tools.ui.NumberToChinese

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import cn.zhangchao.tools.ui.theme.ToolsTheme

object NumberToChineseDestination: NavigationDestination {
    override val route: String = "NumberToChinese"
    override val titleRes: Int = R.string.NumberToChinese
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumberToChineseScreen(
    navigateToBack: () -> Unit,
    navigateToDeveloper: () -> Unit
) {
    var numStr by remember { mutableStateOf("") }
    var numDouble = numStr.toDoubleOrNull() ?: 0.0
    val context = LocalContext.current
    var Str = NumberToChinese.convert(numDouble)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {Text(stringResource(NumberToChineseDestination.titleRes))},
                navigationIcon = {
                    IconButton(onClick = {navigateToBack()}) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack,contentDescription = null)
                    }
                }
            )
        }
    ) { inner ->
        MainItem (
            modifier = Modifier.padding(inner),
            numStr = numStr,
            onValueChanged = {numStr = it},
            label = {Text(stringResource(R.string.label))},
            context = context,
            onReClick = {numStr = ""},
            Str = Str,
            navigateToDeveloper = navigateToDeveloper
        )
    }
}

@Composable
fun MainItem(
    modifier: Modifier = Modifier,
    navigateToDeveloper: () -> Unit,
    numStr:String,
    onValueChanged: (String) -> Unit,
    label: @Composable () -> Unit,
    context: Context,
    onReClick: () -> Unit,
    Str: String
){
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item{
            Column (
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Image(
                    painter = painterResource(R.drawable.r_c),
                    contentDescription = null,
                    modifier = Modifier.size(300.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                TextField(
                    label = label,
                    value = numStr,
                    onValueChange = onValueChanged,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(40.dp))
                Row {
                    Button(
                        onClick = onReClick
                    ) {
                        Text(stringResource(R.string.re))
                    }
                    Spacer(modifier = Modifier.width(24.dp))
                    Button(
                        onClick = { navigateToDeveloper() }
                    ) {
                        Text(stringResource(R.string.button))
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    stringResource(R.string.result, Str),
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(20.dp))
                if (Str != "") {
                    Button(
                        onClick = {
                            // 获取剪贴板服务
                            val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            // 创建 ClipData 对象
                            val clipData = ClipData.newPlainText("", Str)
                            // 写入剪贴板
                            clipboardManager.setPrimaryClip(clipData)
                            // 可选：显示Toast提示
                            Toast.makeText(context, context.getString(R.string.copyTextTo), Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text(stringResource(R.string.copyText))
                    }
                }
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
fun NumberToChineseScreenPreview(){
    ToolsTheme {
        NumberToChineseScreen(
            navigateToBack = {  },
            navigateToDeveloper = {   }
        )
    }
}