package cn.zhangchao.tools.ui.EntryScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.navigation.NavigationDestination

object EntryBloodPressureDestination: NavigationDestination{
    override val route: String = "add_blood_pressure"
    override val titleRes: Int = R.string.add_blood_pressure_record
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryBloodPressureScreen(
    navigateToBack: () -> Unit,
    viewModel: EntryBloodPressureViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {

    val uiState by viewModel.bloodPressureUiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(EntryBloodPressureDestination.titleRes),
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
        },
    ) { innerPadding ->
        AddMedicineForm(
            modifier = Modifier.padding(innerPadding),
            bloodPressureDetails = uiState.bloodPressureDetails,
            updateValue = viewModel::updateBloodPressure,
            onSave = {
                viewModel.saveBloodPressure()
                navigateToBack()
            }
        )
    }
}

@Composable
fun AddMedicineForm(
    modifier: Modifier = Modifier,
    bloodPressureDetails: BloodPressureDetails,
    updateValue: (BloodPressureDetails) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.add_new_blood_pressure_record),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 药品名称输入
            OutlinedTextField(
                value = bloodPressureDetails.systolic,
                onValueChange = { updateValue(bloodPressureDetails.copy(systolic = it)) },
                label = { Text(stringResource(R.string.blood_pressure_systolic)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = bloodPressureDetails.systolic.isBlank(),
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 服药间隔输入
            OutlinedTextField(
                value = bloodPressureDetails.diastolic,
                onValueChange = { updateValue(bloodPressureDetails.copy(diastolic = it)) },
                label = { Text(stringResource(R.string.blood_pressure_diastolic)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = bloodPressureDetails.diastolic.isBlank(),
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 添加按钮
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = bloodPressureDetails.diastolic.isNotBlank() && bloodPressureDetails.systolic.isNotBlank()
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加")
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.add_blood_pressure_record))
            }
        }
    }
}

@Preview
@Composable
fun AddMedicineFormPreview() {
    AddMedicineForm(
        bloodPressureDetails = BloodPressureDetails(diastolic = "140",systolic = "80" ),
        updateValue = {  },
        onSave = {  }
    )
}