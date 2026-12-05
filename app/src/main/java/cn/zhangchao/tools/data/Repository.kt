package cn.zhangchao.tools.data

import android.net.Uri
import cn.zhangchao.tools.data.entities.BloodPressure
import cn.zhangchao.tools.data.entities.BloodPressureBackup
import cn.zhangchao.tools.data.entities.MedicineRecord
import cn.zhangchao.tools.data.entities.Note
import kotlinx.coroutines.flow.Flow
import cn.zhangchao.tools.data.entities.Medicine
import cn.zhangchao.tools.data.entities.MedicineBackup
import cn.zhangchao.tools.data.entities.MedicineRecordBackup
import cn.zhangchao.tools.data.entities.NoteBackup
import cn.zhangchao.tools.data.entities.Todo
import cn.zhangchao.tools.data.entities.TodoBackup
import cn.zhangchao.tools.data.entities.UricAcid
import cn.zhangchao.tools.data.entities.UricAcidBackup
import java.io.File

interface MedicineRepository {

    fun getAllMedicinesStream(): Flow<List<Medicine>>

    fun getMedicineStream(id: Int): Flow<Medicine?>

    suspend fun insertMedicine(medicine: Medicine)

    suspend fun updateMedicine(medicine: Medicine)

    suspend fun deleteMedicine(medicine: Medicine)

    //删除数据备份
    fun getAllMedicinesBackupStream(): Flow<List<MedicineBackup>>
    suspend fun insertMedicineBackup(medicineBackup: MedicineBackup)

}

interface MedicineRecordRepository {
    fun getAllMedicineRecordsStream(): Flow<List<MedicineRecord>>

    suspend fun insertMedicineRecord(medicineRecord: MedicineRecord)

    suspend fun deleteMedicineRecord(medicineRecord: MedicineRecord)

    suspend fun deleteAllRecords()

    //删除数据备份
    fun getAllMedicineRecordsBackupStream(): Flow<List<MedicineRecordBackup>>
    suspend fun insertMedicineRecordBackup(medicineRecordBackup: MedicineRecordBackup)
    suspend fun insertMedicineRecordsBackup(medicineRecordsBackup: List<MedicineRecordBackup>)
}

interface BloodPressureRepository {
    fun getAllBloodPressureDataStream(): Flow<List<BloodPressure>>

    suspend fun insertBloodPressure(bloodPressure: BloodPressure)

    suspend fun deleteBloodPressure(bloodPressure: BloodPressure)

    suspend fun deleteAllBloodPressureData()

    //删除数据备份
    fun getAllBloodPressureDataBackupStream(): Flow<List<BloodPressureBackup>>
    suspend fun insertBloodPressureBackup(bloodPressureBackup: BloodPressureBackup)
    suspend fun insertBloodPressuresBackup(bloodPressuresBackup: List<BloodPressureBackup>)
}

interface UricAcidRepository {
    fun getAllUricAcidDataStream(): Flow<List<UricAcid>>

    suspend fun insertUricAcid(uricAcid: UricAcid)

    suspend fun deleteUricAcid(uricAcid: UricAcid)

    suspend fun deleteAllUricAcidData()

    //删除数据备份
    fun getAllUricAcidDataBackupStream(): Flow<List<UricAcidBackup>>
    suspend fun insertUricAcidBackup(uricAcidBackup: UricAcidBackup)
    suspend fun insertUricAcidsBackup(uricAcidsBackup: List<UricAcidBackup>)
}

interface NoteRepository {

    fun getAllNotesStream(): Flow<List<Note>>

    fun  getNoteStream(id: Int): Flow<Note?>

    suspend fun insertNote(note: Note)

    suspend fun updateNote(note: Note)

    suspend fun deleteNote(note: Note)

    fun searchNotesStream(searchQuery: String): Flow<List<Note>>

    //删除数据备份
    fun getAllNotesBackupStream(): Flow<List<NoteBackup>>
    suspend fun insertNoteBackup(noteBackup: NoteBackup)
}

interface BackupRepository {
    suspend fun exportData(): File
    suspend fun importData(file: File): Boolean
    suspend fun exportDataViaSAF(directoryUri: Uri): Boolean
    suspend fun importDataViaSAF(fileUri: Uri): Boolean

}

//待办事项
interface TodoRepository{
    suspend fun insertTodo(todo: Todo)
    suspend fun deleteTodo(todo: Todo)
    fun getAllTodosStream(): Flow<List<Todo>>
    suspend fun updateTodo(todo: Todo)
    suspend fun deleteAllCompletedTodosStream()
    fun getAllCompletedTodosStream(): Flow<List<Todo>>

    //删除数据备份
    fun getAllTodosBackupStream(): Flow<List<TodoBackup>>
    suspend fun insertTodoBackup(todoBackup: TodoBackup)
    suspend fun insertTodosBackup(todosBackup: List<TodoBackup>)
}