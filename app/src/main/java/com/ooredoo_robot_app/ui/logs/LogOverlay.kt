package com.ooredoo_robot_app.ui.logs

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.logging.AppLog

// A clipboard that is too large crashes the app, so only the newest part of a long log is copied
private const val MAX_COPIED_CHARS = 200_000

/** Opens the hidden log screen; the header calls it when the logo is held. */
val LocalOpenLogs = staticCompositionLocalOf<() -> Unit> { {} }

/** Drawn over the current screen, which keeps running (and listening) underneath. */
@Composable
fun LogOverlay(onClose: () -> Unit) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Ooredoo_Robot_AppTheme {
            val lines by AppLog.lines.collectAsStateWithLifecycle()
            val listState = rememberLazyListState()
            val context = LocalContext.current

            // keep the newest line in view
            LaunchedEffect(lines.lastOrNull()) {
                if (lines.isNotEmpty()) listState.scrollToItem(lines.lastIndex)
            }

            Surface(modifier = Modifier.fillMaxSize(), color = OoredooTheme.colors.background) {
                Column(modifier = Modifier.padding(OoredooTheme.spacing.xl)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.logs_title),
                            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                            color = OoredooTheme.colors.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            context.getSystemService(ClipboardManager::class.java)
                                .setPrimaryClip(ClipData.newPlainText("logs", lines.joinToString("\n").takeLast(MAX_COPIED_CHARS)))
                        }) { Text(stringResource(R.string.logs_copy)) }
                        Button(onClick = AppLog::clear) { Text(stringResource(R.string.logs_clear)) }
                        Button(onClick = onClose) { Text(stringResource(R.string.logs_close)) }
                    }
                    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                        items(lines) { line ->
                            Text(
                                text = line,
                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                color = OoredooTheme.colors.onBackground
                            )
                        }
                    }
                }
            }
        }
    }
}
