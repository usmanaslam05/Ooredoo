package com.ooredoo_robot_app.ui.booths

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ooredoo_robot_app.ui.components.ScreenActionButton
import com.ooredoo_robot_app.ui.components.SimpleScreenLayout

@Composable
fun BoothsScreen(
    onBack: () -> Unit,
    onOpenSchedule: () -> Unit,
    screenViewModel: BoothsScreenViewModel = viewModel()
) {
    val uiState by screenViewModel.uiState.collectAsState()

    SimpleScreenLayout(
        title = uiState.title,
        description = uiState.description,
        onBack = onBack
    ) {
        ScreenActionButton(
            text = uiState.scheduleAction,
            onClick = onOpenSchedule
        )
    }
}
