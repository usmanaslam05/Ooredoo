package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ChainStyle
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

private val SkeletonCardColor = Color(0xFFAAAAAA)
private val SkeletonBlockColor = Color(0xFF979B9B)
private val SkeletonLineColor = Color(0xFFA2A6A6)
private val ErrorTextColor = Color(0xFF9E1F1F)
private val CardShape = RoundedCornerShape(32.dp)

/**
 * Shown when the services or plans could not be loaded: a dimmed placeholder grid with the error message
 * and a "Try Again" button on top.
 */
@Composable
fun UnableToLoad(
    modifier: Modifier = Modifier,
    message: String = stringResource(R.string.unable_message),
    retryText: String = stringResource(R.string.common_try_again),
    btnText1: String,
    showBrowseButton: Boolean,
    browseOtherOptionText: String = stringResource(R.string.unable_browse_other),
    onRetryClick: () -> Unit = {},
    onBrowseOtherClick: () -> Unit = {}
) {

    val sadFaceSize = 120.dp
    val cardShape = RoundedCornerShape(OoredooTheme.radius.lg)
    /* Outer layout: the card + the sad obot sitting on its bottom-start corner.
       The padding leaves room for the half of the obot that sticks out of the card. */
    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(start = 20.dp, end = 10.dp, bottom = 10.dp)
    ) {
        val (cardRef, sadObotRef) = createRefs()

        ConstraintLayout(
            modifier = Modifier
                .constrainAs(cardRef) {
                    start.linkTo(sadObotRef.end)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    width = Dimension.fillToConstraints
                }
                .shadow(12.dp, cardShape)
                .clip(cardShape)
                .background(BrandWhite)
                .padding(horizontal = OoredooTheme.spacing.xl)
        ) {
            val (
                txtTitleConstraint,
                txtSubTitleConstraint,
                btnTryAgainConstraint,
                btnTypeInsteadConstraint
            ) = createRefs()

            // Title: wraps inside the card instead of running out of it
            Text(
                text = message,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 38.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Ink,
                modifier = Modifier.constrainAs(txtTitleConstraint) {
                    top.linkTo(parent.top, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
            )

            // Subtitle (left out when empty, so no blank gap is left)
            if (retryText.isNotEmpty()) {
                Text(
                    text = retryText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 24.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = Ink,
                    modifier = Modifier.constrainAs(txtSubTitleConstraint) {
                        top.linkTo(txtTitleConstraint.bottom, margin = 16.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }
                )
            }
            val buttonsTop = if (retryText.isNotEmpty()) txtSubTitleConstraint else txtTitleConstraint

            // Try Again Button
            Button(
                onClick = onRetryClick,
                modifier = Modifier
                    .wrapContentSize()
                    .constrainAs(btnTryAgainConstraint) {
                        top.linkTo(buttonsTop.bottom, margin = 24.dp)
                        start.linkTo(parent.start)
                        bottom.linkTo(parent.bottom, margin = 32.dp)
                    },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandRed,
                    contentColor = BrandWhite
                ),
                contentPadding = PaddingValues(
                    horizontal = 26.dp,
                    vertical = 18.dp
                )
            ) {
                Icon(imageVector = Icons.Default.Refresh,
                    contentDescription = null)
                Spacer(Modifier.width(OoredooTheme.spacing.sm))
                Text(
                    text = btnText1,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandWhite,
                    maxLines = 1
                )
            }

            if (showBrowseButton) {
                // Browse other options
                OutlinedButton(
                    onClick = onBrowseOtherClick,
                    modifier = Modifier
                        .wrapContentSize()
                        .constrainAs(btnTypeInsteadConstraint) {
                            top.linkTo(btnTryAgainConstraint.top)
                            bottom.linkTo(btnTryAgainConstraint.bottom)
                            start.linkTo(btnTryAgainConstraint.end, margin = 16.dp)
                        },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2DCDA)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = BrandWhite,
                        contentColor = Ink
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 26.dp,
                        vertical = 18.dp
                    )
                ) {
                    Icon(painter = painterResource(R.drawable.ic_view_all_services),
                        contentDescription = null, tint = BrandRed)
                    Spacer(Modifier.width(OoredooTheme.spacing.sm))
                    Text(
                        text = browseOtherOptionText,
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                        maxLines = 1
                    )
                }
            }
        }

        /* Sad obot: its centre is on the card's bottom-start corner (icon is 2 x face size) */
        ObotSadIcon(
            faceSize = sadFaceSize,
            modifier = Modifier.constrainAs(sadObotRef) {
                start.linkTo(parent.start)
                end.linkTo(cardRef.start)
                top.linkTo(cardRef.bottom)
                bottom.linkTo(cardRef.bottom)
            }
        )
    }
}

