package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * Recommended plan card: red border, "Recommended" tag on the top border, category, name,
 * old price (struck through), price, features, "View plan" button and QR button.
 */
@Composable
fun TestComponent(
    modifier: Modifier = Modifier,
    category: String = "Qatarna+",
    name: String = "Qatarna+ Pro",
    oldPrice: String = "QR 365",
    price: String = "QR 280",
    period: String = "/month",
    features: List<String> = listOf(
        "Unlimited data in Qatar",
        "Unlimited mins & SMS",
        "15 GB roaming data"
    ),
    onViewPlanClick: () -> Unit = {},
    onQrClick: () -> Unit = {}
) {
    val padding = 28.dp

    ConstraintLayout(
        modifier = modifier
            // no clip(): the tag sticks out above the card
            .background(Color.White, MaterialTheme.shapes.extraLarge)
            .border(2.dp, BrandRed, MaterialTheme.shapes.extraLarge)
    ) {
        val (tagRef, categoryRef, nameRef, oldPriceRef, priceRef, periodRef,
            featuresRef, viewPlanRef, qrRef) = createRefs()

        /* Recommended tag: centred on the top border, near the right corner */
        RecommendedTag(
            modifier = Modifier
                .zIndex(1f)
                .constrainAs(tagRef) {
                    end.linkTo(parent.end, margin = padding)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.top)
                }
        )

        Text(
            text = category.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = BrandRed,
            modifier = Modifier.constrainAs(categoryRef) {
                start.linkTo(parent.start, margin = padding)
                top.linkTo(parent.top, margin = padding)
            }
        )

        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            color = Ink,
            modifier = Modifier.constrainAs(nameRef) {
                start.linkTo(categoryRef.start)
                top.linkTo(categoryRef.bottom, margin = 8.dp)
            }
        )

        Text(
            text = oldPrice,
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textDecoration = TextDecoration.LineThrough,
            modifier = Modifier.constrainAs(oldPriceRef) {
                start.linkTo(categoryRef.start)
                top.linkTo(nameRef.bottom, margin = 8.dp)
            }
        )

        Text(
            text = price,
            style = MaterialTheme.typography.headlineLarge,
            color = BrandRed,
            modifier = Modifier.constrainAs(priceRef) {
                start.linkTo(categoryRef.start)
                top.linkTo(oldPriceRef.bottom)
            }
        )

        Text(
            text = period,
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            modifier = Modifier.constrainAs(periodRef) {
                start.linkTo(priceRef.end, margin = 8.dp)
                baseline.linkTo(priceRef.baseline)
            }
        )

        Text(
            text = features.joinToString("\n"),
            style = MaterialTheme.typography.bodyLarge,
            color = InkMuted,
            modifier = Modifier.constrainAs(featuresRef) {
                start.linkTo(categoryRef.start)
                end.linkTo(parent.end, margin = padding)
                top.linkTo(priceRef.bottom, margin = 20.dp)
                width = Dimension.fillToConstraints
            }
        )

        // View plan button (red pill with soft red glow), pinned to the bottom of the card
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(72.dp)
                .shadow(16.dp, PillShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
                .clip(PillShape)
                .background(BrandRed)
                .clickable(onClick = onViewPlanClick)
                .padding(horizontal = 32.dp)
                .constrainAs(viewPlanRef) {
                    start.linkTo(categoryRef.start)
                    top.linkTo(featuresRef.bottom, margin = 24.dp)
                    bottom.linkTo(parent.bottom, margin = padding)
                    verticalBias = 1f
                }
        ) {
            Text(
                text = "View plan",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }

        // QR button (white circle with border)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundShape)
                .background(Color.White)
                .border(1.dp, LineLight, RoundShape)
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
                tint = Ink,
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
fun TestComponentPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        TestComponent(
            modifier = Modifier
                .padding(24.dp)
                .width(340.dp)
                .aspectRatio(242f / 390f)
        )
    }
}
