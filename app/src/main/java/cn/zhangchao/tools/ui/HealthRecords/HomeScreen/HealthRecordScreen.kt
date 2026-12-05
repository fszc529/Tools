package cn.zhangchao.tools.ui.HomeScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import cn.zhangchao.tools.R
import cn.zhangchao.tools.data.entities.BloodPressure
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.HealthRecords.HomeScreen.BloodPressureBody
import cn.zhangchao.tools.ui.CommonUi.DeleteConfirmationDialog
import cn.zhangchao.tools.ui.HealthRecords.HomeScreen.HealthRecordViewModel
import cn.zhangchao.tools.ui.HealthRecords.HomeScreen.UricAcidBody
import cn.zhangchao.tools.ui.HealthRecords.HomeScreen.UricAcidViewModel
import cn.zhangchao.tools.ui.note.NoteDetailsDestination
import cn.zhangchao.tools.ui.theme.ToolsTheme

enum class HealthRecord {
    BLOOD_PRESSURE, URIC_ACID
}

object HealthRecordDestination: NavigationDestination{
    override val route: String = "health_record"
    override val titleRes: Int = R.string.health_record
    val screenStateArg = "screenState"
    val routeWithArg = "${NoteDetailsDestination.route}/{$screenStateArg}"
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthRecordScreen(
    navigateToBack: () -> Unit,
    navigateToEntryBloodPressure: () -> Unit,
    navigateToEntryUricAcid: () -> Unit,
    bloodPressureViewModel: BloodPressureViewModel = viewModel(factory = AppViewModelProvider.Factory),
    uricAcidViewModel: UricAcidViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uricAcidUiState by uricAcidViewModel.homeUiState.collectAsStateWithLifecycle()
    val bloodPressureUiState by bloodPressureViewModel.homeUiState.collectAsStateWithLifecycle()
    var showAllDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var currentRecordState by rememberSaveable { mutableStateOf(HealthRecord.BLOOD_PRESSURE) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(HealthRecordDestination.titleRes),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    IconButton(onClick = {
                        showAllDeleteDialog = true
                    }) {
                        Icon(Icons.Default.DeleteSweep,contentDescription = null)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {navigateToBack()}) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack,contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton ={
            when(currentRecordState) {
                HealthRecord.BLOOD_PRESSURE -> {
                    ExtendedFloatingActionButton(
                        onClick = { navigateToEntryBloodPressure() },
                        icon = { Icon(Icons.Default.Add, contentDescription = "添加") },
                        text = { Text(stringResource(R.string.blood_pressure_app_add_new_record)) },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                HealthRecord.URIC_ACID -> {
                    ExtendedFloatingActionButton(
                        onClick = { navigateToEntryUricAcid() },
                        icon = { Icon(Icons.Default.Add, contentDescription = "添加") },
                        text = { Text(stringResource(R.string.blood_pressure_app_add_new_record)) },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentRecordState == HealthRecord.BLOOD_PRESSURE,
                    onClick = { currentRecordState = HealthRecord.BLOOD_PRESSURE },
                    icon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (currentRecordState == HealthRecord.BLOOD_PRESSURE) Icons.Filled.HealthAndSafety else Icons.Outlined.HealthAndSafety,
                                contentDescription = null
                            )
                            if (currentRecordState == HealthRecord.BLOOD_PRESSURE) {
                                Text(
                                    text = stringResource(R.string.blood_pressure),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                )
                NavigationBarItem(
                    selected = currentRecordState == HealthRecord.URIC_ACID,
                    onClick = { currentRecordState = HealthRecord.URIC_ACID },
                    icon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (currentRecordState == HealthRecord.URIC_ACID) Icons.Filled.HealthAndSafety else Icons.Outlined.HealthAndSafety,
                                contentDescription = null
                            )
                            if (currentRecordState == HealthRecord.URIC_ACID) {
                                Text(
                                    text = stringResource(R.string.uric_acid),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                )
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(it),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (currentRecordState) {
                HealthRecord.BLOOD_PRESSURE -> {
                    Text(
                        stringResource(R.string.BloodPressure),
                        style = MaterialTheme.typography.titleLarge
                    )
                    BloodPressureBody(
                        bloodPressureList = bloodPressureUiState.bloodPressureList,
                        onDelete = bloodPressureViewModel::delete,
                        dateFormat = bloodPressureViewModel::formatDate
                    )
                }
                HealthRecord.URIC_ACID -> {
                    Text(
                        stringResource(R.string.UricAcid),
                        style = MaterialTheme.typography.titleLarge
                    )
                    UricAcidBody(
                        uricAcidList = uricAcidUiState.uricAcidList,
                        onDelete = uricAcidViewModel::delete,
                        dateFormat = uricAcidViewModel::formatDate
                    )
                }
            }
        }
    }
    if ( showAllDeleteDialog ) {
        DeleteConfirmationDialog(
            onDeleteConfirm = {
                when (currentRecordState) {
                    HealthRecord.BLOOD_PRESSURE -> {
                        bloodPressureViewModel.deleteAllData()
                    }
                    HealthRecord.URIC_ACID -> {
                        uricAcidViewModel.deleteAllData()
                    }
                }
                showAllDeleteDialog = false
            },
            onDeleteCancel = {
                showAllDeleteDialog = false
            },
            tipsRes = R.string.delete_question
        )
    }
}

@Composable
fun Test() {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = {  }) {
            Text(
                stringResource(R.string.BloodPressure)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = {  }) {
            Text(
                stringResource(R.string.UricAcid)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Preview(showBackground = true)
@Composable
fun BloodPressurePreview() {
    val a: Long = 0
    BloodPressureBody(
        onDelete = {},
        bloodPressureList = listOf(
            BloodPressure(id = 2, systolic = "140", diastolic = "90", createDate = 0)
        ),
        dateFormat = {a->
            a.toString()
        }
    )
}

@Preview(showBackground = true)
@Composable
fun TestPreview() {
    ToolsTheme {
        Test()
    }
}