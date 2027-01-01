package com.ooredoo_robot_app.ui.services

import androidx.lifecycle.viewModelScope
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.remote.http.usecase.plans.GetPlansByNameUseCase
import com.ooredoo_robot_app.domain.remote.http.usecase.plans.GetPlansUseCase
import com.ooredoo_robot_app.domain.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

data class PlansScreenState(
    val uiState: BaseUiState = BaseUiState.Idle,
    val catalog: PlansCatalog? = null,
    // the card marked as selected, only used for plans the server asked for
    val selectedPlanId: String? = null
)

@HiltViewModel
class PlansViewModel @Inject constructor(
    private val getPlansUseCase: GetPlansUseCase,
    private val getPlansByNameUseCase: GetPlansByNameUseCase
) : BaseViewModel<PlansScreenState>() {
    override fun createInitialState() = PlansScreenState()

    private var loadJob: Job? = null

    /** An offer sent by the server (PLAN_PRODUCT_DATA): added to the loaded plans, replaced when the id exists. */

    fun appendOffer(offers: List<PlanOffer>) {
        setState {
            val current = catalog ?: return@setState this

            val plans = current.plans.toMutableList()

            offers.forEach { offer ->
                val index = plans.indexOfFirst { it.id == offer.id }

                if (index != -1) {
                    plans[index] = offer
                } else {
                    plans.add(offer)
                }
            }

            val updated = current.copy(plans = plans.toList())

            copy(
                catalog = updated,
                uiState = BaseUiState.Success(
                    1,
                    "Loaded ${updated.title}",
                    updated
                )
            )
        }
    }


//    fun appendOffer(offers: List<PlanOffer>) {
//        setState {
//            val current = catalog ?: return@setState this // nothing loaded yet, so nothing to append to
//            val plans = if (current.plans.any { it.id == offers.id }) {
//                current.plans.map { if (it.id == offers.id) offers else it }
//            } else {
//                current.plans + offers
//            }
//            val updated = current.copy(plans = plans)
//            copy(
//                catalog = updated,
//                uiState = BaseUiState.Success(1, "Loaded ${updated.title}", updated)
//            )
//        }
//    }

    fun loadPlans(category: String, audience: AllServicesAudience = AllServicesAudience.Personal) {
        load("Unable to load plans for $category") {
            getPlansUseCase(GetPlansUseCase.Params(category, audience))
        }
    }

    /** Plans the server asked for by name; the first one is selected. */
    fun loadPlansByName(names: List<String>, showcases: Boolean = false) {
        load("Unable to load the requested plans", selectFirst = true) {
            if (showcases) getPlansByNameUseCase.showcases(names) else getPlansByNameUseCase(names)
        }
    }

    fun selectPlan(id: String) {
        setState { copy(selectedPlanId = id) }
    }

    private fun load(
        errorMessage: String,
        selectFirst: Boolean = false,
        request: suspend () -> Result<PlansCatalog>
    ) {
        // only the latest request may update the screen
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            setState { copy(uiState = BaseUiState.Loading, catalog = null, selectedPlanId = null) }
            try {
                val result = request()
                ensureActive()
                when (result) {
                    is Result.Success -> setState {
                        copy(
                            uiState = BaseUiState.Success(1, "Loaded ${result.data.title}", result.data),
                            catalog = result.data,
                            selectedPlanId = if (selectFirst) result.data.plans.firstOrNull()?.id else null
                        )
                    }
                    is Result.Error -> setState {
                        copy(uiState = BaseUiState.Error(0, result.error.msg, result))
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                setState {
                    copy(uiState = BaseUiState.Error(0, exception.message ?: errorMessage, exception))
                }
            }
        }
    }
}
