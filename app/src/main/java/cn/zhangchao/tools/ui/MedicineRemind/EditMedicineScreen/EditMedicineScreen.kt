package cn.zhangchao.tools.ui.EditMedicineScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.ui.AddMedicineScreen.MedicineDetails
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.AddMedicineScreen.SelectTextField
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import kotlinx.coroutines.launch

object EditMedicineScreenDestination: NavigationDestination{
    override val route: String = "edit"
    override val titleRes: Int = R.string.edit_screen_title
    val medicineIdArg: String = "medicineId"
    val routeWithArgs = "$route/{$medicineIdArg}"
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMedicineScreen(
    navigateToBack: () -> Unit,
    viewModel: EditMedicineViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(EditMedicineScreenDestination.titleRes),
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
            medicineDetail = uiState.medicineDetail,
            updateValue = viewModel::updateUiState,
            onSave = {
                viewModel.updateMedicine()
                navigateToBack()
            }
        )
    }

}

@Composable
fun AddMedicineForm(
    modifier: Modifier = Modifier,
    medicineDetail: MedicineDetails,
    updateValue: (MedicineDetails) -> Unit,
    onSave: () -> Unit
) {
    val context = LocalContext.current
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
                text = stringResource(R.string.edit_screen_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 药品名称输入
            OutlinedTextField(
                value = medicineDetail.name,
                onValueChange = { updateValue(medicineDetail.copy(name = it)) },
                label = { Text(stringResource(R.string.medicine_name)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = medicineDetail.name.isBlank()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 服药间隔输入
            OutlinedTextField(
                value = medicineDetail.type,
                onValueChange = { updateValue(medicineDetail.copy(type = it)) },
                label = { Text(stringResource(R.string.medicine_type)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = medicineDetail.name.isBlank()
            )
            Spacer(modifier = Modifier.height(16.dp))
            // 药品名称输入
            SelectTextField(
                labelString = R.string.medicine_intervalDays,
                options = listOf(
                    context.getString(R.string.select_intervalDays_item1),
                    context.getString(R.string.select_intervalDays_item2),
                    context.getString(R.string.select_intervalDays_item3),
                    context.getString(R.string.select_intervalDays_item4)
                ),
                selectedInterval = medicineDetail.intervalDays,
                onIntervalSelected = { updateValue(medicineDetail.copy(intervalDays = it)) },
                isError = medicineDetail.intervalDays.isBlank(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            SelectTextField(
                labelString = R.string.Dosage,
                options = listOf(
                    context.getString(R.string.select_dosage_item1),
                    context.getString(R.string.select_dosage_item2),
                    context.getString(R.string.select_dosage_item3)
                ),
                selectedInterval = medicineDetail.dosage,
                onIntervalSelected = { updateValue(medicineDetail.copy(dosage = it)) },
                isError = medicineDetail.dosage.isBlank(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
            SelectTextField(
                labelString = R.string.unit,
                options = listOf(
                    context.getString(R.string.select_unit_item1),
                    context.getString(R.string.select_unit_item2),
                    context.getString(R.string.select_unit_item3)
                ),
                selectedInterval = medicineDetail.unit,
                onIntervalSelected = { updateValue(medicineDetail.copy(unit = it)) },
                isError = medicineDetail.unit.isBlank(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 添加按钮
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = medicineDetail.name.isNotBlank() &&
                        medicineDetail.intervalDays.isNotBlank() &&
                        medicineDetail.type.isNotBlank() &&
                        medicineDetail.dosage.isNotBlank()
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.save_medicine))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddMedicineFormPreview() {
    AddMedicineForm(
        medicineDetail = MedicineDetails(),
        updateValue = {  },
        onSave = {  }
    )
}