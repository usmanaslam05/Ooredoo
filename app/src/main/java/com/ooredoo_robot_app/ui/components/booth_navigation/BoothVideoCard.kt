package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.RoundShape

private val VideoBackground = Color(0xFFE1E8E8)

/**
 * Booth explanation video. FIXME: placeholder, there is no video file or player yet;
 * [onPlayClick] is where playback starts.
 */
@Composable
fun BoothVideoCard(onPlayClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(400.dp)
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(VideoBackground)
            .padding(top = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.lg)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(120.dp)
                .clip(RoundShape)
                .background(Color.White)
                .clickable(onClick = onPlayClick)
        ) {
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = stringResource(R.string.booth_arrival_play),
                tint = OoredooTheme.colors.onBackground,
                modifier = Modifier.size(48.dp)
            )
        }
        Text(
            text = stringResource(R.string.booth_arrival_video),
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 44.sp),
            color = OoredooTheme.colors.onBackground
        )
    }
}

@Preview(name = "Booth video", widthDp = 928)
@Composable
private fun BoothVideoPreview() {
    Ooredoo_Robot_AppTheme { BoothVideoCard(onPlayClick = {}) }
}
