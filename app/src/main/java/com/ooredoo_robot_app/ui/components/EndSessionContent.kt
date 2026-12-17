package com.ooredoo_robot_app.ui.components

import com.ooredoo_robot_app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineGrey
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RubikFamily
import com.ooredoo_robot_app.core.design_system.theme.darkGrayBg
import com.ooredoo_robot_app.utils.PreviewDimen

/** "End this session?" confirmation: message, two buttons and a small note. */
@Composable
fun EndSessionContent(
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.end_session_title),
    message: String = stringResource(R.string.end_session_message),
    note: String = stringResource(R.string.end_session_note),
    keepChattingText: String = stringResource(R.string.end_session_keep_chatting),
    endSessionText: String = stringResource(R.string.end_session_end),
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
            style = TextStyle(
                fontFamily = RubikFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 48.sp,
                lineHeight = 60.sp,
                letterSpacing = 0.sp
            ),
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
            style = TextStyle(
                fontFamily = RubikFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 24.sp,
                lineHeight = 36.sp,
                letterSpacing = 0.sp
            ),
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
        Button(
            onClick = onKeepChattingClick,
            modifier = Modifier
                .height(84.dp)
                .constrainAs(keepRef) {
                    top.linkTo(messageRef.bottom, margin = 36.dp)
                    end.linkTo(parent.end)
                    start.linkTo(middle)
                    width = Dimension.fillToConstraints
                },
            shape = PillShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandRed,
                contentColor = BrandWhite
            ),
            border = BorderStroke(1.dp, LineLight),
            contentPadding = PaddingValues(horizontal = 16.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            )
        ) {
            Text(
                text = keepChattingText,
                style = TextStyle(
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    letterSpacing = 0.sp
                ),
                color = BrandWhite
            )
        }

        /* Yes, end session: red pill */
        Button(
            onClick = onEndSessionClick,
            modifier = Modifier
                .height(84.dp)
                .constrainAs(endRef) {
                    top.linkTo(keepRef.top)
                    end.linkTo(middle, margin = 8.dp)
                    start.linkTo(parent.start)
                    width = Dimension.fillToConstraints
                }.border(2.dp, darkGrayBg, PillShape),
            shape = PillShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandWhite,
                contentColor = Color.Black
            ),
            contentPadding = PaddingValues(horizontal = 16.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            )
        ) {
            Text(
                text = endSessionText,
                style = TextStyle(
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    letterSpacing = 0.sp
                ),
                color = Ink
            )
        }

        Text(
            text = note,
            style = TextStyle(
                fontFamily = RubikFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.sp
            ),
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