//    val spacing = OoredooTheme.spacing
//
//    ConstraintLayout(modifier = modifier.fillMaxSize()) {
//        val (gridRef, messageRef, retryRef, browseOtherOp) = createRefs()
//
//        /* Placeholder grid behind: 2 columns x 3 rows */
//        SkeletonGrid(
//            modifier = Modifier.fillMaxSize().constrainAs(gridRef) {
//                start.linkTo(parent.start)
//                end.linkTo(parent.end)
//                top.linkTo(parent.top)
//                bottom.linkTo(parent.bottom)
//                width = Dimension.fillToConstraints
//                height = Dimension.fillToConstraints
//            }
//        )
//
//        // message + button stay together in the vertical centre
////        createVerticalChain(messageRef, retryRef, chainStyle = ChainStyle.Packed)
//
//        /* Error message chip */
//        Row(
//            verticalAlignment = Alignment.CenterVertically,
//            modifier = Modifier
//                .clip(RoundedCornerShape(12.dp))
//                .background(BrandRedTint)
//                .padding(horizontal = spacing.sm, vertical = spacing.xs)
//                .constrainAs(messageRef) {
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                    top.linkTo(gridRef.top)
//                    bottom.linkTo(gridRef.bottom)
//                }
//        ) {
//            Icon(
//                painter = painterResource(R.drawable.ic_leading),
//                contentDescription = null,
//                tint = ErrorTextColor,
//                modifier = Modifier.size(OoredooTheme.sizes.iconSm)
//            )
//            Spacer(Modifier.width(spacing.xs))
//            Text(
//                text = message,
//                style = MaterialTheme.typography.bodyLarge,
//                color = ErrorTextColor
//            )
//        }
//
//        /* Try Again: red pill */
//        Button(
//            onClick = onRetryClick,
////            verticalAlignment = Alignment.CenterVertically,
//            modifier = Modifier
////                .height(84.dp)
//                .shadow(16.dp, PillShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
//                .clip(PillShape)
//                .background(BrandRed)
////                .clickable(onClick = onRetryClick)
//                .padding(vertical = 19.dp, horizontal = spacing.xl)
//                .constrainAs(retryRef) {
//                    top.linkTo(messageRef.bottom, margin = spacing.lg)
//                    start.linkTo(messageRef.start)
//                    end.linkTo(browseOtherOp.start)
//                }
//        ) {
//            Icon(
//                imageVector = Icons.Default.Refresh,
//                contentDescription = null,
//                tint = Color.White,
//                modifier = Modifier.size(OoredooTheme.sizes.iconSm)
//            )
//            Spacer(Modifier.width(spacing.sm))
//            Text(
//                text = retryText,
//                style = MaterialTheme.typography.titleMedium,
//                color = Color.White
//            )
//        }
//
//
//
//
//        /* Browse Other option */
//
//        Button(
//            onClick = onBrowseOtherClick,
//            modifier = Modifier
//                .clip(PillShape)
//                .background(BrandWhite)
//                .padding(
//                    vertical = 19.dp,
//                    horizontal = spacing.xl
//                )
//                .constrainAs(browseOtherOp) {
//                    start.linkTo(retryRef.end, margin = 10.dp)
//                    top.linkTo(messageRef.bottom, margin = spacing.lg)
//                    end.linkTo(messageRef.end)
//                },
//            shape = PillShape,
//            colors = ButtonDefaults.buttonColors(
//                containerColor = BrandWhite,
//                contentColor = BrandRed
//            ),
//            elevation = ButtonDefaults.buttonElevation(
//                defaultElevation = 0.dp
//            )
//        ) {
//
//            Text(
//                text = browseOtherOptionText,
//                style = MaterialTheme.typography.titleMedium,
//                color = BrandRed
//            )
//        }
//
////        OutlinedButton(
////            onClick = onBrowseOtherClick,
////            modifier = Modifier
////                .wrapContentSize()
////                .constrainAs(browseOtherOp){
////                    start.linkTo(retryRef.end)
////                    top.linkTo(messageRef.bottom, margin = spacing.lg)
////                    end.linkTo(messageRef.end)
////                },
////            shape = PillShape,
////            border = BorderStroke(1.dp, BrandRed),
////            colors = ButtonDefaults.outlinedButtonColors(
////                containerColor = BrandWhite,
////                contentColor = BrandRed
////            ),
////            contentPadding = PaddingValues(
////                horizontal = 26.dp,
////                vertical = 19.dp
////            )
////        ) {
////            Text(
////                text = browseOtherOptionText,
////                style = MaterialTheme.typography.bodyLarge.copy(
////                    fontWeight = FontWeight.Normal,
////                    fontSize = 26.sp,
////                    lineHeight = 26.sp
////                ),
////                color = BrandRed,
////                maxLines = 1
////            )
////        }
//    }

