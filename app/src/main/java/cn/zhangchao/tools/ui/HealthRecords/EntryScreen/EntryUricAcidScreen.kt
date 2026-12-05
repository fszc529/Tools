package cn.zhangchao.tools.ui.HealthRecords.EntryScreen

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

object EntryUricAcidDestination: NavigationDestination{
    override val route: String = "add_uric_acid"
    override val titleRes: Int = R.string.add_blood_pressure_record
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryUricAcidScreen(
    navigateToBack: () -> Unit,
    viewModel: EntryUricAcidViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {

    val uiState by viewModel.uricAcidUiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(EntryUricAcidDestination.titleRes),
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
            uricAcidDetails = uiState.uricAcidDetails,
            updateValue = viewModel::updateUricAcid,
            onSave = {
                viewModel.saveUricAcid()
                navigateToBack()
            }
        )
    }
}

@Composable
fun AddMedicineForm(
    modifier: Modifier = Modifier,
    uricAcidDetails: UricAcidDetails,
    updateValue: (UricAcidDetails) -> Unit,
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
                text = stringResource(R.string.add_new_uric_acid_record),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 药品名称输入
            OutlinedTextField(
                value = uricAcidDetails.uricAcid,
                onValueChange = { updateValue(uricAcidDetails.copy(uricAcid = it)) },
                label = { Text(stringResource(R.string.uric_acid_value)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = uricAcidDetails.uricAcid.isBlank(),
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 添加按钮
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = uricAcidDetails.uricAcid.isNotBlank()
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
        uricAcidDetails = UricAcidDetails(uricAcid = "340"),
        updateValue = {  },
        onSave = {  }
    )
}