package com.ooredoo_robot_app.data.remote.http.mapper.b2b

import com.ooredoo_robot_app.data.remote.http.dto.b2b.B2bShowcaseData
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceIcon
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceItem
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanDetailTab
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog

/** The name of the tile a showcase belongs to: its category, or its own title when it has none. */
val B2bShowcaseData.tileName: String
    get() = categoryName?.trim()?.takeIf { it.isNotEmpty() } ?: title.orEmpty().trim()

/** Business tab of All services: one tile per category, or per showcase when there are no categories. */
fun List<B2bShowcaseData>.toBusinessServices() = AllServicesContent(
    title = "Business Solutions",
    subtitle = "Connectivity, cloud, operations and digital solutions for businesses.",
    footerSubtitle = "Ask about Ooredoo Business solutions",
    services = filter { it.tileName.isNotEmpty() }
        .groupBy { it.tileName }
        .map { (name, showcases) ->
            val first = showcases.first()
            AllServiceItem(
                id = name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_'),
                title = name,
                subtitle = showcases.firstNotNullOfOrNull { it.categoryDescription?.takeIf { d -> d.isNotBlank() } }
                    ?: first.description?.takeIf { first.categoryName.isNullOrBlank() && it.isNotBlank() }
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
    category = showcaseType?.takeIf { it.isNotBlank() } ?: "Showcase",
    name = shortTitle ?: title.orEmpty(),
    // the card lists features; without any, it shows the description
    features = features.clean().ifEmpty { listOf(description).clean() },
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
