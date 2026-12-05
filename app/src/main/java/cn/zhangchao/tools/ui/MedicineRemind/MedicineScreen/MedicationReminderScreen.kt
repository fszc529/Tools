package cn.zhangchao.tools.ui.MedicineRemind.MedicineScreen

import android.app.Activity
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import cn.zhangchao.tools.R
import cn.zhangchao.tools.data.entities.Medicine
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.CommonUi.DeleteConfirmationDialog
import cn.zhangchao.tools.ui.CommonUi.ExitConfirmationDialog
import cn.zhangchao.tools.ui.HomeScreen.MedicineViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object MedicineRemindDestination: NavigationDestination{
    override val route: String = "medicine_remind"
    override val titleRes: Int = R.string.MedicineRemind
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationReminderScreen(
    viewModel: MedicineViewModel = viewModel(factory = AppViewModelProvider.Factory),
    navigateToAddMedicine: () -> Unit,
    navigateToEdit: (Int) -> Unit,
    navigateToRecord: () -> Unit,
    navigateToBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val calculateNextDoseDate by viewModel.nextDoseDates.collectAsStateWithLifecycle()
    val isIntervalDayMatchModern by viewModel.medicineMatchStatus.collectAsStateWithLifecycle()
    var showExitDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(MedicineRemindDestination.titleRes),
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
                },
                actions = {
                    Row(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable { navigateToRecord() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                        Text(
                            text = stringResource(R.string.record_screen_title),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navigateToAddMedicine() },
                icon = { Icon(Icons.Default.Add, contentDescription = "添加") },
                text = { Text(stringResource(R.string.add_medicine)) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            items(items = uiState.medicineList, key = {it.id}) { medication ->
                MedicationCard(
                    isIntervalDayMatchModern = isIntervalDayMatchModern[medication] ?: false,
                    medicine = medication,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    calculateNextDoseDate = calculateNextDoseDate[medication] ?: stringResource(R.string.intervalDays_error),
                    onDelete = viewModel::deleteMedicine,
                    navigateToEdit = navigateToEdit,
                    onRecordSave = viewModel::saveRecord,
                    updateEatenMedicineDateValue = viewModel::updateCurrentMedicineState,
                    isSameDate = viewModel.isSameDate(medication.eatenMedicineDate).collectAsStateWithLifecycle().value,
                )
            }

            item {
                Spacer(modifier = Modifier.height(80.dp)) // 为FAB留出空间
            }
        }
    }
    if (showExitDialog) {
        ExitConfirmationDialog(
            onExitConfirm = { (context as? Activity)?.finish() },
            onExitCancel = { showExitDialog = false }
        )
    }

}

@Composable
fun MedicationCard(
    calculateNextDoseDate: String,
    isIntervalDayMatchModern: Boolean,
    medicine: Medicine,
    modifier: Modifier = Modifier,
    onDelete:(Medicine) -> Unit,
    navigateToEdit: (Int) -> Unit,
    onRecordSave: (String, Int) -> Unit,
    isSameDate: Boolean,
    updateEatenMedicineDateValue: (Medicine) -> Unit,
) {
    val borderColor = if (isIntervalDayMatchModern) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        border = BorderStroke(width = 1.dp, color = borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // 药品图标
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Medication,
                        contentDescription = "药品",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 药品信息
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = medicine.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = medicine.type,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // 服药状态标签
                Box(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .background(
                            if (isIntervalDayMatchModern && !isSameDate) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (!isIntervalDayMatchModern || isSameDate ) stringResource(R.string.NotNeedToEatMedicine) else stringResource(R.string.needToEatMedicine),

                        style = MaterialTheme.typography.labelMedium,
                        color = if (isIntervalDayMatchModern && !isSameDate) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Log.e("123","isSameDate=$isSameDate" )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 服药详情
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.Dosage),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (medicine.intervalDays.toInt() == 1) stringResource(R.string.OnceADay, medicine.dosage, medicine.unit )
                        else stringResource(R.string.OnceSomethingDay, medicine.intervalDays,medicine.dosage, medicine.unit),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.nextEatMedicine),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = calculateNextDoseDate,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isIntervalDayMatchModern) FontWeight.Normal else FontWeight.Bold
                        ),
                        color = if (isIntervalDayMatchModern) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))

            // 操作按钮
            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ){
                Spacer(Modifier.weight(1f))
                Card(
                    border = BorderStroke(width = 0.5.dp, color = MaterialTheme.colorScheme.error),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.clickable{showDeleteDialog = true}
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(12.dp,4.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.delete)
                            )
                    }
                }

                Spacer(Modifier.weight(2f))
                Card(
                    border = BorderStroke(width = 0.5.dp, color = MaterialTheme.colorScheme.secondary),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier.clickable{navigateToEdit(medicine.id)}
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(12.dp,4.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.edit))
                    }
                }

                Spacer(Modifier.weight(2f))
                Card(
                    border = if (isIntervalDayMatchModern) {
                        BorderStroke(width = 0.5.dp, color = MaterialTheme.colorScheme.primary)
                    }else{
                        BorderStroke(width = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                         },
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = if (isIntervalDayMatchModern){
                        CardDefaults.cardColors( containerColor = MaterialTheme.colorScheme.primary )
                    }else{
                        CardDefaults.cardColors( containerColor = MaterialTheme.colorScheme.outlineVariant )
                    },
                    modifier = Modifier.clickable{
                        if (isIntervalDayMatchModern){
                            onRecordSave(medicine.name, medicine.id)
                            updateEatenMedicineDateValue(medicine.copy(eatenMedicineDate = System.currentTimeMillis()))

                        }
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(12.dp,4.dp)
                    ) {
                        Icon(
                            Icons.Default.Done,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.EatMedicine),
                            color = if (isIntervalDayMatchModern) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.weight(1f))
            }
        }
    }
    if (showDeleteDialog){
        DeleteConfirmationDialog(
            onDeleteConfirm = {
                onDelete(medicine)
                showDeleteDialog = false
            },
            onDeleteCancel = { showDeleteDialog = false },
            tipsRes = R.string.delete_question
        )
    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Preview(locale = "zh")
@Composable
fun HomeBodyPreview() {
    MedicationCard(
        calculateNextDoseDate = "2025年6月27日",
        isIntervalDayMatchModern = false,
        medicine = Medicine(
            1,
            "非布司他",
            "降尿酸",
            0,
            "1",
            dosage = "半",
            unit = "瓶",
            eatenMedicineDate = 0
        ),
        onDelete = { },
        navigateToEdit = { },
        onRecordSave = { str, num ->
            print("$str+$num")
        },
        updateEatenMedicineDateValue = {},
        isSameDate = false
    )
}