package com.ooredoo_robot_app.core.design_system.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Layout tokens. 1 Figma px = 1 dp: the Figma frames are 1080 x 1920 and the kiosk preview is
 * 160 dpi. Spacing and sizes are read from the frame geometry; corner radii are estimated from
 * renders (Figma metadata does not expose them), so re-check them against Figma.
 */

@Immutable
data class Spacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp,
    val huge: Dp = 64.dp,
    /** Left/right margin of every screen (content is 928 wide inside the 1080 frame). */
    val screenHorizontal: Dp = 76.dp,
    val screenVertical: Dp = 107.dp
)

@Immutable
data class Radius(
    val xs: Dp = 8.dp,
    val sm: Dp = 16.dp,
    val md: Dp = 24.dp,
    val lg: Dp = 32.dp,
    val xl: Dp = 48.dp,
    /** Fully rounded (pills, circles). */
    val pill: Dp = 999.dp
)

@Immutable
data class Sizes(
    /** Header row. */
    val header: Dp = 72.dp,
    val logoWidth: Dp = 240.dp,
    val logoHeight: Dp = 47.dp,

    /** Touch targets: kiosk screens use large controls. */
    val button: Dp = 72.dp,          // End conversation, tab pills
    val buttonMedium: Dp = 46.dp,          // Start Interaction, tab pills
    val buttonLarge: Dp = 136.dp,    // "Tap anywhere to start"
    val iconButton: Dp = 76.dp,      // 76 x 76 tiles / circular buttons
    val iconButtonSmall: Dp = 56.dp,

    /** Icons. */
    val iconSm: Dp = 24.dp,
    val iconMd: Dp = 36.dp,
    val iconLg: Dp = 44.dp,

    /** Chat. */
    val voiceDock: Dp = 156.dp,
    val voiceDockButton: Dp = 132.dp, // keyboard / speaker buttons
    val chip: Dp = 76.dp,
    val tabBar: Dp = 72.dp,
    val dragHandleWidth: Dp = 80.dp,

    /** Plan card (296 x 500 in Figma). */
    val planCardWidth: Dp = 296.dp,
    val planCardHeight: Dp = 500.dp,

    val divider: Dp = 1.dp
)


