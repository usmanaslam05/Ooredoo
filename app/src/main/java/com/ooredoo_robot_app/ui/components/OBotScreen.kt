package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.utils.PreviewDimen

@Composable
fun ObotScreen(
    modifier: Modifier,
    isWhite: Boolean
){
    Row(
        modifier = modifier.wrapContentSize(),
        verticalAlignment = Alignment.Bottom
    ){
        ORedScreen()
        BScreen(isWhite)
        OBlackScreen(isWhite)
        TScreen(isWhite)
    }
}

@Composable
fun ORedScreen() {
    Icon(
        painter = painterResource(R.drawable.ic_o_red),
        contentDescription = "",
        tint = Color.Unspecified
    )
}

@Composable
fun BScreen(
    isWhite: Boolean
) {
    Icon(
        painter = painterResource(R.drawable.ic_b),
        contentDescription = "",
        tint = if(isWhite) Color.Unspecified else Ink
    )
}

@Composable
fun OBlackScreen(
    isWhite: Boolean
) {
    Icon(
        painter = painterResource(R.drawable.ic_o_white),
        contentDescription = "",
        tint = if(isWhite) Color.Unspecified else Ink
    )
}

@Composable
fun TScreen(
    isWhite: Boolean
) {
    Icon(
        painter = painterResource(R.drawable.ic_t),
        contentDescription = "",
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