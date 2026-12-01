package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.Night
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooColors
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.PromotionalBgColor
import com.ooredoo_robot_app.core.design_system.theme.PromotionalBorderColor
import com.ooredoo_robot_app.utils.PreviewDimen
import com.ooredoo_robot_app.ui.idle.IdlePromotion
import com.ooredoo_robot_app.ui.idle.PromotionMockData

@Composable
fun IdleScreenPromotionContent(
    promotions: List<IdlePromotion> = PromotionMockData.getPromotionMockData()
) {
    val items = promotions
    if (items.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { items.size })

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            IdlePromotionCard(items[page])
        }
        PaginationBars(pageCount = items.size, currentPage = pagerState.currentPage)
    }
}



@Composable
private fun IdlePromotionCard(promotion: IdlePromotion) {
    val badge = stringResource(promotion.badgeRes)
    val title = stringResource(promotion.titleRes)
    val description = stringResource(promotion.descriptionRes)
    val prompt = stringResource(promotion.promptRes)
    val price = stringResource(promotion.priceRes)
    val pricePeriod = stringResource(promotion.pricePeriodRes)
    val numeral = stringResource(promotion.numeralRes)
    val imageDescription = stringResource(promotion.imageDescriptionRes)
    val arrowDescription = stringResource(promotion.arrowDescriptionRes)

    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(OoredooShapes.large)
            .background(PromotionalBgColor)
            .border(
                width = 1.dp,
                color = PromotionalBorderColor,
                shape = OoredooShapes.large
            )
    ) {
        val (
            productImage,
            conditionConstraint,
            productText,
            productDescriptionConstraint,
            askAboutThisConstraint,
            promotionalArrow,
            txtPriceConstraint,
            perTimeConstraint
        ) = createRefs()

        Box(
            modifier = Modifier
                .size(300.dp)
                .wrapContentSize()
                .constrainAs(productImage) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                }
                .padding(vertical = 16.dp, horizontal = 16.dp)
                .clip(OoredooShapes.medium)
                .background(OoredooTheme.colors.background)
                .border(
                    width = 1.dp,
                    color = PromotionalBgColor,
                    shape = OoredooShapes.medium
                )
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
//                val numeral = "1004"
                val baseFontSize = 190.sp
                val baseStyle = MaterialTheme.typography.bodyLarge.copy(
                    drawStyle = Stroke(width = 4f)
                )
                val textMeasurer = rememberTextMeasurer()
                val density = LocalDensity.current
                val numeralFontSize = remember(maxWidth, baseStyle, density, numeral) {
                    val naturalWidth = textMeasurer.measure(
                        text = AnnotatedString(numeral),
                        style = baseStyle.copy(fontSize = baseFontSize),
                        softWrap = false,
                        maxLines = 1
                    ).size.width
                    val availableWidth = with(density) { maxWidth.roundToPx() }
                    val scale = if (naturalWidth == 0) {
                        1f
                    } else {
                        (availableWidth.toFloat() / naturalWidth).coerceAtMost(1f)
                    }
                    baseFontSize * scale
                }

                Image(
                    painter = painterResource(promotion.imageRes),
                    contentDescription = imageDescription,
                    modifier = Modifier.align(Alignment.Center)
                )

                Text(
                    text = numeral,
                    style = baseStyle.copy(fontSize = numeralFontSize),
                    color = OoredooTheme.colors.onBackgroundMuted,
                    textAlign = TextAlign.Center,
                    // one line only (no wrapping, wrapping drew the lines on top of each other)
                    softWrap = false,
                    maxLines = 1,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.layout { measurable, constraints ->
                        // Keep the text aligned to the end and let it overflow only at that edge.
                        val placeable = measurable.measure(
                            constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity)
                        )
                        val overshoot = 16.dp.roundToPx()
                        val fits = placeable.width <= constraints.maxWidth
                        val x = when {
                            layoutDirection == LayoutDirection.Rtl ->
                                if (fits) -overshoot else constraints.maxWidth - placeable.width
                            fits -> constraints.maxWidth - placeable.width + overshoot
                            else -> 0
                        }
                        val y = (
                            constraints.maxHeight - placeable.height - 10.dp.roundToPx()
                        ).coerceAtLeast(0)
                        layout(constraints.maxWidth, constraints.maxHeight) {
                            placeable.place(x, y)
                        }
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .wrapContentSize()
                .clip(OoredooShapes.small)
                .background(Color(0xFFFF2B2B))
                .constrainAs(conditionConstraint) {
                    top.linkTo(parent.top, margin = 30.dp)
                    start.linkTo(productImage.end, margin = 32.dp)
                }
                .padding(vertical = 7.5.dp, horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.225.sp
                ),
                color = Color.White
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 32.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 32.sp,
                letterSpacing = 0.sp
            ),
            color = Color.White,
            modifier = Modifier.constrainAs(productText) {
                top.linkTo(conditionConstraint.bottom, margin = 10.dp)
                start.linkTo(productImage.end, margin = 32.dp)
            }
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            ),
            color = Color(0x99FFFFFF),
            modifier = Modifier.constrainAs(productDescriptionConstraint) {
                top.linkTo(productText.bottom, margin = 10.dp)
                start.linkTo(productImage.end, margin = 32.dp)
            }
        )

        Text(
            text = prompt,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            ),
            color = Color.White,
            modifier = Modifier.constrainAs(askAboutThisConstraint) {
                top.linkTo(productDescriptionConstraint.bottom, margin = 10.dp)
                start.linkTo(productImage.end, margin = 32.dp)
            }
        )

        Icon(
            painter = painterResource(R.drawable.ic_right_arrow),
            contentDescription = arrowDescription,
            modifier = Modifier.constrainAs(promotionalArrow) {
                top.linkTo(askAboutThisConstraint.top)
                start.linkTo(askAboutThisConstraint.end, margin = 10.dp)
                bottom.linkTo(askAboutThisConstraint.bottom)
            },
            tint = Color.Unspecified
        )

        Text(
            text = price,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 48.sp,
                letterSpacing = 0.sp
            ),
            color = Color.White,
            modifier = Modifier.constrainAs(txtPriceConstraint) {
                top.linkTo(parent.top, margin = 36.dp)
                end.linkTo(parent.end, margin = 36.dp)
            }
        )

        Text(
            text = pricePeriod,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 18.sp,
                letterSpacing = 0.sp
            ),
            color = Color(0x8CFFFFFF),
            modifier = Modifier.constrainAs(perTimeConstraint) {
                top.linkTo(txtPriceConstraint.bottom, margin = 2.dp)
                end.linkTo(parent.end, margin = 36.dp)
            }
        )
    }
}

