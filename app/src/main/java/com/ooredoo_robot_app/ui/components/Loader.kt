package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.constraintlayout.compose.ChainStyle
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.LoaderBackground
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
fun Loader(
    modifier: Modifier = Modifier,
    message: String = stringResource(R.string.loader_message),
) {
    val spacing = OoredooTheme.spacing

    ConstraintLayout(modifier = modifier.fillMaxSize()) {
        val (gridRef, messageRef, retryRef,loaderRef) = createRefs()

        /* Placeholder grid behind: 2 columns x 3 rows */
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

        // message + button stay together in the vertical centre
//        createVerticalChain(messageRef, retryRef, chainStyle = ChainStyle.Packed)


        LinearProgressIndicator(
            color = Ink,
            trackColor = BrandWhite,
            modifier = Modifier.constrainAs(loaderRef){
                start.linkTo(messageRef.start)
                end.linkTo(messageRef.end)
                bottom.linkTo(messageRef.top, margin = OoredooTheme.spacing.sm)
            }
        )

        /* Error message chip */
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(LoaderBackground)
                .padding(horizontal = spacing.sm, vertical = spacing.xs)
                .constrainAs(messageRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
//                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom, margin = 20.dp)
                }
        ) {
//            Icon(
//                painter = painterResource(R.drawable.ic_leading),
//                contentDescription = null,
//                tint = ErrorTextColor,
//                modifier = Modifier.size(OoredooTheme.sizes.iconSm)
//            )

//            CircularProgressIndicator(
//                color = BrandWhite,
//                trackColor = BrandRed,
//                modifier = Modifier.size(
//                    OoredooTheme.sizes.iconSm
//                )
//            )
//            Spacer(Modifier.width(spacing.xs))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = BrandWhite
            )
        }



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
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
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
    }
}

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
fun LoaderPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        Loader(modifier = Modifier.padding(24.dp))
    }
}
