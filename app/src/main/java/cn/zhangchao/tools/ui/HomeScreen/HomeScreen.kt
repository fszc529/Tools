package cn.zhangchao.tools.ui.HomeScreen

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Adb
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.CommonUi.ExitConfirmationDialog
import cn.zhangchao.tools.ui.HomeScreen.TodoScreen.TodoScreen
import cn.zhangchao.tools.ui.navigation.NavigationDestination
import cn.zhangchao.tools.ui.theme.ToolsTheme
import kotlinx.coroutines.launch

object HomeDestination: NavigationDestination {
    override val route: String = "home"
    override val titleRes: Int = R.string.app_name
}

enum class BottomNavigation {
    HOME, FAVORITE, TODO
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navigateToNumberToChinese: () -> Unit,
    navigateToMedicineRemind: () -> Unit,
    navigateToHealthRecord: () -> Unit,
    navigateToNote: () -> Unit,
    navigateToSettings: () -> Unit,
    navigateToAbout: () -> Unit,
    //navigateToTestScreen: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(280.dp).fillMaxHeight()
            ) {
                DrawerHeader(
                    onClick = navigateToAbout
                )
                DrawerBody(
                    navigateToItem = navigateToNumberToChinese,
                    icon = Icons.Default.Transform,
                    title = R.string.NumberToChinese
                )
                DrawerBody(
                    navigateToItem = navigateToMedicineRemind,
                    icon = Icons.Default.Medication,
                    title = R.string.MedicineRemind
                )
                DrawerBody(
                    navigateToItem = navigateToHealthRecord,
                    icon = Icons.Default.HealthAndSafety,
                    title = R.string.health_record
                )
                DrawerBody(
                    navigateToItem = navigateToNote,
                    icon = Icons.Default.Notes,
                    title = R.string.note
                )
                DrawerBody(
                    navigateToItem = navigateToSettings,
                    icon = Icons.Default.Settings,
                    title = R.string.SettingsScreen_TopBar_String
                )
            }
        },
    ) {
        val context = LocalContext.current
        var showExitDialog by rememberSaveable { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        var selectedItem by rememberSaveable { mutableStateOf(BottomNavigation.HOME) }
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(text = stringResource(HomeDestination.titleRes)) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = null)
                        }
                    },
                    actions = {
                        /*
                        IconButton(
                            onClick = { navigateToTestScreen() }
                        ) {
                            Icon(
                                Icons.Default.Adb,
                                contentDescription = null
                            )
                        }
                        */

                        IconButton(
                            onClick = { showExitDialog = true }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = null
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = selectedItem == BottomNavigation.HOME,
                        onClick = { selectedItem = BottomNavigation.HOME },
                        icon = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = if (selectedItem == BottomNavigation.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                    contentDescription = null
                                )
                                if (selectedItem == BottomNavigation.HOME) {
                                    Text(
                                        text = stringResource(R.string.home),
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    )
                    NavigationBarItem(
                        selected = selectedItem == BottomNavigation.FAVORITE,
                        onClick = { selectedItem = BottomNavigation.FAVORITE },
                        icon = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = if (selectedItem == BottomNavigation.FAVORITE) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = null
                                )
                                if (selectedItem == BottomNavigation.FAVORITE) {
                                    Text(
                                        text = stringResource(R.string.favorites),
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    )
                    NavigationBarItem(
                        selected = selectedItem == BottomNavigation.TODO,
                        onClick = { selectedItem = BottomNavigation.TODO },
                        icon = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = if (selectedItem == BottomNavigation.TODO) Icons.Filled.Task else Icons.Outlined.Task,
                                    contentDescription = null
                                )
                                if (selectedItem == BottomNavigation.TODO) {
                                    Text(
                                        text = stringResource(R.string.todo),
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    )
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when(selectedItem) {
                    BottomNavigation.HOME -> TotalScreen()
                    BottomNavigation.FAVORITE -> FavoriteScreen(
                        url = "https://developer.android.google.cn/develop?hl=zh-cn",
                        onBack = {  },
                        onForward = {  },
                        onLoading = {  }
                    )
                    BottomNavigation.TODO -> TodoScreen()
                }
            }
        }
        if (showExitDialog){
            ExitConfirmationDialog(
                onExitConfirm = { (context as? Activity)?.finish() },
                onExitCancel = { showExitDialog = false },
            )
        }
    }
}

@Composable
fun DrawerHeader(
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_logo), // 替换为你的图片资源
            contentDescription = "App Logo",
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .clickable { onClick() },
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(HomeDestination.titleRes),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.powered_sting),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun DrawerBody(
    navigateToItem: () -> Unit,
    icon: ImageVector,
    @StringRes title: Int

){
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navigateToItem() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(title),
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview(){
    ToolsTheme {
        HomeScreen(
            navigateToNumberToChinese = {},
            navigateToMedicineRemind = {},
            navigateToHealthRecord = {},
            navigateToNote = {},
            navigateToSettings = {},
            navigateToAbout = {},
            //navigateToTestScreen = {}
        )
    }
}