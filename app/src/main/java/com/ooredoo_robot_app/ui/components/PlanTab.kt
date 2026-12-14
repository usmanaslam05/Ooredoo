package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.TabColor
import com.ooredoo_robot_app.core.design_system.theme.TabTextColor
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * A single pill tab (e.g. "All", "Shahry+", "Family").
 * Selected = dark pill with white text, unselected = white pill with a light border.
 * Reuse it in a Row to build the full tab bar.
 */
@Composable
fun PlanTab(
    text: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    height: Dp = 84.dp,
    horizontalPadding: Dp = 48.dp,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
    onClick: () -> Unit = {}
) {
    val colors = OoredooTheme.colors

    Button(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) TabColor else colors.surface,
            contentColor = if (isSelected) TabTextColor else colors.onBackground
        ),
        border = if (!isSelected) {
            BorderStroke(
                width = 1.dp,
                color = colors.divider
            )
        } else {
            null
        },
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        )
    ) {
        Text(
            text = text,
            style = textStyle,
            color = if (isSelected) TabTextColor else colors.onBackground
        )
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun PlanTabPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
            PlanTab(text = "All", isSelected = true)
            PlanTab(text = "Shahry+")
            PlanTab(text = "Family")
        }
    }
}
