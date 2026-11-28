package com.ooredoo_robot_app.ui.welcome

import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.http.usecase.GetWelcomeMessageUseCase
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Web socket handling lives in the shared [com.ooredoo_robot_app.ui.VoiceCommandViewModel]. */
@HiltViewModel
class GoBotWelcomeScreenViewModel @Inject constructor(
    private val getWelcomeMessageUseCase: GetWelcomeMessageUseCase
) : BaseViewModel<BaseUiState>() {
    override fun createInitialState(): BaseUiState = BaseUiState.Idle

    fun onStartClicked() {
        launch {
            setState { BaseUiState.Loading }

            when (val result = getWelcomeMessageUseCase()) {
                is Result.Success -> setState {
                    BaseUiState.Success(
                        status = 0,
                        msg = "Welcome message loaded",
                        response = result.data
                    )
                }

                is Result.Error -> setState {
                    BaseUiState.Error(
                        status = (result.error as? Errors.RemoteError)?.code ?: 0,
                        msg = result.error.msg,
                        response = result.error
                    )
                }
            }
        }
    }

    fun onSpeechError(message: String) {
        setState {
            BaseUiState.Error(
                status = 0,
                msg = message,
                response = message
            )
        }
    }

    fun clearError() {
        setState { BaseUiState.Idle }
    }
}
