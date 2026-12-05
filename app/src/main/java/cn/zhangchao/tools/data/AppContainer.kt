package cn.zhangchao.tools.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

interface AppContainer {
    val medicineRepository: MedicineRepository
    val medicineRecordRepository: MedicineRecordRepository
    val bloodPressureRepository: BloodPressureRepository
    val uricAcidRepository: UricAcidRepository
    val noteRepository: NoteRepository
    val backupRepository: BackupRepository
    val todoRepository: TodoRepository
}

class AppDefaultContainer(private val context: Context): AppContainer {
    private val database: AppDatabase by lazy { AppDatabase.getDatabase(context) }
    private val localRepository: LocalRepository by lazy {
        LocalRepository(
            toolsDao = database.toolsDao(),
            context = context
        )
    }

    override val medicineRepository: MedicineRepository get() = localRepository
    override val medicineRecordRepository: MedicineRecordRepository get() = localRepository
    override val bloodPressureRepository: BloodPressureRepository get() = localRepository
    override val uricAcidRepository: UricAcidRepository get() = localRepository
    override val noteRepository: NoteRepository get() = localRepository
    override val backupRepository: BackupRepository get() = localRepository
    override val todoRepository: TodoRepository get() = localRepository

}