package com.ooredoo_robot_app.ui.components

import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.Gold
import com.ooredoo_robot_app.core.design_system.theme.GoldDark
import com.ooredoo_robot_app.core.design_system.theme.GoldLight
import com.ooredoo_robot_app.core.design_system.theme.GoldMedium
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.NightSurface
import com.ooredoo_robot_app.core.design_system.theme.NightMuted
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.PremiumDark
import com.ooredoo_robot_app.core.design_system.theme.PremiumGlow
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
    period: String = "/month", // see periodLabel
    onViewPlanClick: () -> Unit = {},
    onQrClick: () -> Unit = {},
    isSelected: Boolean = false       // thicker red border + check mark
) {
    val goldBrush = Brush.horizontalGradient(listOf(GoldLight, GoldMedium, GoldDark))


    ConstraintLayout(
        modifier = Modifier.wrapContentSize()
    ) {
        val (
            recommendedTagConstraint,
            premiumPlanCardContentConstraint
        ) = createRefs()

        RecommendedTag(
            modifier = Modifier
                // the card padding (28.dp) pushes the content down, so lift the tag back onto the border,
                // plus 12.dp so it sits a little above the border instead of centred on it
//                    .offset(y = (-28).dp)
                // elevation: soft shadow so the tag floats above the card border
//                    .shadow(8.dp, PillShape)
                .alpha(if (false) 1f else 0f)
                .constrainAs(recommendedTagConstraint) {
                    end.linkTo(premiumPlanCardContentConstraint.end, margin = 20.dp)
                    top.linkTo(premiumPlanCardContentConstraint.top)
                    bottom.linkTo(premiumPlanCardContentConstraint.top)
                }
                .zIndex(0f)
        )


        ConstraintLayout(
            modifier = modifier
                .constrainAs(premiumPlanCardContentConstraint){
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
                .fillMaxSize()
                // no clip(): the recommended tag overlaps the top border, outside the card bounds
                .background(
                    Brush.linearGradient(
                        0f to PremiumDark,
                        0.6f to PremiumDark,
                        1f to PremiumGlow,
                        start = Offset(0f, Float.POSITIVE_INFINITY),
                        end = Offset(Float.POSITIVE_INFINITY, 0f)
                    ),
                    shape = OoredooShapes.extraLarge
                )
                .border(
                    if (isSelected) 3.dp else 1.5.dp,
                    if (isSelected) BrandRedBright else Gold.copy(alpha = 0.7f),
                    OoredooShapes.extraLarge
                )
                .padding(28.dp)
                .zIndex(1f)
        )
        {
            val (categoryIconRef, categoryRef, nameRef, priceRef, featuresRef, viewPlanRef, qrRef) = createRefs()

            if (isSelected) {
                val tickIconRef = createRef()
                Icon(
                    modifier = Modifier
                        .size(OoredooTheme.sizes.iconSm)
                        .constrainAs(tickIconRef) {
                            end.linkTo(parent.end)
                            top.linkTo(parent.top)
                        },
                    painter = painterResource(com.ooredoo_robot_app.R.drawable.ic_check_blue),
                    contentDescription = null,
                    tint = Color.Unspecified
                )
            }

            /* Recommended tag: centred on the top border, aligned to the right content edge */
//        if (false) {
//            RecommendedTag(
//                modifier = Modifier
//                    // the card padding (28.dp) pushes the content down, so lift the tag back onto the border,
//                    // plus 12.dp so it sits a little above the border instead of centred on it
////                    .offset(y = (-28).dp)
//                    // elevation: soft shadow so the tag floats above the card border
//                    .shadow(8.dp, PillShape)
//                    .constrainAs(recommendedTagConstraint) {
//                        end.linkTo(parent.end, margin = 20.dp)
//                        top.linkTo(parent.top)
//                        bottom.linkTo(parent.top)
//                    }
//            )
//        }

//        if(false){
//            Icon(
//                modifier = Modifier.size(OoredooTheme.sizes.iconSm)
//                    .constrainAs(tickIconConstraint){
//                        end.linkTo(parent.end, margin = 28.dp)
//                        top.linkTo(parent.top, margin = 28.dp)
//                    },
//                painter = painterResource(com.ooredoo_robot_app.R.drawable.ic_selected_check),
//                contentDescription = "",
//                tint = Color.Unspecified
//            )
//        }


            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier
                    .size(24.dp)
                    .constrainAs(categoryIconRef) {
                        start.linkTo(parent.start)
                        top.linkTo(categoryRef.top)
                    }
            )

            Text(
                text = category.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = Gold,
                modifier = Modifier.constrainAs(categoryRef) {
                    top.linkTo(parent.top)
                    start.linkTo(categoryIconRef.end, margin = OoredooTheme.spacing.xs)
                }
            )

            Text(
                text = name,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                modifier = Modifier.constrainAs(nameRef) {
                    top.linkTo(categoryRef.bottom, margin = OoredooTheme.spacing.lg)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
            )

            BoxWithConstraints(
                modifier = Modifier.constrainAs(priceRef) {
                    top.linkTo(nameRef.bottom, margin = OoredooTheme.spacing.lg)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
            ) {
                val compactPriceStyle = when {
                    maxWidth < 180.dp -> MaterialTheme.typography.titleLarge
                    maxWidth < 240.dp -> MaterialTheme.typography.headlineSmall
                    else -> MaterialTheme.typography.displaySmall
                }
                val compactPeriod = maxWidth < 240.dp

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = price,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            brush = goldBrush
                        ),
                        maxLines = 1,
                        softWrap = false,
//                    overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .alignByBaseline()
                    )
                    Spacer(Modifier.width(OoredooTheme.spacing.xs))
                    Text(
                        text = periodLabel(period),
                        style = if (compactPeriod) {
                            MaterialTheme.typography.labelSmall
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = NightMuted,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.alignByBaseline()
                    )
                }
            }

            Text(
                text = features.joinToString("\n"),
                style = MaterialTheme.typography.bodyLarge,
                color = NightMuted,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.constrainAs(featuresRef) {
                    top.linkTo(priceRef.bottom, margin = OoredooTheme.spacing.lg)
                    bottom.linkTo(viewPlanRef.top, margin = OoredooTheme.spacing.lg)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
            )

            Button(
                onClick = onViewPlanClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .clip(PillShape)
                    .background(goldBrush)
                    .shadow(
                        elevation = 14.dp,
                        shape = OoredooShapes.small,
                        ambientColor = Color(0x4DD9B66C),
                        spotColor = Color(0x4DD9B66C)
                    )
                    .wrapContentSize()
                    .height(72.dp)
                    .constrainAs(viewPlanRef){
                        start.linkTo(parent.start)
                        top.linkTo(featuresRef.bottom, margin = OoredooTheme.spacing.xl)
                        bottom.linkTo(parent.bottom)
                        verticalBias = 1f
                    }
            ) {
                Text(
//                modifier = Modifier.padding(vertical = OoredooTheme.spacing.sm, horizontal = OoredooTheme.spacing.sm),
                    text = stringResource(R.string.plan_view_plan),
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink
                )
            }

            IconButton(
                onClick = onQrClick,
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color(0x14FFFFFF))
                    .border(
                        width = 1.5.dp,
                        color = Color(0xB2D9B66C),
                        shape = CircleShape
                    )
                    .constrainAs(qrRef) {
                        end.linkTo(parent.end)
                        start.linkTo(
                            viewPlanRef.end,
                            margin = OoredooTheme.spacing.lg
                        )
                        top.linkTo(viewPlanRef.top)
                        bottom.linkTo(viewPlanRef.bottom)
                    }
            ) {
                Icon(
                    painter = painterResource(com.ooredoo_robot_app.R.drawable.ic_qr_1),
                    contentDescription = stringResource(R.string.common_show_qr),
                    tint = Gold,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }


    /* Same layout as Plan Card */

    /* Premium Plan Card */
//    ConstraintLayout(
//        modifier = modifier
//            .fillMaxSize()
////            .clip(OoredooShapes.large)
////            // dark card with a warm glow in the top right corner
//            .background(
//                Brush.linearGradient(
//                    0f to PremiumDark,
//                    0.6f to PremiumDark,
//                    1f to PremiumGlow,
//                    start = Offset(0f, Float.POSITIVE_INFINITY),   // bottom left
//                    end = Offset(Float.POSITIVE_INFINITY, 0f)      // top right
//                ),
//                shape = OoredooShapes.extraLarge
//            )
////            .border(1.5.dp, Gold.copy(alpha = 0.7f), shape)
//            .padding(OoredooTheme.spacing.lg)
//    )
//    {
//        val (categoryIconRef, categoryRef, nameRef, priceRef, periodRef, featuresRef, viewPlanRef, qrRef) = createRefs()
//
//        // FIXME: replace Home placeholder with the crown icon from Figma
//        Icon(
//            imageVector = Icons.Default.Home,
//            contentDescription = null,
//            tint = Gold,
//            modifier = Modifier
////                .size(24.dp)
//                .constrainAs(categoryIconRef) {
//                    start.linkTo(parent.start)
//                    top.linkTo(categoryRef.top)
////                    bottom.linkTo(categoryRef.bottom)
//                }
//        )
//
//        Text(
//            text = category.uppercase(),
//            style = MaterialTheme.typography.labelMedium,
//            color = Gold,
//            modifier = Modifier.constrainAs(categoryRef) {
//                top.linkTo(parent.top)
//                start.linkTo(categoryIconRef.end, margin = OoredooTheme.spacing.xs)
//            }
//        )
//
//        Text(
//            text = name,
//            style = MaterialTheme.typography.headlineMedium,
//            color = Color.White,
//            modifier = Modifier.constrainAs(nameRef) {
//                top.linkTo(categoryRef.bottom, margin = OoredooTheme.spacing.sm)
//                start.linkTo(parent.start)
//                end.linkTo(parent.end)
//                width = Dimension.fillToConstraints
//            }
//        )
//
//        // price is painted with the gold gradient
//        Text(
//            text = price,
//            style = MaterialTheme.typography.displaySmall.copy(brush = goldBrush),
//            modifier = Modifier.constrainAs(priceRef) {
//                top.linkTo(nameRef.bottom, margin = OoredooTheme.spacing.sm)
//                start.linkTo(parent.start)
//            }
//        )
//
//        Text(
//            text = period,
//            style = MaterialTheme.typography.bodyMedium,
//            color = NightMuted,
//            modifier = Modifier.constrainAs(periodRef) {
//                start.linkTo(priceRef.end)
//                end.linkTo(parent.end)
//                width = Dimension.fillToConstraints
//                baseline.linkTo(priceRef.baseline)
//            }
//        )
//
//        // FIXME: add the faint crown watermark behind the features (image from Figma)
//        Text(
//            text = features.joinToString("\n"),
//            style = MaterialTheme.typography.bodyLarge,
//            color = NightMuted,
//            maxLines = 5,
//            overflow = TextOverflow.Ellipsis,
//            modifier = Modifier.constrainAs(featuresRef) {
//                top.linkTo(priceRef.bottom, margin = OoredooTheme.spacing.lg)
//                start.linkTo(parent.start)
//                end.linkTo(parent.end)
//                bottom.linkTo(viewPlanRef.top, margin = OoredooTheme.spacing.lg)
//                width = Dimension.fillToConstraints
//                height = Dimension.fillToConstraints
//            }
//        )
//
//        /* View plan: gold gradient pill with a soft glow */
//        Button(
//            onClick = onViewPlanClick,
//            colors = ButtonDefaults.buttonColors(
//                containerColor = Color.Transparent
//            ),
////            contentAlignment = Alignment.Center,
//            modifier = Modifier
////                .height(72.dp)
////                .shadow(16.dp, PillShape, ambientColor = Gold.copy(alpha = 0.4f), spotColor = Gold.copy(alpha = 0.4f))
//                .clip(PillShape)
//                .background(goldBrush)
//                .shadow(
//                    elevation = 14.dp,
//                    shape = OoredooShapes.small,
//                    ambientColor = Color(0x4DD9B66C),
//                    spotColor = Color(0x4DD9B66C)
//                )
////                .clickable(onClick = onViewPlanClick)
////                .padding(horizontal = 32.dp)
//                .constrainAs(viewPlanRef) {
//                    top.linkTo(featuresRef.bottom, margin = OoredooTheme.spacing.xl)
//                    start.linkTo(parent.start)
//                    bottom.linkTo(parent.bottom)
//                    verticalBias = 1f
//                }
//        ) {
//            Text(
//                modifier = Modifier.padding(vertical = OoredooTheme.spacing.sm, horizontal = 19.dp),
//                text = "View plan",
//                style = MaterialTheme.typography.titleMedium,
//                color = Ink
//            )
//        }
//
//        /* QR button: dark circle with a gold border */
//        IconButton(
//            onClick = onQrClick,
////            contentAlignment = Alignment.Center,
//            modifier = Modifier
////                .size(72.dp)
//                .clip(RoundShape)
//                .background(NightSurface)
//                .border(1.dp, Gold.copy(alpha = 0.7f), RoundShape)
//                .padding(horizontal = 24.dp, vertical = 22.5.dp)
////                .clickable(onClick = onQrClick)
//                .constrainAs(qrRef) {
//                    start.linkTo(viewPlanRef.end, margin = 10.dp)
//                    end.linkTo(parent.end)
//                    top.linkTo(viewPlanRef.top)
//                    bottom.linkTo(viewPlanRef.bottom)
//                    width = Dimension.fillToConstraints
//                }
//        ) {
//            Icon(
//                painter = painterResource(com.ooredoo_robot_app.R.drawable.ic_qr),
//                contentDescription = "Show QR code",
//                tint = Gold,
//                modifier = Modifier.fillMaxSize()
//            )
//        }
//    }
    /* Premium Plan Card */
}

@Preview(
    showBackground = true,
//    backgroundColor = 0xFFF6F4F3,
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
            modifier = Modifier
                .width(340.dp)
                .aspectRatio(242f / 390f)
        )
    }
}
