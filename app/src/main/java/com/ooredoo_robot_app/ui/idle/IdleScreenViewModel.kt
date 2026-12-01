package com.ooredoo_robot_app.ui.idle

import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@HiltViewModel
class IdleScreenViewModel @Inject constructor() : BaseViewModel<BaseUiState>() {
    private val _promotions = MutableStateFlow<List<IdlePromotion>>(emptyList())
    val promotions = _promotions


    override fun createInitialState() = BaseUiState.Idle

    fun fetchPromotionData() {
        launch {
            setState { BaseUiState.Loading }
            delay(4000L)
            _promotions.value = PromotionMockData.getPromotionMockData()
            if(_promotions.value.isNotEmpty()){
                setState { BaseUiState.Success(status = 1, msg = "Success", response = _promotions) }
            } else {
                setState { BaseUiState.Error(
                    status = 0,
                    msg = "promotions list is empty",
                    response = _promotions
                ) }
            }
        }
    }
}