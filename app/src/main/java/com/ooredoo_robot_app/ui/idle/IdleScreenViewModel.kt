package com.ooredoo_robot_app.ui.idle

import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.http.model.idle.IdlePromotion
import com.ooredoo_robot_app.domain.remote.http.usecase.idle.GetIdlePromotionsDataUseCase
import com.ooredoo_robot_app.domain.remote.http.usecase.idle.GetIdlePromotionsDataUseCase.Params
import com.ooredoo_robot_app.domain.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class IdleScreenViewModel @Inject constructor(
    private val getIdlePromotionsDataUseCase: GetIdlePromotionsDataUseCase
) : BaseViewModel<BaseUiState>() {
    private val _promotions = MutableStateFlow<List<IdlePromotion>>(emptyList())
    val promotions: StateFlow<List<IdlePromotion>> = _promotions.asStateFlow()


    override fun createInitialState() = BaseUiState.Idle

    fun fetchPromotionData() {
        launch {
            try {
                setState { BaseUiState.Loading }
                /* Call use case for getting promotions data */

                when (val result = getIdlePromotionsDataUseCase(Params(""))) {
                    is Result.Error -> {
                        setState { BaseUiState.Error(
                            status = 0,
                            msg = result.error.msg,
                            response = result
                        ) }
                    }
                    is Result.Success<List<IdlePromotion>> -> {
                        _promotions.value = result.data
                        setState { BaseUiState.Success(
                            status = 1,
                            msg = "Success",
                            response = result.data
                        ) }
                    }
                }
            } catch (e: Exception){
                setState {
                    BaseUiState.Error(
                        status = 0,
                        msg = "${e.message}",
                        response = e.cause
                    )
                }
            }
        }
    }
}