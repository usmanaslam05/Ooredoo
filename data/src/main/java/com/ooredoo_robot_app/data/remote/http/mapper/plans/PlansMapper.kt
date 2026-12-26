package com.ooredoo_robot_app.data.remote.http.mapper.plans

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanOfferData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanPricingData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanProductData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlansCatalogData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanDetailTabData
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanDetailTab
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanRequest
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

/** Products of one category (GET /api/product-plans/category/...) -> the catalog the plans screen shows. */
fun List<PlanProductData>.toPlansCatalog(category: String) = PlansCatalog(
    serviceId = category,
    title = category,
    subtitle = "$size plans and products from Ooredoo.",
    footerSubtitle = "Ask about $category",
    plans = map { it.toDomain() }
)

/** One product (also received over the web socket as PLAN_PRODUCT_DATA) -> the offer the plans screen shows. */
fun PlanProductData.toPlanOffer(): PlanOffer = toDomain()

/** Json of one product (web socket PLAN_PRODUCT_DATA payload) -> the offer; throws when the json is invalid. */
fun planOfferFromJson(json: String): List<PlanOffer> {
    val type = object : TypeToken<List<PlanProductData>>() {}.type

    val products: List<PlanProductData> = Gson().fromJson(json, type)

    return products.map { it.toPlanOffer() }
}

private const val WEBSITE_SOURCE = "website"
private const val MAX_REQUESTED_PLANS = 8

/**
 * Json of ui.show_plans -> the website plans to load by name, or null when it has none.
 * Other sources are only shown as chat cards. Throws when the json is invalid.
 */
fun planRequestFromJson(json: String, id: Long): PlanRequest? {
    val data = JsonParser.parseString(json).asJsonObject
    val source = data.text("source")
    val names = data.getAsJsonArray("plans")?.mapNotNull { element ->
        val plan = element.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
        val planSource = plan.text("source").ifBlank { source }
        plan.text("name").takeIf { it.isNotBlank() && planSource.equals(WEBSITE_SOURCE, true) }
    }.orEmpty().distinct().take(MAX_REQUESTED_PLANS)
    return if (names.isEmpty()) null else PlanRequest(id, WEBSITE_SOURCE, names)
}

private fun JsonObject.text(key: String) =
    get(key)?.takeIf { it.isJsonPrimitive }?.asString?.trim().orEmpty()

//fun planOfferFromJson(json: String): PlanOffer =
//    Gson().fromJson(json, PlanProductData::class.java).toPlanOffer()

private fun PlanProductData.toDomain(): PlanOffer {
    val a = allowances
    val features = listOfNotNull(
        a?.localDataGB?.let { "$it GB local data" },
        a?.localData?.let { "$it local data" },
        a?.data,
        a?.localMinutes?.let { "$it local minutes" },
        a?.localCallsSMS?.let { "$it local calls/SMS" },
        a?.perMainLine,
        a?.perMainLineData,
        a?.sharedInternational,
        a?.roamingDataGB?.let { "$it GB roaming data" },
        a?.speed,
        lines?.total?.let { "$it lines (${lines.main ?: 0} main, ${lines.secondary ?: 0} secondary)" }
    ).filter { it.isNotBlank() }
    val benefitList = benefits.clean()
    val entertainment = entertainmentOptions.clean()
    return PlanOffer(
        id = id.orEmpty(),
        category = subCategory ?: category.orEmpty(),
        name = name.orEmpty(),
        price = pricing.toPrice(),
        pricePeriod = if (pricing?.billingPeriod.equals("month", ignoreCase = true)) "/month" else "",
        features = features,
        tabs = listOf(
            PlanDetailTab("Benefits", benefitList),
            PlanDetailTab(
                entertainmentChoiceCount?.let { "Entertainment (choose $it)" } ?: "Entertainment",
                entertainment
            )
        ).filter { it.features.isNotEmpty() },
        terms = terms.clean(),
        description = benefitList.take(2).joinToString(" · "),
        link = sourceUrl ?: "https://www.ooredoo.qa/web/en/",
        isRecommended = isRecommended
    )
}

// promo price when there is one, else the regular price: "QR 400"
private fun PlanPricingData?.toPrice(): String {
    val amount = this?.promo?.price ?: this?.regular ?: return ""
    val currency = if (this?.currency.equals("QAR", ignoreCase = true)) "QR" else this?.currency.orEmpty()
    val value = if (amount % 1.0 == 0.0) amount.toLong().toString() else amount.toString()
    return "$currency $value".trim()
}

private fun List<String?>?.clean() = this.orEmpty().filterNotNull().filter { it.isNotBlank() }