@Composable
fun HomeScreenPromotionContent(onViewOfferClick: () -> Unit = {})
{

    val spacing = OoredooTheme.spacing
    val cardShape = RoundedCornerShape(OoredooTheme.radius.xl)

    // Dark card: 928 x 360 in Figma
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
            .clip(cardShape)
            .background(Night)
    ) {

        // Background art on the right, faded into the card colour on its left edge
        Image(
            painter = painterResource(R.drawable.promotional_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(460.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Night,
                        0.50f to Night.copy(alpha = 0.85f),
                        1.0f to Color.Transparent
                    )
                )
        )

        // Outlined "18" numeral, cut off by the card edge
        Text(
            text = stringResource(R.string.idle_promo_numeral),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 320.sp,
                lineHeight = 320.sp,
                drawStyle = Stroke(width = 3f)
            ),
            color = Color.White.copy(alpha = 0.35f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 40.dp, y = (-10).dp)
        )

        // Text + button + price
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = spacing.xxl)
        ) {
            // NEW badge
            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(BrandRedBright)
                    .padding(horizontal = spacing.md, vertical = spacing.xxs + 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.idle_promo_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(spacing.md))

            Text(
                text = stringResource(R.string.idle_promo_title),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
            )

            Spacer(Modifier.height(spacing.xs))

            Text(
                text = stringResource(R.string.idle_promo_description),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.6f)
            )

            Spacer(Modifier.height(spacing.lg))

            Row(verticalAlignment = Alignment.CenterVertically) {
                // View offer button (191 x 72)
                Row(
                    modifier = Modifier
                        .height(OoredooTheme.sizes.button)
                        .clip(PillShape)
                        .background(Color.White)
                        .clickable(onClick = onViewOfferClick)
                        .padding(horizontal = spacing.xl),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Text(
                        text = stringResource(R.string.idle_promo_view_offer),
                        style = MaterialTheme.typography.labelMedium,
                        color = Ink
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_right_arrow),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                }

                Spacer(Modifier.width(spacing.lg))

                // Price
                Column {
                    Text(
                        text = stringResource(R.string.idle_promo_price),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.idle_promo_period),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.55f)
                    )
                }
            }
        }

        // Pagination (1 selected + 2 idle)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = spacing.lg, bottom = spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .width(if (index == 0) 40.dp else 12.dp)
                        .height(6.dp)
                        .clip(PillShape)
                        .background(Color.White.copy(alpha = if (index == 0) 1f else 0.35f))
                )
            }
        }
    }









//    val spacing = OoredooTheme.spacing
//    val colors = OoredooTheme.colors
//
//    val PromotionalCardGradient = Brush.horizontalGradient(
//        colorStops = arrayOf(
//            0.0f to Color(0xFF12090B),
//            0.42f to Color(0xE612090B),
//            0.80f to Color.Transparent
//        )
//    )


