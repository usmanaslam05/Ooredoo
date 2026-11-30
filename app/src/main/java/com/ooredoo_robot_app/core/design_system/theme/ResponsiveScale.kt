package com.ooredoo_robot_app.core.design_system.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The Figma frame every dp / sp value in the app was designed on (1080 x 1920 px). */
private const val DesignWidthPx = 1080f
private const val DesignHeightPx = 1920f

/**
 * Makes the whole UI scale with the screen.
 *
 * 1 dp / sp is redefined as "1 design pixel" scaled to the real screen: the screen is compared with the
 * design frame and the smaller ratio (width or height) is used, so the layout always fits and keeps
 * its proportions on any resolution, density or aspect ratio. Layouts that fill the width or height
 * (ConstraintLayout, fillMaxWidth ...) simply use the extra space.
 *
 * On the design screen (1080 x 1920) the scale is 1, so nothing changes there. Android Studio previews
 * are left untouched ([LocalInspectionMode]).
 */
@Composable
fun ResponsiveScale(content: @Composable () -> Unit) {
    if (LocalInspectionMode.current) {
        content()
        return
    }

    val configuration = LocalConfiguration.current
    val systemDensity = LocalDensity.current

    val density = remember(configuration, systemDensity.fontScale) {
        // real screen size in px (configuration is in dp of the *system* density)
        val systemScale = configuration.densityDpi / 160f
        val widthPx = configuration.screenWidthDp * systemScale
        val heightPx = configuration.screenHeightDp * systemScale
        val scale = minOf(widthPx / DesignWidthPx, heightPx / DesignHeightPx)
        Density(density = scale, fontScale = systemDensity.fontScale)
    }

    CompositionLocalProvider(LocalDensity provides density, content = content)
}

/**
 * Size rule for elements that must keep their proportion to the screen width.
 *
 * Baseline: the 21.5" tablet (1080 px wide) where the element is [designPx] px (e.g. obot = 150 x 150).
 * On any other screen:  size = designPx x (screen width px / 1080)
 * e.g. 150 px on 1080 px wide, 75 px on 540 px wide, 200 px on 1440 px wide.
 *
 * The result is converted to dp with the *current* density, so it can be used like any other dp value
 * (it does not get scaled a second time by [ResponsiveScale]).
 */
@Composable
fun designSize(designPx: Float): Dp {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current.density
    val screenWidthPx = configuration.screenWidthDp * (configuration.densityDpi / 160f)
    return (designPx * screenWidthPx / DesignWidthPx / density).dp
}
