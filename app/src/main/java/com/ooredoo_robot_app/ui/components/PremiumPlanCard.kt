package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.Gold
import com.ooredoo_robot_app.core.design_system.theme.GoldDark
import com.ooredoo_robot_app.core.design_system.theme.GoldLight
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.NightSurface
import com.ooredoo_robot_app.core.design_system.theme.NightMuted
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.PremiumDark
import com.ooredoo_robot_app.core.design_system.theme.PremiumGlow
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * Dark gold "VIP" plan card (same content as [PlanCard]).
 * [features] are shown one per line.
 */
@Composable
fun PremiumPlanCard(
    category: String,
    name: String,
    price: String,
    features: List<String>,
    modifier: Modifier = Modifier,
    period: String = "/month",
    onViewPlanClick: () -> Unit = {},
    onQrClick: () -> Unit = {}
) {
    val shape = MaterialTheme.shapes.extraLarge
    val goldBrush = Brush.horizontalGradient(listOf(GoldLight, GoldDark))

    ConstraintLayout(
        modifier = modifier
            .clip(shape)
            // dark card with a warm glow in the top right corner
            .background(
                Brush.linearGradient(
                    0f to PremiumDark,
                    0.6f to PremiumDark,
                    1f to PremiumGlow,
                    start = Offset(0f, Float.POSITIVE_INFINITY),   // bottom left
                    end = Offset(Float.POSITIVE_INFINITY, 0f)      // top right
                )
            )
            .border(1.5.dp, Gold.copy(alpha = 0.7f), shape)
            .padding(28.dp)
    ) {
        val (categoryIconRef, categoryRef, nameRef, priceRef, periodRef, featuresRef, viewPlanRef, qrRef) = createRefs()

        // FIXME: replace Home placeholder with the crown icon from Figma
        Icon(
            imageVector = Icons.Default.Home,
            contentDescription = null,
            tint = Gold,
            modifier = Modifier
                .size(24.dp)
                .constrainAs(categoryIconRef) {
                    start.linkTo(parent.start)
                    top.linkTo(categoryRef.top)
                    bottom.linkTo(categoryRef.bottom)
                }
        )

        Text(
            text = category.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = Gold,
            modifier = Modifier.constrainAs(categoryRef) {
                top.linkTo(parent.top)
                start.linkTo(categoryIconRef.end, margin = 10.dp)
            }
        )

        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            modifier = Modifier.constrainAs(nameRef) {
                top.linkTo(categoryRef.bottom, margin = 12.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        // price is painted with the gold gradient
        Text(
            text = price,
            style = MaterialTheme.typography.displayMedium.copy(brush = goldBrush),
            modifier = Modifier.constrainAs(priceRef) {
                top.linkTo(nameRef.bottom, margin = 12.dp)
                start.linkTo(parent.start)
            }
        )

        Text(
            text = period,
            style = MaterialTheme.typography.bodyMedium,
            color = NightMuted,
            modifier = Modifier.constrainAs(periodRef) {
                start.linkTo(priceRef.end, margin = 8.dp)
                baseline.linkTo(priceRef.baseline)
            }
        )

        // FIXME: add the faint crown watermark behind the features (image from Figma)
        Text(
            text = features.joinToString("\n"),
            style = MaterialTheme.typography.bodyLarge,
            color = NightMuted,
            modifier = Modifier.constrainAs(featuresRef) {
                top.linkTo(priceRef.bottom, margin = 20.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        /* View plan: gold gradient pill with a soft glow */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(72.dp)
                .shadow(16.dp, PillShape, ambientColor = Gold.copy(alpha = 0.4f), spotColor = Gold.copy(alpha = 0.4f))
                .clip(PillShape)
                .background(goldBrush)
                .clickable(onClick = onViewPlanClick)
                .padding(horizontal = 32.dp)
                .constrainAs(viewPlanRef) {
                    top.linkTo(featuresRef.bottom, margin = 24.dp)
                    start.linkTo(parent.start)
                    bottom.linkTo(parent.bottom)
                    // keep the buttons at the bottom when the card is taller than its content
                    verticalBias = 1f
                }
        ) {
            Text(
                text = "View plan",
                style = MaterialTheme.typography.titleMedium,
                color = Ink
            )
        }

        /* QR button: dark circle with a gold border */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundShape)
                .background(NightSurface)
                .border(1.dp, Gold.copy(alpha = 0.7f), RoundShape)
                .clickable(onClick = onQrClick)
                .constrainAs(qrRef) {
                    start.linkTo(viewPlanRef.end, margin = 12.dp)
                    top.linkTo(viewPlanRef.top)
                    bottom.linkTo(viewPlanRef.bottom)
                }
        ) {
            // FIXME: replace Home placeholder with the QR code icon from Figma
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Show QR code",
                tint = Gold,
                modifier = Modifier.size(32.dp)
            )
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
fun PremiumPlanCardPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        PremiumPlanCard(
            category = "Al Nokhba · VIP",
            name = "Qatarna+ Al Nokhba",
            price = "QR 1,200",
            features = listOf(
                "Unlimited data in 33 countries",
                "Unlimited mins & SMS",
                "200 GB roaming data"
            ),
//            modifier = Modifier
//                .padding(24.dp)
//                .width(340.dp)
//                .height(520.dp)
        )
    }
}
