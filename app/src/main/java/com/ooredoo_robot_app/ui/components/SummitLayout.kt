package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

/**
 * "At the summit" card (454 x 224 in Figma): image on top, title + subtitle and an icon chip below.
 * Title, subtitle, icon and image are all passed in so the same card serves "Find a booth",
 * "Selfie with obot", etc.
 */
@Composable
fun SummitLayout(
    title: String,
    subtitle: String,
    icon: Int,
    image: Painter,
    modifier: Modifier = Modifier.width(454.dp), // pass a weight / fillMaxWidth to make it flexible
    onClick: () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing
    val shape = RoundedCornerShape(OoredooTheme.radius.lg)

    Column(
        modifier = modifier
            .height(224.dp)
            .clip(shape)
            .background(Color.White)
            .border(1.dp, LineLight, shape)
            .clickable(onClick = onClick)
    ) {
        // Preview image
        Image(
            painter = image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
        )

        // Text + icon chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.lg, vertical = OoredooTheme.spacing.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = OoredooTheme.colors.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OoredooTheme.colors.onBackgroundMuted
                )
            }

            Box(
                modifier = Modifier
                    .size(OoredooTheme.sizes.iconButton)
                    .clip(CircleShape)
                    .background(BrandRedTint.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = BrandRed,
                    modifier = Modifier.size(OoredooTheme.sizes.iconMd)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F4F3)
@Composable
fun SummitLayoutPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        SummitLayout(
            title = stringResource(R.string.home_find_a_booth),
            subtitle = stringResource(R.string.home_booth_subtitle),
            icon = R.drawable.ic_location,
            image = painterResource(R.drawable.promotional_bg)
        )
    }
}
