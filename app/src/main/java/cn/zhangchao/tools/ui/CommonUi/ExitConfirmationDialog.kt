package cn.zhangchao.tools.ui.CommonUi

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cn.zhangchao.tools.R

@Composable
fun ExitConfirmationDialog(
    onExitConfirm: () -> Unit,
    onExitCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = { /* Do nothing */ },
        title = {
            Text(
                stringResource(R.string.exit),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                stringResource(R.string.exit_question),
                style = MaterialTheme.typography.bodyLarge
            )
        },
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = colorScheme.surfaceContainerHigh,
        titleContentColor = colorScheme.onSurface,
        textContentColor = colorScheme.onSurface.copy(alpha = 0.8f),
        dismissButton = {
            TextButton(
                onClick = onExitCancel,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colorScheme.primary
                )
            ) {
                Text(
                    text = stringResource(R.string.cancel),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onExitConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colorScheme.error
                )
            ) {
                Text(
                    text = stringResource(R.string.confirm),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}