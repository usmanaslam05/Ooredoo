package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

private val FallBackCardShape = RoundedCornerShape(40.dp)

/**
 * Card shown when obot cannot answer: the visitor's question, a short apology and
 * three quick actions ("Keep Chatting" is the highlighted one).
 */
@Composable
fun ChatFallBack(
    isRepeatedSpeech: Boolean,
    modifier: Modifier = Modifier,
    question: String = "Who's going to win the World Cup?",
    title: String = stringResource(R.string.fallback_title),
    message: String = stringResource(R.string.fallback_message),
    keepChattingLabel: String = stringResource(R.string.fallback_browse_plans),
    findBoothLabel: String = stringResource(R.string.home_find_a_booth),
    selfieLabel: String = stringResource(R.string.fallback_selfie),
    onKeepChattingClick: () -> Unit = {},
    onFindBoothClick: () -> Unit = {},
    onSelfieClick: () -> Unit = {},
    onTryAgainClick: () -> Unit = {},
    onTypeInsteadClick: () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing
    // FIXME: replace the Home placeholders with the icons from Figma (signal, pin, people)
    val placeholder = Icons.Default.Home

    val sadFaceSize = 120.dp

    /* Outer layout: the card + the sad obot sitting on its bottom-left corner */
    ConstraintLayout(modifier = modifier.fillMaxWidth().background(Color.Transparent)) {
    val (cardRef, sadObotRef, repeatedSpeechConstraint) = createRefs()

    if(isRepeatedSpeech) {
        RepeatedSpeechRecognition(
            onTryAgain = onTryAgainClick,
            onTypeInstead = onTypeInsteadClick,
            modifier = Modifier.constrainAs(
                repeatedSpeechConstraint
            ){
                end.linkTo(parent.end)
                top.linkTo(parent.top)
                // leave room on the left for the sad obot
                start.linkTo(parent.start, margin = sadFaceSize * 1.7f)
                width = Dimension.fillToConstraints
            }
                .clip(OoredooShapes.extraSmall)
        )
    } else {
        ConstraintLayout(
            modifier = Modifier
                .constrainAs(cardRef) {
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    // leave room on the left for the sad obot
                    start.linkTo(parent.start, margin = sadFaceSize * 1.7f)
                    width = Dimension.fillToConstraints
                }
                .clip(OoredooShapes.extraSmall)
                .background(Color.White)
                .padding(spacing.xl)
        )
        {
            val (questionRef, titleRef, messageRef, keepRef, boothRef, selfieRef) = createRefs()

            Text(
                text = stringResource(R.string.fallback_you_asked, question),
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                modifier = Modifier.constrainAs(questionRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    width = Dimension.fillToConstraints
                }
            )

            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = Ink,
                modifier = Modifier.constrainAs(titleRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(questionRef.bottom, margin = spacing.sm)
                    width = Dimension.fillToConstraints
                }
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = Ink,
                modifier = Modifier.constrainAs(messageRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(titleRef.bottom, margin = spacing.sm)
                    width = Dimension.fillToConstraints
                }
            )

            FallBackAction(
                text = keepChattingLabel,
                icon = R.drawable.ic_signal,
                highlighted = true,
                onClick = onKeepChattingClick,
                modifier = Modifier.constrainAs(keepRef) {
                    start.linkTo(parent.start)
                    top.linkTo(messageRef.bottom, margin = spacing.lg)
                }
            )

            FallBackAction(
                text = findBoothLabel,
                icon = R.drawable.ic_location,
                onClick = onFindBoothClick,
                modifier = Modifier.constrainAs(boothRef) {
                    start.linkTo(keepRef.end, margin = spacing.md)
                    top.linkTo(keepRef.top)
                    bottom.linkTo(keepRef.bottom)
                }
            )

//            FallBackAction(
//                text = selfieLabel,
//                icon = placeholder,
//                onClick = onSelfieClick,
//                modifier = Modifier.constrainAs(selfieRef) {
//                    start.linkTo(parent.start)
//                    top.linkTo(keepRef.bottom, margin = spacing.md)
//                    bottom.linkTo(parent.bottom)
//                }
//            )
        }
    }

        /* Sad obot: its centre is on the card's bottom-left corner (icon is 2 x face size) */
        ObotSadIcon(
            faceSize = sadFaceSize,
            modifier = Modifier.constrainAs(sadObotRef) {
                start.linkTo(parent.start)
                bottom.linkTo(if(isRepeatedSpeech) repeatedSpeechConstraint.bottom else cardRef.bottom, margin = -sadFaceSize)
            }
        )
    }
}

/** Pill with an icon and a label. [highlighted] = red filled, otherwise white with a thin border. */
@Composable
private fun FallBackAction(
    text: String,
    icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm),
        modifier = modifier
            .height(72.dp)
            .clip(PillShape)
            .background(if (highlighted) BrandRed else Color.White)
            .border(1.dp, if (highlighted) BrandRed else LineLight, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = OoredooTheme.spacing.xl)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = if (highlighted) Color.White else BrandRed,
            modifier = Modifier.size(OoredooTheme.sizes.iconSm)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = if (highlighted) Color.White else Ink
        )
    }
}

@Composable
fun RepeatedSpeechRecognition(
    modifier: Modifier,
    onTryAgain: () -> Unit = {},
    onTypeInstead: () -> Unit = {}
) {
    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .background(BrandWhite)
            .padding(horizontal = OoredooTheme.spacing.xl)
    ) {
        val (
            txtTitleConstraint,
            txtSubTitleConstraint,
            btnTryAgainConstraint,
            btnTypeInsteadConstraint
        ) = createRefs()

        // Title
        Text(
            text = stringResource(R.string.fallback_didnt_catch),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 38.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Medium
            ),
            color = Ink,
            modifier = Modifier.constrainAs(txtTitleConstraint) {
                top.linkTo(parent.top, margin = 32.dp)
                start.linkTo(parent.start)
//                end.linkTo(parent.end)
            }
        )

        // Subtitle
        Text(
            text = stringResource(R.string.fallback_speak_again),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 24.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Normal
            ),
            color = Ink,
            modifier = Modifier.constrainAs(txtSubTitleConstraint) {
                top.linkTo(txtTitleConstraint.bottom, margin = 16.dp)
                start.linkTo(parent.start)
//                end.linkTo(parent.end)
            }
        )

        // Try Again Button
        Button(
            onClick = onTryAgain,
            modifier = Modifier
                .wrapContentSize()
                .constrainAs(btnTryAgainConstraint) {
                    top.linkTo(txtSubTitleConstraint.bottom, margin = 16.dp)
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
            Text(
                text = stringResource(R.string.common_try_again),
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                color = BrandWhite,
                maxLines = 1
            )
        }

        // Type Instead Button
        OutlinedButton(
            onClick = onTypeInstead,
            modifier = Modifier
                .wrapContentSize()
                .constrainAs(btnTypeInsteadConstraint) {
                    top.linkTo(txtSubTitleConstraint.bottom, margin = 16.dp)
                    bottom.linkTo(parent.bottom, margin = 32.dp)
                    start.linkTo(
                        btnTryAgainConstraint.end,
                        margin = 16.dp
                    )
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
            Text(
                text = stringResource(R.string.fallback_type_instead),
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                maxLines = 1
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
fun ChatFallBackPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ChatFallBack(modifier = Modifier.padding(24.dp), isRepeatedSpeech = true)
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFF6F4F3,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun RepeatedSpeechRecognitionPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        RepeatedSpeechRecognition(
            modifier = Modifier
        )
    }
}
