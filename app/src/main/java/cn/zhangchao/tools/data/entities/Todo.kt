package cn.zhangchao.tools.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val content: String,
    val isComplete: Boolean = false,
    @ColumnInfo(name = "update_time")
    val updateTime: Long
)

@Entity(tableName = "todos_backup")
data class TodoBackup(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val content: String,
    val isComplete: Boolean = false,
    @ColumnInfo(name = "update_time")
    val updateTime: Long
)
