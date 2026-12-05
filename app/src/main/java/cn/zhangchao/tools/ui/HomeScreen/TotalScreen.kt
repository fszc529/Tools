package cn.zhangchao.tools.ui.HomeScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.zhangchao.tools.R
import cn.zhangchao.tools.ui.AppViewModelProvider
import cn.zhangchao.tools.ui.HealthRecords.HomeScreen.UricAcidViewModel
import cn.zhangchao.tools.ui.home.NoteHomeViewModel
import cn.zhangchao.tools.ui.navigation.NavigationDestination

object TotalDestination: NavigationDestination {
    override val route: String = "totalScreen"
    override val titleRes: Int = R.string.app_name
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun TotalScreen(
    modifier: Modifier = Modifier,
    bloodPressureViewModel: BloodPressureViewModel = viewModel(factory = AppViewModelProvider.Factory),
    uricAcidViewModel: UricAcidViewModel = viewModel(factory = AppViewModelProvider.Factory),
    medicineViewModel: MedicineViewModel = viewModel(factory = AppViewModelProvider.Factory),
    noteHomeViewModel: NoteHomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val bloodPressureUiState by bloodPressureViewModel.homeUiState.collectAsStateWithLifecycle()
    val uricAcidUiState by uricAcidViewModel.homeUiState.collectAsStateWithLifecycle()
    val medicineUiState by medicineViewModel.uiState.collectAsStateWithLifecycle()
    val noteHomeUiState by noteHomeViewModel.homeUiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + slideInHorizontally { -40 },
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                ItemCard(
                    modifier = Modifier.weight(1f),
                    iconRes = Icons.Default.MonitorHeart,
                    stringRes = R.string.BloodPressure,
                    totalNum = bloodPressureUiState.bloodPressureList.size,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(16.dp))
                ItemCard(
                    modifier = Modifier.weight(1f),
                    iconRes = Icons.Default.Science,
                    stringRes = R.string.UricAcid,
                    totalNum = uricAcidUiState.uricAcidList.size,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.secondary,
                )
            }
        }

        // Second row with elevation and animation
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + slideInHorizontally { 40 },
            exit = fadeOut(),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                ItemCard(
                    modifier = Modifier.weight(1f),
                    iconRes = Icons.Default.Medication,
                    stringRes = R.string.MedicineRemind,
                    totalNum = medicineUiState.medicineList.size,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                )
                Spacer(modifier = Modifier.width(16.dp))
                ItemCard(
                    modifier = Modifier.weight(1f),
                    iconRes = Icons.Default.Note,
                    stringRes = R.string.note,
                    totalNum = noteHomeUiState.noteList.size,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ItemCard(
    modifier: Modifier = Modifier,
    iconRes: ImageVector,
    @StringRes stringRes: Int,
    totalNum: Int,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    navigateToDestination : () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    Card(
        modifier = modifier
            .height(160.dp)
            .clickable {
                /*TODO*/
            }
            .hoverable(interactionSource = interactionSource)
            .shadow(elevation = if (isHovered) 8.dp else 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isHovered) 8.dp else 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = iconRes,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                        text = stringResource(stringRes),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$totalNum",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = iconTint
            )
        }
    }
}

@Composable
fun ColorTest(){
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null
                    )
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null
                )
            }
        }
        Row {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.inverseSurface
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null
                )
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ColorTestPreview(){
    ColorTest()
}