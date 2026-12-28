package com.ooredoo_robot_app.ui.booths

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.ui.VoiceCommandViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ooredoo_robot_app.ui.components.ScreenActionButton
import com.ooredoo_robot_app.ui.components.SimpleScreenLayout

@Composable
fun BoothsScreen(
    onBack: () -> Unit,
    onOpenSchedule: () -> Unit,
    screenViewModel: BoothsScreenViewModel = viewModel(),
    // Activity-scoped: the instance that holds the web socket
    voiceCommandViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
) {
    val uiState by screenViewModel.uiState.collectAsState()
    val recommendedBooths by voiceCommandViewModel.recommendedBooths.collectAsState()
    LaunchedEffect(Unit) { voiceCommandViewModel.requestBoothRecommendations() }

    SimpleScreenLayout(
        title = uiState.title,
        description = uiState.description,
        onBack = onBack
    ) {
        if (recommendedBooths.isNotEmpty()) {
            Text(
                text = stringResource(R.string.booths_recommended_title),
                style = MaterialTheme.typography.titleMedium
            )
            recommendedBooths.forEach { booth ->
                Text(text = booth, style = MaterialTheme.typography.bodyLarge)
            }
        }
        ScreenActionButton(
            text = uiState.scheduleAction,
            onClick = onOpenSchedule
        )
    }
}
