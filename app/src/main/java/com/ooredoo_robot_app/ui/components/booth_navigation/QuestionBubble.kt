package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

/** Shown next to the robot when the visitor asks something while it is guiding. */
@Composable
fun QuestionBubble(topic: String, modifier: Modifier = Modifier) {
    val colors = OoredooTheme.colors
    val shape = RoundedCornerShape(OoredooTheme.radius.sm)
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.card)
            .border(2.dp, Color(0xFFAAAAAA), shape)
            .padding(horizontal = 18.dp, vertical = OoredooTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.xxs)
    ) {
        Text(
            stringResource(R.string.booth_question_ack),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.onBackground
        )
        Text(
            stringResource(R.string.booth_question_remembered, topic),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onBackgroundMuted
        )
    }
}

@Preview(name = "Question remembered")
@Composable
private fun QuestionBubblePreview() {
    Ooredoo_Robot_AppTheme { QuestionBubble(topic = "5G Experience") }
}
