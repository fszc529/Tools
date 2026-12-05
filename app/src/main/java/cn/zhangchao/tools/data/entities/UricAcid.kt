package cn.zhangchao.tools.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "uric_acid")
data class UricAcid(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uricAcid: String,
    val createDate: Long
)

@Entity(tableName = "uric_acid_backup")
data class UricAcidBackup(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uricAcid: String,
    val createDate: Long
)
