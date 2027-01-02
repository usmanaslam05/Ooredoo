package com.ooredoo_robot_app.core.design_system.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R

/*
 * Ooredoo kiosk type scale. Font: Outfit.
 *
 * Sizes are derived from the Figma text-box heights (Outfit line height is about 1.26 x size),
 * with 1 Figma px = 1 dp/sp. Re-check against Figma text styles when the MCP quota allows.
 */

val OutfitFamily = FontFamily(
    Font(R.font.outfit_light, FontWeight.Light),
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold),
    Font(R.font.outfit_extrabold, FontWeight.ExtraBold)
)

val RubikFamily = FontFamily(
    Font(R.font.rubik_light, FontWeight.Light),
    Font(R.font.rubik_regular, FontWeight.Normal),
    Font(R.font.rubik_medium, FontWeight.Medium),
    Font(R.font.rubik_semi_bold, FontWeight.SemiBold),
    Font(R.font.rubik_bold, FontWeight.Bold),
    Font(R.font.rubik_extra_bold, FontWeight.ExtraBold)
)

private fun style(size: Int, lineHeight: Int, weight: FontWeight, letterSpacing: Double = 0.0) =
//    TextStyle(
//        fontFamily = OutfitFamily,
//        fontWeight = weight,
//        fontSize = size.sp,
//        lineHeight = lineHeight.sp,
//        letterSpacing = letterSpacing.sp
//    )
    TextStyle(
        fontFamily = RubikFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp
    )

/* Home headline ("What can I help you discover today?"): Outfit bold 64, line 102%, spacing -2% */
val HomeHeadlineStyle = TextStyle(
    fontFamily = OutfitFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 64.sp,
    lineHeight = 1.02.em,
    letterSpacing = (-0.02).em,
    // Figma "leading-trim: none"
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
)

val OoredooTypography = Typography(
    // Hero greeting ("Hello, I'm obot.")
    displayLarge = style(106, 133, FontWeight.Bold, -1.0),
    // Big titles (plan name on sheets, dialog headline)
    displayMedium = style(56, 70, FontWeight.Bold, -0.5),
    // Prices, primary call to action ("Tap anywhere to start")
    displaySmall = style(48, 60, FontWeight.Bold),

    // Section titles ("Browse by category")
    headlineLarge = style(40, 50, FontWeight.SemiBold),
    // Card titles
    headlineMedium = style(32, 40, FontWeight.SemiBold),
    headlineSmall = style(28, 35, FontWeight.SemiBold),

    // Sub-headings, wake word hint, chat prompts
    titleLarge = style(28, 35, FontWeight.Medium),
    titleMedium = style(24, 30, FontWeight.SemiBold),
    titleSmall = style(22, 28, FontWeight.Medium),

    // Body copy
    bodyLarge = style(24, 30, FontWeight.Normal),
    bodyMedium = style(20, 25, FontWeight.Normal),
    bodySmall = style(18, 23, FontWeight.Normal),

    // Buttons, chips, pills, badges
    labelLarge = style(24, 30, FontWeight.SemiBold),
    labelMedium = style(20, 25, FontWeight.Medium),
    labelSmall = style(15, 19, FontWeight.Bold, 0.5)
)
