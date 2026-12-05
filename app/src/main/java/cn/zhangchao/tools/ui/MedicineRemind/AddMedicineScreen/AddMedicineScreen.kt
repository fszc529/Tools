package cn.zhangchao.tools.ui.AddMedicineScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import kotlinx.coroutines.launch
import java.util.*
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.AppViewModelProvider

object AddMedicineScreenDestination: NavigationDestination {
    override val route: String = "add_medicine_record"
    override val titleRes: Int = R.string.add_screen_title
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicineScreen(
    navigateToBack: () -> Unit,
    viewModel: AddMedicineViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(AddMedicineScreenDestination.titleRes),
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
                viewModel.saveMedicine()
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
    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.add_new_medicine),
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
                        isError = medicineDetail.name.isBlank(),
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Next
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 药品类型输入
                    OutlinedTextField(
                        value = medicineDetail.type,
                        onValueChange = { updateValue(medicineDetail.copy(type = it)) },
                        label = { Text(stringResource(R.string.medicine_type)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = medicineDetail.name.isBlank(),
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Done
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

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
                    Spacer(modifier = Modifier.height(16.dp))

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
                                medicineDetail.dosage.isNotBlank() &&
                                medicineDetail.unit.isNotBlank()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "添加")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.add_medicine))
                    }
                }
            }
        }
    }

}

@Composable
fun SelectTextField(
    @StringRes labelString: Int,
    options: List<String>,
    selectedInterval: String,
    onIntervalSelected: (String) -> Unit,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    // 用于显示文本字段的值
    val textFieldValue = remember(selectedInterval) {
        mutableStateOf(TextFieldValue(selectedInterval))
    }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = textFieldValue.value,
            onValueChange = {
                // 阻止直接编辑，只能通过下拉选择
                if (it.text in options) {
                    textFieldValue.value = it
                    onIntervalSelected(it.text)
                }
            },
            label = { Text(stringResource(labelString)) },
            readOnly = true,  // 设置为只读，强制用户通过下拉选择
            trailingIcon = {
                Icon(Icons.Default.ArrowDropDown, null,modifier = Modifier.clickable { expanded = true })
            },
            modifier = Modifier.fillMaxWidth(),
            isError = isError
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option)},
                    onClick = {
                        textFieldValue.value = TextFieldValue(option)
                        onIntervalSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview
@Composable
fun AddMedicineFormPreview() {
    AddMedicineForm(
        medicineDetail = MedicineDetails(name = "非布司他", type = "降尿酸", intervalDays = "2", dosage = "半", startDate = 0, ),
        updateValue = {  },
        onSave = {  }
    )
}