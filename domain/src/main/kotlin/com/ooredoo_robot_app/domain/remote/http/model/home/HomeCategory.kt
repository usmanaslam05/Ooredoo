package com.ooredoo_robot_app.domain.remote.http.model.home

sealed interface HomeCategory {
    data class MobilePlan(
        val title: String,
        val subtitle: String
    ) : HomeCategory

    data class Tile(
        val id: String,
        val title: String,
        val iconKey: String,
        val style: Style
    ) : HomeCategory

    enum class Style {
        Dark,
        Tinted,
        Light
    }
}
