package cn.zhangchao.tools.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "Medicine")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String,
    val startDate: Long, // 开始服药的日期
    val intervalDays: String, // 服药间隔天数
    val dosage: String, // 剂量
    val unit: String, // 单位
    val eatenMedicineDate: Long // 是否吃过药
)

@Entity(tableName = "Medicine_backup")
data class MedicineBackup(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String,
    val startDate: Long, // 开始服药的日期
    val intervalDays: String, // 服药间隔天数
    val dosage: String, // 剂量
    val unit: String, // 单位
    val eatenMedicineDate: Long // 是否吃过药
)