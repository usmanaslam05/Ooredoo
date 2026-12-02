package com.ooredoo_robot_app.ui.home

import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.ui.home.data.HomeCategory
import com.ooredoo_robot_app.ui.home.data.HomeMockData
import com.ooredoo_robot_app.ui.home.data.HomePromotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

data class HomeScreenState(
    val title: String = "Welcome to GoBot",
    val description: String = "What would you like to explore?",
    val boothsAction: String = "Explore booths",
    val scheduleAction: String = "View schedule",
    val promotionsState: BaseUiState = BaseUiState.Idle,
    val categoriesState: BaseUiState = BaseUiState.Idle
)

class HomeScreenViewModel : BaseViewModel<HomeScreenState>() {

    private val _homePromotions = MutableStateFlow<List<HomePromotion>>(emptyList())
    val homePromotions = _homePromotions

    private val _homeCategories = MutableStateFlow<List<HomeCategory>>(emptyList())
    val homeCategories = _homeCategories

    private val _promotionsLoader = MutableStateFlow<Boolean>(false)
    val promotionsLoader = _promotionsLoader

    private val _categoriesLoader = MutableStateFlow<Boolean>(false)
    val categoriesLoader = _categoriesLoader


    override fun createInitialState() = HomeScreenState()

    /* Get All Home Promotions */
    fun getAllHomePromotions(){
        launch {
            _promotionsLoader.value = true
            setState { copy(promotionsState = BaseUiState.Loading) }
            delay(4000L)
            val promotions = HomeMockData.getHomePromotionalContent()
            _homePromotions.value = promotions
            if (promotions.isNotEmpty()) {
                setState {
                    copy(
                        promotionsState = BaseUiState.Success(
                            status = 0,
                            msg = "Success",
                            response = promotions
                        )
                    )
                }
            } else {
                setState {
                    copy(
                        promotionsState = BaseUiState.Error(
                            status = 1,
                            msg = "Error",
                            response = promotions
                        )
                    )
                }
            }
            _promotionsLoader.value = false
        }
    }
    /* Get All Home Promotions */


    /* Get All Categories */
    fun getAllHomeCategories(){
        launch {
            _categoriesLoader.value = true
            setState { copy(categoriesState = BaseUiState.Loading) }
            delay(4000L)
            _homeCategories.value = HomeMockData.getHomeCategoriesMockData()
            if (_homeCategories.value.isNotEmpty()) {
                setState {
                    copy(
                        categoriesState = BaseUiState.Success(
                            status = 0,
                            msg = "Success",
                            response = _homeCategories.value
                        )
                    )
                }
            } else {
                setState {
                    copy(
                        categoriesState = BaseUiState.Error(
                            status = 1,
                            msg = "Error",
                            response = _homeCategories.value
                        )
                    )
                }
            }
            _categoriesLoader.value = false
        }
    }
    /* Get All Categories */
}
