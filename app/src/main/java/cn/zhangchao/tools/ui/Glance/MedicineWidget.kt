package cn.zhangchao.tools.ui.Glance

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import cn.zhangchao.tools.MainActivity
import cn.zhangchao.tools.ToolsApplication
import cn.zhangchao.tools.data.entities.Medicine
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

class MedicineWidget: GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        Log.d("MedicineWidget", "provideGlance 执行了")
        val medicineKey = stringPreferencesKey("medicine_data")
        var medicines: List<Medicine>? = null
        updateAppWidgetState(context, id) { prefs ->
            prefs[medicineKey]?.let {
                medicines = Json.decodeFromString<List<Medicine>>(it)
            }
        }
        // 状态中没有数据（首次加载）时才查数据库
        val data = medicines ?: run {
            val repository = (context.applicationContext as ToolsApplication)
                .container.medicineRepository
            repository.getAllMedicinesStream().first()
        }
        provideContent {

            MyContent(data)
        }
    }
    // 无效代码
    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        super.providePreview(context, widgetCategory)
        provideContent {
            MainScreen(
                listOf(
                    Medicine(
                        id = 1,
                        name = "非布司他",
                        type = "",
                        startDate = 0L,
                        intervalDays = "",
                        dosage = "",
                        unit = "",
                        eatenMedicineDate = 0L
                    )
                )
            )
        }
    }

    @Composable
    private fun MyContent(medicines: List<Medicine>) {
        MainScreen(medicines = medicines)
    }
}



@Composable
fun MainScreen(medicines: List<Medicine>) {

    val medicine = medicines.firstOrNull()

    val isToday = isToday(medicine?.eatenMedicineDate ?: 0L)
    val needTake = shouldTakeMedicineToday(startDate = medicine?.startDate ?: 0L, intervalDays = medicine?.intervalDays ?: "1") && !isToday
    // 主题色
    val accentColor = if (needTake) Color(0xFF2E7D32) else Color(0xFF9E9E9E)   // 绿 / 灰
    val accentBg = if (needTake) Color(0xFFE8F5E9) else Color(0xFFF5F5F5)      // 浅绿 / 浅灰
    val cardBg = Color(0xFFFFFFFF)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(cardBg)
            .cornerRadius(20.dp)
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
    ) {
        // 顶部：药品名（主标题）
        Text(
            text = medicine?.name ?: "暂无药品",
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )

        Spacer(modifier = GlanceModifier.height(12.dp))

        // 状态胶囊：图标 + 文字
        Row(
            modifier = GlanceModifier
                .background(accentBg)
                .cornerRadius(50.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 小圆点指示器
            Box(
                modifier = GlanceModifier
                    .size(8.dp)
                    .background(accentColor)
                    .cornerRadius(50.dp)
            ) {}
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = if (needTake) "需服药" else "无需服药",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
        // 可选：副标题显示下次服药提示
        if (needTake) {
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = "今天记得服药",
                style = TextStyle(
                    fontSize = 11.sp,
                )
            )
        }else {
            if (isToday) {
                Spacer(modifier = GlanceModifier.height(8.dp))
                Text(
                    text = "今天已经服药",
                    style = TextStyle(
                        fontSize = 11.sp,
                    )
                )
            }else{
                Spacer(modifier = GlanceModifier.height(8.dp))
                Text(
                    text = nextDoseDates(startDate = medicine?.startDate ?: 0L, intervalDays = medicine?.intervalDays ?: ""),
                    style = TextStyle(
                        fontSize = 11.sp,
                    )
                )
            }
        }
    }
}

private fun shouldTakeMedicineToday(
    startDate: Long,
    intervalDays: String,
    zoneId: ZoneId = ZoneId.systemDefault(),
    today: LocalDate = LocalDate.now(zoneId)
): Boolean {

    val startLocalDate = LocalDate.ofInstant(
        java.time.Instant.ofEpochMilli(startDate),
        ZoneId.systemDefault()
    )

    // 还没到开始日期，自然不需要服药
    if (today.isBefore(startLocalDate)) return false

    val daysSinceStart = ChronoUnit.DAYS.between(startLocalDate, today)
    return daysSinceStart % intervalDays.toInt() == 0L
}

private fun isToday(
    timestamp: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
    today: LocalDate = LocalDate.now(zoneId)
): Boolean {
    val date = LocalDate.ofInstant(
        java.time.Instant.ofEpochMilli(timestamp),
        ZoneId.systemDefault()
    )
    return date == today
}

private fun nextDoseDates (
    startDate: Long,
    intervalDays: String,
    today: LocalDate = LocalDate.now(ZoneId.systemDefault())
):String{

    val startLocalDate = LocalDate.ofInstant(
        java.time.Instant.ofEpochMilli(startDate),
        ZoneId.systemDefault()
    )
    val daysSinceStart = ChronoUnit.DAYS.between(startLocalDate, today)
    val remainDays = daysSinceStart % intervalDays.toInt()
    val nextDoseDate = today.plusDays(intervalDays.toInt() - remainDays)
    val formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日 EEEE", Locale.CHINA)
    return "下次服药日期：${nextDoseDate.format(formatter)}"
}