package cn.zhangchao.tools.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "medicine_records",
    foreignKeys = [
        ForeignKey(
            entity = Medicine::class,
            parentColumns = ["id"],
            childColumns = ["medicine_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["record"], unique = true),Index(value = ["medicine_id"])]
)
data class MedicineRecord (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "medicine_id") val medicineId: Int,  // 添加药品ID字段
    val record: String,
    val createDate: Long
)

@Entity(
    tableName = "medicine_records_backup"
)
data class MedicineRecordBackup (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "medicine_id") val medicineId: Int,  // 添加药品ID字段
    val record: String,
    val createDate: Long
)