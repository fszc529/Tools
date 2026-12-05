package cn.zhangchao.tools.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import cn.zhangchao.tools.ui.AddMedicineScreen.AddMedicineScreen
import cn.zhangchao.tools.ui.AddMedicineScreen.AddMedicineScreenDestination
import cn.zhangchao.tools.ui.BiometricScreen
import cn.zhangchao.tools.ui.BiometricScreenDestination
import cn.zhangchao.tools.ui.EditMedicineScreen.EditMedicineScreen
import cn.zhangchao.tools.ui.EditMedicineScreen.EditMedicineScreenDestination
import cn.zhangchao.tools.ui.MedicineRemind.MedicineScreen.MedicationReminderScreen
import cn.zhangchao.tools.ui.MedicineRemind.MedicineScreen.MedicineRemindDestination
import cn.zhangchao.tools.ui.RecordScreen.RecordScreen
import cn.zhangchao.tools.ui.RecordScreen.RecordScreenDestination
import cn.zhangchao.tools.ui.CommonUi.AboutDestination
import cn.zhangchao.tools.ui.CommonUi.AboutScreen
import cn.zhangchao.tools.ui.CommonUi.PersonInfo
import cn.zhangchao.tools.ui.CommonUi.PersonInfoDestination
import cn.zhangchao.tools.ui.DeleteDataBackup.DeleteDataBackupScreen
import cn.zhangchao.tools.ui.DeleteDataBackup.DeleteDataBackupScreenDestination
import cn.zhangchao.tools.ui.EntryScreen.EntryBloodPressureDestination
import cn.zhangchao.tools.ui.EntryScreen.EntryBloodPressureScreen
import cn.zhangchao.tools.ui.HealthRecords.EntryScreen.EntryUricAcidDestination
import cn.zhangchao.tools.ui.HealthRecords.EntryScreen.EntryUricAcidScreen
import cn.zhangchao.tools.ui.HomeScreen.HealthRecordDestination
import cn.zhangchao.tools.ui.HomeScreen.HealthRecordScreen
import cn.zhangchao.tools.ui.HomeScreen.HomeDestination
import cn.zhangchao.tools.ui.HomeScreen.HomeScreen
import cn.zhangchao.tools.ui.HomeScreen.TestScreen
import cn.zhangchao.tools.ui.HomeScreen.TestScreenDestination
import cn.zhangchao.tools.ui.LogScreen.UpdateLogScreen
import cn.zhangchao.tools.ui.LogScreen.UpdateLogScreenDestination
import cn.zhangchao.tools.ui.NumberToChinese.NumberToChineseDestination
import cn.zhangchao.tools.ui.NumberToChinese.NumberToChineseScreen
import cn.zhangchao.tools.ui.home.NoteHomeDestination
import cn.zhangchao.tools.ui.home.NoteHomeScreen
import cn.zhangchao.tools.ui.home.SearchDestination
import cn.zhangchao.tools.ui.home.SearchScreen
import cn.zhangchao.tools.ui.note.NoteDetailsDestination
import cn.zhangchao.tools.ui.note.NoteDetailsScreen
import cn.zhangchao.tools.ui.note.NoteEditDestination
import cn.zhangchao.tools.ui.note.NoteEditScreen
import cn.zhangchao.tools.ui.note.NoteEntryDestination
import cn.zhangchao.tools.ui.note.NoteEntryScreen
import cn.zhangchao.tools.ui.settings.BackupScreen
import cn.zhangchao.tools.ui.settings.BackupScreenDestination
import cn.zhangchao.tools.ui.settings.SettingsDestination
import cn.zhangchao.tools.ui.settings.SettingsScreen

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun AppNavGraph(
    navController: NavHostController,
    isDarkMode: Boolean,
    isSystemDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onSystemDarkModeChange: (Boolean) -> Unit,
) {

    NavHost(
        navController = navController,
        startDestination = BiometricScreenDestination.route
    ) {
        composable(route = HomeDestination.route) {
            HomeScreen(
                navigateToNumberToChinese = { navController.navigate(NumberToChineseDestination.route) },
                navigateToMedicineRemind = { navController.navigate(MedicineRemindDestination.route) },
                navigateToSettings = { navController.navigate(SettingsDestination.route) },
                navigateToHealthRecord = {navController.navigate(HealthRecordDestination.route)},
                navigateToNote = {navController.navigate(NoteHomeDestination.route)},
                navigateToAbout = { navController.navigate(AboutDestination.route) },
                //navigateToTestScreen = { navController.navigate(TestScreenDestination.route) }
            )
        }
        composable(route = MedicineRemindDestination.route) {
            MedicationReminderScreen(
                navigateToAddMedicine = { navController.navigate(AddMedicineScreenDestination.route) },
                navigateToEdit = {navController.navigate("${EditMedicineScreenDestination.route}/$it")},
                navigateToRecord = {navController.navigate(RecordScreenDestination.route)},
                navigateToBack = { navController.popBackStack() }
            )
        }
        composable(route = AddMedicineScreenDestination.route) {
            AddMedicineScreen(
                navigateToBack = { navController.popBackStack() },
            )
        }
        composable(
            route = EditMedicineScreenDestination.routeWithArgs,
            arguments = listOf(navArgument(EditMedicineScreenDestination.medicineIdArg){
                type = NavType.IntType
            }
            )
        ) {
            EditMedicineScreen(
                navigateToBack = { navController.popBackStack() },
            )
        }
        composable(route = RecordScreenDestination.route) {
            RecordScreen(
                navigateToBack = { navController.popBackStack() },
            )
        }
        composable(route = SettingsDestination.route) {
            SettingsScreen(
                navigateBack = { navController.popBackStack() },
                navigateToAbout = {navController.navigate(AboutDestination.route)},
                isDarkMode = isDarkMode,
                isSystemDarkMode = isSystemDarkMode,
                onDarkModeChange = onDarkModeChange,
                onSystemDarkModeChange = onSystemDarkModeChange,
                navigateToBackupScreen = {navController.navigate(BackupScreenDestination.route)},
                navigateToUpdateLog = { navController.navigate(UpdateLogScreenDestination.route) },
                navigateToDeletedScreen = { navController.navigate(DeleteDataBackupScreenDestination.route) }
            )
        }
        composable(route = NumberToChineseDestination.route) {
            NumberToChineseScreen(
                navigateToBack = { navController.popBackStack() },
                navigateToDeveloper = { navController.navigate(PersonInfoDestination.route) }
            )
        }

        composable(route = HealthRecordDestination.route) {
            HealthRecordScreen(
                navigateToBack = { navController.navigate(HomeDestination.route) },
                navigateToEntryBloodPressure = { navController.navigate(EntryBloodPressureDestination.route) },
                navigateToEntryUricAcid = { navController.navigate(EntryUricAcidDestination.route) },

            )
        }
        composable(route = EntryBloodPressureDestination.route) {
            EntryBloodPressureScreen(
                navigateToBack = { navController.popBackStack() },
            )
        }
        composable(route = EntryUricAcidDestination.route) {
            EntryUricAcidScreen(
                navigateToBack = { navController.popBackStack() },
            )
        }


        composable(route = NoteHomeDestination.route) {
            NoteHomeScreen(
                navigationToNoteEntry = { navController.navigate(NoteEntryDestination.route) },
                navigationToNoteUpdate = {
                    navController.navigate("${NoteDetailsDestination.route}/${it}")
                },
                navigationToSearch = { navController.navigate(SearchDestination.route) },
                navigationToBack = { navController.popBackStack() }
            )
        }
        composable(route = NoteEntryDestination.route) {
            NoteEntryScreen(
                navigationBack = { navController.popBackStack() },
                onNavigationUp = { navController.navigateUp() }
            )
        }
        composable(
            route = NoteDetailsDestination.routeWithArg,
            arguments = listOf(navArgument(NoteDetailsDestination.noteIdArg) {
                type = NavType.IntType
            })
        ) {
            NoteDetailsScreen(
                navigateToEditItem = { navController.navigate("${NoteEditDestination.route}/$it") },
                navigateBack = { navController.navigateUp() }
            )
        }
        composable(
            route = NoteEditDestination.routeWithArgs,
            arguments = listOf(navArgument(NoteEditDestination.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            NoteEditScreen(
                navigationBack = { navController.popBackStack() },
                onNavigationUp = { navController.navigateUp() }
            )
        }
        composable(route = AboutDestination.route) {
            AboutScreen(
                navigateBack = { navController.popBackStack() },
                navigationToPersonInfo = { navController.navigate(PersonInfoDestination.route) }
            )
        }
        composable(route = PersonInfoDestination.route) {
            PersonInfo(
                navigateBack = { navController.popBackStack() },
            )
        }
        composable(route = SearchDestination.route) {
            SearchScreen(
                navigateBack = { navController.popBackStack() },
                onNoteClick = {navController.navigate("${NoteDetailsDestination.route}/${it}")}
            )
        }
        composable(route = BackupScreenDestination.route) {
            BackupScreen(
                navigateToBack = { navController.popBackStack() }
            )
        }
        composable(route = BiometricScreenDestination.route) {
            BiometricScreen(
                navigateToHome = {
                    navController.navigate(HomeDestination.route){
                        popUpTo(BiometricScreenDestination.route) { inclusive = true } // 移除 fingerprint 界面
                    }
                }
            )
        }
        composable(route = UpdateLogScreenDestination.route) {
            UpdateLogScreen(
                navigateToBack = { navController.popBackStack() }
            )
        }
        composable(route = DeleteDataBackupScreenDestination.route) {
            DeleteDataBackupScreen(
                navigateToBack = { navController.popBackStack() }
            )
        }
    }
}