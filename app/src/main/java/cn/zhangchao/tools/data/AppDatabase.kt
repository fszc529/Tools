package cn.zhangchao.tools.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cn.zhangchao.tools.data.entities.BloodPressure
import cn.zhangchao.tools.data.entities.BloodPressureBackup
import cn.zhangchao.tools.data.entities.MedicineRecord
import cn.zhangchao.tools.data.entities.Note
import kotlin.also
import kotlin.jvm.java
import cn.zhangchao.tools.data.entities.Medicine
import cn.zhangchao.tools.data.entities.MedicineBackup
import cn.zhangchao.tools.data.entities.MedicineRecordBackup
import cn.zhangchao.tools.data.entities.NoteBackup
import cn.zhangchao.tools.data.entities.Todo
import cn.zhangchao.tools.data.entities.TodoBackup
import cn.zhangchao.tools.data.entities.UricAcid
import cn.zhangchao.tools.data.entities.UricAcidBackup

@Database(
    entities = [
        Medicine::class, MedicineRecord::class, BloodPressure::class, Note::class, UricAcid::class, Todo::class,
        MedicineBackup::class, MedicineRecordBackup::class, BloodPressureBackup::class, NoteBackup::class, UricAcidBackup::class, TodoBackup::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun toolsDao(): ToolsDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, "app_database")
                    .addMigrations(*MIGRATIONS)
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { instance = it }
            }
        }
    }
}



val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // 创建新表
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `todos` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `content` TEXT NOT NULL,
                `isComplete` INTEGER NOT NULL DEFAULT 0,
                `update_time` INTEGER NOT NULL
            )
        """
        )
    }
}
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // 创建新表
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `Medicine_backup` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `startDate` INTEGER NOT NULL,
                `intervalDays` TEXT NOT NULL,
                `dosage` TEXT NOT NULL,
                `unit` TEXT NOT NULL,
                `eatenMedicineDate` INTEGER NOT NULL
            )
        """
        )
        db.execSQL(
            """
    CREATE TABLE IF NOT EXISTS `blood_pressure_backup` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `systolic` TEXT NOT NULL,
        `diastolic` TEXT NOT NULL,
        `createDate` INTEGER NOT NULL
    )
"""
        )
        db.execSQL(
            """
    CREATE TABLE IF NOT EXISTS `medicine_records_backup` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `medicine_id` INTEGER NOT NULL,
        `record` TEXT NOT NULL,
        `createDate` INTEGER NOT NULL
    )
"""
        )
        db.execSQL(
            """
    CREATE TABLE IF NOT EXISTS `notes_backup` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `title` TEXT NOT NULL,
        `content` TEXT NOT NULL,
        `createTime` INTEGER NOT NULL
    )
"""
        )
        db.execSQL(
            """
    CREATE TABLE IF NOT EXISTS `todos_backup` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `content` TEXT NOT NULL,
        `isComplete` INTEGER NOT NULL,  -- SQLite中用INTEGER表示布尔值
        `update_time` INTEGER NOT NULL
    )
"""
        )
        db.execSQL(
            """
    CREATE TABLE IF NOT EXISTS `uric_acid_backup` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `uricAcid` TEXT NOT NULL,
        `createDate` INTEGER NOT NULL
    )
"""
        )
    }
}
private val MIGRATIONS = arrayOf(
    MIGRATION_1_2,
    MIGRATION_2_3,
)