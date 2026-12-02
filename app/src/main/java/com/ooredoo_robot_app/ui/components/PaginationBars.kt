package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

@Composable
fun PaginationBars(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues? = null,
    selectedColor: Color? = null,
    unselectedColor: Color? = null
) {
    if (pageCount <= 0) return

    val themeColors = OoredooTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                contentPadding
                    ?: PaddingValues(top = 16.dp, end = OoredooTheme.spacing.screenHorizontal)
            ),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage

            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .width(if (isSelected) 24.dp else 8.dp)
                    .height(8.dp)
                    .clip(OoredooShapes.extraSmall)
                    .background(
                        if (isSelected)
                            selectedColor ?: themeColors.onBackground
                        else
                            (unselectedColor ?: themeColors.onBackgroundMuted).copy(alpha = 0.5f)
                    )
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun PaginationBarsPreview(){
    PaginationBars(pageCount = 3, currentPage = 0)
}