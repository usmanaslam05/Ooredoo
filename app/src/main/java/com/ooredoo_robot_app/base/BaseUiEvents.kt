package com.ooredoo_robot_app.base

sealed interface BaseUiEvent {

    data class ShowToast(
        val message: String
    ) : BaseUiEvent

    data class ShowSnackbar(
        val message: String
    ) : BaseUiEvent

}