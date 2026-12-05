package cn.zhangchao.tools.data

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import cn.zhangchao.tools.data.entities.BloodPressure
import cn.zhangchao.tools.data.entities.BloodPressureBackup
import cn.zhangchao.tools.data.entities.MedicineRecord
import cn.zhangchao.tools.data.entities.Note
import cn.zhangchao.tools.data.entities.Medicine
import cn.zhangchao.tools.data.entities.MedicineBackup
import cn.zhangchao.tools.data.entities.MedicineRecordBackup
import cn.zhangchao.tools.data.entities.NoteBackup
import cn.zhangchao.tools.data.entities.Todo
import cn.zhangchao.tools.data.entities.TodoBackup
import cn.zhangchao.tools.data.entities.UricAcid
import cn.zhangchao.tools.data.entities.UricAcidBackup
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

class LocalRepository(
    private val toolsDao: ToolsDao,
    private val context: Context
    ): MedicineRepository, MedicineRecordRepository, BloodPressureRepository, UricAcidRepository, NoteRepository, BackupRepository, TodoRepository {
    override fun getAllMedicinesStream(): Flow<List<Medicine>>  = toolsDao.getAllMedicines()

    override fun getMedicineStream(id: Int): Flow<Medicine?> = toolsDao.getMedicine(id)

    override suspend fun insertMedicine(medicine: Medicine)  = toolsDao.insert(medicine)

    override suspend fun updateMedicine(medicine: Medicine) = toolsDao.update(medicine)

    override suspend fun deleteMedicine(medicine: Medicine) = toolsDao.delete(medicine)
    //删除数据备份
    override fun getAllMedicinesBackupStream(): Flow<List<MedicineBackup>> = toolsDao.getAllMedicinesBackup()

    override suspend fun insertMedicineBackup(medicineBackup: MedicineBackup) = toolsDao.insertMedicineBackup(medicineBackup)



    override fun getAllMedicineRecordsStream(): Flow<List<MedicineRecord>> = toolsDao.getAllMedicineRecords()

    override suspend fun insertMedicineRecord(medicineRecord: MedicineRecord)  = toolsDao.insert(medicineRecord)

    override suspend fun deleteMedicineRecord(medicineRecord: MedicineRecord) = toolsDao.delete(medicineRecord)

    override suspend fun deleteAllRecords() = toolsDao.deleteAllRecords()
    //删除数据备份
    override fun getAllMedicineRecordsBackupStream(): Flow<List<MedicineRecordBackup>> = toolsDao.getAllMedicineRecordsBackup()

    override suspend fun insertMedicineRecordBackup(medicineRecordBackup: MedicineRecordBackup) = toolsDao.insertMedicineRecordBackup(medicineRecordBackup)

    override suspend fun insertMedicineRecordsBackup(medicineRecordsBackup: List<MedicineRecordBackup>) = toolsDao.insertMedicineRecordsBackup(medicineRecordsBackup)



    override fun getAllBloodPressureDataStream(): Flow<List<BloodPressure>> = toolsDao.getAllBloodPressureData()

    override suspend fun insertBloodPressure(bloodPressure: BloodPressure) = toolsDao.insert(bloodPressure)

    override suspend fun deleteBloodPressure(bloodPressure: BloodPressure) = toolsDao.delete(bloodPressure)

    override suspend fun deleteAllBloodPressureData() = toolsDao.deleteAllBloodPressureData()
    //删除数据备份
    override fun getAllBloodPressureDataBackupStream(): Flow<List<BloodPressureBackup>> = toolsDao.getAllBloodPressureDataBackup()

    override suspend fun insertBloodPressureBackup(bloodPressureBackup: BloodPressureBackup) = toolsDao.insertBloodPressureBackup(bloodPressureBackup)

    override suspend fun insertBloodPressuresBackup(bloodPressuresBackup: List<BloodPressureBackup>) = toolsDao.insertBloodPressuresBackup(bloodPressuresBackup)



    override fun getAllUricAcidDataStream(): Flow<List<UricAcid>> = toolsDao.getAllUricAcidData()

    override suspend fun insertUricAcid(uricAcid: UricAcid) = toolsDao.insert(uricAcid)

    override suspend fun deleteUricAcid(uricAcid: UricAcid) = toolsDao.delete(uricAcid)

    override suspend fun deleteAllUricAcidData() = toolsDao.deleteAllUricAcidData()
    //删除数据备份
    override fun getAllUricAcidDataBackupStream(): Flow<List<UricAcidBackup>> = toolsDao.getAllUricAcidDataBackup()

    override suspend fun insertUricAcidBackup(uricAcidBackup: UricAcidBackup) = toolsDao.insertUricAcidBackup(uricAcidBackup)

    override suspend fun insertUricAcidsBackup(uricAcidsBackup: List<UricAcidBackup>) = toolsDao.insertUricAcidsBackup(uricAcidsBackup)


    override fun getAllNotesStream(): Flow<List<Note>> = toolsDao.getAllNotes()

    override fun getNoteStream(id: Int): Flow<Note?> = toolsDao.getNote(id)

    override suspend fun insertNote(note: Note) = toolsDao.insert(note)

    override suspend fun updateNote(note: Note) = toolsDao.update(note)

    override suspend fun deleteNote(note: Note) = toolsDao.delete(note)

    override fun searchNotesStream(searchQuery: String): Flow<List<Note>> = toolsDao.searchNotes(searchQuery)
    //删除数据备份
    override fun getAllNotesBackupStream(): Flow<List<NoteBackup>> = toolsDao.getAllNotesBackup()

    override suspend fun insertNoteBackup(noteBackup: NoteBackup) = toolsDao.insertNoteBackup(noteBackup)



    override suspend fun exportData(): File {

        // 收集所有数据
        val medicines = try {
            withContext(Dispatchers.IO){
                toolsDao.getAllMedicines().first()
            }
        }catch (e: Exception) {
            emptyList<Medicine>()
        }
        val notes = try {
            withContext(Dispatchers.IO){
                toolsDao.getAllNotes().first()
            }
        }catch (e: Exception) {
            emptyList<Note>()
        }
        val medicineRecords = try {
            withContext(Dispatchers.IO){
                toolsDao.getAllMedicineRecords().first()
            }
        }catch (e: Exception) {
            emptyList<MedicineRecord>()
        }
        val bloodPressures = try {
            withContext(Dispatchers.IO){
                toolsDao.getAllBloodPressureData().first()
            }
        }catch (e: Exception) {
            emptyList<BloodPressure>()
        }
        val uricAcids = try {
            withContext(Dispatchers.IO){
                toolsDao.getAllUricAcidData().first()
            }
        }catch (e: Exception) {
            emptyList<UricAcid>()
        }
        val todos = try {
            withContext(Dispatchers.IO){
                toolsDao.getAllTodos().first()
            }
        }catch (e: Exception) {
            emptyList<Todo>()
        }

        val backupData = BackupData(
            timestamp = System.currentTimeMillis(),
            appVersion = getAppVersion(),
            databaseVersion = 1,
            notes = notes,
            bloodPressure = bloodPressures,
            medicine = medicines,
            medicineRecord = medicineRecords,
            uricAcid = uricAcids,
            todo = todos
        )

        // 转换为 JSON
        val jsonString = Gson().toJson(backupData)

        // 保存到文件
        val fileName = "backup_${System.currentTimeMillis()}.json"
        val file = File(context.getExternalFilesDir(null), fileName)
        file.writeText(jsonString)

        return file
    }

    override suspend fun importData(file: File): Boolean {
        return try {
            val jsonString = file.readText()
            val backupData = Gson().fromJson(jsonString, BackupData::class.java)

            // 验证数据
            if (!isValidBackup(backupData)) {
                return false
            }

            withContext(Dispatchers.IO){
                // 清空现有数据并导入新数据
                toolsDao.deleteAllRecords()
                toolsDao.deleteAllBloodPressureData()
                toolsDao.deleteAllUricAcidData()
                toolsDao.deleteAllMedicine()
                toolsDao.deleteAllNotes()
                toolsDao.deleteAllTodos()

                if (backupData.notes.isNotEmpty()) toolsDao.insertNotes(backupData.notes)
                if (backupData.medicine.isNotEmpty()) toolsDao.insertMedicines(backupData.medicine)
                if (backupData.medicineRecord.isNotEmpty()) toolsDao.insertMedicineRecords(backupData.medicineRecord)
                if (backupData.bloodPressure.isNotEmpty()) toolsDao.insertBloodPressures(backupData.bloodPressure)
                if (backupData.uricAcid.isNotEmpty()) toolsDao.insertUricAcids(backupData.uricAcid)
                if (backupData.todo.isNotEmpty()) toolsDao.insertTodos(backupData.todo)
            }

            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun exportDataViaSAF(directoryUri: Uri): Boolean {
        return try {
            val medicines = try {
                withContext(Dispatchers.IO){
                    toolsDao.getAllMedicines().first()
                }
            }catch (e: Exception) {
                Log.e("TAG","吃药提醒导出发生异常")
                emptyList<Medicine>()
            }
            val notes = try {
                withContext(Dispatchers.IO){
                    toolsDao.getAllNotes().first()
                }
            }catch (e: Exception) {
                Log.e("TAG","笔记导出发生异常")
                emptyList<Note>()
            }
            val medicineRecords = try {
                withContext(Dispatchers.IO){
                    toolsDao.getAllMedicineRecords().first()
                }
            }catch (e: Exception) {
                Log.e("TAG","吃药记录导出发生异常")
                emptyList<MedicineRecord>()
            }
            val bloodPressures = try {
                withContext(Dispatchers.IO){
                    toolsDao.getAllBloodPressureData().first()
                }
            }catch (e: Exception) {
                Log.e("TAG","血压记录导出发生异常")
                emptyList<BloodPressure>()
            }
            val uricAcids = try {
                withContext(Dispatchers.IO){
                    toolsDao.getAllUricAcidData().first()
                }
            }catch (e: Exception) {
                Log.e("TAG","尿酸导出发生异常")
                emptyList<UricAcid>()
            }
            val todos = try {
                withContext(Dispatchers.IO){
                    toolsDao.getAllTodos().first()
                }
            }catch (e: Exception) {
                Log.e("TAG","待办事项导出发生异常")
                emptyList<Todo>()
            }

            val backupData = BackupData(
                timestamp = System.currentTimeMillis(),
                appVersion = getAppVersion(),
                databaseVersion = 1,
                notes = notes,
                bloodPressure = bloodPressures,
                medicine = medicines,
                medicineRecord = medicineRecords,
                uricAcid = uricAcids,
                todo = todos
            )

            val jsonString = Gson().toJson(backupData)

            // 在指定目录下创建备份文件
            val fileName = "backup_${System.currentTimeMillis()}.json"
            // 使用 DocumentFile 来处理目录和文件创建
            val dirDoc = DocumentFile.fromTreeUri(context, directoryUri)
            val backupFileDoc = dirDoc?.createFile("application/json", fileName)

            if (backupFileDoc == null) {
                false
            } else {
                // 验证文件是否成功创建和写入
                var writeSuccess = false
                try {
                    context.contentResolver.openOutputStream(backupFileDoc.uri)?.use { outputStream ->
                        outputStream.write(jsonString.toByteArray())
                        outputStream.flush() // 确保数据写入
                        writeSuccess = true
                    }
                } catch (e: Exception) {
                    writeSuccess = false
                }

                // 验证文件大小
                if (writeSuccess) {
                    // 检查文件是否真的写入了数据
                    val fileSize = backupFileDoc.length()
                    writeSuccess = fileSize > 0
                }

                writeSuccess
            }

        } catch (e: Exception) {
            false
        }
    }

    override suspend fun importDataViaSAF(fileUri: Uri): Boolean {
        return try {
            context.contentResolver.openInputStream(fileUri)?.use { inputStream ->
                val jsonString = inputStream.bufferedReader().use { it.readText() }
                val backupData = Gson().fromJson(jsonString, BackupData::class.java)

                if (!isValidBackup(backupData)) {
                    return false
                }

                withContext(Dispatchers.IO){
                    // 清空现有数据并导入新数据
                    toolsDao.deleteAllRecords()
                    toolsDao.deleteAllBloodPressureData()
                    toolsDao.deleteAllUricAcidData()
                    toolsDao.deleteAllMedicine()
                    toolsDao.deleteAllNotes()
                    toolsDao.deleteAllTodos()

                    if (backupData.notes.isNotEmpty()) toolsDao.insertNotes(backupData.notes)
                    if (backupData.medicine.isNotEmpty()) toolsDao.insertMedicines(backupData.medicine)
                    if (backupData.medicineRecord.isNotEmpty()) toolsDao.insertMedicineRecords(backupData.medicineRecord)
                    if (backupData.bloodPressure.isNotEmpty()) toolsDao.insertBloodPressures(backupData.bloodPressure)
                    if (backupData.uricAcid.isNotEmpty()) toolsDao.insertUricAcids(backupData.uricAcid)
                    if (backupData.todo.isNotEmpty()) toolsDao.insertTodos(backupData.todo)
                }

                true
            } ?: false // 如果输入流打开失败则返回 false
        } catch (e: Exception) {
            false
        }
    }

    // 校验数据是否有效
    private fun isValidBackup(backupData: BackupData): Boolean {
        val notesValid = backupData.notes.isEmpty() || backupData.notes.all { it.id > 0 }
        val medicineValid = backupData.medicine.isEmpty() || backupData.medicine.all { it.id > 0 }
        return true //暂时不校验数据有效性
    }

    private fun getAppVersion(): String {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "1.0.0"
        } catch (e: Exception) {
            "1.0.0"
        }
    }

    //待办事项
    override suspend fun insertTodo(todo: Todo) = toolsDao.insert(todo)

    override suspend fun deleteTodo(todo: Todo) = toolsDao.delete(todo)

    override fun getAllTodosStream(): Flow<List<Todo>> = toolsDao.getAllTodos()

    override suspend fun updateTodo(todo: Todo) = toolsDao.update(todo)

    override suspend fun deleteAllCompletedTodosStream() = toolsDao.deleteAllCompletedTodos()

    override fun getAllCompletedTodosStream(): Flow<List<Todo>> = toolsDao.getAllCompletedTodos()

    //删除数据备份
    override fun getAllTodosBackupStream(): Flow<List<TodoBackup>> = toolsDao.getAllTodosBackup()

    override suspend fun insertTodoBackup(todoBackup: TodoBackup) = toolsDao.insertTodoBackup(todoBackup)

    override suspend fun insertTodosBackup(todosBackup: List<TodoBackup>) = toolsDao.insertTodosBackup(todosBackup)
}
