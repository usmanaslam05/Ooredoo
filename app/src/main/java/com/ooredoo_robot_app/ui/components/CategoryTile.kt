package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineGrey
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Paper
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.core.design_system.theme.RubikFamily


/** Colour variants of the small category tiles. */
enum class CategoryTileStyle { Dark, Tinted, Light }

private class TileColors(
    val background: Color,
    val border: Color,
    val chip: Color,
    val icon: Color,
    val arrowChip: Color,
    val arrow: Color,
    val text: Color,
    val subtitle: Color
)

@Composable
private fun tileColors(style: CategoryTileStyle): TileColors {
    val themeColors = OoredooTheme.colors
    return when (style) {
        CategoryTileStyle.Dark -> TileColors(
            background = if (themeColors.isDark) themeColors.background else themeColors.onBackground,
            border = Color.Transparent,
            chip = Color.White.copy(alpha = 0.12f),
            icon = Color.White,
            arrowChip = Color.White.copy(alpha = 0.12f),
            arrow = Color.White,
            text = Color.White,
            subtitle = Color.White.copy(alpha = 0.6f)
        )
        CategoryTileStyle.Tinted -> TileColors(
            background = Color(0xFFFDF0F0),
            border = BrandRed.copy(alpha = 0.08f),
            chip = Color.White,
            icon = BrandRed,
            arrowChip = Color.White,
            arrow = BrandRed,
            text = Ink,
            subtitle = InkMuted
        )
        CategoryTileStyle.Light -> TileColors(
            background = Color.White,
            border = LineLight,
            chip = BrandRedTint.copy(alpha = 0.6f),
            icon = BrandRed,
            arrowChip = Paper,
            arrow = Ink,
            text = Ink,
            subtitle = InkMuted
        )
    }
}

@Composable
fun CategoryTile(
    title: String? = null,
    icon: Int = R.drawable.ic_home_1,
    style: CategoryTileStyle = CategoryTileStyle.Light,
    showSubtitle: Boolean = false,
    subtitle: String = "",
    modifier: Modifier = Modifier.size(width = 289.dp, height = 170.dp),
    onClick: () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing
    val displayedTitle = title ?: stringResource(R.string.home_category_home_internet)
    val c = tileColors(style)
    val shape = RoundedCornerShape(OoredooTheme.radius.lg)

    val screenWidthDp = LocalConfiguration.current.screenWidthDp.toFloat()
    val scale = screenWidthDp / 1080f


    Column(
        modifier = modifier
            .clip(shape)
            .background(c.background)
            .border(1.5.dp, Color(0xFFD4D4D4), shape)
            .clickable(onClick = onClick)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Icon chip
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(OoredooTheme.radius.sm)),
//                    .background(c.chip),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = Color.Unspecified,
//                    modifier = Modifier.size(28.dp)
                )
            }

//            // Arrow chip
//            Box(
//                modifier = Modifier
//                    .size(44.dp)
//                    .clip(RoundShape)
//                    .background(c.arrowChip),
//                contentAlignment = Alignment.Center
//            ) {
//                Icon(
//                    Icons.AutoMirrored.Filled.ArrowForward,
//                    contentDescription = null,
//                    tint = c.arrow,
//                    modifier = Modifier.size(20.dp)
//                )
//            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ){
                Text(
                    text = displayedTitle,
                    style = TextStyle(
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 28.sp,
                        lineHeight = 28.sp,
                        letterSpacing = 0.sp
                    ),
                    color = Color(0xFF221E20),
                    modifier = Modifier.weight(1f)
                )

                // Arrow chip
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundShape),
//                        .background(c.arrowChip),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = c.arrow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Optional second line, e.g. "From QR 304/month"
            if (showSubtitle) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.subtitle
                )
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun CategoryTilePreview(){
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        CategoryTile(
            title = stringResource(R.string.idle_promo_home_title),
            style = CategoryTileStyle.Light,
            showSubtitle = true,
            subtitle = stringResource(R.string.home_category_preview_subtitle),
            modifier = Modifier.size(width = 455.dp, height = 200.dp)
        )
    }
}
