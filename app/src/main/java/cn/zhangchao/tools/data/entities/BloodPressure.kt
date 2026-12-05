package cn.zhangchao.tools.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blood_pressure")
data class BloodPressure (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val systolic: String,
    val diastolic: String,
    val createDate: Long
)

@Entity(tableName = "blood_pressure_backup")
data class BloodPressureBackup (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val systolic: String,
    val diastolic: String,
    val createDate: Long
)