package com.ooredoo_robot_app.data.remote.http.mapper.plans

import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanOfferData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlansCatalogData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanDetailTabData
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanDetailTab
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog

fun PlansCatalogData.toDomain() = PlansCatalog(
    serviceId = serviceId,
    title = title,
    subtitle = subtitle,
    footerSubtitle = footerSubtitle,
    plans = plans.map(PlanOfferData::toDomain)
)

private fun PlanOfferData.toDomain() = PlanOffer(
    id = id,
    category = category,
    name = name,
    price = price,
    pricePeriod = pricePeriod,
    features = features,
    tabs = tabs.map(PlanDetailTabData::toDomain),
    terms = terms,
    description = description,
    isPremium = isPremium,
    isRecommended = isRecommended,
    link = link
)

private fun PlanDetailTabData.toDomain() = PlanDetailTab(
    title = title,
    features = features
)
