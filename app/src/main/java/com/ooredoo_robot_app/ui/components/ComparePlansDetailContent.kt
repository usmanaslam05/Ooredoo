package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.constraintlayout.compose.Visibility
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.Paper
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/** Plan shown in a column header of the comparison table. */
data class CompareColumn(
    val label: String,      // "Current", "Qatarna+"
    val name: String,
    val price: String,
    val oldPrice: String? = null
)

/** How a table cell is drawn. */
enum class CompareValueType { Normal, NotIncluded, Highlight }

data class CompareValue(
    val text: String,
    val type: CompareValueType = CompareValueType.Normal
)

/** One table row: a label and the value of each plan. */
data class CompareRow(
    val label: String,
    val first: CompareValue,
    val second: CompareValue
)

/** Comparison result of two plans: obot insight, side by side table and a close button. */
@Composable
fun ComparePlansDetailsContent(
    title: String,
    // null hides the banner
    insight: String?,
    firstPlan: CompareColumn,
    secondPlan: CompareColumn,
    rows: List<CompareRow>,
    modifier: Modifier = Modifier,
    onCloseClick: () -> Unit = {}
) {
    ConstraintLayout(
        modifier = modifier
            .background(Color.White)
            .padding(bottom = 24.dp)
    ) {
        val (categoryRef, titleRef, closeRef, insightRef, tableRef, countRef, closeComparisonRef, switchRef) = createRefs()
        var showDifferencesOnly by remember { mutableStateOf(false) }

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
            text = title,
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
                    top.linkTo(categoryRef.top)
                    end.linkTo(parent.end, margin = 56.dp)
                    bottom.linkTo(categoryRef.bottom)
                }
        ) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_close), tint = Ink, modifier = Modifier.size(32.dp))
        }

        /* Obot insight */
        InsightBanner(
            text = insight.orEmpty(),
            modifier = Modifier.constrainAs(insightRef) {
                visibility = if (insight == null) Visibility.Gone else Visibility.Visible
                top.linkTo(titleRef.bottom, margin = 28.dp)
                start.linkTo(categoryRef.start)
                end.linkTo(closeRef.end)
                width = Dimension.fillToConstraints
            }
        )

        Row(
            modifier = Modifier.constrainAs(
                switchRef
            ){
                start.linkTo(insightRef.start)
                top.linkTo(insightRef.bottom, margin = 32.dp)
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ){
            Switch(
                checked = showDifferencesOnly,
                onCheckedChange = { showDifferencesOnly = it },
            )

            Text(stringResource(R.string.compare_show_differences))

        }



        /* Comparison table */
        CompareTable(
            firstPlan = firstPlan,
            secondPlan = secondPlan,
            rows = if (showDifferencesOnly) rows.filter { it.first != it.second } else rows,
            modifier = Modifier.constrainAs(tableRef) {
                top.linkTo(switchRef.bottom, margin = 32.dp)
                start.linkTo(categoryRef.start)
                end.linkTo(closeRef.end)
                width = Dimension.fillToConstraints
            }
        )

        /* Footer */
        Text(
            text = stringResource(R.string.compare_two_compared),
            style = MaterialTheme.typography.titleLarge,
            color = InkMuted,
            modifier = Modifier.constrainAs(countRef) {
                start.linkTo(categoryRef.start)
                top.linkTo(closeComparisonRef.top)
                bottom.linkTo(closeComparisonRef.bottom)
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
                .clickable(onClick = onCloseClick)
                .padding(horizontal = 64.dp)
                .constrainAs(closeComparisonRef) {
                    top.linkTo(tableRef.bottom, margin = 40.dp)
                    end.linkTo(closeRef.end)
                    bottom.linkTo(parent.bottom)
                }
        ) {
            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            Text(
                text = stringResource(R.string.compare_close),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
        }
    }
}

/** Grey rounded banner with the obot face and a short text. */
@Composable
private fun InsightBanner(text: String, modifier: Modifier = Modifier) {
    ConstraintLayout(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Paper)
            .padding(horizontal = 28.dp, vertical = 24.dp)
    ) {
        val (iconRef, textRef) = createRefs()

//        Image(
//            painter = painterResource(R.drawable.ic_obot),
//            contentDescription = null,
//            modifier = Modifier
//                .size(56.dp)
//                .constrainAs(iconRef) {
//                    start.linkTo(parent.start)
//                    top.linkTo(parent.top)
//                    bottom.linkTo(parent.bottom)
//                }
//        )

        val screenWidthDp = LocalConfiguration.current.screenWidthDp.toFloat()
        val scale = screenWidthDp / 1080f

        ObotIcon(
            modifier = Modifier
                .size(56.dp * scale)
                .constrainAs(iconRef) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )

        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = Ink,
            modifier = Modifier.constrainAs(textRef) {
                start.linkTo(iconRef.end, margin = 20.dp)
                end.linkTo(parent.end)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                width = Dimension.fillToConstraints
            }
        )
    }
}

