package com.ooredoo_robot_app.core.design_system.theme

import android.view.View
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val LocalOoredooColors = staticCompositionLocalOf { LightOoredooColors }
private val LocalSpacing = staticCompositionLocalOf { Spacing() }
private val LocalRadius = staticCompositionLocalOf { Radius() }
private val LocalSizes = staticCompositionLocalOf { Sizes() }

/**
 * Access to the design tokens inside any composable:
 * `OoredooTheme.colors.accent`, `OoredooTheme.spacing.lg`, `OoredooTheme.sizes.header` ...
 * Text styles come from `MaterialTheme.typography` (see [OoredooTypography]).
 */
object OoredooTheme {
    val colors: OoredooColors
        @Composable @ReadOnlyComposable get() = LocalOoredooColors.current
    val spacing: Spacing = Spacing()
//        @Composable @ReadOnlyComposable get() = LocalSpacing.current
    val radius: Radius = Radius()
//        @Composable @ReadOnlyComposable get() = LocalRadius.current
    val sizes: Sizes = Sizes()
//        @Composable @ReadOnlyComposable get() = LocalSizes.current
}

/**
 * App theme. The kiosk does not follow the system dark mode (and does not use dynamic colour):
 * each screen picks its look, e.g. `Ooredoo_Robot_AppTheme(darkTheme = true)` for Idle.
 */
@Composable
fun Ooredoo_Robot_AppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkOoredooColors else LightOoredooColors
    val layoutDirection =
        if (LocalConfiguration.current.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        }

    val materialColors = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            background = colors.background,
            onBackground = colors.onBackground,
            surface = colors.surface,
            onSurface = colors.onBackground,
            surfaceVariant = colors.card,
            onSurfaceVariant = colors.onBackgroundMuted,
            outline = colors.divider,
            scrim = colors.scrim
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            background = colors.background,
            onBackground = colors.onBackground,
            surface = colors.surface,
            onSurface = colors.onBackground,
            surfaceVariant = colors.card,
            onSurfaceVariant = colors.onBackgroundMuted,
            outline = colors.divider,
            scrim = colors.scrim
        )
    }

    CompositionLocalProvider(
        LocalOoredooColors provides colors,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = OoredooTypography,
            shapes = OoredooShapes
        ) {
            // every dp / sp below scales with the real screen size
            ResponsiveScale(content)
        }
    }
}
