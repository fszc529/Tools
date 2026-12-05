package cn.zhangchao.tools.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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

@Dao
interface ToolsDao {
    @Query("SELECT * FROM Medicine")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM Medicine WHERE id =:id")
    fun getMedicine(id: Int): Flow<Medicine?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(medicine: Medicine)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMedicines(medicines: List<Medicine>)

    @Update
    suspend fun update(medicine: Medicine)

    @Delete
    suspend fun delete(medicine: Medicine)

    @Query("DELETE FROM Medicine")
    suspend fun deleteAllMedicine()

    //吃药提醒删除数据备份
    @Insert
    suspend fun insertMedicineBackup(medicineBackup: MedicineBackup)
    @Query("SELECT * FROM Medicine_backup")
    fun getAllMedicinesBackup(): Flow<List<MedicineBackup>>






    @Query("SELECT * FROM medicine_records ORDER BY createDate DESC")
    fun getAllMedicineRecords(): Flow<List<MedicineRecord>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(medicineRecord: MedicineRecord)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMedicineRecords(medicineRecords: List<MedicineRecord>)

    @Delete
    suspend fun delete(medicineRecord: MedicineRecord)

    @Query("DELETE FROM medicine_records")
    suspend fun deleteAllRecords()

    //吃药记录删除数据备份
    @Query("SELECT * FROM medicine_records_backup ORDER BY createDate DESC")
    fun getAllMedicineRecordsBackup(): Flow<List<MedicineRecordBackup>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMedicineRecordBackup(medicineRecordBackup: MedicineRecordBackup)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMedicineRecordsBackup(medicineRecordsBackup: List<MedicineRecordBackup>)



    @Query("SELECT * from blood_pressure ORDER BY createDate DESC")
    fun getAllBloodPressureData(): Flow<List<BloodPressure>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(bloodPressure: BloodPressure)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBloodPressures(bloodPressures: List<BloodPressure>)

    @Delete
    suspend fun delete(bloodPressure: BloodPressure)

    @Query("DELETE FROM blood_pressure")
    suspend fun deleteAllBloodPressureData()

    //血压值删除数据备份
    @Query("SELECT * from blood_pressure_backup ORDER BY createDate DESC")
    fun getAllBloodPressureDataBackup(): Flow<List<BloodPressureBackup>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBloodPressureBackup(bloodPressureBackup: BloodPressureBackup)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBloodPressuresBackup(bloodPressuresBackup: List<BloodPressureBackup>)



    @Query("SELECT * from uric_acid ORDER BY createDate DESC")
    fun getAllUricAcidData(): Flow<List<UricAcid>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(uricAcid: UricAcid)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUricAcids(uricAcids: List<UricAcid>)

    @Delete
    suspend fun delete(uricAcid: UricAcid)

    @Query("DELETE FROM uric_acid")
    suspend fun deleteAllUricAcidData()

    //尿酸值删除数据备份
    @Query("SELECT * from uric_acid_backup ORDER BY createDate DESC")
    fun getAllUricAcidDataBackup(): Flow<List<UricAcidBackup>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUricAcidBackup(uricAcidBackup: UricAcidBackup)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUricAcidsBackup(uricAcidsBackup: List<UricAcidBackup>)



    @Query("SELECT * from notes ORDER BY createTime ASC")
    fun getAllNotes(): Flow<List<Note>>

    @Query("SELECT * from notes WHERE id = :id")
    fun getNote(id: Int): Flow<Note?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(note: Note)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNotes(notes: List<Note>)

    @Delete
    suspend fun delete(note: Note)

    @Update
    suspend fun update(note: Note)

    @Query("""
    SELECT * FROM notes 
    WHERE title LIKE '%' || :searchQuery || '%' 
    OR content LIKE '%' || :searchQuery || '%' 
    ORDER BY createTime ASC
""")
    fun searchNotes(searchQuery: String): Flow<List<Note>>

    @Query("DELETE FROM notes")
    suspend fun deleteAllNotes()

    //笔记删除数据备份
    @Query("SELECT * from notes_backup ORDER BY createTime ASC")
    fun getAllNotesBackup(): Flow<List<NoteBackup>>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNoteBackup(noteBackup: NoteBackup)



    //待办事项
    @Insert
    suspend fun insert(todo: Todo)
    @Insert
    suspend fun insertTodos(todos: List<Todo>)
    @Delete
    suspend fun delete(todo: Todo)
    @Query("SELECT id, content, isComplete, update_time FROM todos ORDER BY update_time DESC")
    fun getAllTodos(): Flow<List<Todo>>
    @Update
    suspend fun update(todo: Todo)
    @Query("DELETE FROM todos WHERE isComplete = 1")
    suspend fun deleteAllCompletedTodos()
    @Query("SELECT id, content, isComplete, update_time FROM todos WHERE isComplete = 1")
    fun getAllCompletedTodos(): Flow<List<Todo>>
    @Query("DELETE FROM todos")
    suspend fun deleteAllTodos()

    //待办事项删除数据备份
    @Insert
    suspend fun insertTodoBackup(todoBackup: TodoBackup)
    @Insert
    suspend fun insertTodosBackup(todosBackup: List<TodoBackup>)
    @Query("SELECT id, content, isComplete, update_time FROM todos_backup ORDER BY update_time DESC")
    fun getAllTodosBackup(): Flow<List<TodoBackup>>
}