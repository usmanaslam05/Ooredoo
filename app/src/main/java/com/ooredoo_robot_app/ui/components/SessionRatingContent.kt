package com.ooredoo_robot_app.ui.components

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/** One smiley choice in the rating row. */
data class RatingOption(
    val label: String,
    val icon: ImageVector
)

// FIXME: replace the Home placeholders with the smiley icons from Figma (very bad, bad, okay, good, great)
private val defaultRatings = listOf(
    RatingOption("Very bad", Icons.Default.Home),
    RatingOption("Bad", Icons.Default.Home),
    RatingOption("Okay", Icons.Default.Home),
    RatingOption("Good", Icons.Default.Home),
    RatingOption("Great", Icons.Default.Home)
)

/** "How was your session?" feedback: smiley rating, optional comment, Skip and Submit buttons. */
@Composable
fun SessionRatingContent(
    modifier: Modifier = Modifier,
    ratings: List<RatingOption> = defaultRatings,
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
        val (skipRef, submitRef, noteRef) = createRefs()
        val middle = createGuidelineFromStart(0.5f)

        Text(
            text = "How was your session?",
            style = MaterialTheme.typography.displaySmall,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(titleRef) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = "Your session has ended.\nTell us how we did — it only takes a moment.",
            style = MaterialTheme.typography.titleLarge,
            color = InkMuted,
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
                    onClick = { onRatingSelected(index) }
                )
            }
        }

        /* Comment */
        Text(
            text = "Comment (optional)",
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            modifier = Modifier.constrainAs(commentLabelRef) {
                top.linkTo(ratingsRef.bottom, margin = 36.dp)
                start.linkTo(parent.start)
            }
        )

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
                    top.linkTo(commentLabelRef.bottom, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp)) {
                    if (comment.isEmpty()) {
                        Text(
                            text = "Anything else you'd like to share?",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkMuted
                        )
                    }
                    innerTextField()
                }
            }
        )

        /* Skip: white pill with border */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(84.dp)
                .clip(PillShape)
                .background(Color.White)
                .border(1.dp, LineLight, PillShape)
                .clickable(onClick = onSkipClick)
                .constrainAs(skipRef) {
                    top.linkTo(commentRef.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(middle, margin = 8.dp)
                    width = Dimension.fillToConstraints
                }
        ) {
            Text("Skip", style = MaterialTheme.typography.titleMedium, color = Ink)
        }

        /* Submit feedback: red pill */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(84.dp)
                .shadow(16.dp, PillShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
                .clip(PillShape)
                .background(BrandRed)
                .clickable(onClick = onSubmitClick)
                .constrainAs(submitRef) {
                    top.linkTo(skipRef.top)
                    start.linkTo(middle, margin = 8.dp)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        ) {
            Text("Submit feedback", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }

        Text(
            text = "Your feedback helps us make the next session better.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(noteRef) {
                top.linkTo(skipRef.bottom, margin = 28.dp)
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(104.dp)
            .shadow(12.dp, RoundShape, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.08f))
            .clip(RoundShape)
            .background(if (isSelected) BrandRedTint else Color.White)
            .border(if (isSelected) 2.dp else 1.dp, if (isSelected) BrandRed else LineLight, RoundShape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = option.icon,
            contentDescription = null,
            tint = Ink,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = option.label,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
            modifier = Modifier.padding(top = 6.dp)
        )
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
            onCommentChange = { comment = it }
        )
    }
}
