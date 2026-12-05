package cn.zhangchao.tools.data

import cn.zhangchao.tools.data.entities.BloodPressure
import cn.zhangchao.tools.data.entities.Medicine
import cn.zhangchao.tools.data.entities.MedicineRecord
import cn.zhangchao.tools.data.entities.Note
import cn.zhangchao.tools.data.entities.Todo
import cn.zhangchao.tools.data.entities.UricAcid

data class BackupData(
    val timestamp: Long,
    val appVersion: String,
    val databaseVersion: Int,
    val bloodPressure: List<BloodPressure>,
    val notes: List<Note>,
    val medicine: List<Medicine>,
    val medicineRecord: List<MedicineRecord>,
    val uricAcid: List<UricAcid>,
    val todo: List<Todo>
)
