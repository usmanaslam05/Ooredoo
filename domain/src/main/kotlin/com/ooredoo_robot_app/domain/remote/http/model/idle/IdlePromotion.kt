package com.ooredoo_robot_app.domain.remote.http.model.idle

data class IdlePromotion(
    val badge: String,
    val title: String,
    val description: String,
    val prompt: String,
    val price: String,
    val pricePeriod: String,
    val numeral: String,
    val imageRes: Int,
    val imageDescription: String,
    val arrowDescription: String
)
