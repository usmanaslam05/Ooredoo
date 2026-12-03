package com.ooredoo_robot_app.ui.all_services

import android.content.Context
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent
import com.ooredoo_robot_app.domain.remote.http.usecase.all_services.GetAllServicesDataUseCase
import com.ooredoo_robot_app.domain.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class AllServicesViewState(
    val personal: BaseUiState = BaseUiState.Idle,
    val business: BaseUiState = BaseUiState.Idle
)

@HiltViewModel
class AllServicesViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getAllServicesDataUseCase: GetAllServicesDataUseCase
) : BaseViewModel<AllServicesViewState>() {
    private val _personalContent = MutableStateFlow<AllServicesContent?>(null)
    val personalContent = _personalContent.asStateFlow()

    private val _businessContent = MutableStateFlow<AllServicesContent?>(null)
    val businessContent = _businessContent.asStateFlow()

    override fun createInitialState() = AllServicesViewState()

    fun fetchAllServices() {
        fetchServices(AllServicesAudience.Personal)
        fetchServices(AllServicesAudience.Business)
    }

    private fun fetchServices(audience: AllServicesAudience) {
        launch {
            setAudienceState(audience, BaseUiState.Loading)
            try {
                when (
                    val result = getAllServicesDataUseCase(
                        GetAllServicesDataUseCase.Params(audience)
                    )
                ) {
                    is Result.Error -> setAudienceState(
                        audience,
                        BaseUiState.Error(
                            0,
                            context.getString(R.string.all_services_load_error),
                            result
                        )
                    )

                    is Result.Success -> {
                        when (audience) {
                            AllServicesAudience.Personal -> _personalContent.value = result.data
                            AllServicesAudience.Business -> _businessContent.value = result.data
                        }
                        setAudienceState(
                            audience,
                            BaseUiState.Success(
                                1,
                                context.getString(R.string.all_services_load_success),
                                result.data
                            )
                        )
                    }
                }
            } catch (exception: Exception) {
                setAudienceState(
                    audience,
                    BaseUiState.Error(
                        0,
                        exception.message ?: context.getString(R.string.all_services_load_error),
                        exception
                    )
                )
            }
        }
    }

    private fun setAudienceState(audience: AllServicesAudience, state: BaseUiState) {
        setState {
            when (audience) {
                AllServicesAudience.Personal -> copy(personal = state)
                AllServicesAudience.Business -> copy(business = state)
            }
        }
    }
}
