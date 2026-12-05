package cn.zhangchao.tools.ui.HealthRecords.HomeScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cn.zhangchao.tools.R
import cn.zhangchao.tools.data.entities.BloodPressure
import cn.zhangchao.tools.data.entities.UricAcid
import cn.zhangchao.tools.ui.CommonUi.DeleteConfirmationDialog
import cn.zhangchao.tools.ui.navigation.NavigationDestination

object UricAcidDestination: NavigationDestination{
    override val route: String = "blood_pressure"
    override val titleRes: Int = R.string.BloodPressure
}

@Composable
fun UricAcidBody(
    modifier: Modifier = Modifier,
    uricAcidList: List<UricAcid>,
    onDelete:(UricAcid) -> Unit,
    dateFormat: (Long) -> String
) {
    Column(modifier = modifier.padding(16.dp)) {
        // 1. 单独渲染表头
        Card(
            shape = RoundedCornerShape(0.dp),
            border = BorderStroke(width = 0.5.dp, color = MaterialTheme.colorScheme.primary),
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.blood_pressure_app_date),
                    modifier = Modifier.weight(1.4f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge
                )
                VerticalDivider(
                    modifier = Modifier
                        .height(16.dp), // 可选，与子元素对齐
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.uric_acid_value),
                    modifier = Modifier.weight(1.5f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge
                )
                VerticalDivider(
                    modifier = Modifier
                        .height(16.dp), // 可选，与子元素对齐
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.blood_pressure_app_operation),
                    modifier = Modifier.weight(0.8f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        // 2. 数据部分用LazyVerticalGrid
        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(items= uricAcidList, key = {it.id}) { uricAcid ->
                BloodPressureTableCell(
                    uricAcid = uricAcid,
                    onDelete = onDelete,
                    dateFormat = dateFormat
                )
            }
        }
    }
}

@Composable
fun BloodPressureTableCell(
    modifier: Modifier = Modifier,
    uricAcid: UricAcid,
    onDelete:(UricAcid) -> Unit,
    dateFormat: (Long) -> String
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(0.dp),
        border = BorderStroke(width = 0.5.dp, color = MaterialTheme.colorScheme.primary),
        modifier = modifier.padding(horizontal = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = dateFormat(uricAcid.createDate),
                modifier = Modifier.weight(1.4f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge
            )
            VerticalDivider(
                modifier = Modifier
                    .height(32.dp), // 可选，与子元素对齐
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = uricAcid.uricAcid,
                modifier = Modifier.weight(1.5f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                color = if (uricAcid.uricAcid.toInt() <= 370) Color.Unspecified
                else if (uricAcid.uricAcid.toInt() <= 420) Color(0xFFFF9800)
                else Color.Red
            )
            VerticalDivider(
                modifier = Modifier
                    .height(32.dp), // 可选，与子元素对齐
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.weight(0.8f)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null
                )
            }
        }
    }
    if ( showDeleteDialog ){
        DeleteConfirmationDialog(
            onDeleteConfirm = {
                onDelete(uricAcid)
                showDeleteDialog = false
            },
            onDeleteCancel = {
                showDeleteDialog = false
            },
            tipsRes = R.string.delete_question
        )
    }
}

@Preview(showBackground = true)
@Composable
fun UricAcidBodyPreview() {
    val a: Long = 0
    UricAcidBody(
        uricAcidList = listOf(),
        onDelete = {},
        dateFormat = {a->
            a.toString()
        }
    )
}