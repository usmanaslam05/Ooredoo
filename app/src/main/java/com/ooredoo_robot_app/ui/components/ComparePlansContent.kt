package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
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

/**
 * One selectable plan in the compare list.
 * [isCurrent] = the plan being compared from: shown with a lock, always selected.
 */
data class ComparePlanOption(
    val name: String,
    val summary: String,
    val price: String,
    val isSelected: Boolean = false,
    val isCurrent: Boolean = false,
    val features: List<String> = emptyList(),
    val id: String = name,
    val category: String = ""
)

/** "Compare with..." sheet content: pick up to 2 plans to compare with the current one. */
@Composable
fun ComparePlansContent(
    planName: String,
    tabs: List<String>,
    selectedTabIndex: Int,
    plans: List<ComparePlanOption>,
    modifier: Modifier = Modifier,
    totalSelectedCount: Int? = null,
    onTabClick: (Int) -> Unit = {},
    onPlanClick: (Int) -> Unit = {},
    onCloseClick: () -> Unit = {},
    onCompareClick: () -> Unit = {}
) {
    val selectedCount = totalSelectedCount ?: plans.count { it.isSelected || it.isCurrent }

    ConstraintLayout(
        modifier = modifier
            .background(Color.White)
            .padding(bottom = 24.dp)
    ) {
        val (categoryRef, titleRef, closeRef, subtitleRef, tabsRef) = createRefs()
        val (listRef, countRef, compareRef) = createRefs()

        Text(
            text = stringResource(R.string.compare_plans_label),
            style = MaterialTheme.typography.labelMedium,
            color = BrandRed,
            modifier = Modifier.constrainAs(categoryRef) {
                top.linkTo(parent.top, margin = 40.dp)
                start.linkTo(parent.start, margin = 56.dp)
            }
        )

        Text(
            text = stringResource(R.string.compare_with),
            style = MaterialTheme.typography.displayMedium,
            color = Ink,
            modifier = Modifier.constrainAs(titleRef) {
                top.linkTo(categoryRef.bottom, margin = 4.dp)
                start.linkTo(categoryRef.start)
            }
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(84.dp)
                .clip(RoundShape)
                .background(Paper)
                .clickable(onClick = onCloseClick)
                .constrainAs(closeRef) {
                    top.linkTo(parent.top, margin = 40.dp)
                    end.linkTo(parent.end, margin = 56.dp)
                }
        ) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_close), tint = Ink, modifier = Modifier.size(32.dp))
        }

        Text(
            text = stringResource(R.string.compare_pick_up_to_two, planName),
            style = MaterialTheme.typography.titleLarge,
            color = InkMuted,
            modifier = Modifier.constrainAs(subtitleRef) {
                top.linkTo(titleRef.bottom, margin = 8.dp)
                start.linkTo(categoryRef.start)
            }
        )

        /* Tabs */
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.constrainAs(tabsRef) {
                top.linkTo(subtitleRef.bottom, margin = 28.dp)
                start.linkTo(categoryRef.start)
            }
        ) {
            tabs.forEachIndexed { index, tab ->
                PlanTab(
                    text = tab,
                    isSelected = index == selectedTabIndex,
                    height = 68.dp,
                    horizontalPadding = 32.dp,
                    textStyle = MaterialTheme.typography.titleSmall,
                    onClick = { onTabClick(index) }
                )
            }
        }

        /* Plans list */
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.constrainAs(listRef) {
                top.linkTo(tabsRef.bottom, margin = 32.dp)
                start.linkTo(categoryRef.start)
                end.linkTo(closeRef.end)
                width = Dimension.fillToConstraints
            }
        ) {
            plans.forEachIndexed { index, plan ->
                ComparePlanRow(plan = plan, onClick = { onPlanClick(index) })
            }
        }

        /* Footer */
        Text(
            text = stringResource(R.string.compare_plans_selected, selectedCount),
            style = MaterialTheme.typography.titleLarge,
            color = InkMuted,
            modifier = Modifier.constrainAs(countRef) {
                start.linkTo(categoryRef.start)
                top.linkTo(compareRef.top)
                bottom.linkTo(compareRef.bottom)
            }
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .height(104.dp)
                .shadow(16.dp, PillShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
                .clip(PillShape)
                .background(BrandRed)
                .clickable(onClick = onCompareClick)
                .padding(horizontal = 48.dp)
                .constrainAs(compareRef) {
                    top.linkTo(listRef.bottom, margin = 40.dp)
                    end.linkTo(closeRef.end)
                    bottom.linkTo(parent.bottom)
                }
        ) {
            Icon(painter = painterResource(R.drawable.ic_compare), contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
            Text(
                text = stringResource(R.string.compare_n_plans, selectedCount),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
        }
    }
}

/** A single row: checkbox, name (+ Current badge), summary and price. */
@Composable
private fun ComparePlanRow(
    plan: ComparePlanOption,
    onClick: () -> Unit
) {
    val highlighted = plan.isSelected || plan.isCurrent
    val shape = RoundedCornerShape(32.dp)

    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (highlighted) BrandRedTint.copy(alpha = 0.6f) else Color.White)
            .border(if (highlighted) 2.dp else 1.dp, if (highlighted) BrandRed else LineLight, shape)
            .clickable(enabled = !plan.isCurrent, onClick = onClick)
            .padding(horizontal = 32.dp, vertical = 28.dp)
    ) {
        val (checkRef, nameRef, badgeRef, summaryRef, priceRef, periodRef) = createRefs()

        /* Checkbox: lock for current plan, tick for selected, empty otherwise */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (highlighted) BrandRed else Color.White)
                .border(1.dp, if (highlighted) BrandRed else LineLight, RoundedCornerShape(14.dp))
                .constrainAs(checkRef) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        ) {
            if (plan.isCurrent) {
                Icon(painter = painterResource(R.drawable.ic_lock), contentDescription = stringResource(R.string.compare_current_plan), tint = Color.White, modifier = Modifier.size(28.dp))
            } else if (plan.isSelected) {
                Icon(painter = painterResource(R.drawable.ic_tick), contentDescription = stringResource(R.string.common_selected), tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }

        Text(
            text = plan.name,
            style = MaterialTheme.typography.headlineSmall,
            color = Ink,
            modifier = Modifier.constrainAs(nameRef) {
                start.linkTo(checkRef.end, margin = 24.dp)
                top.linkTo(parent.top)
            }
        )

        if (plan.isCurrent) {
            Text(
                text = stringResource(R.string.compare_current),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier
                    .clip(PillShape)
                    .background(Ink)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .constrainAs(badgeRef) {
                        start.linkTo(nameRef.end, margin = 12.dp)
                        top.linkTo(nameRef.top)
                        bottom.linkTo(nameRef.bottom)
                    }
            )
        }

        Text(
            text = plan.summary,
            style = MaterialTheme.typography.bodyLarge,
            color = InkMuted,
            modifier = Modifier.constrainAs(summaryRef) {
                start.linkTo(nameRef.start)
                top.linkTo(nameRef.bottom, margin = 4.dp)
                bottom.linkTo(parent.bottom)
                end.linkTo(priceRef.start, margin = 16.dp)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = stringResource(R.string.per_month_short),
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            modifier = Modifier.constrainAs(periodRef) {
                end.linkTo(parent.end)
                baseline.linkTo(priceRef.baseline)
            }
        )

        Text(
            text = plan.price,
            style = MaterialTheme.typography.headlineMedium,
            color = BrandRed,
            modifier = Modifier.constrainAs(priceRef) {
                end.linkTo(periodRef.start, margin = 8.dp)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
            }
        )
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun ComparePlansContentPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ComparePlansContent(
            planName = "Shahry+ Super",
            tabs = listOf("Suggested", "Shahry+", "Qatarna+", "Family", "Data SIM"),
            selectedTabIndex = 0,
            plans = listOf(
                ComparePlanOption("Qatarna+ Pro", "Unlimited GB · Unlimited local mins", "QR 280", isCurrent = true),
                ComparePlanOption("Qatarna+ Premium", "Unlimited GB in Qatar & GCC · Unlimited mins & SMS", "QR 405"),
                ComparePlanOption("Qatarna+ Platinum", "Unlimited data in 33 countries · Unlimited mins & SMS", "QR 750", isSelected = true),
                ComparePlanOption("Data SIM+ Platinum", "Unlimited data in Qatar & GCC", "QR 550"),
                ComparePlanOption("Qatarna+ Al Nokhba", "Unlimited GB in Qatar & GCC · Unlimited mins & SMS", "QR 1,200")
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
