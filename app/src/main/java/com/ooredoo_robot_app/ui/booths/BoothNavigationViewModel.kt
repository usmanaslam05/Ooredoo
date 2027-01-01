package com.ooredoo_robot_app.ui.booths

import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothRouteState

/** Holds the tour being planned. Activity scoped, so it survives leaving the screen. */
class BoothNavigationViewModel : BaseViewModel<BoothRouteState>() {
    override fun createInitialState() = BoothRouteState()

    /** Applies one of the [BoothRouteState] rules. */
    fun update(change: BoothRouteState.() -> BoothRouteState) = setState(change)

    /** The session ended, the next visitor starts with an empty route. */
    fun reset() = setState { BoothRouteState() }
}
