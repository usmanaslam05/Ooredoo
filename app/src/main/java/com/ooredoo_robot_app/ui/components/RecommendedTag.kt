package com.ooredoo_robot_app.ui.components

import com.ooredoo_robot_app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

/** Red pill with a white star and the "Recommended" text. */
@Composable
fun RecommendedTag(
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.recommended)
)
{
    ConstraintLayout(
        modifier = modifier
            .wrapContentWidth()
            .height(77.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0047BB))
            .padding(
                start = 14.dp,
                top = 5.dp,
                end = 14.dp,
                bottom = 15.dp
            )
    ) {
        val (iconRef, textRef) = createRefs()

        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            modifier = Modifier
                .height(77.dp)
//                .zIndex(-1f)
                .constrainAs(textRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                }
        )
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFF6F4F3,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun RecommendedTagPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        RecommendedTag(
//            modifier = Modifier.padding(24.dp)
        )
    }
}
