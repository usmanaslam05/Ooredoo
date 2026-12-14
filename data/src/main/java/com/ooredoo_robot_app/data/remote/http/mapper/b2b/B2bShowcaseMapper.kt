package com.ooredoo_robot_app.data.remote.http.mapper.b2b

import com.ooredoo_robot_app.data.remote.http.dto.b2b.B2bShowcaseData
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceIcon
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceItem
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanDetailTab
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog

/** Business tab of All services: one tile per category (categoryName + categoryDescription). */
fun List<B2bShowcaseData>.toBusinessServices() = AllServicesContent(
    title = "Business Solutions",
    subtitle = "Connectivity, cloud, operations and digital solutions for businesses.",
    footerSubtitle = "Ask about Ooredoo Business solutions",
    services = filter { !it.categoryName.isNullOrBlank() }
        .groupBy { it.categoryName.orEmpty().trim() }
        .map { (name, showcases) ->
            AllServiceItem(
                id = name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_'),
                title = name,
                subtitle = showcases.firstNotNullOfOrNull { it.categoryDescription?.takeIf { d -> d.isNotBlank() } }
                    ?: "${showcases.size} showcases",
                icon = AllServiceIcon.Business
            )
        }
)

/** Showcases of one category -> the catalog the plans screen shows (a showcase is shown like a plan). */
fun List<B2bShowcaseData>.toBusinessCatalog(category: String) = PlansCatalog(
    serviceId = category,
    title = category,
    subtitle = "$size showcases from Ooredoo Business.",
    footerSubtitle = "Ask about $category",
    plans = map { it.toDomain(category) }
)

// FIXME: showcases have no price, the price stays empty
private fun B2bShowcaseData.toDomain(category: String) = PlanOffer(
    id = id.orEmpty(),
    category = showcaseType ?: category,
    name = shortTitle ?: title.orEmpty(),
    features = features.clean(),
    tabs = listOf(
        PlanDetailTab("Visitor experience", visitorExperience.clean()),
        PlanDetailTab("Technical", technicalCapabilities.clean()),
        PlanDetailTab("KPIs", kpis.clean()),
        PlanDetailTab("Key messages", keyMessages.clean())
    ).filter { it.features.isNotEmpty() },
    terms = notes.clean(),
    description = headline ?: description.orEmpty(),
    link = "https://www.ooredoo.qa/web/en/"
)

private fun List<String?>?.clean() = this.orEmpty().filterNotNull().filter { it.isNotBlank() }
