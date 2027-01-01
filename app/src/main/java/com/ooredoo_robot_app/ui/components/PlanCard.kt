package com.ooredoo_robot_app.ui.components

import com.ooredoo_robot_app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen
import com.ooredoo_robot_app.utils.extensions.toQrCode

/**
 * Plan card: category, plan name, price, features, "View plan" button and a QR button.
 * [features] are shown one per line.
 */
@Composable
fun PlanCard(
    category: String,
    name: String,
    price: String,
    features: List<String>,
    qrPlan: String?,
    modifier: Modifier = Modifier,
    period: String = "/month", // see periodLabel
    onViewPlanClick: () -> Unit = {},
    onQrClick: () -> Unit = {},
    isSwitchLayout: Boolean,
    isRecommended: Boolean = false,   // red "Recommended" tag on the top border
    isHighlighted: Boolean = true,   // red border + check mark (selected)
    viewLabel: String? = null,       // replaces "View plan"
)
{
    if(isSwitchLayout){
        ConstraintLayout(
            modifier = modifier
                .fillMaxSize()
                // no clip(): the recommended tag overlaps the top border, outside the card bounds
                .background(Color.White, OoredooShapes.extraLarge)
                .border(2.dp, if(isHighlighted) BrandRedBright else LineLight, MaterialTheme.shapes.extraLarge)
                .padding(
                    start = 28.dp,
                    end = 28.dp,
                    bottom = 28.dp
                ).zIndex(1f)
        )
        {

            val (categoryRef, nameRef, featuresRef, qrRef) = createRefs()

            Text(
                text = category.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = BrandRed,
                modifier = Modifier.constrainAs(categoryRef) {
                    top.linkTo(parent.top, margin = 28.dp)
                    start.linkTo(parent.start)
                }
            )

            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmall,
                color = Ink,
                modifier = Modifier.constrainAs(nameRef) {
                    top.linkTo(categoryRef.bottom, margin = OoredooTheme.spacing.lg)
                    start.linkTo(parent.start)
                }
            )

            Text(
                text = features.joinToString("\n"),
                style = MaterialTheme.typography.bodyLarge,
                color = InkMuted,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.constrainAs(featuresRef) {
                    top.linkTo(nameRef.bottom, margin = OoredooTheme.spacing.lg)
//                    bottom.linkTo(viewPlanRef.top, margin = OoredooTheme.spacing.lg)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
//                    height = Dimension.fillToConstraints
                }
            )

            Box(
                modifier = Modifier
                    .size(width = 135.dp, height = 133.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .border(
                        width = 2.dp,
                        color = Color(0xFFECE7E5),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(8.dp),
                        ambientColor = Color(0x14141414),
                        spotColor = Color(0x14141414)
                    )
                    .padding(28.dp)
                    .constrainAs(qrRef) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        bottom.linkTo(parent.bottom)
                        top.linkTo(featuresRef.bottom)
                    },
                contentAlignment = Alignment.Center
            ) {
                qrPlan?.let { qr ->
                    qr.toQrCode(400)?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    } else {
        /* New Parent to contain recommended tag. */
        ConstraintLayout(
            modifier = Modifier.wrapContentSize()
        )
        {
            val (
                recommendedTagConstraint,
                planCardContentConstraint
            ) = createRefs()

            RecommendedTag(
                modifier = Modifier
                    // the card padding (28.dp) pushes the content down, so lift the tag back onto the border,
                    // plus 12.dp so it sits a little above the border instead of centred on it
//                    .offset(y = (-28).dp)
                    // elevation: soft shadow so the tag floats above the card border
//                    .shadow(8.dp, PillShape)
                    .alpha(if (isRecommended) 1f else 0f)
                    .constrainAs(recommendedTagConstraint) {
                        end.linkTo(planCardContentConstraint.end)
                        top.linkTo(planCardContentConstraint.top)
                        bottom.linkTo(planCardContentConstraint.top)
                    }
                    .zIndex(0f)
            )





            /* Content */
            ConstraintLayout(
                modifier = modifier
                    .constrainAs(planCardContentConstraint){
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .fillMaxSize()
                    // no clip(): the recommended tag overlaps the top border, outside the card bounds
                    .background(Color.White, OoredooShapes.extraLarge)
                    .border(2.dp, if(isHighlighted) BrandRedBright else LineLight, MaterialTheme.shapes.extraLarge)
                    .padding(
                        start = 28.dp,
                        end = 28.dp,
                        bottom = 28.dp
                    ).zIndex(1f)
            )
            {
                val (categoryRef, nameRef, recommendedTagConstraint,priceRef, periodRef, featuresRef, viewPlanRef, qrRef, tickIconConstraint) = createRefs()

                /* Recommended tag: centred on the top border, aligned to the right content edge */
//            if (isRecommended) {
//                RecommendedTag(
//                    modifier = Modifier
//                        // the card padding (28.dp) pushes the content down, so lift the tag back onto the border,
//                        // plus 12.dp so it sits a little above the border instead of centred on it
////                    .offset(y = (-28).dp)
//                        // elevation: soft shadow so the tag floats above the card border
//                        .shadow(8.dp, PillShape)
//                        .constrainAs(recommendedTagConstraint) {
//                            end.linkTo(parent.end, margin = 20.dp)
//                            top.linkTo(parent.top)
//                            bottom.linkTo(parent.top)
//                        }
//                        .zIndex(1f)
//                )
//            }

                if(isHighlighted){
                    Icon(
                        modifier = Modifier.size(OoredooTheme.sizes.iconSm)
                            .constrainAs(tickIconConstraint){
                                end.linkTo(parent.end, margin = 28.dp)
                                top.linkTo(parent.top, margin = 28.dp)
                            },
                        painter = painterResource(com.ooredoo_robot_app.R.drawable.ic_check_blue),
                        contentDescription = "",
                        tint = Color.Unspecified
                    )
                }


                Text(
                    text = category.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandRed,
                    modifier = Modifier.constrainAs(categoryRef) {
                        top.linkTo(parent.top, margin = 28.dp)
                        start.linkTo(parent.start)
                    }
                )

                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Ink,
                    modifier = Modifier.constrainAs(nameRef) {
                        top.linkTo(categoryRef.bottom, margin = OoredooTheme.spacing.lg)
                        start.linkTo(parent.start)
                    }
                )

                Text(
                    text = price,
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrandRed,
                    modifier = Modifier.constrainAs(priceRef) {
                        top.linkTo(nameRef.bottom, margin = OoredooTheme.spacing.lg)
                        start.linkTo(parent.start)
                    }
                )

                Text(
                    text = periodLabel(period),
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

                // View plan button (red pill with soft red glow)
                Button(
                    onClick = {onViewPlanClick()},
                    modifier = Modifier.wrapContentSize()
                        .height(72.dp)
                        .constrainAs(viewPlanRef){
                            start.linkTo(parent.start)
                            top.linkTo(featuresRef.bottom, margin = OoredooTheme.spacing.xl)
                            bottom.linkTo(parent.bottom)
                            verticalBias = 1f
                        }
//            contentAlignment = Alignment.Center,
//            modifier = Modifier
//                .height(72.dp)
//                .shadow(16.dp, PillShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
//                .clip(PillShape)
//                .background(BrandRed)
//                .clickable(onClick = onViewPlanClick)
//                .padding(horizontal = 12.dp)
//                .constrainAs(viewPlanRef) {
//                    top.linkTo(featuresRef.bottom, margin = 24.dp)
//                    start.linkTo(parent.start, margin = 28.dp)
//                    end.linkTo(qrRef.start, margin = 12.dp)
//                    bottom.linkTo(parent.bottom, margin = 28.dp)
//                    width = Dimension.fillToConstraints
//                    // keep the buttons at the bottom when the card is taller than its content
//                    verticalBias = 1f
//                }
                ) {
                    Text(
                        text = viewLabel ?: stringResource(R.string.plan_view_plan),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                // QR button (white circle with border)
                IconButton(
                    onClick = onQrClick,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(
                            width = 1.5.dp,
                            color = Color(0xFFE2DCDA),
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
                        painter = painterResource(
                            com.ooredoo_robot_app.R.drawable.ic_qr_1
                        ),
                        contentDescription = stringResource(R.string.common_show_qr),
                        tint = Ink,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            /* Content */


        }
        /* New Parent to contain recommended tag. */
    }




}
@Preview(
    showBackground = true,
    backgroundColor = 0xFFF6F4F3,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun PlanCardPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        PlanCard(
            category = "Shahry+",
            name = "Shahry+ Go",
            price = "QR 130",
            features = listOf(
                "15 GB local data",
                "500 local mins & SMS",
                "Up to 300 intl mins"
            ),
            isSwitchLayout = false,
            qrPlan = "as",
            modifier = Modifier
//                .padding(24.dp)
                .width(340.dp)
                .aspectRatio(242f / 390f)
        )
    }
}
