package com.ooredoo_robot_app.ui.schedule

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ooredoo_robot_app.ui.components.SimpleScreenLayout

@Composable
fun ScheduleScreen(
    onBack: () -> Unit,
    screenViewModel: ScheduleScreenViewModel = viewModel()
) {
    val uiState by screenViewModel.uiState.collectAsState()

    SimpleScreenLayout(
        title = uiState.title,
        description = uiState.description,
        onBack = onBack
    ) {}
}