/** Header (plan names and prices) + rows. Every row uses the same two column guidelines. */
@Composable
private fun CompareTable(
    firstPlan: CompareColumn,
    secondPlan: CompareColumn,
    rows: List<CompareRow>,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(32.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .border(1.dp, LineLight, shape)
    ) {
        TableHeader(firstPlan, secondPlan)
        rows.forEach { row ->
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(LineLight))
            TableRow(row)
        }
    }
}

@Composable
private fun TableHeader(firstPlan: CompareColumn, secondPlan: CompareColumn) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .padding(vertical = 28.dp)
    ) {
        val firstStart = createGuidelineFromStart(0.31f)
        val secondStart = createGuidelineFromStart(0.65f)
        val first = createRef()
        val second = createRef()

        PlanColumnHeader(
            column = firstPlan,
            modifier = Modifier.constrainAs(first) {
                start.linkTo(firstStart)
                end.linkTo(secondStart, margin = 8.dp)
                top.linkTo(parent.top)
                width = Dimension.fillToConstraints
            }
        )
        PlanColumnHeader(
            column = secondPlan,
            modifier = Modifier.constrainAs(second) {
                start.linkTo(secondStart)
                end.linkTo(parent.end, margin = 8.dp)
                top.linkTo(parent.top)
                width = Dimension.fillToConstraints
            }
        )
    }
}

@Composable
private fun PlanColumnHeader(column: CompareColumn, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = column.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = BrandRed
        )
        Text(
            text = column.name,
            style = MaterialTheme.typography.headlineSmall,
            color = Ink
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = column.price,
                style = MaterialTheme.typography.headlineLarge,
                color = BrandRed
            )
            Text(
                text = " ${stringResource(R.string.per_month)}",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
            )
        }
        if (column.oldPrice != null) {
            Text(
                text = column.oldPrice,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                textDecoration = TextDecoration.LineThrough
            )
        }
    }
}

@Composable
private fun TableRow(row: CompareRow) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 30.dp)
    ) {
        val firstStart = createGuidelineFromStart(0.31f)
        val secondStart = createGuidelineFromStart(0.65f)
        val (labelRef, firstRef, secondRef) = createRefs()

        Text(
            text = row.label,
            style = MaterialTheme.typography.titleSmall,
            color = InkMuted,
            modifier = Modifier.constrainAs(labelRef) {
                start.linkTo(parent.start, margin = 28.dp)
                end.linkTo(firstStart, margin = 8.dp)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                width = Dimension.fillToConstraints
            }
        )

        ValueText(
            value = row.first,
            modifier = Modifier.constrainAs(firstRef) {
                start.linkTo(firstStart)
                end.linkTo(secondStart, margin = 8.dp)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                width = Dimension.fillToConstraints
            }
        )

        ValueText(
            value = row.second,
            modifier = Modifier.constrainAs(secondRef) {
                start.linkTo(secondStart)
                end.linkTo(parent.end, margin = 8.dp)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                width = Dimension.fillToConstraints
            }
        )
    }
}

@Composable
private fun ValueText(value: CompareValue, modifier: Modifier = Modifier) {
    when (value.type) {
        CompareValueType.Normal -> Text(
            text = value.text,
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            modifier = modifier
        )
        CompareValueType.NotIncluded -> Text(
            text = "–  ${value.text}",
            style = MaterialTheme.typography.titleSmall,
            color = InkMuted,
            modifier = modifier
        )
        CompareValueType.Highlight -> Text(
            text = "↑ ${value.text}",
            style = MaterialTheme.typography.titleMedium,
            color = BrandRed,
            modifier = modifier
        )
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun ComparePlansDetailsContentPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ComparePlansDetailsContent(
            title = "Qatarna+ Pro vs Platinum",
            insight = "Qatarna+ Platinum gives you more data and unlimited social apps for " +
                "international locations other than Qatar but it is almost 4x more expensive.",
            firstPlan = CompareColumn("Current", "Qatarna+ Pro", "QR 165", "QR 365"),
            secondPlan = CompareColumn("Qatarna+", "Qatarna+ Platinum", "QR 750", "QR 890"),
            rows = listOf(
                CompareRow("Local data", CompareValue("Unlimited"), CompareValue("Unlimited")),
                CompareRow("Local mins & SMS", CompareValue("Unlimited in"), CompareValue("Unlimited")),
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
            modifier = Modifier.fillMaxWidth()
        )
    }
}
