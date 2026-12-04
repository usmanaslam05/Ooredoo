package com.ooredoo_robot_app.data.remote.http.api.plans

import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanOfferData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlansCatalogData

object PlansMockData {
    private val catalogs = listOf(
        catalog(
            id = "home_internet",
            title = "Home Internet",
            subtitle = "Home+ fibre internet and entertainment packages.",
            offers = listOf(
                offer("home-go", "Home+", "Home+ Go", "QR 304", "1 Gbps unlimited internet", "1 Wi-Fi device", "Ooredoo TV app and 44 Marhaba channels."),
                offer("home-go-ent", "Home+", "Home+ Go Entertainment", "QR 330", "1 Gbps unlimited internet", "1 Wi-Fi device", "Ooredoo TV app and 10 entertainment credits."),
                offer("home-premium", "Home+", "Home+ Premium Entertainment", "QR 400", "1.5 Gbps unlimited internet", "2 Wi-Fi devices", "Ooredoo TV box and 40 entertainment credits."),
                offer("home-super", "Home+", "Home+ Super Entertainment", "QR 950", "2 Gbps unlimited internet", "Fibre to 3 rooms", "2 Ooredoo TV boxes and 60 entertainment credits."),
                offer("home-elite", "Home+", "Home+ Elite", "QR 6,500", "10 Gbps unlimited internet", "Fibre to 5 rooms", "3 Ooredoo TV boxes and 100 entertainment credits.")
            )
        ),
        catalog(
            id = "devices",
            title = "Devices",
            subtitle = "Featured devices listed on the Ooredoo Qatar website.",
            offers = listOf(
                offer("iphone-18-pro-max", "Apple", "iPhone 18 Pro Max", "QR 5,399", "Latest featured device", "Price shown on the Ooredoo homepage.", period = ""),
                offer("iphone-18-pro", "Apple", "iPhone 18 Pro", "QR 4,999", "Latest featured device", "Price shown on the Ooredoo homepage.", period = ""),
                offer("apple-watch", "Apple", "Apple Watch", "QR 1,599", "Featured wearable", "Price shown on the Ooredoo homepage.", period = ""),
                offer("iphone-17-pro-max", "Apple", "iPhone 17 Pro Max", "QR 4,499", "Featured device", "Price shown on the Ooredoo homepage.", period = "")
            )
        ),
        catalog(
            id = "postpaid",
            title = "Postpaid Plans",
            subtitle = "Shahry+ and Qatarna+ postpaid plans from Ooredoo.",
            offers = postpaidPlans()
        ),
        catalog(
            id = "prepaid",
            title = "Prepaid Plans",
            subtitle = "Hala prepaid SIM and selected recharge offers.",
            offers = listOf(
                offer("hala-sim", "Hala", "Hala Prepaid SIM", "QR 0", "Free SIM with delivery", "Choose prepaid recharges as needed.", period = ""),
                offer("hala-super-65", "Hala Recharge", "Hala Super Recharge 65", "QR 65", "8 GB + 1.2 GB local data", "240 + 36 local minutes", "30 days validity.", period = "")
            )
        ),
        catalog(
            id = "switch_to_ooredoo",
            title = "Switch to Ooredoo",
            subtitle = "Keep your number and move to an Ooredoo mobile plan.",
            offers = listOf(
                offer("number-porting", "Switching", "Keep your number", "No extra fee", "Keep your current mobile number", "SIM delivery is free; activation is stated as 24–48 business hours.", period = "")
            ) + postpaidPlans()
        ),
        catalog(
            id = "esim",
            title = "Get an eSIM",
            subtitle = "Digital SIM service available with eligible prepaid and postpaid plans.",
            offers = listOf(
                offer("prepaid-esim", "Prepaid eSIM", "Hala eSIM", "Plan-dependent", "Available with prepaid plans", "Activate a compatible eSIM digitally; choose a Hala offer separately.", period = ""),
                offer("postpaid-esim", "Postpaid eSIM", "Postpaid eSIM", "Plan-dependent", "Available with postpaid plans", "Activate a compatible eSIM digitally; choose a postpaid offer separately.", period = ""),
                offer("international-esim", "Travel", "International data plans", "Plan-dependent", "Stay connected while travelling", "International data plans are available for eSIM-compatible devices.", period = "")
            )
        ),
        catalog(
            id = "recharge",
            title = "Recharge",
            subtitle = "Selected Hala recharge and international calling key products.",
            offers = listOf(
                offer("hala-super-65", "Super Recharge", "Hala Super Recharge 65", "QR 65", "8 GB + 1.2 GB local data", "240 + 36 local minutes", "30 days validity.", period = ""),
                offer("philippines-super-key", "International Key", "Philippines Super Key", "QR 2", "9 Dhs/min", "7 days validity", period = ""),
                offer("philippines-key", "International Key", "Philippines Key", "QR 1", "14 Dhs/min", "7 days validity", period = ""),
                offer("india-super-key", "International Key", "India Super Key", "QR 2", "11 Dhs/min", "7 days validity", period = ""),
                offer("india-key", "International Key", "India Key", "QR 1", "18 Dhs/min", "7 days validity", period = ""),
                offer("nepal-super-key", "International Key", "Nepal Super Key", "QR 2", "15 Dhs/min", "7 days validity", period = ""),
                offer("nepal-key", "International Key", "Nepal Key", "QR 1", "25 Dhs/min", "7 days validity", period = ""),
                offer("bangladesh-key", "International Key", "Bangladesh Key", "QR 2", "25 Dhs/min", "7 days validity", period = ""),
                offer("egypt-key", "International Key", "Egypt Key", "QR 2", "45 Dhs/min", "7 days validity", period = ""),
                offer("pakistan-key", "International Key", "Pakistan Key", "QR 2", "20 Dhs/min", "7 days validity", period = ""),
                offer("international-saver-key", "International Key", "International Saver Key", "QR 1", "65 Dhs/min", "7 days validity", period = "")
            )
        ),
        catalog(
            id = "pay_bills",
            title = "Pay Bills",
            subtitle = "Pay Ooredoo bills online; this service does not have subscription plans.",
            offers = listOf(
                offer("bill-payment", "Account service", "Ooredoo Bill Payment", "Bill amount", "Pay an Ooredoo bill online", "Payment amount depends on the account balance.", period = "")
            )
        ),
        catalog(
            id = "nojoom",
            title = "Nojoom",
            subtitle = "Ooredoo's rewards programme with points, tiers and partner benefits.",
            offers = listOf(
                offer("nojoom-red", "Nojoom", "Red Tier", "Free", "Join to start earning points", "Earn 1 point for every QR 2 spent with Ooredoo.", period = ""),
                offer("nojoom-silver", "Nojoom", "Silver Tier", "Spend-based", "Average monthly spend QR 500–999 over 3 months", "Earn 1 point for every QR 1 spent on Ooredoo services.", period = ""),
                offer("nojoom-gold", "Nojoom", "Gold Tier", "Spend-based", "Average monthly spend QR 1,000–2,999 over 3 months", "Earn 2 points for every QR 1 spent on Ooredoo services.", period = ""),
                offer("nojoom-al-nokhba", "Nojoom", "Al Nokhba Tier", "Spend-based", "Average monthly spend QR 3,000 over 3 months", "VIP customer care, priority service and partner benefits.", period = "")
            )
        ),
        catalog(
            id = "addons",
            title = "Add-ons",
            subtitle = "Postpaid local calling, data, social media and international add-ons.",
            offers = listOf(
                offer("local-calls-pack-10", "Local Calls", "Local Calls Pack 10", "QR 10", "100 minutes of local calls"),
                offer("local-calls-pack-20", "Local Calls", "Local Calls Pack 20", "QR 20", "250 minutes of local calls"),
                offer("local-calls-pack-30", "Local Calls", "Local Calls Pack 30", "QR 30", "400 minutes of local calls"),
                offer("local-calls-pack-50", "Local Calls", "Local Calls Pack 50", "QR 50", "Unlimited local calls"),
                offer("data-pack-15", "Local Data", "Data Pack 15", "QR 15", "2 GB local internet"),
                offer("data-pack-30", "Local Data", "Data Pack 30", "QR 30", "4 GB local internet"),
                offer("data-pack-50", "Local Data", "Data Pack 50", "QR 50", "8 GB local internet"),
                offer("tiktok-pack", "Social Data", "TikTok Pack", "QR 30", "Unlimited TikTok data", period = ""),
                offer("snapchat-pack", "Social Data", "Snapchat Pack", "QR 30", "Unlimited Snapchat data", period = ""),
                offer("instagram-pack", "Social Data", "Instagram Pack", "QR 30", "Unlimited Instagram data", period = ""),
                offer("facebook-pack", "Social Data", "Facebook Pack", "QR 30", "Unlimited Facebook data", period = ""),
                offer("social-pack", "Social Data", "Social Pack", "QR 100", "Unlimited social data", period = ""),
                offer("maps-pack", "Social Data", "Maps Pack", "QR 30", "Unlimited maps data", period = ""),
                offer("international-pack-10", "International Add-on", "International Pack 10", "QR 10", "20 international minutes", "Valid for 118 destinations; one-time or recurring options are available."),
                offer("international-pack-30", "International Add-on", "International Pack 30", "QR 30", "100 international minutes", "Valid for 118 destinations; one-time or recurring options are available."),
                offer("international-pack-50", "International Add-on", "International Pack 50", "QR 50", "200 international minutes", "Valid for 118 destinations; one-time or recurring options are available."),
                offer("india-pack-10", "Single-country Add-on", "India Pack", "QR 10", "150 minutes to India", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("india-pack-35", "Single-country Add-on", "India Pack", "QR 35", "650 minutes to India", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("sri-lanka-pack-10", "Single-country Add-on", "Sri Lanka Pack", "QR 10", "20 minutes to Sri Lanka", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("sri-lanka-pack-35", "Single-country Add-on", "Sri Lanka Pack", "QR 35", "70 minutes to Sri Lanka", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("philippines-pack-10", "Single-country Add-on", "Philippines Pack", "QR 10", "25 minutes to the Philippines", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("philippines-pack-35", "Single-country Add-on", "Philippines Pack", "QR 35", "140 minutes to the Philippines", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("pakistan-pack-10", "Single-country Add-on", "Pakistan Pack", "QR 10", "25 minutes to Pakistan", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("pakistan-pack-35", "Single-country Add-on", "Pakistan Pack", "QR 35", "250 minutes to Pakistan", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("egypt-pack-10", "Single-country Add-on", "Egypt Pack", "QR 10", "20 minutes to Egypt", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("egypt-pack-35", "Single-country Add-on", "Egypt Pack", "QR 35", "100 minutes to Egypt", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("bangladesh-pack-10", "Single-country Add-on", "Bangladesh Pack", "QR 10", "150 minutes to Bangladesh", "One-time or recurring options; one-time packs are valid for 30 days.", period = ""),
                offer("bangladesh-pack-35", "Single-country Add-on", "Bangladesh Pack", "QR 35", "800 minutes to Bangladesh", "One-time or recurring options; one-time packs are valid for 30 days.", period = "")
            )
        ),
        catalog(
            id = "roaming",
            title = "Roaming",
            subtitle = "Roaming options and included allowances for postpaid customers.",
            offers = listOf(
                offer("data-sim-roaming-key-weekly", "Data SIM Roaming", "Roaming Key - Weekly", "QR 150", "Use local data allowances while roaming in 35 countries", "Valid for one week; Data SIM service."),
                offer("roaming-qatarna-pro", "Qatarna+ Roaming", "Qatarna+ Pro", "QR 280", "15 GB roaming data", "Unlimited local calls and SMS; up to 500 international minutes and SMS."),
                offer("roaming-qatarna-premium", "Qatarna+ Roaming", "Qatarna+ Premium", "QR 405", "30 GB roaming data", "100 roaming minutes; unlimited data, calls and SMS in Qatar and GCC."),
                offer("roaming-qatarna-platinum", "Qatarna+ Roaming", "Qatarna+ Platinum", "QR 750", "100 GB roaming data", "200 roaming minutes; unlimited data, calls and SMS in Qatar, GCC and 31 countries."),
                offer("roaming-qatarna-al-nokhba", "Qatarna+ Roaming", "Qatarna+ Al Nokhba", "QR 1,200", "200 GB roaming data", "500 roaming minutes; premium roaming and lifestyle benefits.", premium = true)
            )
        ),
        catalog(
            id = "ooredoo_money",
            title = "Ooredoo Money",
            subtitle = "A mobile wallet for money transfers, payments and mobile top-ups.",
            offers = listOf(
                offer("money-wallet", "Ooredoo Money", "Mobile Wallet", "Transaction-based", "Send money and pay locally", "Additional wallet services and applicable fees depend on the transaction.", period = ""),
                offer("money-international-transfer", "Ooredoo Money", "International Money Transfer", "Rate-dependent", "Send money abroad", "Exchange rates and fees are shown in the Ooredoo Money app.", period = ""),
                offer("money-mobile-top-up", "Ooredoo Money", "Mobile Top-up", "Amount-dependent", "Top up local and international mobiles", "Choose the destination and top-up amount in the app.", period = "")
            )
        ),
        catalog(
            id = "data_sim",
            title = "Data SIM+",
            subtitle = "Mobile broadband plans with local data and entertainment benefits.",
            offers = listOf(
                offer("data-sim-platinum", "Data SIM+", "Data SIM+ Platinum", "QR 550", "Unlimited data in Qatar, GCC and 31 destinations", "500 GB at full speed; then unlimited data at 20 Mbps in 27 countries. Urban Point and two streaming subscriptions."),
                offer("data-sim-premium", "Data SIM+", "Data SIM+ Premium", "QR 400", "Unlimited data in Qatar and GCC", "500 GB plus 140 GB bonus at full speed; then unlimited data at 20 Mbps. Urban Point and two streaming subscriptions."),
                offer("data-sim-pro", "Data SIM+", "Data SIM+ Pro", "QR 300", "Unlimited data in Qatar", "300 GB plus 60 GB bonus at full speed; then unlimited data at 1 Mbps. Urban Point and two streaming subscriptions."),
                offer("data-sim-super", "Data SIM+", "Data SIM+ Super", "QR 200", "60 GB plus 30 GB bonus at full speed", "Unlimited data at 128 Kbps after the allowance; Urban Point included."),
                offer("data-sim-go", "Data SIM+", "Data SIM+ Go", "QR 150", "35 GB plus 5 GB bonus at full speed", "Unlimited data at 128 Kbps after the allowance; Urban Point included."),
                offer("data-sim-roaming-key-weekly", "Roaming", "Roaming Key - Weekly", "QR 150", "Use your local Data SIM allowance in 35 countries", "Weekly roaming add-on for Data SIM services.", period = "/week")
            )
        ),
        catalog(
            id = "visitor_sim",
            title = "Visitor SIM",
            subtitle = "Prepaid SIM and eSIM plans for visitors to Qatar.",
            offers = listOf(
                offer("visitor-go", "Visitor SIM", "Visitor SIM Go", "QR 75", "6 GB data", "25 local minutes; 7 days validity.", period = ""),
                offer("visitor-plus", "Visitor SIM", "Visitor SIM Plus", "QR 100", "10 GB data", "100 local minutes, 25 international minutes; 14 days validity.", period = ""),
                offer("visitor-pro", "Visitor SIM", "Visitor SIM Pro", "QR 150", "25 GB data", "400 local minutes, 75 international minutes; 30 days validity.", period = "")
            )
        ),
        catalog(
            id = "family_plans",
            title = "Family Plans",
            subtitle = "Mobile plans with multiple lines and shared family benefits.",
            offers = listOf(
                offer("shahry-family-pro", "Shahry+ Family", "Shahry+ Family Pro", "QR 400", "3 lines: 2 main and 1 secondary", "30 GB and unlimited calls and SMS per main line", "Unlimited calls between family lines; up to 700 international minutes and SMS. Promotional price shown for the first 4 months."),
                offer("shahry-family-premium", "Shahry+ Family", "Shahry+ Family Premium", "QR 600", "4 lines: 2 main and 2 secondary", "Unlimited data and calls and SMS per main line", "10 GB roaming data, unlimited calls between family lines and up to 1,000 international minutes and SMS. Promotional price shown for the first 4 months."),
                offer("baytna-family", "Baytna", "Baytna Family Plans", "From QR 800", "Multiple family lines on one plan", "Shared family benefits and roaming options", "Premium Baytna family plans start from QR 800 per month.")
            )
        ),
        catalog(
            id = "kids_plans",
            title = "Plans for Kids",
            subtitle = "Mobile add-ons for children, activated on a main postpaid line.",
            offers = listOf(
                offer("shahry-kids", "Kids Add-on", "Shahry+ For Kids", "QR 99", "12 GB local data and unlimited WhatsApp data", "200 local calls and SMS; requires an eligible main postpaid plan."),
                offer("apple-watch-kids", "Kids Add-on", "Apple Watch For Your Kids", "QR 30", "5 GB local data", "200 local calls and SMS; requires an eligible main postpaid plan.")
            )
        )
    ).associateBy(PlansCatalogData::serviceId)

    fun getPlans(serviceId: String): PlansCatalogData? = catalogs[serviceId]

    private fun postpaidPlans() = listOf(
        offer("shahry-go", "Shahry+", "Shahry+ Go", "QR 130", "15 GB local data", "500 local minutes and SMS", "Up to 300 international minutes and SMS; unlimited WhatsApp data and Urban Point.", recommended = true),
        offer("shahry-shahid", "Shahry+", "Shahry+ Shahid", "QR 145", "8 GB local data", "150 local minutes and SMS", "Unlimited Shahid data, Shahid subscription, unlimited WhatsApp data and Urban Point."),
        offer("shahry-super", "Shahry+", "Shahry+ Super", "QR 165", "25 GB local data", "Unlimited local minutes and SMS", "Up to 300 international minutes and SMS, 20 GB social data and entertainment benefits."),
        offer("shahry-social", "Shahry+", "Shahry+ Social", "QR 210", "40 GB local data", "Unlimited local minutes and SMS", "Up to 300 international minutes and SMS, unlimited social data and entertainment benefits."),
        offer("shahry-select", "Shahry+", "Shahry+ Select", "From QR 100", "From 8 GB local data", "From 150 local minutes and SMS", "Build a plan with optional data, calling, international and entertainment add-ons."),
        offer("qatarna-pro", "Qatarna+", "Qatarna+ Pro", "QR 280", "Unlimited data in Qatar", "Unlimited local minutes and SMS", "Up to 500 international minutes and SMS; 15 GB roaming data.", recommended = true),
        offer("qatarna-premium", "Qatarna+", "Qatarna+ Premium", "QR 405", "Unlimited data in Qatar and GCC", "Unlimited minutes and SMS in Qatar and GCC", "Up to 750 international minutes and SMS; 30 GB roaming data and 100 roaming minutes."),
        offer("qatarna-platinum", "Qatarna+", "Qatarna+ Platinum", "QR 750", "Unlimited data in Qatar, GCC and 31 countries", "Unlimited minutes and SMS in Qatar, GCC and 31 countries", "Up to 1,250 international minutes and SMS; 100 GB roaming data and 200 roaming minutes."),
        offer("qatarna-al-nokhba", "Qatarna+", "Qatarna+ Al Nokhba", "QR 1,200", "Unlimited data in Qatar, GCC and 31 countries", "Unlimited minutes and SMS in Qatar, GCC and 31 countries", "Up to 2,500 international minutes and SMS; 200 GB roaming data and 500 roaming minutes.", premium = true)
    )

    private fun catalog(
        id: String,
        title: String,
        subtitle: String,
        offers: List<PlanOfferData>
    ) = PlansCatalogData(
        serviceId = id,
        title = title,
        subtitle = subtitle,
        footerSubtitle = "Ask about ${title.lowercase()}",
        plans = offers
    )

    private fun offer(
        id: String,
        category: String,
        name: String,
        price: String,
        vararg features: String,
        description: String = "",
        period: String = "/month",
        premium: Boolean = false,
        recommended: Boolean = false
    ) = PlanOfferData(
        id = id,
        category = category,
        name = name,
        price = price,
        pricePeriod = period,
        features = features.toList(),
        description = description,
        isPremium = premium,
        isRecommended = recommended
    )
}
