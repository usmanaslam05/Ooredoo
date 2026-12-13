package com.ooredoo_robot_app.ui.services

import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.remote.http.usecase.plans.GetPlansUseCase
import com.ooredoo_robot_app.domain.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class PlansScreenState(
    val uiState: BaseUiState = BaseUiState.Idle,
    val catalog: PlansCatalog? = null
)

@HiltViewModel
class PlansViewModel @Inject constructor(
    private val getPlansUseCase: GetPlansUseCase
) : BaseViewModel<PlansScreenState>() {
    override fun createInitialState() = PlansScreenState()

    fun loadPlans(category: String, audience: AllServicesAudience = AllServicesAudience.Personal) {
        launch {
            setState { copy(uiState = BaseUiState.Loading, catalog = null) }
            try {
                when (val result = getPlansUseCase(GetPlansUseCase.Params(category, audience))) {
                    is Result.Success -> setState {
                        copy(
                            uiState = BaseUiState.Success(1, "Loaded ${result.data.title}", result.data),
                            catalog = result.data
                        )
                    }
                    is Result.Error -> setState {
                        copy(uiState = BaseUiState.Error(0, result.error.msg, result))
                    }
                }
            } catch (exception: Exception) {
                setState {
                    copy(
                        uiState = BaseUiState.Error(
                            0,
                            exception.message ?: "Unable to load plans for $category",
                            exception
                        )
                    )
                }
            }
        }
    }
}
