package com.ooredoo_robot_app.data.remote.http.api.plans

import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanOfferData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlansCatalogData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanDetailTabData

object PlansMockData {
    private val catalogs = listOf(
        catalog(
            id = "home_internet",
            title = "Home Internet",
            subtitle = "Home+ fibre internet and entertainment packages.",
            offers = listOf(
                offer("home-go", "Home+", "Home+ Go", "QR 304", "1 Gbps unlimited internet", "1 Wi-Fi device", "Ooredoo TV app and 44 Marhaba channels.", recommended = true),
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
    ).plus(businessCatalogs()).associateBy(PlansCatalogData::serviceId)

    fun getPlans(serviceId: String): PlansCatalogData? = catalogs[serviceId]

    private fun businessCatalogs() = listOf(
        catalog(
            id = "business_mobile_plans",
            title = "Mobile Plans",
            subtitle = "Business postpaid plans with mobile data, calls, roaming and team benefits.",
            offers = listOf(
                offer(
                    "business-mobile-basic", "Business Mobile", "Mobile Basic", "QR 135",
                    "10 GB local data; endless data at 128 Kbps",
                    "Unlimited local calls, SMS and business-group minutes",
                    "30 international units to 118 destinations",
                    "Up to QR 1,000 device ETR discount; installment devices",
                    "Microsoft 365 Basic and unlimited local data for selected apps"
                ),
                offer(
                    "business-mobile-pro", "Business Mobile", "Mobile Pro", "QR 200",
                    "14 GB local data plus 10 GB at 3 Mbps; endless data at 128 Kbps",
                    "Unlimited local calls, SMS and business-group minutes",
                    "100 international units to 118 destinations",
                    "Up to QR 3,000 device ETR discount; installment devices",
                    "Microsoft 365 Basic and unlimited local data for selected apps"
                ),
                offer(
                    "business-mobile-premier", "Business Mobile", "Mobile Premier", "QR 300",
                    "Unlimited local data; 100 GB at full speed, then reduced speeds",
                    "Unlimited local calls, SMS and business-group minutes",
                    "10 GB roaming data; 200 international units",
                    "Up to QR 5,000 device ETR discount; installment devices",
                    "Microsoft 365 Standard and selected app data"
                ),
                offer(
                    "business-mobile-ultra", "Business Mobile", "Mobile Ultra", "QR 500",
                    "Unlimited local and 37-country data; 200 GB at full speed",
                    "Unlimited local calls and SMS in Qatar and 37 countries",
                    "80 GB roaming data; Roam Like Home in 37 countries",
                    "350 international units; 100 roaming units",
                    "Up to QR 10,000 device ETR discount and unlimited group minutes"
                ),
                offer(
                    "business-mobile-ultimate", "Business Mobile", "Mobile Ultimate", "QR 750",
                    "Unlimited local and 37-country data; 500 GB at full speed",
                    "Unlimited local calls and SMS in Qatar and 37 countries",
                    "100 GB roaming data; 200 roaming units",
                    "1,000 international units to 118 destinations",
                    "Up to QR 20,000 device ETR discount and unlimited group minutes"
                ),
                offer(
                    "business-mobile-executive", "Business Mobile", "Mobile Executive", "QR 1,000",
                    "Unlimited local and 37-country data; 1 TB at full speed",
                    "Unlimited local calls and SMS in Qatar and 37 countries",
                    "150 GB roaming data; 250 roaming units",
                    "2,000 international units to 118 destinations",
                    "Up to QR 20,000 device ETR discount and unlimited group minutes"
                ),
                offer(
                    "business-mobile-elite", "Business Mobile", "Mobile Elite", "QR 1,500",
                    "Unlimited local and 37-country data; 2 TB at full speed",
                    "Unlimited local calls and SMS in Qatar and 37 countries",
                    "200 GB roaming data; 300 roaming units",
                    "2,500 international units to 118 destinations",
                    "One additional SIM; up to QR 20,000 device ETR discount",
                    premium = true
                )
            )
        ),
        catalog(
            id = "business_broadband",
            title = "Business Broadband",
            subtitle = "Fixed fibre broadband packages with calling, Wi-Fi and business services.",
            offers = listOf(
                fixedBroadbandOffer("basic", "Basic", "QR 750", "100 Mbps", "400"),
                fixedBroadbandOffer("boost", "Boost", "QR 1,150", "250 Mbps", "600"),
                fixedBroadbandOffer("pro", "Pro", "QR 1,550", "500 Mbps", "800"),
                fixedBroadbandOffer("max", "Max", "QR 1,950", "1 Gbps", "1,000"),
                fixedBroadbandOffer("ultra", "Ultra", "QR 2,500", "2.5 Gbps", "2,500", premium = true)
            )
        ),
        catalog(
            id = "startup_solutions",
            title = "Startup Solutions",
            subtitle = "Launchpad Pro combines mobile, mobile broadband and business tools for startups.",
            offers = listOf(
                offer(
                    "launchpad-pro", "Launchpad Pro", "Launchpad Pro", "QR 550",
                    "One mobile SIM and two mobile-broadband data SIMs",
                    "Mobile: 20 GB local data in Qatar and 37 countries, then endless data at 1 Mbps",
                    "Unlimited local calls and SMS; 25 GB roaming data and 200 international units",
                    "MBB: 200 GB at full speed, then endless data at 10 Mbps",
                    "Shared roaming allowance, Microsoft 365 Business Standard, Zoho One and Mobile Secure",
                    description = "Included software and security benefits are subject to the plan's terms and eligibility.",
                    premium = true
                )
            )
        ),
        catalog(
            id = "mobile_broadband",
            title = "Mobile Broadband",
            subtitle = "Business 5G mobile-broadband plans for teams and connected devices.",
            offers = listOf(
                offer(
                    "mbb-standard", "Mobile Broadband", "MBB Standard", "QR 150",
                    "30 GB local data at full speed; endless data at 1 Mbps",
                    "One master SIM",
                    "Unlimited local data for selected apps",
                    "Mobile Secure included"
                ),
                offer(
                    "mbb-boost", "Mobile Broadband", "MBB Boost", "QR 300",
                    "250 GB local data at full speed; endless data at 5 Mbps",
                    "One master SIM",
                    "Unlimited local data for selected apps",
                    "Mobile Secure included"
                ),
                offer(
                    "mbb-premier", "Mobile Broadband", "MBB Premier", "QR 500",
                    "500 GB local data plus access across 37 countries",
                    "Endless local data at 10 Mbps",
                    "Roam Like Home in 37 countries",
                    "One master SIM; Mobile Secure included"
                ),
                offer(
                    "mbb-ultimate", "Mobile Broadband", "MBB Ultimate", "QR 750",
                    "Unlimited local and 37-country data; 1 TB at full speed",
                    "Endless data at 15 Mbps; Roam Like Home in 37 countries",
                    "One master SIM and one additional SIM",
                    "One GCC Traveler SIM; Microsoft 365 Basic and Mobile Secure"
                ),
                offer(
                    "mbb-ultra", "Mobile Broadband", "MBB Ultra", "QR 1,500",
                    "Unlimited local and 37-country data; 2 TB at full speed",
                    "Endless data at 20 Mbps; Roam Like Home in 37 countries",
                    "One master SIM, one additional local data SIM and one GCC Traveler SIM",
                    "Microsoft 365 Standard and Mobile Secure",
                    premium = true
                ),
                offer(
                    "mbb-elite", "Mobile Broadband", "MBB Elite", "QR 3,000",
                    "Unlimited local and 37-country data; 5 TB at full speed",
                    "Endless data at 50 Mbps; Roam Like Home in 37 countries",
                    "One master SIM, two additional local data SIMs and one GCC Traveler SIM",
                    "Microsoft 365 Standard and Mobile Secure",
                    premium = true
                )
            )
        ),
        catalog(
            id = "push_to_talk",
            title = "Aamali Push To Talk",
            subtitle = "Radio-style group communication using Ooredoo's business mobile network.",
            offers = listOf(
                offer(
                    "ptt-basic", "Aamali PTT", "Push-to-Talk Basic", "QR 90",
                    "Voice and text messaging",
                    "PTT groups included",
                    "Unlimited PTT-app data at 1 Mbps",
                    description = "QR 50 one-time charge."
                ),
                offer(
                    "ptt-premium", "Aamali PTT", "Push-to-Talk Premium", "QR 120",
                    "Voice, video and text messaging",
                    "PTT groups included",
                    "Unlimited PTT-app data at 5 Mbps",
                    description = "QR 50 one-time charge."
                ),
                offer(
                    "ptt-dispatcher", "Aamali PTT", "PTT Dispatcher", "QR 500",
                    "Optional dispatcher service for managing PTT communications",
                    period = "/month"
                ),
                offer(
                    "ptt-device-te100", "PTT Device", "TE100", "QR 500",
                    "Compact, lightweight, IP68-rated rugged device",
                    "Dedicated Push-to-Talk button and full keypad",
                    period = ""
                ),
                offer(
                    "ptt-device-te300k", "PTT Device", "TE300K", "QR 765",
                    "IP67-rated rugged device with channel selector",
                    "3,600 mAh battery and 2 W speaker",
                    period = ""
                ),
                offer(
                    "ptt-device-te590plus", "PTT Device", "TE590Plus", "QR 1,500",
                    "IP68 and MIL-STD-810G rugged device",
                    "Display, 4,200 mAh battery and video calling",
                    period = "",
                    premium = true
                ),
                offer(
                    "ptt-device-m6", "PTT Device", "M6 Vehicle PTT", "QR 1,900",
                    "Vehicle-mounted PTT device with 5-inch anti-glare touchscreen",
                    "Noise-cancelling microphones and support for accessories",
                    period = ""
                )
            )
        ),
        catalog(
            id = "cloud_phone",
            title = "Cloud Phone",
            subtitle = "Cloud-based unified communications over Ooredoo Business fibre, with configurable packages and add-ons.",
            offers = listOf(
                businessQuoteOffer(
                    "cloud-phone-standard", "Cloud Phone", "Standard Enterprise",
                    "Cloud Phone package; confirm included features and pricing with Ooredoo.",
                    listOf("One of three available Cloud Phone packages", "Package features and add-ons are configured for the business")
                ),
                businessQuoteOffer(
                    "cloud-phone-advance", "Cloud Phone", "Advance",
                    "Cloud Phone package; confirm included features and pricing with Ooredoo.",
                    listOf("One of three available Cloud Phone packages", "Package features and add-ons are configured for the business")
                ),
                businessQuoteOffer(
                    "cloud-phone-uc-one-premium", "Cloud Phone", "UC-One Premium",
                    "Cloud Phone package; confirm included features and pricing with Ooredoo.",
                    listOf("One of three available Cloud Phone packages", "Package features and add-ons are configured for the business")
                )
            )
        ),
        catalog(
            id = "microsoft_365",
            title = "Microsoft 365",
            subtitle = "Per-user business productivity and collaboration subscriptions.",
            offers = listOf(
                businessQuoteOffer(
                    "m365-business-basic", "Microsoft 365", "Business Basic",
                    "Web and mobile Office apps with secure cloud services.",
                    listOf("Teams, OneDrive, SharePoint and Exchange", "Web and mobile Word, Excel, PowerPoint and Outlook", "Copilot available as an add-on")
                ),
                businessQuoteOffer(
                    "m365-business-standard", "Microsoft 365", "Business Standard",
                    "Desktop, web and mobile Office apps with secure cloud services.",
                    listOf("Word, Excel, PowerPoint and Outlook", "Teams, OneDrive, SharePoint and Exchange", "Clipchamp and Loop; Copilot available as an add-on")
                ),
                businessQuoteOffer(
                    "m365-business-premium", "Microsoft 365", "Business Premium",
                    "Business productivity apps with additional identity, device and information protection.",
                    listOf("Business Standard apps and cloud services", "Microsoft Defender and Intune", "Entra ID and Information Protection; Copilot available as an add-on")
                )
            )
        ),
        catalog(
            id = "fleet_management",
            title = "Fleet Management",
            subtitle = "Geotab-powered fleet plans, priced per vehicle per month on a three-year plan.",
            offers = listOf(
                offer(
                    "fleet-management-basic", "Fleet Management", "Basic - Track & Secure", "QR 40",
                    "Per vehicle/month on a three-year plan",
                    "GPS tracking, odometer, geofencing and ignition status",
                    "Alarms, tamper detection, 40+ reports and open API/SDK",
                    "Driver identification through the mobile app",
                    period = "/vehicle/mo"
                ),
                offer(
                    "fleet-management-pro", "Fleet Management", "Pro - Track & Safe", "QR 65",
                    "Per vehicle/month on a three-year plan",
                    "All Basic features plus driver behaviour and safety alerts",
                    "Driver-door status monitoring",
                    "GPS tracking, reports, open API/SDK and app-based driver identification",
                    period = "/vehicle/mo"
                ),
                offer(
                    "fleet-management-pro-plus", "Fleet Management", "Pro Plus - Total Fleet Intelligence", "QR 75",
                    "Per vehicle/month on a three-year plan",
                    "All Pro features plus all-door status monitoring",
                    "Engine, fuel-consumption and cargo/axle-weight data",
                    "GPS tracking, reports, open API/SDK and app-based driver identification",
                    period = "/vehicle/mo"
                ),
                offer(
                    "fleet-management-premium", "Fleet Management", "Premium - Complete Control + AI", "QR 110",
                    "Per vehicle/month on a three-year plan",
                    "All lower-tier features plus collision detection and reconstruction",
                    "EV data and second-by-second active tracking",
                    "Geotab ACE AI features; NFC driver ID option",
                    "Engine, fuel, cargo and all-door monitoring where vehicle data is supported",
                    period = "/vehicle/mo",
                    premium = true
                )
            )
        ),
        catalog(
            id = "pos",
            title = "Point of Sale (POS)",
            subtitle = "Payment terminals and online services for business transactions.",
            offers = listOf(
                businessQuoteOffer(
                    "pos-pro", "Ooredoo POS", "PRO Terminal",
                    "Multi-function payment terminal for business operations.",
                    listOf("NFC and dual-band Wi-Fi", "Android device with built-in printer", "Card, contactless and digital payment support")
                ),
                businessQuoteOffer(
                    "pos-smart", "Ooredoo POS", "SMART Terminal",
                    "Mobile payment terminal for businesses on the go.",
                    listOf("NFC and dual-band Wi-Fi", "Android device with external printer", "Card, contactless and digital payment support")
                )
            )
        ),
        businessQuoteCatalog(
            id = "ideahub",
            title = "Huawei IdeaHub",
            subtitle = "Interactive collaboration displays for business meetings and shared workspaces.",
            offerName = "IdeaHub ES2 Plus",
            features = listOf("Monthly subscription options up to three years", "Integrated camera, microphones and speakers", "4K display and bring-your-own-meeting capability", "Plug-and-play setup for collaboration spaces")
        ),
        catalog(
            id = "bulk_sms",
            title = "Aamali Bulk SMS",
            subtitle = "Local and international business messaging with usage-based rates and subscription packs.",
            offers = listOf(
                offer(
                    "bulk-sms-pay-as-you-use", "Aamali Bulk SMS", "Pay as You Use", "QR 0.100",
                    "Local SMS rate for usage up to 5,000 messages per month",
                    "Volume-based rates reduce as monthly message volume increases",
                    "Minimum monthly charge QR 200",
                    "International SMS rates vary by destination zone",
                    description = "Published local rates range from QR 0.100 per SMS at the lowest volume tier to QR 0.050 per SMS at up to 2.5 million messages.",
                    period = "/SMS"
                ),
                offer(
                    "bulk-sms-basic", "Aamali Bulk SMS", "Basic Pack", "QR 30,000",
                    "500,000 local SMS per month",
                    "Minimum three-month commitment",
                    "QR 1,500 activation fee",
                    period = "/month"
                ),
                offer(
                    "bulk-sms-starter", "Aamali Bulk SMS", "Starter Pack", "QR 50,000",
                    "1,000,000 local SMS per month",
                    "Minimum three-month commitment",
                    "QR 1,500 activation fee",
                    period = "/month"
                )
            )
        ),
        catalog(
            id = "goconnect",
            title = "Aamali GoConnect",
            subtitle = "Indicative 24-month device bundles with global 4G/5G data and built-in security.",
            offers = listOf(
                goConnectBundle(
                    "surface-pro-11", "MS Surface Pro 11 5G", "QR 650"
                ),
                goConnectBundle(
                    "dell-pro-14-plus", "Dell Pro 14 Plus", "QR 482"
                ),
                goConnectBundle(
                    "dell-pro-14-premium", "Dell Pro 14 Premium", "QR 550"
                ),
                goConnectBundle(
                    "dell-latitude-7350", "Dell Latitude 7350 Detachable", "QR 600"
                )
            )
        ),
        catalog(
            id = "ooredoo_tv_business",
            title = "Ooredoo TV Business",
            subtitle = "Business TV over broadband with private and public viewing options and channel packs.",
            offers = listOf(
                offer(
                    "otv-business", "Ooredoo TV", "OTV Business", "With broadband",
                    "Delivered over Ooredoo broadband",
                    "One set-top box included; up to two boxes per site",
                    "Private and public viewing options",
                    "Additional set-top box QR 100/month",
                    period = "",
                    description = "Service is bundled with broadband; channel-pack prices are listed separately."
                ),
                offer(
                    "otv-essential-pack", "TV Pack", "Essential Pack", "Free",
                    "Channel pack for Ooredoo TV Business",
                    "Check the current channel list before subscribing",
                    period = ""
                ),
                tvPackOffer("bein-premium", "beIN Premium", "QR 125"),
                tvPackOffer("bein-ultimate", "beIN Ultimate", "QR 200"),
                tvPackOffer("alfa", "Alfa Pack", "QR 60"),
                tvPackOffer("sports", "Sports Package", "QR 50"),
                tvPackOffer("doosra", "Doosra Package", "QR 120"),
                tvPackOffer("mygma", "MyGMA Business", "QR 99"),
                tvPackOffer("osn-el-farq", "OSN El-Farq", "QR 249"),
                tvPackOffer("osn-pinoy-plus", "OSN Pinoy Plus", "QR 123"),
                tvPackOffer("osn-pinoy-plus-extra", "OSN Pinoy Plus Extra", "QR 164"),
                tvPackOffer("osn-tfc-plus-basic", "OSN TFC Plus Basic", "QR 99"),
                tvPackOffer("zee-family", "Zee Family", "QR 35"),
                tvPackOffer("cnn-turner", "CNN-Turner", "QR 30"),
                tvPackOffer("mbc", "MBC Package", "QR 25")
            )
        ),
        catalog(
            id = "starlink",
            title = "Starlink",
            subtitle = "Low-Earth-orbit satellite connectivity for remote and mobile business operations.",
            offers = listOf(
                businessQuoteOffer(
                    "starlink-local-priority", "Starlink", "Local Priority",
                    "Local-priority satellite connectivity; request a tailored quote.",
                    listOf("Low-latency satellite connectivity", "Fixed or in-motion business use cases", "Ooredoo provisioning, deployment and enterprise support")
                ),
                businessQuoteOffer(
                    "starlink-global-priority", "Starlink", "Global Priority",
                    "Global-priority satellite connectivity; request a tailored quote.",
                    listOf("Connectivity for remote and offshore operations", "High-speed service beyond terrestrial coverage", "Scalable capacity for operational requirements")
                )
            )
        ),
        businessQuoteCatalog(
            id = "business_edge",
            title = "Business EDGE",
            subtitle = "Cloud-managed networking designed to help businesses connect and secure expanding branches.",
            features = listOf("Cloud-managed business networking", "Branch connectivity and network visibility", "Scalable configuration based on business requirements")
        ),
        businessQuoteCatalog(
            id = "business_internet",
            title = "Business Internet",
            subtitle = "Managed business-grade internet connectivity over Ooredoo's fibre network.",
            features = listOf("Symmetric internet speeds up to 1 Gbps", "Eight static IP addresses and business-grade equipment", "Business-class SLA and real-time network monitoring", "Firewall and DDoS protection options")
        ),
        catalog(
            id = "ipvpn",
            title = "IPVPN",
            subtitle = "MPLS-based private networking for secure connectivity between business sites.",
            offers = listOf(
                businessQuoteOffer(
                    "ipvpn-silver", "IPVPN", "Silver",
                    "Default IPVPN class-of-service package.",
                    listOf("Secure any-to-any connectivity over Ooredoo MPLS", "Class-of-service traffic prioritization", "Connect voice, video and data across business sites")
                ),
                businessQuoteOffer(
                    "ipvpn-gold", "IPVPN", "Gold",
                    "Higher-priority IPVPN class-of-service package; request a tailored quote.",
                    listOf("Secure MPLS private networking", "Traffic prioritization for converged applications", "Package and performance profile configured for the customer")
                ),
                businessQuoteOffer(
                    "ipvpn-platinum", "IPVPN", "Platinum",
                    "Premium IPVPN class-of-service package; request a tailored quote.",
                    listOf("Secure MPLS private networking", "Class-of-service traffic prioritization", "Designed for business-critical site connectivity")
                )
            )
        ),
        businessQuoteCatalog(
            id = "multi_cloud_connect",
            title = "Multi-Cloud Connect",
            subtitle = "Single-point connectivity from local networks to multiple cloud providers and hyperscalers.",
            features = listOf("Connect to multiple cloud providers", "Private, direct cloud connectivity", "Scalable capacity for enterprise workloads")
        ),
        businessQuoteCatalog(
            id = "global_ipvpn",
            title = "Global IPVPN",
            subtitle = "Secure private network connectivity across international business locations.",
            features = listOf("Connect distributed global branches", "Private, managed connectivity", "Designed for international voice, video and data traffic")
        ),
        businessQuoteCatalog(
            id = "tetra",
            title = "TETRA",
            subtitle = "Radio communications for mission-critical business and public-safety operations.",
            features = listOf("Dedicated radio network service", "Supports mission-critical operational communications", "Coverage and deployment tailored to the organization")
        ),
        catalog(
            id = "enterprise_edge",
            title = "Enterprise EDGE",
            subtitle = "Managed SD-WAN solutions that combine and optimize enterprise network connections.",
            offers = listOf(
                businessQuoteOffer(
                    "enterprise-edge-fortinet", "Enterprise EDGE", "Fortinet",
                    "Fortinet SD-WAN solution; request a tailored quote.",
                    listOf("Combines MPLS, LTE and broadband links", "Application-aware path selection", "Managed service model with enhanced SLA")
                ),
                businessQuoteOffer(
                    "enterprise-edge-vmware", "Enterprise EDGE", "VMware",
                    "VMware SD-WAN solution; request a tailored quote.",
                    listOf("Software-defined enterprise networking", "Flexible licensing that can scale with demand", "Cloud-delivered platform hosted in Qatar")
                )
            )
        ),
        businessQuoteCatalog(
            id = "ethernet_vpn",
            title = "Ethernet VPN",
            subtitle = "High-capacity point-to-point virtual network connectivity for enterprise locations.",
            features = listOf("Private Ethernet connectivity between sites", "High-capacity point-to-point links", "Network capacity configured to business requirements")
        ),
        businessQuoteCatalog(
            id = "qatar_data_center",
            title = "Qatar Data Center",
            subtitle = "Locally hosted data-center infrastructure for secure and sovereign business operations.",
            features = listOf("Data hosting within Qatar", "Enterprise infrastructure and operational support", "Capacity and service configuration based on workload")
        ),
        businessQuoteCatalog(
            id = "ooredoo_cloud",
            title = "Ooredoo Cloud",
            subtitle = "Locally managed cloud hosting for secure and scalable business workloads.",
            features = listOf("Cloud hosting managed in Qatar", "Scalable compute and storage resources", "Local expertise and support")
        ),
        businessQuoteCatalog(
            id = "iot_connect",
            title = "IoT Connect",
            subtitle = "Secure IoT connectivity and device-management services for business deployments.",
            features = listOf("4G, 5G, NB-IoT and LTE-M connectivity", "Centralized SIM management and usage monitoring", "IoT Connect Manager dashboard and reporting", "Secure APN, VPN and isolated channels")
        ),
        businessQuoteCatalog(
            id = "teams_phone",
            title = "Microsoft Teams Phone",
            subtitle = "Enterprise voice and collaboration integrated with Microsoft Teams.",
            features = listOf("Business calling in Microsoft Teams", "Unified communications for enterprise teams", "Licensing and calling configuration tailored to the organization")
        ),
        businessQuoteCatalog(
            id = "gpu_as_a_service",
            title = "Nvidia GPUaaS",
            subtitle = "On-demand GPU computing resources for AI and other accelerated workloads.",
            features = listOf("GPU compute capacity for AI workloads", "Scalable infrastructure for accelerated processing", "Capacity configured for project requirements")
        ),
        businessQuoteCatalog(
            id = "ooredoo_flow",
            title = "Ooredoo Flow",
            subtitle = "Location analytics and intelligence to support business operations and planning.",
            features = listOf("Location-based analytics", "Insights to optimize operational performance", "Platform configuration tailored to business needs")
        ),
        catalog(
            id = "otv_enterprise",
            title = "OTV Enterprise",
            subtitle = "Standalone TV offerings over MPLS with enterprise pricing based on the site and viewing requirements.",
            offers = listOf(
                offer(
                    "otv-enterprise", "OTV Enterprise", "OTV Enterprise", "Contact sales",
                    "Standalone service delivered over MPLS",
                    "One set-top box included",
                    "Public and private viewing",
                    "Additional set-top box QR 100/month",
                    "Site setup charge listed as QR 10,000/month",
                    description = "Confirm setup charges and channel-pack selection with Ooredoo."
                ),
                offer(
                    "otv-enterprise-plus", "OTV Enterprise", "OTV Enterprise Plus", "Contact sales",
                    "Standalone offering with middleware integration for IP-address broadcast",
                    "Unlimited set-top boxes",
                    "Public viewing; pricing customized by room count or outlet seating capacity",
                    description = "Request a customized public-viewing quote."
                )
            )
        ),
        businessQuoteCatalog(
            id = "doha_ix",
            title = "Doha IX",
            subtitle = "Direct, secure, carrier-neutral peering with content providers and networks.",
            features = listOf("Local internet exchange connectivity", "Carrier-neutral peering platform", "Designed to improve direct access to participating networks")
        ),
        businessQuoteCatalog(
            id = "nojoom_business",
            title = "Nojoom Business",
            subtitle = "Points-based rewards for eligible Ooredoo Business services and spend.",
            category = "Business rewards",
            price = "Points-based",
            features = listOf("Earn points on eligible business spending", "Redeem points against future bills or devices", "Eligibility and rewards are subject to programme terms")
        ),
        businessQuoteCatalog(
            id = "invoice_payments",
            title = "View & Pay Invoices",
            subtitle = "Business portal tools for reviewing invoices and managing payments.",
            category = "Business portal",
            price = "Portal access",
            features = listOf("View business invoices and transaction history", "Pay invoices through the business portal", "Payment amount depends on the account balance")
        ),
        businessQuoteCatalog(
            id = "user_management",
            title = "Manage Users",
            subtitle = "Business portal controls for team members and account permissions.",
            category = "Business portal",
            price = "Portal access",
            features = listOf("Add team members to the account", "Manage access permissions", "Control portal access for business users")
        ),
        businessQuoteCatalog(
            id = "place_orders",
            title = "Place Orders",
            subtitle = "Order new Ooredoo Business services and additional plans online.",
            category = "Business portal",
            price = "Portal access",
            features = listOf("Add business services and plans online", "Review available service options", "Manage orders through the business portal")
        ),
        businessQuoteCatalog(
            id = "service_requests",
            title = "Track Service Requests",
            subtitle = "Business portal tools for following support requests.",
            category = "Business portal",
            price = "Portal access",
            features = listOf("Track submitted service requests", "Follow request progress to resolution", "Access request information through the business portal")
        ),
        businessQuoteCatalog(
            id = "payment_allocation",
            title = "Allocate Payments",
            subtitle = "Business portal tools for allocating payments across accounts and cost centres.",
            category = "Business portal",
            price = "Portal access",
            features = listOf("Allocate payments across multiple accounts", "Organize payments by cost centre", "Manage allocations through the business portal")
        ),
        businessQuoteCatalog(
            id = "business_live_chat",
            title = "Business Live Chat",
            subtitle = "Online business support through Ooredoo's AI assistant.",
            category = "Business support",
            price = "Portal access",
            features = listOf("Get instant answers from the online assistant", "Available 24/7 as described on the business site", "Access support through the Ooredoo Business website")
        )
    )

    private fun fixedBroadbandOffer(
        id: String,
        name: String,
        price: String,
        speed: String,
        mobileMinutes: String,
        premium: Boolean = false
    ) = offer(
        "fixed-broadband-$id",
        "Fixed Broadband",
        "Fixed Broadband $name",
        price,
        "$speed fibre broadband",
        "Unlimited landline-to-landline calls",
        "$mobileMinutes minutes to national mobiles",
        "Aamali Group Call and basic Wi-Fi access point included",
        "Aamali Reach marketing SMS access; QR 500 one-time setup",
        description = "Fixed broadband package with the listed inclusions.",
        premium = premium
    )

    private fun goConnectBundle(
        id: String,
        name: String,
        price: String
    ) = offer(
        "goconnect-$id",
        "Aamali GoConnect",
        name,
        price,
        "Indicative 24-month device and connectivity bundle",
        "200 GB local and roaming data at 20 Mbps",
        "Unlimited local data at 5 Mbps after the allowance",
        "Extra 200 GB at 20 Mbps available for QR 50/month",
        "Accidental-damage protection and two-year warranty included",
        description = "The Ooredoo page itemizes device and connectivity charges separately; confirm final charges before ordering."
    )

    private fun tvPackOffer(
        id: String,
        name: String,
        price: String
    ) = offer(
        "otv-$id",
        "TV Pack",
        name,
        price,
        "Channel pack for Ooredoo TV Business",
        "Check the current channel list before subscribing",
        period = "/month"
    )

    private fun businessQuoteCatalog(
        id: String,
        title: String,
        subtitle: String,
        features: List<String>,
        category: String = "Business solution",
        offerName: String = title,
        price: String = "Contact sales"
    ) = catalog(
        id = id,
        title = title,
        subtitle = subtitle,
        offers = listOf(
            businessQuoteOffer(
                id = "$id-overview",
                category = category,
                name = offerName,
                description = subtitle,
                features = features,
                price = price
            )
        )
    )

    private fun businessQuoteOffer(
        id: String,
        category: String,
        name: String,
        description: String,
        features: List<String>,
        price: String = "Contact sales"
    ) = offer(
        id,
        category,
        name,
        price,
        *features.toTypedArray(),
        description = description,
        period = ""
    )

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
        recommended: Boolean = false,
        link: String = "https://www.ooredoo.qa/web/en/"
    ): PlanOfferData {
        val featureList = features.toList()
        val internationalFeatures = featureList.filter {
            val value = it.lowercase()
            value.contains("international") || value.contains("roaming") || value.contains("abroad")
        }
        val benefitsFeatures = featureList.filter {
            val value = it.lowercase()
            value.contains("benefit") ||
                value.contains("subscription") ||
                value.contains("entertainment") ||
                value.contains("urban point") ||
                value.contains("whatsapp") ||
                value.contains("social") ||
                value.contains("shahid") ||
                value.contains("streaming") ||
                value.contains("discount")
        }
        val planDetailFeatures = (featureList - internationalFeatures - benefitsFeatures).ifEmpty {
            featureList.take(2)
        }
        val tabs = buildList {
            val details = planDetailFeatures.distinct()
            if (details.isNotEmpty()) add(PlanDetailTabData("Plan details", details))

            val international = internationalFeatures.distinct()
            if (international.isNotEmpty()) {
                add(PlanDetailTabData("International minutes", international))
            }

            val benefits = benefitsFeatures.distinct()
            if (benefits.isNotEmpty()) add(PlanDetailTabData("Benefits", benefits))
        }
        val terms = buildList {
            if (description.isNotBlank()) add(description)
            featureList.forEach { feature ->
                if (feature.lowercase().contains("valid") || feature.lowercase().contains("subject")) add(feature)
            }
            if (isEmpty()) {
                featureList.forEach { feature -> add("Included allowance: $feature") }
            }
        }

        return PlanOfferData(
            id = id,
            category = category,
            name = name,
            price = price,
            pricePeriod = period,
            features = featureList,
            tabs = tabs,
            terms = terms,
            description = description,
            isPremium = premium,
            isRecommended = recommended,
            link = link
        )
    }
}
