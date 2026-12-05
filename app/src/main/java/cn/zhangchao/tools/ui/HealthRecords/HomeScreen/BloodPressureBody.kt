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
import androidx.compose.ui.unit.dp
import cn.zhangchao.tools.R
import cn.zhangchao.tools.data.entities.BloodPressure
import cn.zhangchao.tools.ui.CommonUi.DeleteConfirmationDialog
import cn.zhangchao.tools.ui.navigation.NavigationDestination

object BloodPressureScreenDestination: NavigationDestination{
    override val route: String = "blood_pressure"
    override val titleRes: Int = R.string.BloodPressure
}

@Composable
fun BloodPressureBody(
    modifier: Modifier = Modifier,
    bloodPressureList: List<BloodPressure>,
    onDelete:(BloodPressure) -> Unit,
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
                    modifier = Modifier.weight(1.6f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge
                )
                VerticalDivider(
                    modifier = Modifier
                        .height(16.dp), // 可选，与子元素对齐
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.blood_pressure_app_systolic),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge
                )
                VerticalDivider(
                    modifier = Modifier
                        .height(16.dp), // 可选，与子元素对齐
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.blood_pressure_app_diastolic),
                    modifier = Modifier.weight(1f),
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
                    modifier = Modifier.weight(0.6f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        // 2. 数据部分用LazyVerticalGrid
        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(items= bloodPressureList, key = {it.id}) { bloodPressure ->
                BloodPressureTableCell(
                    bloodPressure = bloodPressure,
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
    bloodPressure: BloodPressure,
    onDelete:(BloodPressure) -> Unit,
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
                text = dateFormat(bloodPressure.createDate),
                modifier = Modifier.weight(1.6f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge
            )
            VerticalDivider(
                modifier = Modifier
                    .height(32.dp), // 可选，与子元素对齐
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = bloodPressure.systolic,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                color = if (bloodPressure.systolic.toInt() <= 120) Color.Unspecified
                else if (bloodPressure.systolic.toInt() <= 140) Color(0xFFFF9800)
                else Color.Red
            )
            VerticalDivider(
                modifier = Modifier
                    .height(32.dp), // 可选，与子元素对齐
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = bloodPressure.diastolic,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                color = if (bloodPressure.diastolic.toInt() <= 80) Color.Unspecified
                else if (bloodPressure.diastolic.toInt() <= 90) Color(0xFFFF9800)
                else Color.Red
            )
            VerticalDivider(
                modifier = Modifier
                    .height(32.dp), // 可选，与子元素对齐
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.weight(0.6f)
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
                onDelete(bloodPressure)
                showDeleteDialog = false
            },
            onDeleteCancel = {
                showDeleteDialog = false
            },
            tipsRes = R.string.delete_question
        )
    }
}