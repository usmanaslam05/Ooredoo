package com.ooredoo_robot_app.ui.idle

import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.http.usecase.idle.GetIdlePromotionsDataUseCase
import com.ooredoo_robot_app.domain.remote.http.usecase.idle.GetIdlePromotionsDataUseCase.*
import com.ooredoo_robot_app.domain.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@HiltViewModel
class IdleScreenViewModel @Inject constructor(
    private val getIdlePromotionsDataUseCase: GetIdlePromotionsDataUseCase
) : BaseViewModel<BaseUiState>() {
    private val _promotions = MutableStateFlow<List<IdlePromotion>>(emptyList())
    val promotions = _promotions


    override fun createInitialState() = BaseUiState.Idle

    fun fetchPromotionData() {
        launch {
            setState { BaseUiState.Loading }
            /* Call use case for getting promotions data */

            when(val result = getIdlePromotionsDataUseCase(Params(""))){
                is Result.Error -> {
                    setState { BaseUiState.Error(
                        status = 0,
                        msg = result.error.msg,
                        response = result
                    ) }
                }
                is Result.Success<*> -> {
                    setState { BaseUiState.Success(
                        status = 1,
                        msg = "Success",
                        response = result.data
                    ) }
                }
            }
//            _promotions.value =
//            if(_promotions.value.isNotEmpty()){
//                setState { BaseUiState.Success(status = 1, msg = "Success", response = _promotions) }
//            } else {
//                setState { BaseUiState.Error(
//                    status = 0,
//                    msg = "promotions list is empty",
//                    response = _promotions
//                ) }
//            }
            /* Call use case for getting promotions data */
        }
    }
}