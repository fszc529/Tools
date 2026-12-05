package cn.zhangchao.tools.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cn.zhangchao.tools.NotificationViewModel
import cn.zhangchao.tools.ui.EntryScreen.EntryBloodPressureViewModel
import cn.zhangchao.tools.ui.HomeScreen.BloodPressureViewModel
import cn.zhangchao.tools.ui.AddMedicineScreen.AddMedicineViewModel
import cn.zhangchao.tools.ui.EditMedicineScreen.EditMedicineViewModel
import cn.zhangchao.tools.ui.HomeScreen.MedicineViewModel
import cn.zhangchao.tools.ui.RecordScreen.RecordViewModel
import cn.zhangchao.tools.ToolsApplication
import cn.zhangchao.tools.ui.DeleteDataBackup.DeleteDataBackupViewModel
import cn.zhangchao.tools.ui.HealthRecords.EntryScreen.EntryUricAcidViewModel
import cn.zhangchao.tools.ui.HealthRecords.HomeScreen.HealthRecordViewModel
import cn.zhangchao.tools.ui.HealthRecords.HomeScreen.UricAcidViewModel
import cn.zhangchao.tools.ui.HomeScreen.TodoScreen.TodoViewModel
import cn.zhangchao.tools.ui.home.NoteHomeViewModel
import cn.zhangchao.tools.ui.home.SearchViewModel
import cn.zhangchao.tools.ui.note.NoteDetailsViewModel
import cn.zhangchao.tools.ui.note.NoteEditViewModel
import cn.zhangchao.tools.ui.note.NoteEntryViewModel
import cn.zhangchao.tools.ui.settings.BackupViewModel
import cn.zhangchao.tools.ui.settings.SettingsViewModel


object AppViewModelProvider {
    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    val Factory = viewModelFactory {
        initializer {
            MedicineViewModel(repository = toolsApplication().container.medicineRepository, medicineRecordRepository = toolsApplication().container.medicineRecordRepository)

        }
        initializer {
            AddMedicineViewModel(toolsApplication().container.medicineRepository)
        }
        initializer {
            EditMedicineViewModel(
                this.createSavedStateHandle(),
                toolsApplication().container.medicineRepository
            )
        }
        initializer {
            RecordViewModel(toolsApplication().container.medicineRecordRepository)
        }
        initializer {
            SettingsViewModel(toolsApplication().userPreferencesRepository)
        }

        initializer {
            BloodPressureViewModel(toolsApplication().container.bloodPressureRepository)
        }
        initializer {
            EntryBloodPressureViewModel(toolsApplication().container.bloodPressureRepository)
        }


        initializer {
            NoteHomeViewModel(toolsApplication().container.noteRepository)
        }
        initializer {
            NoteEntryViewModel(toolsApplication().container.noteRepository)
        }
        initializer {
            NoteEditViewModel(
                this.createSavedStateHandle(),
                toolsApplication().container.noteRepository
            )
        }
        initializer {
            NoteDetailsViewModel(
                this.createSavedStateHandle(),
                toolsApplication().container.noteRepository
            )
        }
        initializer {
            SearchViewModel(toolsApplication().container.noteRepository)
        }
        initializer {
            EntryUricAcidViewModel(toolsApplication().container.uricAcidRepository)
        }
        initializer {
            UricAcidViewModel(toolsApplication().container.uricAcidRepository)
        }
        initializer {
            BackupViewModel(toolsApplication().container.backupRepository)
        }
        initializer {
            HealthRecordViewModel(this.createSavedStateHandle())
        }
        initializer {
            TodoViewModel(toolsApplication().container.todoRepository)
        }
        initializer {
            DeleteDataBackupViewModel(
                medicineRepository = toolsApplication().container.medicineRepository,
                medicineRecordRepository = toolsApplication().container.medicineRecordRepository,
                bloodPressureRepository = toolsApplication().container.bloodPressureRepository,
                uricAcidRepository = toolsApplication().container.uricAcidRepository,
                noteRepository = toolsApplication().container.noteRepository,
                todoRepository = toolsApplication().container.todoRepository
            )
        }
        initializer {
            NotificationViewModel(repository = toolsApplication().container.medicineRepository)
        }
    }
}

fun CreationExtras.toolsApplication(): ToolsApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as ToolsApplication