//    Card(
//        modifier = Modifier.fillMaxWidth().background(PromotionalCardGradient),
//        shape = OoredooShapes.medium,
//        colors = CardDefaults.cardColors(
//            containerColor = OoredooTheme.colors.onBackground
//        )
//    )
//    {
//
//
//
//
////        Box(
////            modifier = Modifier.fillMaxWidth()
////                .wrapContentHeight()
////        )
////        {
////
////            /* Image */
////            Image(painter = painterResource(R.drawable.promotional_bg),
////                contentDescription = "",
////                modifier = Modifier.align(Alignment.End)
////            )
////
////            /* Image */
////
////            /* Promotion screen content */
//////            ConstraintLayout(
//////                modifier = Modifier
//////                    .fillMaxWidth()
//////                    .padding(spacing.md)
//////            )
//////            {
//////
//////                val (
//////                    newLabel,
//////                    productTitle,
//////                    productDescription,
//////                    viewOfferButton,
//////                    price,
//////                    perMonth,
//////                    pagination
//////                ) = createRefs()
//////
//////                // NEW Label
//////                Surface(
//////                    modifier = Modifier.constrainAs(newLabel) {
//////                        start.linkTo(parent.start)
//////                        top.linkTo(parent.top)
//////                    },
//////                    shape = PillShape,
//////                    color = colors.primary
//////                ) {
//////                    Text(
//////                        text = "NEW",
//////                        modifier = Modifier.padding(
//////                            horizontal = spacing.sm,
//////                            vertical = spacing.xs
//////                        ),
//////                        style = MaterialTheme.typography.labelMedium,
//////                        color = colors.onPrimary
//////                    )
//////                }
//////
//////                // Product Title
//////                Text(
//////                    text = "iPhone 18 Pro Max",
//////                    modifier = Modifier.constrainAs(productTitle) {
//////                        start.linkTo(parent.start)
//////                        top.linkTo(newLabel.bottom, margin = spacing.md)
//////                    },
//////                    style = MaterialTheme.typography.titleLarge,
//////                    color = colors.onBackground
//////                )
//////
//////                // Product Description
//////                Text(
//////                    text = "Zero downpayment with any Shahry plan",
//////                    modifier = Modifier.constrainAs(productDescription) {
//////                        start.linkTo(parent.start)
//////                        top.linkTo(productTitle.bottom, margin = spacing.xs)
//////                    },
//////                    style = MaterialTheme.typography.bodyMedium,
//////                    color = colors.onBackgroundMuted
//////                )
//////
//////                // View Offer Button
//////                Button(
//////                    onClick = {},
//////                    modifier = Modifier.constrainAs(viewOfferButton) {
//////                        start.linkTo(parent.start)
//////                        top.linkTo(
//////                            productDescription.bottom,
//////                            margin = spacing.md
//////                        )
//////                    },
//////                    shape = PillShape,
//////                    colors = ButtonDefaults.buttonColors(
//////                        containerColor = colors.primary,
//////                        contentColor = colors.onPrimary
//////                    )
//////                ) {
//////                    Row(
//////                        verticalAlignment = Alignment.CenterVertically,
//////                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
//////                    ) {
//////                        Text(
//////                            text = "View Offer",
//////                            style = MaterialTheme.typography.labelLarge
//////                        )
//////
//////                        Icon(
//////                            painter = painterResource(R.drawable.ic_right_arrow),
//////                            contentDescription = null
//////                        )
//////                    }
//////                }
//////
//////                /* Price  */
//////
//////
//////                Text(
//////                    text = "QAR 249",
//////                    modifier = Modifier.constrainAs(price) {
//////                        start.linkTo(viewOfferButton.end)
//////                        top.linkTo(viewOfferButton.top)
//////                    },
//////                    style = MaterialTheme.typography.titleLarge,
//////                    color = colors.onBackground
//////                )
//////
//////                /* Per Month */
//////
//////                Text(
//////                    text = "/Month",
//////                    modifier = Modifier.constrainAs(perMonth) {
//////                        start.linkTo(price.start)
//////                        top.linkTo(price.bottom)
//////                    },
//////                    style = MaterialTheme.typography.bodyMedium,
//////                    color = colors.onBackgroundMuted
//////                )
//////
//////                /* Price  */
//////
//////                /* Pagination */
//////                Box(
//////                    modifier = Modifier.constrainAs(pagination) {
//////                        end.linkTo(parent.end)
//////                        bottom.linkTo(parent.bottom)
//////                    }
//////                ){
//////                    PaginationBars(
//////
//////                    )
//////                }
//////
//////                /* Pagination */
//////
//////            }
////            /* Promotion screen content */
////
////        }
//    }


}

@Preview(
    showSystemUi = true,
    name = "Idle Promotion (1080x1920)",
    device = "spec:width=1080px,height=1920px,dpi=160"
)
@Composable
fun PreviewIdlePromotionalContent() {
    Ooredoo_Robot_AppTheme(darkTheme = true) {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .background(OoredooTheme.colors.background)
        ) {
            IdleScreenPromotionContent()
        }
    }
}

@Preview(showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
    )
@Composable
fun PreviewHomePromotionalContent() {
    Ooredoo_Robot_AppTheme(darkTheme = true) {
        HomeScreenPromotionContent()
    }
}
