package com.ooredoo_robot_app.ui.components

import com.ooredoo_robot_app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.Paper
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * Question sheet: drag handle, "QUESTION x OF y", title, close button, progress bar,
 * hint pill ("Choose all that apply", optional icon), a dynamic [content] area and a footer
 * with "Not sure - skip" and the "Continue" button.
 *
 * The [content] fills the space between the hint pill and the footer, so give this composable a height.
 */
@Composable
fun QuestionContent(
    modifier: Modifier = Modifier,
    questionLabel: String = "Question 2 of 3",
    title: String = "What do you mostly use your phone for?",
    progress: Float = 0.45f,
    hint: String = stringResource(R.string.question_hint_default),
    showHintIcon: Boolean = false,
    skipText: String = stringResource(R.string.question_skip),
    continueText: String = stringResource(R.string.common_continue),
    selectedCount: Int = 0,
    onCloseClick: () -> Unit = {},
    onSkipClick: () -> Unit = {},
    onContinueClick: () -> Unit = {},
    content: @Composable () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing
    val sideMargin = spacing.screenHorizontal

    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        val (handleRef, questionRef, titleRef, closeRef, progressRef, hintRef,
            contentRef, footerRef, skipRef, continueRef) = createRefs()

        /* Drag handle */
        Box(
            modifier = Modifier
                .size(width = 100.dp, height = 8.dp)
                .clip(PillShape)
                .background(LineLight)
                .constrainAs(handleRef) {
                    top.linkTo(parent.top, margin = spacing.sm)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        )

        Text(
            text = questionLabel.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = BrandRed,
            modifier = Modifier.constrainAs(questionRef) {
                top.linkTo(handleRef.bottom, margin = spacing.lg)
                start.linkTo(parent.start, margin = sideMargin)
            }
        )

        /* Close button */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(66.dp)
                .clip(RoundShape)
                .background(Paper)
                .clickable(onClick = onCloseClick)
                .constrainAs(closeRef) {
                    top.linkTo(questionRef.top)
                    end.linkTo(parent.end, margin = sideMargin)
                }
        ) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_close), tint = Ink, modifier = Modifier.size(28.dp))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            color = Ink,
            modifier = Modifier.constrainAs(titleRef) {
                top.linkTo(questionRef.bottom, margin = spacing.xs)
                start.linkTo(questionRef.start)
                end.linkTo(closeRef.start, margin = spacing.md)
                width = Dimension.fillToConstraints
            }
        )

        /* Progress bar: grey track, red fill */
        Box(
            modifier = Modifier
                .height(10.dp)
                .clip(PillShape)
                .background(LineLight)
                .constrainAs(progressRef) {
                    top.linkTo(titleRef.bottom, margin = spacing.lg)
                    start.linkTo(parent.start, margin = sideMargin)
                    end.linkTo(parent.end, margin = sideMargin)
                    width = Dimension.fillToConstraints
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .background(BrandRed)
            )
        }

        /* Hint pill: optional icon + text */
        Box(
            modifier = Modifier
                .clip(PillShape)
                .background(Color.White)
                .border(1.dp, LineLight, PillShape)
                .padding(horizontal = spacing.md, vertical = spacing.xs)
                .constrainAs(hintRef) {
                    top.linkTo(progressRef.bottom, margin = spacing.lg)
                    start.linkTo(parent.start, margin = sideMargin)
                }
        ) {
            ConstraintLayout {
                val (hintIconRef, hintTextRef) = createRefs()

                if (showHintIcon) {
                    // FIXME: replace the Material icon with the icon from Figma (e.g. the drag arrows)
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier
                            .size(OoredooTheme.sizes.iconSm)
                            .constrainAs(hintIconRef) {
                                start.linkTo(parent.start)
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                            }
                    )
                }

                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    modifier = Modifier.constrainAs(hintTextRef) {
                        if (showHintIcon) {
                            start.linkTo(hintIconRef.end, margin = spacing.xs)
                        } else {
                            start.linkTo(parent.start)
                        }
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                )
            }
        }

        /* Dynamic content: between the hint pill and the footer */
        Box(
            modifier = Modifier.constrainAs(contentRef) {
                top.linkTo(hintRef.bottom, margin = spacing.lg)
                bottom.linkTo(footerRef.top, margin = spacing.lg)
                start.linkTo(parent.start, margin = sideMargin)
                end.linkTo(parent.end, margin = sideMargin)
                width = Dimension.fillToConstraints
                height = Dimension.fillToConstraints
            }
        ) {
            content()
        }

        /* Footer: grey bar with "skip" and "Continue" */
        Box(
            modifier = Modifier
                .background(Paper)
                .constrainAs(footerRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(skipRef.top, margin = -spacing.lg)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
        )

        Text(
            text = skipText,
            style = MaterialTheme.typography.titleSmall,
            color = Ink,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .clickable(onClick = onSkipClick)
                .constrainAs(skipRef) {
                    start.linkTo(parent.start, margin = sideMargin)
                    top.linkTo(continueRef.top)
                    bottom.linkTo(continueRef.bottom)
                }
        )

        /* Continue button: red pill with glow */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(76.dp)
                .shadow(16.dp, PillShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
                .clip(PillShape)
                .background(BrandRed)
                .clickable(onClick = onContinueClick)
                .padding(horizontal = spacing.xl)
                .constrainAs(continueRef) {
                    end.linkTo(parent.end, margin = sideMargin)
                    bottom.linkTo(parent.bottom, margin = spacing.xl)
                }
        ) {
            ConstraintLayout {
                val (continueTextRef, arrowRef) = createRefs()

                Text(
                    text = if (selectedCount > 0) stringResource(R.string.question_continue_selected, continueText, selectedCount) else continueText,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    modifier = Modifier.constrainAs(continueTextRef) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                )
                // FIXME: replace the Material arrow with the arrow icon from Figma
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(OoredooTheme.sizes.iconSm)
                        .constrainAs(arrowRef) {
                            start.linkTo(continueTextRef.end, margin = spacing.xs)
                            end.linkTo(parent.end)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun QuestionContentPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        QuestionContent(
            modifier = Modifier.height(900.dp),
            showHintIcon = false,
            selectedCount = 2
        ) {
//            Box(modifier = Modifier.fillMaxSize().background(Paper))
            val items = listOf(
                CheckBoxItem("video", "Streaming video", "Netflix, YouTube, TikTok"),
                CheckBoxItem("social", "Social media", "Instagram, TikTok, Snapchat"),
                CheckBoxItem("gaming", "Gaming", "Online & cloud gaming"),
                CheckBoxItem("work", "Work & calls", "Video calls, hotspot"),
                CheckBoxItem("travel", "Travel abroad", "Roaming data & calls"),
                CheckBoxItem("calls", "Mostly calls & chat", "Light data use")
            )
            var selected by remember { mutableStateOf(setOf("video", "travel")) }

            OoredooCheckBoxGrid(
                items = items,
                selectedIds = selected,
                onToggle = { item ->
                    selected = if (item.id in selected) selected - item.id else selected + item.id
                },
                contentPadding = PaddingValues(24.dp)
            )
        }
    }
}


/** Same sheet with the range selector as content (question 3: budget). */
@Preview(
    showBackground = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun QuestionContentRangePreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        var range by remember { mutableStateOf(150f..400f) }

        QuestionContent(
            modifier = Modifier.height(900.dp),
            questionLabel = "Question 3 of 3",
            title = "Your monthly budget & data",
            progress = 1f,
            hint = "Drag to set a range",
            showHintIcon = true
        ) {
            RangeSelectorContent(
                range = range,
                onRangeChange = { range = it }
            )
        }
    }
}