@Composable
private fun SkeletonGrid(modifier: Modifier = Modifier) {
    ConstraintLayout(modifier = modifier) {
        val cards = List(6) { createRef() }
        val middle = createGuidelineFromStart(0.5f)
        val rowOne = createGuidelineFromTop(1f / 3f)
        val rowTwo = createGuidelineFromTop(2f / 3f)
        val gap = 6.dp

        cards.forEachIndexed { index, ref ->
            SkeletonCard(
                modifier = Modifier.constrainAs(ref) {
                    if (index % 2 == 0) {
                        start.linkTo(parent.start)
                        end.linkTo(middle, margin = gap)
                    } else {
                        start.linkTo(middle, margin = gap)
                        end.linkTo(parent.end)
                    }
                    when (index / 2) {
                        0 -> { top.linkTo(parent.top); bottom.linkTo(rowOne, margin = gap) }
                        1 -> { top.linkTo(rowOne); bottom.linkTo(rowTwo, margin = gap) }
                        else -> { top.linkTo(rowTwo); bottom.linkTo(parent.bottom) }
                    }
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
            )
        }
    }
}

/** Grey placeholder tile: icon square, two text lines and a small badge. */
@Composable
private fun SkeletonCard(modifier: Modifier = Modifier) {
    ConstraintLayout(
        modifier = modifier
            .clip(CardShape)
            .background(SkeletonCardColor)
            .border(1.dp, Color(0xFF8E8E8E), CardShape)
    ) {
        val (iconRef, titleRef, subtitleRef, badgeRef) = createRefs()
        val pad = 32.dp

        Spacer(
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SkeletonBlockColor)
                .constrainAs(iconRef) {
                    start.linkTo(parent.start, margin = pad)
                    top.linkTo(parent.top, margin = pad)
                }
        )
        Spacer(
            Modifier
                .height(30.dp)
                .clip(PillShape)
                .background(SkeletonLineColor)
                .constrainAs(titleRef) {
                    start.linkTo(parent.start, margin = pad)
                    top.linkTo(iconRef.bottom, margin = 32.dp)
                    end.linkTo(parent.end, margin = 64.dp)
                    width = Dimension.fillToConstraints
                }
        )
        Spacer(
            Modifier
                .height(20.dp)
                .clip(PillShape)
                .background(SkeletonLineColor)
                .constrainAs(subtitleRef) {
                    start.linkTo(parent.start, margin = pad)
                    top.linkTo(titleRef.bottom, margin = 16.dp)
                    end.linkTo(badgeRef.start, margin = 120.dp)
                    width = Dimension.fillToConstraints
                }
        )
        Spacer(
            Modifier
                .size(width = 36.dp, height = 28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SkeletonBlockColor)
                .constrainAs(badgeRef) {
                    end.linkTo(parent.end, margin = 16.dp)
                    bottom.linkTo(parent.bottom, margin = 16.dp)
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
fun UnableToLoadPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        UnableToLoad(modifier = Modifier.padding(24.dp), showBrowseButton = true, btnText1 = stringResource(R.string.common_try_again))
    }
}
