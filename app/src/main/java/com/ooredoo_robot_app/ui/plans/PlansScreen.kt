package com.ooredoo_robot_app.ui.plans

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.ooredoo_robot_app.ui.components.CompareColumn
import com.ooredoo_robot_app.ui.components.QRCodeScanner
import com.ooredoo_robot_app.ui.components.ComparePlanOption
import com.ooredoo_robot_app.ui.components.ComparePlansDetailsContent
import com.ooredoo_robot_app.ui.components.CompareRow
import com.ooredoo_robot_app.ui.components.CompareValue
import com.ooredoo_robot_app.ui.components.CompareValueType
import com.ooredoo_robot_app.ui.components.ComparePlansContent
import com.ooredoo_robot_app.ui.components.PlanDetailsContent
import com.ooredoo_robot_app.ui.components.SheetFeature
import com.ooredoo_robot_app.ui.components.SheetTerm
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.ui.components.CompareButton
import com.ooredoo_robot_app.ui.components.EndSessionContent
import com.ooredoo_robot_app.ui.components.ObotChatScreen
import com.ooredoo_robot_app.ui.components.OoredooDialog
import com.ooredoo_robot_app.ui.components.OoredooFooter
import com.ooredoo_robot_app.ui.components.PlanCardGrid
import com.ooredoo_robot_app.ui.components.PlanItem
import com.ooredoo_robot_app.ui.components.PlanTab
import com.ooredoo_robot_app.ui.components.ProductServicesEnquiries
import com.ooredoo_robot_app.ui.components.SessionRatingContent
import com.ooredoo_robot_app.utils.PreviewDimen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansScreen(){
    /* Bottom sheet state: the plan whose details are shown (null = sheet hidden) */
    var selectedPlan by remember { mutableStateOf<PlanItem?>(null) }
    var selectedSheetTab by remember { mutableIntStateOf(0) }

    /* QR code sheet state: the plan to buy on the phone */
    var showQrCode by remember { mutableStateOf(false) }
    var isObotExpanded by remember { mutableStateOf(true) }
    var qrPlan by remember { mutableStateOf<PlanItem?>(null) }
    val qrSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // skipPartiallyExpanded = false -> sheet opens half way first
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val scope = rememberCoroutineScope()

    /* Compare sheet state */
    var showCompare by remember { mutableStateOf(true) }
    var showCompareDetails by remember { mutableStateOf(false) }
    var showEndSessionDialog by remember { mutableStateOf(false) }
    var showSessionRatingDialog by remember { mutableStateOf(false) }
    val compareDetailsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var compareTab by remember { mutableIntStateOf(0) }
    val compareSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // FIXME: replace with the plans returned by the API for the selected tab
    var comparePlans by remember {
        mutableStateOf(
            listOf(
                ComparePlanOption("Qatarna+ Pro", "Unlimited GB · Unlimited local mins", "QR 280", isCurrent = true),
                ComparePlanOption("Qatarna+ Premium", "Unlimited GB in Qatar & GCC · Unlimited mins & SMS", "QR 405"),
                ComparePlanOption("Qatarna+ Platinum", "Unlimited data in 33 countries · Unlimited mins & SMS", "QR 750"),
                ComparePlanOption("Data SIM+ Platinum", "Unlimited data in Qatar & GCC", "QR 550"),
                ComparePlanOption("Qatarna+ Al Nokhba", "Unlimited GB in Qatar & GCC · Unlimited mins & SMS", "QR 1,200")
            )
        )
    }

    ProductServicesEnquiries(
        title = "Post Paid Plans",
        subtitle = "Choose a plan family, then tap a plan to see its details."
    ) {
        ConstraintLayout(
            modifier = Modifier.fillMaxSize()
        ) {
            val (
                planTabsConstraint,
                planCardsConstraint,
                obotChatConstraint,
                compareButtonConstraint,
                ooredooFooter
            ) = createRefs()

            /* Plan Tabs */
            Box(
                modifier = Modifier.fillMaxWidth()
                    .constrainAs(planTabsConstraint){
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                    }
            ){
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ){
                    tabs.forEach {
                        PlanTab(it.text, isSelected = it.isSelected)
                    }
                }
            }
            /* Plan Tabs */

            /* Plan Cards */

            Box(
                modifier = Modifier.fillMaxWidth()
                    .then(
                        // horizontal: the row decides its own height (from card width), so give it
                        // unbounded height; vertical: it fills the space down to the chat
                        if (isObotExpanded) Modifier.wrapContentHeight(unbounded = true) else Modifier
                    )
                    .constrainAs(planCardsConstraint){
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(planTabsConstraint.bottom, margin = OoredooTheme.spacing.md)
                        if (!isObotExpanded) {
                            // the chat is anchored above the footer here, so no cycle
                            bottom.linkTo(obotChatConstraint.top)
                            height = Dimension.fillToConstraints
                        }
                        // horizontal: no bottom link, the chat is placed below the cards instead
                    }
            ){
                PlanCardGrid(
                    horizontalOrientation = isObotExpanded,
                    onViewPlanClick = {
                        selectedSheetTab = 0
                        selectedPlan = it
                    },
                    onQrClick = {
                        qrPlan = it
                        showQrCode = true
                    },
                    plans = listOf(
                        PlanItem("Shahry+", "Shahry+ Go", "QR 130", isPremium = true,
                            listOf("15 GB local data", "500 local mins & SMS", "Up to 300 intl mins")),
                        PlanItem("Shahry+", "Shahry+ Go", "QR 130", isPremium = true,
                            listOf("15 GB local data", "500 local mins & SMS", "Up to 300 intl mins")),
                        PlanItem("Shahry+", "Shahry+ Go", "QR 130", isPremium = true,
                            listOf("15 GB local data", "500 local mins & SMS", "Up to 300 intl mins")),
                        PlanItem("Shahry+", "Shahry+ Go", "QR 130", isPremium = false,
                            listOf("15 GB local data", "500 local mins & SMS", "Up to 300 intl mins")),
                        PlanItem("Shahry+", "Shahry+ Shahid", "QR 145", isPremium = true,
                            listOf("8 GB local data", "150 local mins & SMS", "Unlimited Shahid data")),
                        PlanItem("Most popular", "Shahry+ Super", "QR 160", isPremium = false,
                            listOf("25 GB local data", "Unlimited local mins & SMS", "Up to 300 intl mins")),
                        PlanItem("Unlimited social", "Shahry+ Social", "QR 210", isPremium = true,
                            listOf("40 GB local data", "Unlimited social data", "Up to 300 intl mins")),
                        PlanItem("Build your plan", "Shahry+ Select", "QR 100", isPremium = true,
                            listOf("From 8 GB local data", "From 150 local mins & SMS", "Add-ons of your choice")),
                        PlanItem("Qatarna+", "Qatarna+ Pro", "QR 280", isPremium = false,
                            listOf("Unlimited data in Qatar", "Unlimited mins & SMS", "15 GB roaming data")),
                        PlanItem("Al Nokhba · VIP", "Qatarna+ Al Nokhba", "QR 1,200", isPremium = true,
                            listOf("Unlimited data in 33 countries", "Unlimited mins & SMS", "200 GB roaming data"))
                    )
                )
            }
            /* Plan Cards */

            /* Compare Button */
            if(showCompare && isObotExpanded){
                Box(
                    modifier = Modifier.constrainAs(compareButtonConstraint){
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        // only linked to the cards; the chat is linked below the button (no bottom link here, otherwise cyclic)
                        top.linkTo(planCardsConstraint.bottom, margin = OoredooTheme.spacing.xl)
                    }
                ){
                    CompareButton()
                }
            }
            /* Compare Button */

            /* Obot Chat */
            Box(
                modifier = Modifier.constrainAs(obotChatConstraint){
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    if(!isObotExpanded){
                        bottom.linkTo(
                            ooredooFooter.top,
                            margin = OoredooTheme.spacing.xl
                        )
                        height = Dimension.fillToConstraints
                    } else if(showCompare && isObotExpanded){
                        top.linkTo(
                            compareButtonConstraint.bottom,
                            margin = OoredooTheme.spacing.xl
                        )
                        height = Dimension.fillToConstraints
                    } else {
                        top.linkTo(
                            planCardsConstraint.bottom,
                            margin = OoredooTheme.spacing.xl
                        )
                        height = Dimension.fillToConstraints
                    }

                }
            ){
                ObotChatScreen(
                    isObotExpanded = isObotExpanded
                )
            }
            /* Obot Chat */

            /* Ooredoo Foooter */
            Box(
                modifier = Modifier.constrainAs(ooredooFooter){
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    bottom.linkTo(parent.bottom, margin = OoredooTheme.spacing.xl)
                }
            ){
                OoredooFooter()
            }
            /* Ooredoo Foooter */

        }
    }

    /* Plan details bottom sheet: opens half way, drag up to expand.
       Keep it outside ConstraintLayout: it lives in its own window, so constrainAs does not apply. */
    selectedPlan?.let { plan ->
        ModalBottomSheet(
            onDismissRequest = { selectedPlan = null },
            sheetState = sheetState,
            sheetMaxWidth = Dp.Unspecified, // default is 640dp, we want full screen width
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = Color.White,
            dragHandle = null
        ) {
                // FIXME: replace Home placeholders with the real icons and plan details from the API
                val icon = Icons.Default.Home
                PlanDetailsContent(
                    category = "${plan.category} plans",
                    title = plan.name,
                    tabs = listOf("Plan details", "International minutes", "Benefits"),
                    selectedTabIndex = selectedSheetTab,
                    features = listOf(
                        SheetFeature("15 GB", "Local data", icon),
                        SheetFeature("500", "Local mins & SMS", icon),
                        SheetFeature("Unlimited", "WhatsApp data", icon),
                        SheetFeature("Discount on Special Number", "up to 1,000 QR", icon),
                        SheetFeature("Up to 300", "International mins & SMS", icon),
                        SheetFeature("Urban Point", "subscription", icon)
                    ),
                    terms = listOf(
                        SheetTerm("Enjoy QR10 off for the first 4 months, then pay QR140.", icon),
                        SheetTerm(
                            "Gives 15 GB of local data at full speed. After consuming 100% of allowances given, " +
                                    "speed will be throttled to 128Kbps and the customer can still enjoy unlimited " +
                                    "access to the internet at the throttled speed.",
                            icon
                        )
                    ),
                    price = plan.price,
                    // scrollable so the content can be reached while the sheet is only half open
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    onTabClick = { selectedSheetTab = it },
                    showQrButton = true,
                    onQrClick = {
                        qrPlan = plan
                        showQrCode = true
                    },
                    onCompareClick = { showCompare = true },
                    onCloseClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion { selectedPlan = null }
                    }
                )
        }
    }


    /* Compare Plans Bottom Sheet */
    if (showCompare && !isObotExpanded) {
        ModalBottomSheet(
            onDismissRequest = { showCompare = false },
            sheetState = compareSheetState,
            sheetMaxWidth = Dp.Unspecified,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = Color.White
        ) {
            ComparePlansContent(
                planName = selectedPlan?.name ?: "",
                tabs = listOf("Suggested", "Shahry+", "Qatarna+", "Family", "Data SIM"),
                selectedTabIndex = compareTab,
                plans = comparePlans,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                onTabClick = { compareTab = it },
                onPlanClick = { index ->
                    // max 2 plans selected in total (the current plan counts as one)
                    val selectedCount = comparePlans.count { it.isSelected || it.isCurrent }
                    comparePlans = comparePlans.mapIndexed { i, plan ->
                        when {
                            i != index -> plan
                            plan.isSelected -> plan.copy(isSelected = false)
                            selectedCount < 2 -> plan.copy(isSelected = true)
                            else -> plan
                        }
                    }
                },
                onCloseClick = {
                    scope.launch { compareSheetState.hide() }.invokeOnCompletion { showCompare = false }
                },
                onCompareClick = {
                    // needs the current plan plus one picked plan
                    if (comparePlans.any { it.isSelected }) showCompareDetails = true
                }
            )
        }
    }
    /* Compare Plans Bottom Sheet */


    /* Compare Plans Details Content Bottom Sheet */
    if (showCompareDetails) {
        val current = comparePlans.firstOrNull { it.isCurrent }
        val other = comparePlans.firstOrNull { it.isSelected }

        if (current != null && other != null) {
            ModalBottomSheet(
                onDismissRequest = { showCompareDetails = false },
                sheetState = compareDetailsSheetState,
                sheetMaxWidth = Dp.Unspecified,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                containerColor = Color.White
            ) {
                // FIXME: replace the sample insight and table values with the real comparison from the API
                ComparePlansDetailsContent(
                    title = "${current.name} vs ${other.name}",
                    insight = "${other.name} gives you more data and unlimited social apps for " +
                        "international locations other than Qatar but it costs more.",
                    firstPlan = CompareColumn("Current", current.name, current.price),
                    secondPlan = CompareColumn("Qatarna+", other.name, other.price),
                    rows = listOf(
                        CompareRow("Local data", CompareValue("Unlimited"), CompareValue("Unlimited")),
                        CompareRow("Local mins & SMS", CompareValue("Unlimited"), CompareValue("Unlimited")),
                        CompareRow(
                            "International",
                            CompareValue("Not included", CompareValueType.NotIncluded),
                            CompareValue("Unlimited in 33 Countries")
                        ),
                        CompareRow(
                            "Social media data",
                            CompareValue("Not included", CompareValueType.NotIncluded),
                            CompareValue("Unlimited", CompareValueType.Highlight)
                        ),
                        CompareRow(
                            "Roaming",
                            CompareValue("Not included", CompareValueType.NotIncluded),
                            CompareValue("30 GB")
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    onCloseClick = {
                        scope.launch { compareDetailsSheetState.hide() }
                            .invokeOnCompletion { showCompareDetails = false }
                    }
                )
            }
        }
    }
    /* Compare Plans Details Content Bottom Sheet */

    /* End Session Dialogue */
    if(showEndSessionDialog){
        OoredooDialog {
            EndSessionContent()
        }
    }
    /* End Session Dialogue */

    /* Session Rating Dialogue */
    if(showSessionRatingDialog){
        OoredooDialog {
            SessionRatingContent()
        }
    }
    /* Session Rating Dialogue */

    /* QR Code Scanning  */
    if (showQrCode) {
        ModalBottomSheet(
            onDismissRequest = { showQrCode = false },
            sheetState = qrSheetState,
            sheetMaxWidth = Dp.Unspecified,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = Color.White
        ) {
            // FIXME: pass the real QR code image for the plan (qrCode = { ... })
            QRCodeScanner(
                category = "${qrPlan?.category ?: ""} plans",
                title = "Buy ${qrPlan?.name ?: ""}",
                modifier = Modifier.verticalScroll(rememberScrollState()),
                onCloseClick = {
                    scope.launch { qrSheetState.hide() }.invokeOnCompletion { showQrCode = false }
                }
            )
        }
    }
    /* QR Code Scanning  */
}

data class TabsData(
    val text: String,
    val isSelected: Boolean
)


private val tabs = listOf(
    TabsData(text = "All", isSelected = true),
    TabsData(text = "Shahri+", isSelected = false),
    TabsData(text = "Qatarna+", isSelected = false),
    TabsData(text = "Family", isSelected = false),
    TabsData(text = "Kids", isSelected = false),
    TabsData(text = "Data Sim", isSelected = false),
)

@Preview(showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device)
@Composable
fun PlansScreenPreview(){
    PlansScreen()
}