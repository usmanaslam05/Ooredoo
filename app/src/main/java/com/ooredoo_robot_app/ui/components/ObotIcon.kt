package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.ooredoo_robot_app.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

@Composable
fun ObotIcon(
    modifier: Modifier = Modifier,
    size: Dp = OoredooTheme.spacing.screenHorizontal
){
    Icon(
        modifier = modifier.fillMaxSize(),
        painter = painterResource(R.drawable.ic_obot_1),
        contentDescription = "",
        tint = Color.Unspecified
    )
}

@Preview(showSystemUi = true)
@Composable
fun ObotIconPreview(){
    ObotIcon()
}