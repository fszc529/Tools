package cn.zhangchao.tools.ui.DeleteDataBackup


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.R
import cn.zhangchao.tools.data.entities.BloodPressure
import cn.zhangchao.tools.data.entities.BloodPressureBackup
import cn.zhangchao.tools.data.entities.Medicine
import cn.zhangchao.tools.data.entities.MedicineBackup
import cn.zhangchao.tools.data.entities.MedicineRecordBackup
import cn.zhangchao.tools.data.entities.NoteBackup
import cn.zhangchao.tools.data.entities.Todo
import cn.zhangchao.tools.data.entities.TodoBackup
import cn.zhangchao.tools.data.entities.UricAcidBackup
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.navigation.NavigationDestination

object DeleteDataBackupScreenDestination: NavigationDestination{
    override val route: String = "delete_data_backup"
    override val titleRes: Int = R.string.DeleteDataBackup_title
}

enum class DeleteData(val str: String) {
    MEDICINE("Medicine"), MEDICINE_RECORD("MedicineRecord"), BLOOD_PRESSURE("BloodPressure"),
    URIC_ACID("UricAcid"), NOTE("Note"), TODO("Todo")
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteDataBackupScreen(
    navigateToBack: ()->Unit,
    viewModel: DeleteDataBackupViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {

    val medicineUiState by viewModel.medicineUiState.collectAsStateWithLifecycle()
    val medicineRecordUiState by viewModel.medicineRecordUiState.collectAsStateWithLifecycle()
    val bloodPressureUiState by viewModel.bloodPressureUiState.collectAsStateWithLifecycle()
    val uricAcidUiState by viewModel.uricAcidUiState.collectAsStateWithLifecycle()
    val noteUiState by viewModel.noteUiState.collectAsStateWithLifecycle()
    val todoUiState by viewModel.todoUiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(DeleteDataBackupScreenDestination.titleRes),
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
    ) {
        DeleteDataBackupBody(
            contentPaddingValues = it,
            medicineList = medicineUiState.medicineList,
            medicineRecordList = medicineRecordUiState.medicineRecordList,
            bloodPressureList = bloodPressureUiState.bloodPressureList,
            uricAcidList = uricAcidUiState.uricAcidList,
            noteList = noteUiState.noteList,
            todoList = todoUiState.todoList,
        )
    }
}

@Composable
fun DeleteDataBackupBody(
    contentPaddingValues: PaddingValues = PaddingValues(),
    medicineList: List<MedicineBackup>,
    medicineRecordList: List<MedicineRecordBackup>,
    bloodPressureList: List<BloodPressureBackup>,
    uricAcidList: List<UricAcidBackup>,
    noteList: List<NoteBackup>,
    todoList: List<TodoBackup>
){
    var uiState by remember { mutableStateOf(DeleteData.MEDICINE) }
    val list = listOf("Medicine", "MedicineRecord", "BloodPressure", "UricAcid", "Note", "Todo")
    Column(
        modifier = Modifier.fillMaxSize().padding(contentPaddingValues)
    ) {
        LazyRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(list) { text ->
                TextButton(
                    onClick = {
                        when(text){
                            "Medicine" -> { uiState = DeleteData.MEDICINE }
                            "MedicineRecord" -> { uiState = DeleteData.MEDICINE_RECORD }
                            "BloodPressure" -> { uiState = DeleteData.BLOOD_PRESSURE }
                            "UricAcid" -> { uiState = DeleteData.URIC_ACID }
                            "Note" -> { uiState = DeleteData.NOTE }
                            "Todo" -> { uiState = DeleteData.TODO }
                        }
                    }
                ) {
                    Text(
                        text = text,
                        textDecoration = if (text == uiState.str) TextDecoration.Underline else null
                    )
                }
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            when(uiState) {
                DeleteData.MEDICINE -> {
                    items(medicineList) {item ->
                        DeleteDataMedicineItem(item)
                    }
                }
                DeleteData.MEDICINE_RECORD -> {
                    items(medicineRecordList) {item ->
                        DeleteDataMedicineRecordItem(item)
                    }
                }
                DeleteData.BLOOD_PRESSURE -> {
                    items(bloodPressureList) {item ->
                        DeleteDataBloodPressureItem(item)
                    }
                }
                DeleteData.URIC_ACID -> {
                    items(uricAcidList) {item ->
                        DeleteDataUricAcidItem(item)
                    }
                }
                DeleteData.NOTE -> {
                    items(noteList) {item ->
                        DeleteDataNoteItem(item)
                    }
                }
                DeleteData.TODO -> {
                    items(todoList) {item ->
                        DeleteDataTodoItem(item)
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteDataTodoRowItem(
    leftStr: String,
    rightStr: String
){
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            text = leftStr
        )
        VerticalDivider(modifier = Modifier.height(20.dp))
        Text(
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            text = rightStr
        )
    }
}

@Composable
fun DeleteDataTodoItem(todoBackup: TodoBackup) {
    Card(
        modifier = Modifier.padding(4.dp)
    ) {
        DeleteDataTodoRowItem(
            leftStr = "id:${todoBackup.id}",
            rightStr = "content:${todoBackup.content}"
        )
        HorizontalDivider()
        DeleteDataTodoRowItem(
            leftStr = "isComplete:${todoBackup.isComplete}",
            rightStr = "updateTime:${todoBackup.updateTime}"
        )
    }
}


@Composable
fun DeleteDataNoteItem(noteBackup: NoteBackup) {
    Card(
        modifier = Modifier.padding(4.dp)
    ) {
        DeleteDataTodoRowItem(
            leftStr = "id:${noteBackup.id}",
            rightStr = "title:${noteBackup.title}"
        )
        HorizontalDivider()
        DeleteDataTodoRowItem(
            leftStr = "content:${noteBackup.content}",
            rightStr = "createTime:${noteBackup.createTime}"
        )
    }
}

@Composable
fun DeleteDataUricAcidItem(uricAcid: UricAcidBackup) {
    Card(
        modifier = Modifier.padding(4.dp)
    ) {
        DeleteDataTodoRowItem(
            leftStr = "id:${uricAcid.id}",
            rightStr = "uricAcid:${uricAcid.uricAcid}"
        )
        HorizontalDivider()
        DeleteDataTodoRowItem(
            leftStr = "createDate:${uricAcid.createDate}",
            rightStr = ""
        )
    }
}

@Composable
fun DeleteDataBloodPressureItem(bloodPressureBackup: BloodPressureBackup) {
    Card(
        modifier = Modifier.padding(4.dp)
    ) {
        DeleteDataTodoRowItem(
            leftStr = "id:${bloodPressureBackup.id}",
            rightStr = "systolic:${bloodPressureBackup.systolic}"
        )
        HorizontalDivider()
        DeleteDataTodoRowItem(
            leftStr = "diastolic:${bloodPressureBackup.diastolic}",
            rightStr = "createDate:${bloodPressureBackup.createDate}"
        )
    }
}

@Composable
fun DeleteDataMedicineRecordItem(
    medicineRecordBackup: MedicineRecordBackup
) {
    Card(
        modifier = Modifier.padding(4.dp)
    ) {
        DeleteDataTodoRowItem(
            leftStr = "id:${medicineRecordBackup.id}",
            rightStr = "medicineId:${medicineRecordBackup.medicineId}"
        )
        HorizontalDivider()
        DeleteDataTodoRowItem(
            leftStr = "record:${medicineRecordBackup.record}",
            rightStr = "createDate:${medicineRecordBackup.createDate}"
        )
    }
}

@Composable
fun DeleteDataMedicineItem(
    medicineBackup: MedicineBackup
) {
    Card(
        modifier = Modifier.padding(4.dp)
    ) {
        DeleteDataTodoRowItem(
            leftStr = "id:${medicineBackup.id}",
            rightStr = "name:${medicineBackup.name}"
        )
        HorizontalDivider()
        DeleteDataTodoRowItem(
            leftStr = "type:${medicineBackup.type}",
            rightStr = "startDate:${medicineBackup.startDate}"
        )
        HorizontalDivider()
        DeleteDataTodoRowItem(
            leftStr = "intervalDays:${medicineBackup.intervalDays}",
            rightStr = "dosage:${medicineBackup.dosage}"
        )
        HorizontalDivider()
        DeleteDataTodoRowItem(
            leftStr = "unit:${medicineBackup.unit}",
            rightStr = "eatenMedicineDate:${medicineBackup.eatenMedicineDate}"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DeleteDataBackupBodyPreview(){
    DeleteDataBackupBody(
        medicineList = listOf(
            MedicineBackup(
                id = 1,
                name = "name",
                type = "type",
                startDate = 0,
                intervalDays = "intervalDays",
                dosage = "dosage",
                unit = "unit",
                eatenMedicineDate = 0
            )
        ),
        medicineRecordList = listOf(),
        bloodPressureList = listOf(),
        uricAcidList = listOf(),
        noteList = listOf(),
        todoList = listOf()
    )
}
@Preview(showBackground = true)
@Composable
fun DeleteDataTodoRowItemPreview(){
    DeleteDataTodoRowItem(
        leftStr = "leftStr:leftStr",
        rightStr = "rightStr:rightStr"
    )
}