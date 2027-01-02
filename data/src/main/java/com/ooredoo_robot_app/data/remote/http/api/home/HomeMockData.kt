package com.ooredoo_robot_app.data.remote.http.api.home

import com.ooredoo_robot_app.data.remote.http.dto.home.HomeCategoryData
import com.ooredoo_robot_app.data.remote.http.dto.home.HomePromotionData

object HomeMockData {
    fun getHomePromotions(): List<HomePromotionData> = listOf(
        HomePromotionData(
            badge = "NEW",
            badgeAr = "جديد",
            title = "iPhone 18 Pro Max",
            titleAr = "آيفون 18 برو ماكس",
            description = "Zero downpayment with any Shahry plan.",
            descriptionAr = "دفعة مقدمة صفرية مع أي باقة شهري.",
            prompt = "View offer",
            promptAr = "عرض العرض",
            price = "QAR 249",
            priceAr = "249 ريالاً قطرياً",
            pricePeriod = "/month",
            pricePeriodAr = "/شهرياً",
            numeral = "18",
            imageDescription = "iPhone 18 Pro Max promotion",
            imageDescriptionAr = "عرض هاتف iPhone 18 Pro Max",
            arrowDescription = "Open iPhone 18 Pro Max offer",
            arrowDescriptionAr = "فتح عرض iPhone 18 Pro Max"
        ),
        HomePromotionData(
            badge = "POPULAR",
            badgeAr = "الأكثر رواجاً",
            title = "Shahry+ Super",
            titleAr = "شهري+ سوبر",
            description = "Explore the Shahry+ Super mobile plan.",
            descriptionAr = "اكتشف باقة شهري+ سوبر للهاتف المحمول.",
            prompt = "View offer",
            promptAr = "عرض العرض",
            price = "QR 160",
            priceAr = "160 ر.ق",
            pricePeriod = "/month",
            pricePeriodAr = "/شهرياً",
            numeral = "160",
            imageDescription = "Shahry+ Super plan promotion",
            imageDescriptionAr = "عرض باقة شهري+ سوبر",
            arrowDescription = "Ask obot about Shahry+ Super",
            arrowDescriptionAr = "اسأل obot عن شهري+ سوبر"
        ),
        HomePromotionData(
            badge = "HOME INTERNET",
            badgeAr = "إنترنت منزلي",
            title = "Home internet plans",
            titleAr = "باقات الإنترنت المنزلي",
            description = "Explore home internet plans starting from QR 304 per month.",
            descriptionAr = "اكتشف باقات الإنترنت المنزلي ابتداءً من 304 ريال قطري شهرياً.",
            prompt = "View offer",
            promptAr = "عرض العرض",
            price = "From QR 304",
            priceAr = "ابتداءً من 304 ر.ق",
            pricePeriod = "/month",
            pricePeriodAr = "/شهرياً",
            numeral = "304",
            imageDescription = "Home internet promotion",
            imageDescriptionAr = "عرض الإنترنت المنزلي",
            arrowDescription = "Ask obot about home internet plans",
            arrowDescriptionAr = "اسأل obot عن باقات الإنترنت المنزلي"
        )
    )

    fun getHomeCategories(): List<HomeCategoryData> = listOf(
        HomeCategoryData(
            type = "mobile_plan",
            title = "Postpaid\nplans",
            titleAr = "باقات الدفع\nالآجل",
            subtitle = "Shahry, prepaid, 5G",
            subtitleAr = "شهري، مسبق الدفع، 5G"
        ),
        HomeCategoryData(
            type = "tile",
            id = "home_internet",
            title = "Home internet",
            titleAr = "الإنترنت المنزلي",
            icon = "home",
            style = "dark"
        ),
        HomeCategoryData(
            type = "tile",
            id = "get_esim",
            title = "Get an eSIM",
            titleAr = "احصل على eSIM",
            icon = "esim",
            style = "light"
        ),
        HomeCategoryData(
            type = "tile",
            id = "business",
            title = "Business",
            titleAr = "الأعمال",
            icon = "business",
            style = "tinted"
        )
    )
}
