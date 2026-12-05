package cn.zhangchao.tools

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import cn.zhangchao.tools.data.AppContainer
import cn.zhangchao.tools.data.AppDefaultContainer
import cn.zhangchao.tools.data.UserPreferencesRepository

private const val DARK_MODE_PREFERENCE_NAME = "dark_mode_preferences"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = DARK_MODE_PREFERENCE_NAME
)

// 修改的应用程序类
class ToolsApplication : Application() {
    lateinit var container: AppContainer
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate() {
        super.onCreate()
        container = AppDefaultContainer(this)
        userPreferencesRepository = UserPreferencesRepository(dataStore)
    }
}