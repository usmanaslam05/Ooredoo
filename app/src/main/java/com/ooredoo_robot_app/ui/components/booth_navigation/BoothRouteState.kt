package com.ooredoo_robot_app.ui.components.booth_navigation

/*
 * Journey 2 planning state and its rules. Plain Kotlin (no Android imports) so it can be unit tested.
 */

/** Which of the two planning screens is shown. */
enum class BoothStep { Explore, Ready }

val GuidanceSpeeds = listOf(2f, 1.5f, 1f, 0.5f)

data class BoothRouteState(
    val step: BoothStep = BoothStep.Explore,
    val showList: Boolean = false,
    val previewId: String? = null,
    /** Asked about by voice: shown on the map, but not stops until the visitor adds them. */
    val highlightedIds: List<String> = emptyList(),
    val detailsId: String? = null,
    val route: List<String> = emptyList(),
    val isRoutePanelVisible: Boolean = false,
    val speed: Float = 1f,
    val confirmFullTour: Boolean = false,
    val showRecommended: Boolean = false,
    val showResumePrompt: Boolean = false
) {
    /** The screen was opened: with stops already selected, ask before going on, see [showResumePrompt]. */
    fun onReturn(): BoothRouteState {
        // what was asked about by voice belongs to the previous visit
        val fresh = copy(highlightedIds = emptyList())
        return if (route.isEmpty()) fresh
        else fresh.copy(showResumePrompt = true, showList = false, showRecommended = false, previewId = null, detailsId = null)
    }

    /** The stops are shown again, also when their panel was closed before leaving. */
    fun continueTour() = copy(showResumePrompt = false, isRoutePanelVisible = true)

    fun startNewTour() = BoothRouteState()

    fun preview(id: String) = copy(previewId = id, showList = false, showRecommended = false)

    /** One destination opens its preview, several are only highlighted so the visitor can choose. */
    fun show(ids: List<String>) = copy(
        step = BoothStep.Explore,
        highlightedIds = ids,
        previewId = ids.singleOrNull(),
        detailsId = null,
        showList = false,
        showRecommended = false,
        showResumePrompt = false
    )

    fun openRecommended() = copy(showRecommended = true, showList = false, previewId = null)

    fun closeRecommended() = copy(showRecommended = false)

    fun startRecommended(ids: List<String>) =
        copy(route = ids, showRecommended = false, isRoutePanelVisible = true, step = BoothStep.Ready)

    /** The robot is already guiding to [ids], asked by voice or by a tour: show them as the route. */
    fun follow(ids: List<String>) = copy(
        route = ids,
        isRoutePanelVisible = true,
        showResumePrompt = false,
        showList = false,
        showRecommended = false,
        previewId = null
    )

    /** Closing the only highlighted destination removes its highlight, a choice of several stays. */
    fun closePreview() = copy(
        previewId = null,
        highlightedIds = if (highlightedIds.size == 1) emptyList() else highlightedIds
    )

    /** A destination is added once; its position is its stop number. */
    fun addToRoute(id: String) = copy(
        route = if (id in route) route else route + id,
        previewId = null,
        highlightedIds = highlightedIds - id,
        isRoutePanelVisible = true
    )

    fun removeFromRoute(id: String): BoothRouteState {
        val remaining = route - id
        return copy(
            route = remaining,
            isRoutePanelVisible = isRoutePanelVisible && remaining.isNotEmpty(),
            // an empty route cannot be started
            step = if (remaining.isEmpty()) BoothStep.Explore else step
        )
    }

    /** Hides the panel only, the stops stay selected. */
    fun closeRoutePanel() = copy(isRoutePanelVisible = false)

    /** An existing custom route is never replaced without asking. */
    fun requestFullTour(allIds: List<String>) =
        if (route.isNotEmpty() && route.toSet() != allIds.toSet()) copy(confirmFullTour = true)
        else startFullTour(allIds)

    fun startFullTour(allIds: List<String>) = copy(
        // the same stops already selected keep the visitor's order
        route = if (route.toSet() == allIds.toSet()) route else allIds,
        confirmFullTour = false,
        previewId = null,
        isRoutePanelVisible = true,
        step = BoothStep.Ready
    )

    fun reviewRoute() = if (route.isEmpty()) this else copy(step = BoothStep.Ready, previewId = null, showRecommended = false)

    fun moveStop(from: Int, to: Int): BoothRouteState {
        if (from !in route.indices || to !in route.indices || from == to) return this
        return copy(route = route.toMutableList().apply { add(to, removeAt(from)) })
    }

    val canGoBack get() = step == BoothStep.Ready || previewId != null || showList || showRecommended

    fun back() = when {
        step == BoothStep.Ready -> copy(step = BoothStep.Explore, isRoutePanelVisible = route.isNotEmpty())
        previewId != null -> closePreview()
        showList -> copy(showList = false)
        showRecommended -> closeRecommended()
        else -> this
    }
}
