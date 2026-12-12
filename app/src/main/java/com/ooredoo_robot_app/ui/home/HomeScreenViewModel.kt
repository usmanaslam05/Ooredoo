package com.ooredoo_robot_app.ui.home

import android.content.Context
//import android.util.Log
//import com.csjbot.sdk.core.RobotSDK
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.http.model.home.HomeCategory
import com.ooredoo_robot_app.domain.remote.http.model.home.HomePromotion
import com.ooredoo_robot_app.domain.remote.http.usecase.home.GetHomeCategoriesDataUseCase
import com.ooredoo_robot_app.domain.remote.http.usecase.home.GetHomePromotionsDataUseCase
//import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ConnectUseCase
import com.ooredoo_robot_app.domain.utils.Result
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class HomeScreenState(
    val promotionsState: BaseUiState = BaseUiState.Idle,
    val categoriesState: BaseUiState = BaseUiState.Idle
)

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getHomePromotionDataUseCase: GetHomePromotionsDataUseCase,
    private val getHomeCategoriesDataUseCase: GetHomeCategoriesDataUseCase
) : BaseViewModel<HomeScreenState>() {

    // ---------------- State ----------------

    private val TAG = HomeScreenViewModel::class.java.simpleName
    private val _homePromotions = MutableStateFlow<List<HomePromotion>>(emptyList())
    val homePromotions = _homePromotions.asStateFlow()

    private val _homeCategories = MutableStateFlow<List<HomeCategory>>(emptyList())
    val homeCategories = _homeCategories.asStateFlow()

    private val _promotionsLoader = MutableStateFlow(false)
    val promotionsLoader = _promotionsLoader.asStateFlow()

    private val _categoriesLoader = MutableStateFlow(false)
    val categoriesLoader = _categoriesLoader.asStateFlow()

    override fun createInitialState() = HomeScreenState()

    // ---------------- Promotions ----------------

    fun getAllHomePromotions() {
        launch {
            _promotionsLoader.value = true
            setState { copy(promotionsState = BaseUiState.Loading) }
            try {
                when (val result = getHomePromotionDataUseCase(GetHomePromotionsDataUseCase.Params("home"))) {
                    is Result.Error -> setState {
                        copy(promotionsState = BaseUiState.Error(0, result.error.msg, result))
                    }
                    is Result.Success -> {
                        _homePromotions.value = result.data
                        setState {
                            copy(
                                promotionsState = BaseUiState.Success(
                                    1,
                                    context.getString(R.string.home_load_success),
                                    result.data
                                )
                            )
                        }
                    }
                }
            } catch (exception: Exception) {
                setState {
                    copy(
                        promotionsState = BaseUiState.Error(
                            0,
                            exception.message ?: context.getString(R.string.home_promotions_load_error),
                            exception
                        )
                    )
                }
            } finally {
                _promotionsLoader.value = false
            }
        }
    }

    // ---------------- Categories ----------------

    fun getAllHomeCategories() {
        launch {
            _categoriesLoader.value = true
            setState { copy(categoriesState = BaseUiState.Loading) }
            try {
                when (val result = getHomeCategoriesDataUseCase(GetHomeCategoriesDataUseCase.Params("home"))) {
                    is Result.Error -> setState {
                        copy(categoriesState = BaseUiState.Error(0, result.error.msg, result))
                    }
                    is Result.Success -> {
                        _homeCategories.value = result.data
                        setState {
                            copy(
                                categoriesState = BaseUiState.Success(
                                    1,
                                    context.getString(R.string.home_load_success),
                                    result.data
                                )
                            )
                        }
                    }
                }
            } catch (exception: Exception) {
                setState {
                    copy(
                        categoriesState = BaseUiState.Error(
                            0,
                            exception.message ?: context.getString(R.string.home_categories_load_error),
                            exception
                        )
                    )
                }
            } finally {
                _categoriesLoader.value = false
            }
        }
    }

    // The listening (microphone) service is not part of this ViewModel: HomeScreen uses the shared
    // VoiceCommandViewModel (startAudioListening / stopAudioListening), same as Idle and All services.
}
