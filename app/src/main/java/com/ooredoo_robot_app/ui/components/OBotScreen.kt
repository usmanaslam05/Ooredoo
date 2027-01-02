package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.utils.PreviewDimen

@Composable
fun ObotScreen(
    modifier: Modifier,
    isWhite: Boolean,
    height: Dp = LogoHeight
){
    // every letter is scaled by the same factor, so the logo keeps its shape at any size
    val scale = height / LogoHeight
    // a logo reads left to right in Arabic too
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier.wrapContentSize(),
            verticalAlignment = Alignment.Bottom
        ){
            ORedScreen(Modifier.size(width = 62.dp * scale, height = 61.dp * scale))
            BScreen(isWhite, Modifier.size(width = 62.dp * scale, height = LogoHeight * scale))
            OBlackScreen(isWhite, Modifier.size(width = 62.dp * scale, height = 61.dp * scale))
            TScreen(isWhite, Modifier.size(width = 37.dp * scale, height = LogoHeight * scale))
        }
    }
}

/* Height of the "b" and the "t" in the drawables */
private val LogoHeight = 82.dp

@Composable
fun ORedScreen(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(R.drawable.ic_o_red),
        contentDescription = "",
        modifier = modifier,
        tint = Color.Unspecified
    )
}

@Composable
fun BScreen(
    isWhite: Boolean,
    modifier: Modifier = Modifier
) {
    Icon(
        painter = painterResource(R.drawable.ic_b),
        contentDescription = "",
        modifier = modifier,
        tint = if(isWhite) Color.Unspecified else Ink
    )
}

@Composable
fun OBlackScreen(
    isWhite: Boolean,
    modifier: Modifier = Modifier
) {
    Icon(
        painter = painterResource(R.drawable.ic_o_white),
        contentDescription = "",
        modifier = modifier,
        tint = if(isWhite) Color.Unspecified else Ink
    )
}

@Composable
fun TScreen(
    isWhite: Boolean,
    modifier: Modifier = Modifier
) {
    Icon(
        painter = painterResource(R.drawable.ic_t),
        contentDescription = "",
        modifier = modifier,
        tint = if(isWhite) Color.Unspecified else Ink
    )
}


@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun ObotScreenPreview(){
    ObotScreen(
        modifier = Modifier,
        isWhite = false
    )
}