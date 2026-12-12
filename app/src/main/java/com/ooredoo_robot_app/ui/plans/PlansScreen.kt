//package com.ooredoo_robot_app.ui.plans
//
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.horizontalScroll
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.ModalBottomSheet
//import androidx.compose.material3.rememberModalBottomSheetState
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.unit.Dp
//import androidx.compose.ui.unit.dp
//import androidx.compose.foundation.layout.Arrangement
//import kotlinx.coroutines.launch
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Home
//import androidx.compose.material3.CircularProgressIndicator
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableIntStateOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import com.ooredoo_robot_app.ui.components.CompareColumn
//import com.ooredoo_robot_app.ui.components.QRCodeScanner
//import com.ooredoo_robot_app.ui.components.ComparePlanOption
//import com.ooredoo_robot_app.ui.components.ComparePlansDetailsContent
//import com.ooredoo_robot_app.ui.components.CompareRow
//import com.ooredoo_robot_app.ui.components.CompareValue
//import com.ooredoo_robot_app.ui.components.CompareValueType
//import com.ooredoo_robot_app.ui.components.ComparePlansContent
//import com.ooredoo_robot_app.ui.components.PlanDetailsContent
//import com.ooredoo_robot_app.ui.components.SheetFeature
//import com.ooredoo_robot_app.ui.components.SheetTerm
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.asImageBitmap
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.constraintlayout.compose.ConstraintLayout
//import androidx.constraintlayout.compose.Dimension
//import com.ooredoo_robot_app.base.BaseUiState
//import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
//import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
//import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
//import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
//import com.ooredoo_robot_app.domain.remote.http.repository.plans.PlansRepository
//import com.ooredoo_robot_app.domain.remote.http.usecase.plans.GetPlansUseCase
//import com.ooredoo_robot_app.domain.utils.Result
//import com.ooredoo_robot_app.ui.components.PlanCardGrid
//import com.ooredoo_robot_app.ui.components.PlanTab
//import com.ooredoo_robot_app.ui.components.ProductServicesEnquiries
//import com.ooredoo_robot_app.ui.services.PlansViewModel
//import com.ooredoo_robot_app.utils.PreviewDimen
//import com.ooredoo_robot_app.utils.extensions.toQrCode
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun PlansScreen(
//    serviceId: String = "postpaid",
//    onBack: () -> Unit = {},
//    onEndConversation: () -> Unit = {},
//    viewModel: PlansViewModel = hiltViewModel()
//){
//    val screenState by viewModel.uiState.collectAsStateWithLifecycle()
//    val catalog = screenState.catalog
//    val uiState = screenState.uiState
//    var selectedCategory by remember(serviceId) { mutableStateOf("All") }
//
//    LaunchedEffect(serviceId) {
//        viewModel.loadPlans(serviceId)
//    }
//
//    /* Bottom sheet state: the plan whose details are shown (null = sheet hidden) */
//    var selectedPlan by remember { mutableStateOf<PlanOffer?>(null) }
//    var selectedSheetTab by remember { mutableIntStateOf(0) }
//
//    /* QR code sheet state: the plan to buy on the phone */
//    var showQrCode by remember { mutableStateOf(false) }
//    // mirrors the chat drag state (set by ProductServicesEnquiries)
//    var isObotExpanded by remember { mutableStateOf(false) }
//    var qrPlan by remember { mutableStateOf<PlanOffer?>(null) }
//    val qrSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
//    // skipPartiallyExpanded = false -> sheet opens half way first
//    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
//    val scope = rememberCoroutineScope()
//
//    /* Compare sheet state */
//    var showCompare by remember { mutableStateOf(false) }
//    var showCompareDetails by remember { mutableStateOf(false) }
//    val compareDetailsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
//    var compareTab by remember { mutableIntStateOf(0) }
//    val compareSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
//    var comparePlans by remember {
//        mutableStateOf(emptyList<ComparePlanOption>())
//    }
//
//    LaunchedEffect(catalog, selectedPlan?.id) {
//        val currentPlanId = selectedPlan?.id ?: catalog?.plans?.firstOrNull()?.id
//        compareTab = 0
//        comparePlans = catalog?.plans.orEmpty().map { plan ->
//            ComparePlanOption(
//                name = plan.name,
//                summary = plan.features.take(2).joinToString(" · "),
//                price = plan.price,
//                isCurrent = plan.id == currentPlanId,
//                features = plan.features,
//                id = plan.id,
//                category = plan.category
//            )
//        }
//    }
//    val compareTabs = remember(catalog) {
//        listOf("Suggested") + catalog?.plans.orEmpty()
//            .map { it.category }
//            .filter(String::isNotBlank)
//            .distinct()
//    }
//    val visibleComparePlans = remember(comparePlans, compareTab, compareTabs, selectedPlan?.category) {
//        val selectedCategory = compareTabs.getOrNull(
//            compareTab.coerceIn(0, (compareTabs.size - 1).coerceAtLeast(0))
//        )
//        comparePlans.filter { plan ->
//            when (selectedCategory) {
//                null -> true
//                "Suggested" -> plan.category == selectedPlan?.category
//                else -> plan.category == selectedCategory
//            }
//        }
//    }
//
//    ProductServicesEnquiries(
//        title = catalog?.title ?: "Plans & services",
//        backLabel = "All categories",
//        footerSubtitle = catalog?.footerSubtitle ?: "Ask about plans and services",
//        onBack = onBack,
//        onEndConversation = onEndConversation,
//        subtitle = catalog?.subtitle ?: "Loading plans and products...",
//        onObotExpandedChange = { isObotExpanded = it },
//        chatMessages = emptyList()//FIXME add a proper chat message here as well.
//    )
//    { isObotExpanded ->
//        // same structure as AllServicesScreen: tabs on top, content under them with an xl gap
//        ConstraintLayout(
//            modifier = Modifier.fillMaxSize()
//        ) {
//            val (
//                planTabsConstraint,
//                planCardsConstraint,
//                compareButtonConstraint
//            ) = createRefs()
//
//            /* Plan Tabs: hidden while the chat is dragged up, to leave room for the cards */
//            if (!isObotExpanded) Box(
//                modifier = Modifier.fillMaxWidth()
//                    .constrainAs(planTabsConstraint){
//                        start.linkTo(parent.start)
//                        end.linkTo(parent.end)
//                        top.linkTo(parent.top)
//                    }
//            ){
//                Row(
//                    modifier = Modifier.horizontalScroll(rememberScrollState()),
//                    horizontalArrangement = Arrangement.spacedBy(12.dp)
//                ){
//                    planCategories(catalog).forEach { category ->
//                        PlanTab(
//                            text = category,
//                            isSelected = selectedCategory == category,
//                            onClick = { selectedCategory = category }
//                        )
//                    }
//                }
//            }
//            /* Plan Tabs */
//
//            /* Plan Cards */
//
//            Box(
//                modifier = Modifier.fillMaxWidth()
//                    .constrainAs(planCardsConstraint){
//                        start.linkTo(parent.start)
//                        end.linkTo(parent.end)
//                        if (isObotExpanded) {
//                            top.linkTo(parent.top)
//                        } else {
//                            top.linkTo(planTabsConstraint.bottom, margin = OoredooTheme.spacing.xl)
//                        }
//                        // both layouts fill the rest of the body; the cards in the row are sized from
//                        // this height, so they are always fully visible (the chat is below the body)
//                        bottom.linkTo(parent.bottom)
//                        height = Dimension.fillToConstraints
//                        width = Dimension.fillToConstraints
//                    }
//            ){
//                when (uiState) {
//                    BaseUiState.Idle, BaseUiState.Loading -> CircularProgressIndicator(
//                        modifier = Modifier.align(Alignment.Center)
//                    )
//                    is BaseUiState.Error<*> -> Text(
//                        text = uiState.msg,
//                        style = MaterialTheme.typography.titleMedium,
//                        modifier = Modifier.align(Alignment.Center)
//                    )
//                    is BaseUiState.Success<*> -> PlanCardGrid(
//                        horizontalOrientation = isObotExpanded,
//                        onViewPlanClick = {
//                            selectedSheetTab = 0
//                            selectedPlan = it
//                        },
//                        onQrClick = {
//                            qrPlan = it
//                            showQrCode = true
//                        },
//                        plans = catalog?.plans.orEmpty()
//                            .filter { selectedCategory == "All" || it.category == selectedCategory }
//                    )
//                }
//            }
//            /* Plan Cards */
//
//            /* Compare Button: below the cards row */
////            if(showCompare && isObotExpanded){
////                Box(
////                    modifier = Modifier.constrainAs(compareButtonConstraint){
////                        start.linkTo(parent.start)
////                        end.linkTo(parent.end)
////                        top.linkTo(planCardsConstraint.bottom, margin = OoredooTheme.spacing.md)
////                    }
////                ){
////                    CompareButton()
////                }
////            }
//            /* Compare Button */
//
//
//        }
//    }
//    /* Uncomment out above code.*/
//
//    /* Plan details bottom sheet: opens half way, drag up to expand.
//       Keep it outside ConstraintLayout: it lives in its own window, so constrainAs does not apply. */
//    selectedPlan?.let { plan ->
//        val planTabs = plan.tabs.filter { it.title.isNotBlank() && it.features.isNotEmpty() }
//        val selectedFeatures = planTabs
//            .getOrNull(selectedSheetTab.coerceIn(0, (planTabs.size - 1).coerceAtLeast(0)))
//            ?.features
//            ?: plan.features
//        ModalBottomSheet(
//            onDismissRequest = { selectedPlan = null },
//            sheetState = sheetState,
//            sheetMaxWidth = Dp.Unspecified, // default is 640dp, we want full screen width
//            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
//            containerColor = Color.White,
//            dragHandle = null
//        ) {
//                // FIXME: replace Home placeholders with the real icons and plan details from the API
//                val icon = Icons.Default.Home
//                PlanDetailsContent(
//                    category = "${plan.category} plans",
//                    title = plan.name,
//                    tabs = planTabs.map { it.title },
//                    selectedTabIndex = selectedSheetTab,
//                    features = selectedFeatures.map { SheetFeature(it, "", icon) },
//                    terms = plan.terms.map { SheetTerm(it, icon) },
//                    price = plan.price,
//                    period = plan.pricePeriod,
//                    // scrollable so the content can be reached while the sheet is only half open
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .verticalScroll(rememberScrollState()),
//                    onTabClick = { selectedSheetTab = it },
//                    showQrButton = true,
//                    onQrClick = {
//                        qrPlan = plan
//                        showQrCode = true
//                    },
//                    onCompareClick = { showCompare = true },
//                    onCloseClick = {
//                        scope.launch { sheetState.hide() }.invokeOnCompletion { selectedPlan = null }
//                    },
//                    onSelectPlanClick = {
//                        //FIXME with navigating to a particular screen on plan selection.
//                        qrPlan = plan
//                        showQrCode = true
//                    }
//                )
//        }
//    }
//
//
//    /* Compare Plans Bottom Sheet */
//    if (showCompare /*&& !isObotExpanded*/) {
//        ModalBottomSheet(
//            onDismissRequest = { showCompare = false },
//            sheetState = compareSheetState,
//            sheetMaxWidth = Dp.Unspecified,
//            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
//            containerColor = Color.White
//        ) {
//            ComparePlansContent(
//                planName = selectedPlan?.name ?: "",
//                tabs = compareTabs,
//                selectedTabIndex = compareTab.coerceIn(0, (compareTabs.size - 1).coerceAtLeast(0)),
//                plans = visibleComparePlans,
//                totalSelectedCount = comparePlans.count { it.isSelected || it.isCurrent },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .verticalScroll(rememberScrollState()),
//                onTabClick = { compareTab = it },
//                onPlanClick = { index ->
//                    val clickedPlanId = visibleComparePlans.getOrNull(index)?.id
//                    // max 2 plans selected in total (the current plan counts as one)
//                    val selectedCount = comparePlans.count { it.isSelected || it.isCurrent }
//                    comparePlans = comparePlans.map { plan ->
//                        when {
//                            plan.id != clickedPlanId -> plan
//                            plan.isSelected -> plan.copy(isSelected = false)
//                            selectedCount < 2 -> plan.copy(isSelected = true)
//                            else -> plan
//                        }
//                    }
//                },
//                onCloseClick = {
//                    scope.launch { compareSheetState.hide() }.invokeOnCompletion { showCompare = false }
//                },
//                onCompareClick = {
//                    // needs the current plan plus one picked plan
//                    if (comparePlans.any { it.isSelected }) showCompareDetails = true
//                }
//            )
//        }
//    }
//    /* Compare Plans Bottom Sheet */
//
//
//    /* Compare Plans Details Content Bottom Sheet */
//    if (showCompareDetails) {
//        val current = comparePlans.firstOrNull { it.isCurrent }
//        val other = comparePlans.firstOrNull { it.isSelected }
//
//        if (current != null && other != null) {
//            ModalBottomSheet(
//                onDismissRequest = { showCompareDetails = false },
//                sheetState = compareDetailsSheetState,
//                sheetMaxWidth = Dp.Unspecified,
//                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
//                containerColor = Color.White
//            ) {
//                val newlyIncludedFeature = other.features.firstOrNull { it !in current.features }
//                ComparePlansDetailsContent(
//                    title = " ${current.category} ${current.name.removePrefix(current.category).trim()} vs " +
//                            other.name.removePrefix(current.category).trim(),
//                    insight = newlyIncludedFeature?.let {
//                        "${other.name} includes $it, which is not listed for ${current.name}."
//                    } ?: "Both plans have the same listed features.",
//                    firstPlan = CompareColumn("Current", current.name.removePrefix(current.category).trim(), current.price),
//                    secondPlan = CompareColumn(current.category, other.name.removePrefix(current.category).trim(), other.price),
//                    rows = (current.features + other.features).distinct().map { feature ->
//                        CompareRow(
//                            feature,
//                            if (feature in current.features) CompareValue("Included")
//                            else CompareValue("Not included", CompareValueType.NotIncluded),
//                            if (feature in other.features) CompareValue("Included")
//                            else CompareValue("Not included", CompareValueType.NotIncluded)
//                        )
//                    },
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .verticalScroll(rememberScrollState()),
//                    onCloseClick = {
//                        scope.launch { compareDetailsSheetState.hide() }
//                            .invokeOnCompletion { showCompareDetails = false }
//                    }
//                )
//            }
//        }
//    }
//    /* Compare Plans Details Content Bottom Sheet */
//
//    // End session -> rating -> thanks is handled for all screens by SessionEndFlow (see AppNavGraph)
//
//    /* QR Code Scanning  */
//    if (showQrCode) {
//        ModalBottomSheet(
//            onDismissRequest = { showQrCode = false },
//            sheetState = qrSheetState,
//            sheetMaxWidth = Dp.Unspecified,
//            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
//            containerColor = Color.White
//        ) {
//            QRCodeScanner(
//                category = "${qrPlan?.category ?: ""} plans",
//                title = qrPlan?.name ?: "",
//                modifier = Modifier.verticalScroll(rememberScrollState()),
//                onCloseClick = {
//                    scope.launch { qrSheetState.hide() }.invokeOnCompletion { showQrCode = false }
//                },
//                qrCode = {
//                    qrPlan?.let { qr ->
//                        qr.link.toQrCode(400)?.let {
//                            Image(
//                                bitmap = it.asImageBitmap(),
//                                contentDescription = ""
//                            )
//                        }
//
//                    }
//                }
//            )
//        }
//    }
//    /* QR Code Scanning  */
//}
//
//private fun planCategories(catalog: PlansCatalog?): List<String> =
//    listOf("All") + catalog?.plans?.map { it.category }?.distinct().orEmpty()
//
//@Preview(showSystemUi = true,
//    name = PreviewDimen.name,
//    device = PreviewDimen.device)
//@Composable
//fun PlansScreenPreview(){
//    Ooredoo_Robot_AppTheme {
//        val viewModel = remember {
//            PlansViewModel(GetPlansUseCase(PlansPreviewRepository))
//        }
//        PlansScreen(viewModel = viewModel)
//    }
//}
//
//private object PlansPreviewRepository : PlansRepository {
//    override suspend fun getPlans(serviceId: String): Result<PlansCatalog> = Result.Success(
//        PlansCatalog(
//            serviceId = serviceId,
//            title = "Postpaid Plans",
//            subtitle = "Shahry+ and Qatarna+ postpaid plans from Ooredoo.",
//            footerSubtitle = "Ask about postpaid plans",
//            plans = listOf(
//                PlanOffer(
//                    id = "preview-shahry-go",
//                    category = "Shahry+",
//                    name = "Shahry+ Go",
//                    price = "QR 130",
//                    pricePeriod = "/month",
//                    features = listOf("15 GB local data", "500 local minutes and SMS", "Up to 300 international minutes"),
//                    description = "Unlimited WhatsApp data and Urban Point subscription.",
//                    isRecommended = true
//                ),
//                PlanOffer(
//                    id = "preview-shahry-super",
//                    category = "Shahry+",
//                    name = "Shahry+ Super",
//                    price = "QR 165",
//                    pricePeriod = "/month",
//                    features = listOf("25 GB local data", "Unlimited local minutes and SMS", "20 GB social data"),
//                    description = "Up to 300 international minutes and entertainment benefits."
//                ),
//                PlanOffer(
//                    id = "preview-qatarna-pro",
//                    category = "Qatarna+",
//                    name = "Qatarna+ Pro",
//                    price = "QR 280",
//                    pricePeriod = "/month",
//                    features = listOf("Unlimited data in Qatar", "Unlimited local minutes and SMS", "15 GB roaming data"),
//                    description = "Up to 500 international minutes and SMS."
//                ),
//                PlanOffer(
//                    id = "preview-qatarna-al-nokhba",
//                    category = "Qatarna+",
//                    name = "Qatarna+ Al Nokhba",
//                    price = "QR 1,200",
//                    pricePeriod = "/month",
//                    features = listOf(
//                        "Unlimited data in Qatar, GCC and 31 countries",
//                        "Unlimited minutes and SMS in Qatar, GCC and 31 countries",
//                        "200 GB roaming data",
//                        "500 roaming minutes",
//                        "Entertainment and lifestyle benefits"
//                    ),
//                    description = "Premium roaming and lifestyle benefits.",
//                    isPremium = true
//                )
//            )
//        )
//    )
//}