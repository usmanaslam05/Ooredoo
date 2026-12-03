package com.ooredoo_robot_app.domain.remote.http.model.home

data class HomePromotion(
    val badge: String,
    val title: String,
    val description: String,
    val prompt: String,
    val price: String,
    val pricePeriod: String,
    val numeral: String,
    val imageDescription: String,
    val arrowDescription: String
)
