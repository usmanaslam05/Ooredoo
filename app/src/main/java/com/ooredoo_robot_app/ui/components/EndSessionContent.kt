package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

/** "End this session?" confirmation: message, two buttons and a small note. */
@Composable
fun EndSessionContent(
    modifier: Modifier = Modifier,
    title: String = "End this session?",
    message: String = "Are you sure you want to end our conversation?\nYou won't be able to return to this session.",
    note: String = "You can share feedback after ending your session.",
    keepChattingText: String = "Keep chatting",
    endSessionText: String = "Yes, end session",
    onKeepChattingClick: () -> Unit = {},
    onEndSessionClick: () -> Unit = {}
) {
    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 56.dp, vertical = 40.dp)
    ) {
        val (titleRef, messageRef, keepRef, endRef, noteRef) = createRefs()
        val middle = createGuidelineFromStart(0.5f)

        Text(
            text = title,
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
            text = message,
            style = MaterialTheme.typography.titleLarge,
            color = InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(messageRef) {
                top.linkTo(titleRef.bottom, margin = 24.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        /* Keep chatting: white pill with border */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(84.dp)
                .clip(PillShape)
                .background(Color.White)
                .border(1.dp, LineLight, PillShape)
                .clickable(onClick = onKeepChattingClick)
                .constrainAs(keepRef) {
                    top.linkTo(messageRef.bottom, margin = 36.dp)
                    start.linkTo(parent.start)
                    end.linkTo(middle, margin = 8.dp)
                    width = Dimension.fillToConstraints
                }
        ) {
            Text(
                text = keepChattingText,
                style = MaterialTheme.typography.titleMedium,
                color = Ink
            )
        }

        /* Yes, end session: red pill */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(84.dp)
                .shadow(16.dp, PillShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
                .clip(PillShape)
                .background(BrandRed)
                .clickable(onClick = onEndSessionClick)
                .constrainAs(endRef) {
                    top.linkTo(keepRef.top)
                    start.linkTo(middle, margin = 8.dp)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        ) {
            Text(
                text = endSessionText,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }

        Text(
            text = note,
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(noteRef) {
                top.linkTo(keepRef.bottom, margin = 32.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(parent.bottom)
                width = Dimension.fillToConstraints
            }
        )
    }
}

@Preview(
    showBackground = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun EndSessionContentPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        EndSessionContent()
    }
}
