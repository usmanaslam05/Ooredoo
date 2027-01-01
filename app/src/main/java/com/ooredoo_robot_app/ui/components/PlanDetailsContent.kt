package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.ui.BotStatus
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.Paper
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/** One line in the plan details list, e.g. bold "15 GB" + " Local data". */
data class SheetFeature(
    val boldText: String,
    val text: String,
    val icon: ImageVector
)

/** One line in the terms & conditions list. */
data class SheetTerm(
    val text: String,
    val icon: ImageVector
)

/** Plan details bottom sheet content: header, tabs, features, terms and a price bar. */
@Composable
fun PlanDetailsContent(
    category: String,
    title: String,
    tabs: List<String>,
    selectedTabIndex: Int,
    features: List<SheetFeature>,
    terms: List<SheetTerm>,
    price: String,
    modifier: Modifier = Modifier,
    period: String = "/month",
    oldPrice: String? = null,           // struck-through price before the current one
    showQrButton: Boolean = true,      // QR button next to the close button
    showSelectPlanButton: Boolean = true, // red "Select plan" button in the price bar
    selectLabel: String? = null,          // replaces "Select plan"
    showSpeakFooter: Boolean = true,   // dark "Tap to speak" pill under the price bar
    onSpeakClick: () -> Unit = {},
    isListening: Boolean = false,
    botStatus: BotStatus = BotStatus.Ready,
    audioLevel: (() -> Float)? = null,
    onStopClick: () -> Unit = {},
    onTabClick: (Int) -> Unit = {},
    onCloseClick: () -> Unit = {},
    onCompareClick: () -> Unit = {},
    onQrClick: () -> Unit = {},
    onSelectPlanClick: () -> Unit = {}
) {
    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(Color.White)
    ) {
        val (categoryRef, titleRef, closeRef, tabsRef, featuresRef, dividerRef) = createRefs()
        val (termsTitleRef, termsRef, bottomBarRef) = createRefs()
        val (qrRef, footerRef) = createRefs()

        /* Header */
        Text(
            text = category.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = BrandRed,
            modifier = Modifier.constrainAs(categoryRef) {
                top.linkTo(parent.top, margin = 24.dp)
                start.linkTo(parent.start, margin = 52.dp)
            }
        )

        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            color = Ink,
            modifier = Modifier.constrainAs(titleRef) {
                top.linkTo(categoryRef.bottom, margin = 4.dp)
                start.linkTo(categoryRef.start)
            }
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(66.dp)
                .clip(RoundShape)
                .background(Paper)
                .clickable(onClick = onCloseClick)
                .constrainAs(closeRef) {
                    top.linkTo(parent.top, margin = 24.dp)
                    end.linkTo(parent.end, margin = 36.dp)
                }
        ) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_close), tint = Ink, modifier = Modifier.size(28.dp))
        }

        /* QR button (optional) */
        if (showQrButton) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundShape)
                    .background(Color.White)
                    .border(1.dp, LineLight, RoundShape)
                    .clickable(onClick = onQrClick)
                    .constrainAs(qrRef) {
                        top.linkTo(closeRef.top)
                        bottom.linkTo(closeRef.bottom)
                        end.linkTo(closeRef.start, margin = 16.dp)
                    }
            ) {
                Icon(painter = painterResource(R.drawable.ic_qr), contentDescription = stringResource(R.string.common_show_qr), tint = Ink, modifier = Modifier.size(28.dp))
            }
        }

        /* Tabs */
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.constrainAs(tabsRef) {
                top.linkTo(titleRef.bottom, margin = 24.dp)
                start.linkTo(categoryRef.start)
            }
        ) {
            tabs.forEachIndexed { index, tab ->
                PlanTab(
                    text = tab,
                    isSelected = index == selectedTabIndex,
                    height = 56.dp,
                    horizontalPadding = 24.dp,
                    textStyle = MaterialTheme.typography.titleSmall,
                    onClick = { onTabClick(index) }
                )
            }
        }

        /* Features */
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.constrainAs(featuresRef) {
                top.linkTo(tabsRef.bottom, margin = 24.dp)
                start.linkTo(categoryRef.start)
                end.linkTo(parent.end, margin = 52.dp)
                width = Dimension.fillToConstraints
            }
        ) {
            features.forEach { feature ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandRedTint.copy(alpha = 0.6f))
                    ) {
                        Icon(feature.icon, contentDescription = null, tint = BrandRed, modifier = Modifier.size(24.dp))
                    }
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(feature.boldText) }
                            if (feature.text.isNotBlank()) append(" ${feature.text}")
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ink,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }
        }

        /* Terms & conditions */
        Box(
            modifier = Modifier
                .height(1.dp)
                .background(LineLight)
                .constrainAs(dividerRef) {
                    top.linkTo(featuresRef.bottom, margin = 24.dp)
                    start.linkTo(categoryRef.start)
                    end.linkTo(parent.end, margin = 36.dp)
                    width = Dimension.fillToConstraints
                }
        )

        Text(
            text = stringResource(R.string.plan_terms_conditions),
            style = MaterialTheme.typography.labelMedium,
            color = InkMuted,
            modifier = Modifier.constrainAs(termsTitleRef) {
                top.linkTo(dividerRef.bottom, margin = 20.dp)
                start.linkTo(categoryRef.start)
            }
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.constrainAs(termsRef) {
                top.linkTo(termsTitleRef.bottom, margin = 16.dp)
                start.linkTo(categoryRef.start)
                end.linkTo(parent.end, margin = 36.dp)
                width = Dimension.fillToConstraints
            }
        ) {
            terms.forEach { term ->
                Row {
                    Icon(
                        imageVector = term.icon,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = term.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
        }

        /* Bottom price bar: old price, price, period, compare and select plan buttons */
        ConstraintLayout(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
                .background(Paper)
                .constrainAs(bottomBarRef) {
                    top.linkTo(termsRef.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    if (showSpeakFooter) bottom.linkTo(footerRef.top) else bottom.linkTo(parent.bottom)
                }
        )
        {
            val (oldPriceRef, priceRef, periodRef, compareRef, selectPlanRef) = createRefs()

            if (oldPrice != null) {
                Text(
                    text = oldPrice,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkMuted,
                    textDecoration = TextDecoration.LineThrough,
                    modifier = Modifier.constrainAs(oldPriceRef) {
                        start.linkTo(parent.start, margin = 52.dp)
                        baseline.linkTo(priceRef.baseline)
                    }
                )
            }

            Text(
                text = price,
                style = MaterialTheme.typography.displayMedium,
                color = BrandRed,
                modifier = Modifier.constrainAs(priceRef) {
                    if (oldPrice != null) {
                        start.linkTo(oldPriceRef.end, margin = 12.dp)
                    } else {
                        start.linkTo(parent.start, margin = 52.dp)
                    }
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
            )

            Text(
                text = periodLabel(period),
                style = MaterialTheme.typography.bodyLarge,
                color = InkMuted,
                modifier = Modifier.constrainAs(periodRef) {
                    start.linkTo(priceRef.end, margin = 12.dp)
                    baseline.linkTo(priceRef.baseline)
                }
            )

            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                ),
                onClick = onCompareClick,
                modifier = Modifier
//                    .height(76.dp)
                    .clip(PillShape)
//                    .background(Color.White)
                    .border(1.dp, LineLight, PillShape)
//                    .clickable(onClick = onCompareClick)
//                    .padding(horizontal = 32.dp)
                    .constrainAs(compareRef) {
                        if (showSelectPlanButton) {
                            end.linkTo(selectPlanRef.start, margin = 16.dp)
                        } else {
                            end.linkTo(parent.end, margin = 24.dp)
                        }
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            ) {
                Row(
                    modifier = Modifier
                        .padding(
                            horizontal = 32.dp,
                            vertical = 30.dp

                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ){
                    Icon(painter = painterResource(R.drawable.ic_compare), contentDescription = null, tint = Ink, modifier = Modifier.size(24.dp))
                    Text(stringResource(R.string.plan_compare), style = MaterialTheme.typography.titleMedium, color = Ink)
                }
            }

            /* Select plan button (optional) */
            if (showSelectPlanButton) {
                Button(
                    onClick = onSelectPlanClick,
                    modifier = Modifier
//                        .height(76.dp)
                        .shadow(16.dp, PillShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
                        .clip(PillShape)
                        .background(BrandRed)
//                        .clickable(onClick = onSelectPlanClick)
//                        .padding(horizontal = 40.dp)
                        .constrainAs(selectPlanRef) {
                            end.linkTo(parent.end, margin = 24.dp)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(
                                horizontal = 40.dp,
                                vertical = 30.5.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ){

                        Text(selectLabel ?: stringResource(R.string.plan_select_plan), style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        /* Ooredoo Sheet Footer */

        /* Ooredoo Sheet Footer */

        /* Ooredoo Sheet Footer */
        if (showSpeakFooter) {

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .background(Paper)
                    .fillMaxWidth()
                    .border(
                        2.dp, color = Paper
                    )
                    .padding(vertical = 24.dp)
                    .constrainAs(footerRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(bottomBarRef.bottom)
                }
            ) {
                OoredooSheetFooter(
                    modifier = Modifier.fillMaxWidth(0.5f),
                    isListening = isListening,
                    botStatus = botStatus,
                    audioLevel = audioLevel,
                    onStopClick = onStopClick,
                    onClick = onSpeakClick
                )
            }

//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .background(Paper)
//                    .constrainAs(footerRef) {
//                        start.linkTo(parent.start)
//                        end.linkTo(parent.end)
//                        top.linkTo(bottomBarRef.bottom)
//                    }
//            ) {
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(1.dp)
//                        .background(LineLight)
//                )
//
//            }
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFF6F4F3,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun OoredooBottomSheetPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        // FIXME: replace Home placeholders below with the real icons (data, call, WhatsApp, #, globe, Urban Point, % and speed)
        val placeholder = Icons.Default.Home
        PlanDetailsContent(
            category = "Shahry+ plans",
            title = "Shahry+ Go",
            tabs = listOf("Plan details", "International minutes", "Benefits"),
            selectedTabIndex = 0,
            features = listOf(
                SheetFeature("15 GB", "Local data", placeholder),
                SheetFeature("500", "Local mins & SMS", placeholder),
                SheetFeature("Unlimited", "WhatsApp data", placeholder),
                SheetFeature("Discount on Special Number", "up to 1,000 QR", placeholder),
                SheetFeature("Up to 300", "International mins & SMS", placeholder),
                SheetFeature("Urban Point", "subscription", placeholder)
            ),
            terms = listOf(
                SheetTerm("Enjoy QR10 off for the first 4 months, then pay QR140.", placeholder),
                SheetTerm(
                    "Gives 15 GB of local data at full speed. After consuming 100% of allowances given, " +
                        "speed will be throttled to 128Kbps and the customer can still enjoy unlimited " +
                        "access to the internet at the throttled speed.",
                    placeholder
                )
            ),
            price = "QR 130",
            modifier = Modifier.width(928.dp)
        )
    }
}
