package com.ooredoo_robot_app.data.remote.http.api.all_services

import com.ooredoo_robot_app.data.remote.http.dto.all_services.AllServiceData
import com.ooredoo_robot_app.data.remote.http.dto.all_services.AllServicesData
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience

object AllServicesMockData {
    fun getAllServices(audience: AllServicesAudience) = when (audience) {
        AllServicesAudience.Personal -> personalServices()
        AllServicesAudience.Business -> businessServices()
    }

    private fun personalServices() = AllServicesData(
        title = "Personal Plans & Services",
        subtitle = "Mobile, home internet, data SIM, devices, family plans and account services.",
        footerSubtitle = "Ask about personal plans and services",
        services = listOf(
            AllServiceData("home_internet", "Home Internet", "Home+ broadband plans", "home"),
            AllServiceData("devices", "Devices", "Phones, watches and more", "plan"),
            AllServiceData("postpaid", "Postpaid Plans", "Shahry mobile plans", "plan"),
            AllServiceData("prepaid", "Prepaid Plans", "Hala SIMs and plans", "plan"),
            AllServiceData("family_plans", "Family Plans", "Shared mobile plans for families", "plan"),
            AllServiceData("kids_plans", "Plans for Kids", "Mobile plans and add-ons for children", "plan"),
            AllServiceData("data_sim", "Data SIM+", "Mobile broadband plans", "plan"),
            AllServiceData("visitor_sim", "Visitor SIM", "Prepaid plans for visitors to Qatar", "plan"),
            AllServiceData("switch_to_ooredoo", "Switch to Ooredoo", "Keep your number", "business"),
            AllServiceData("esim", "Get an eSIM", "Activate a SIM digitally", "plan"),
            AllServiceData("recharge", "Recharge", "Top up your prepaid account", "plan"),
            AllServiceData("pay_bills", "Pay Bills", "Make payments to Ooredoo", "business"),
            AllServiceData("nojoom", "Nojoom", "Earn and redeem loyalty points", "business"),
            AllServiceData("addons", "Add-ons", "Extra calls, data and services", "plan"),
            AllServiceData("roaming", "Roaming", "Stay connected while travelling", "home"),
            AllServiceData("ooredoo_money", "Ooredoo Money", "Send money and make payments", "business")
        )
    )

    private fun businessServices() = AllServicesData(
        title = "Business Solutions",
        subtitle = "Connectivity, cloud, operations and digital solutions for businesses.",
        footerSubtitle = "Ask about Ooredoo Business solutions",
        services = listOf(
            AllServiceData("business_mobile_plans", "Mobile Plans", "Mobile connectivity for teams", "plan"),
            AllServiceData("business_broadband", "Business Broadband", "Reliable fixed broadband", "home"),
            AllServiceData("startup_solutions", "Startup Solutions", "Digital services for growing businesses", "business"),
            AllServiceData("cloud_phone", "Cloud Phone", "Flexible virtual phone systems", "business"),
            AllServiceData("mobile_broadband", "Mobile Broadband", "Internet for mobile workforces", "plan"),
            AllServiceData("push_to_talk", "Aamali Push To Talk", "Group communication over mobile networks", "business"),
            AllServiceData("microsoft_365", "Microsoft 365", "Cloud productivity and collaboration", "business"),
            AllServiceData("fleet_management", "Fleet Management", "Track and manage business vehicles", "business"),
            AllServiceData("pos", "Point of Sale (POS)", "Payment processing for retail", "business"),
            AllServiceData("ideahub", "Huawei IdeaHub", "Interactive collaboration displays", "business"),
            AllServiceData("bulk_sms", "Aamali Bulk SMS", "Send messages to customer groups", "business"),
            AllServiceData("goconnect", "Aamali GoConnect", "Global business connectivity", "business"),
            AllServiceData("ooredoo_tv_business", "Ooredoo TV Business", "Entertainment for business venues", "business"),
            AllServiceData("starlink", "Starlink", "Satellite internet for remote locations", "home"),
            AllServiceData("business_edge", "Business EDGE", "Cloud-managed business networking", "business"),
            AllServiceData("business_internet", "Business Internet", "Enterprise connectivity", "home"),
            AllServiceData("ipvpn", "IPVPN", "Private networking for local branches", "business"),
            AllServiceData("multi_cloud_connect", "Multi-Cloud Connect", "Connect to multiple cloud providers", "business"),
            AllServiceData("global_ipvpn", "Global IPVPN", "Private connectivity across global branches", "business"),
            AllServiceData("tetra", "TETRA", "Radio networks for critical operations", "business"),
            AllServiceData("enterprise_edge", "Enterprise EDGE", "Flexible enterprise broadband infrastructure", "business"),
            AllServiceData("ethernet_vpn", "Ethernet VPN", "High-capacity point-to-point networking", "business"),
            AllServiceData("qatar_data_center", "Qatar Data Center", "Locally hosted data infrastructure", "business"),
            AllServiceData("ooredoo_cloud", "Ooredoo Cloud", "Locally managed cloud hosting", "business"),
            AllServiceData("iot_connect", "IoT Connect", "Manage connected business assets", "business"),
            AllServiceData("teams_phone", "Microsoft Teams Phone", "Enterprise calling and collaboration", "business"),
            AllServiceData("gpu_as_a_service", "Nvidia GPUaaS", "GPU computing for AI workloads", "business"),
            AllServiceData("ooredoo_flow", "Ooredoo Flow", "Location intelligence for operations", "business"),
            AllServiceData("otv_enterprise", "OTV Enterprise", "Entertainment for workplaces and customers", "business"),
            AllServiceData("doha_ix", "Doha IX", "Direct connectivity for global peering", "business"),
            AllServiceData("nojoom_business", "Nojoom Business", "Earn and redeem rewards on eligible spend", "business"),
            AllServiceData("invoice_payments", "View & Pay Invoices", "Pay and review business invoices", "business"),
            AllServiceData("user_management", "Manage Users", "Manage team access and permissions", "business"),
            AllServiceData("place_orders", "Place Orders", "Add services and plans online", "business"),
            AllServiceData("service_requests", "Track Service Requests", "Follow support requests to resolution", "business"),
            AllServiceData("payment_allocation", "Allocate Payments", "Allocate payments across accounts", "business"),
            AllServiceData("business_live_chat", "Business Live Chat", "Get support through online chat", "business")
        )
    )
}
