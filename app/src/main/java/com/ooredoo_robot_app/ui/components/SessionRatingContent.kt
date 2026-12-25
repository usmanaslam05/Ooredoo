package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OutfitFamily
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

/** One smiley choice in the rating row. */
data class RatingOption(
    val label: String,
    val icon: Int
)

// FIXME: replace the Home placeholders with the smiley icons from Figma (very bad, bad, okay, good, great)
@Composable
fun defaultRatingOptions() = listOf(
    RatingOption(stringResource(R.string.rating_very_bad), R.drawable.ic_angry),
    RatingOption(stringResource(R.string.rating_bad), R.drawable.ic_sad_1),
    RatingOption(stringResource(R.string.rating_okay), R.drawable.ic_neutral),
    RatingOption(stringResource(R.string.rating_good), R.drawable.ic_happy),
    RatingOption(stringResource(R.string.rating_great), R.drawable.ic_very_happy)
)

/** "How was your session?" feedback: smiley rating, optional comment, Skip and Submit buttons. */
@Composable
fun SessionRatingContent(
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    ratings: List<RatingOption> = defaultRatingOptions(),
    subtitle: String = stringResource(R.string.rating_subtitle),
    selectedRating: Int? = null,
    comment: String = "",
    onRatingSelected: (Int) -> Unit = {},
    onCommentChange: (String) -> Unit = {},
    onSkipClick: () -> Unit = {},
    onSubmitClick: () -> Unit = {}
) {
    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 40.dp, vertical = 40.dp)
    ) {
        val (titleRef, messageRef, ratingsRef, commentLabelRef, commentRef) = createRefs()
        val (skipRef, submitRef, noteRef, crossRef) = createRefs()
        val middle = createGuidelineFromStart(0.5f)

        IconButton(
            modifier = Modifier.constrainAs(
                crossRef
            ){
                end.linkTo(parent.end)
                top.linkTo(parent.top)
            },
            onClick = onSkipClick
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_cross),
                contentDescription = "",
                tint = Color.Unspecified,
            )
        }


        Text(
            text = stringResource(R.string.rating_title),
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.Black,
                fontSize = 40.sp,
                lineHeight = 48.sp,
                letterSpacing = 0.sp
            ),
            color = Color(0xFF221E20),
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(titleRef) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = subtitle,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 24.sp,
                lineHeight = 36.sp,
                letterSpacing = 0.sp
            ),
            color = Color(0xFF6D6D6D),
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(messageRef) {
                top.linkTo(titleRef.bottom, margin = 20.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        /* Smiley rating row */
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.constrainAs(ratingsRef) {
                top.linkTo(messageRef.bottom, margin = 36.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        ) {
            ratings.forEachIndexed { index, option ->
                RatingCircle(
                    option = option,
                    isSelected = index == selectedRating,
                    onClick = {
                        onRatingSelected(index)
                    }
                )
            }
        }

        /* Comment */
//        Text(
//            text = "Comment (optional)",
//            style = MaterialTheme.typography.titleMedium,
//            color = Ink,
//            modifier = Modifier.constrainAs(commentLabelRef) {
//                top.linkTo(ratingsRef.bottom, margin = 36.dp)
//                start.linkTo(parent.start)
//            }
//        )

        val boxShape = RoundedCornerShape(24.dp)
        BasicTextField(
            value = comment,
            onValueChange = onCommentChange,
            textStyle = MaterialTheme.typography.titleLarge.copy(color = Ink),
            cursorBrush = SolidColor(BrandRed),
            modifier = Modifier
                .height(160.dp)
                .clip(boxShape)
                .background(Color.White)
                .border(1.dp, LineLight, boxShape)
                .constrainAs(commentRef) {
                    top.linkTo(ratingsRef.bottom, margin = 28.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp)) {
                    if (comment.isEmpty()) {
                        Text(
                            text = stringResource(R.string.rating_add_comment),
                            style = MaterialTheme.typography.titleLarge,
                            color = InkMuted
                        )
                    }
                    innerTextField()
                }
            }
        )

        /* Skip: white pill with border */
//        Box(
//            contentAlignment = Alignment.Center,
//            modifier = Modifier
//                .height(84.dp)
//                .clip(PillShape)
//                .background(Color.White)
//                .border(1.dp, LineLight, PillShape)
//                .clickable(onClick = onSkipClick)
//                .constrainAs(skipRef) {
//                    top.linkTo(commentRef.bottom, margin = 32.dp)
//                    start.linkTo(parent.start)
//                    end.linkTo(middle, margin = 8.dp)
//                    width = Dimension.fillToConstraints
//                }
//        ) {
//            Text("Skip", style = MaterialTheme.typography.titleMedium, color = Ink)
//        }

        /* Submit feedback: red pill */
        Button(
            onClick = onSubmitClick,
            modifier = Modifier
                .height(84.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = PillShape,
                    ambientColor = BrandRed.copy(alpha = 0.4f),
                    spotColor = BrandRed.copy(alpha = 0.4f)
                )
                .constrainAs(submitRef) {
                    top.linkTo(commentRef.bottom, margin = 28.dp)
                    start.linkTo(parent.start, margin = 8.dp)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
            shape = PillShape,
            enabled = selectedRating != null,
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandRed,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 16.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            )
        ) {
            if(isLoading){
                CircularProgressIndicator(
                    color = BrandWhite
                )
            } else {
                Text(
                    text = stringResource(R.string.rating_submit),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }

        Text(
            text = stringResource(R.string.rating_footer),
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(noteRef) {
                top.linkTo(submitRef.bottom, margin = 28.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(parent.bottom)
                width = Dimension.fillToConstraints
            }
        )
    }
}

/** Round white button with a smiley and its label; red border when selected. */
@Composable
private fun RatingCircle(
    option: RatingOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val screenWidthDp = LocalConfiguration.current.screenWidthDp.toFloat()
    val scale = screenWidthDp / 1080f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(124.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (isSelected) BrandRedTint else Color.White
            )
            .border(
                width = if (isSelected) 2.dp else 1.5.dp,
                color = if (isSelected) BrandRed else Color(0xFFAAAAAA),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
    ){
        Icon(
            painter = painterResource(option.icon),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(60.dp * scale)
        )
//        Text(
//            text = option.label,
//            style = MaterialTheme.typography.labelSmall,
//            color = InkMuted,
//            modifier = Modifier.padding(top = 6.dp)
//        )
    }
}

@Preview(
    showBackground = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun SessionRatingContentPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        var rating by remember { mutableIntStateOf(-1) }
        var comment by remember { mutableStateOf("") }
        SessionRatingContent(
            selectedRating = rating.takeIf { it >= 0 },
            comment = comment,
            onRatingSelected = { rating = it },
            onCommentChange = { comment = it },
            isLoading = true
        )
    }
}
