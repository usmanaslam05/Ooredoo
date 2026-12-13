package com.ooredoo_robot_app.core.design_system.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/*
 * Ooredoo kiosk colour tokens.
 *
 * Source: Figma "obot - Dev File". Values marked (sampled) were read from rendered frames and
 * values marked (est.) were estimated. Re-check both against Figma styles/variables when the
 * Figma MCP quota allows and adjust here only: screens must read colours from
 * [OoredooTheme.colors], never hardcode them.
 */

// ---- Palette (raw values) -------------------------------------------------------------------

// Brand
val BrandRed = Color(0xFFED1C24)           // brand red, logo, primary actions
val BrandRedBright = Color(0xFFFF2B2B)     // (sampled) accent text on dark, e.g. "obot."
val BrandRedLight = Color(0xFFE04242)     // (sampled) accent text on dark, e.g. "obot."
val BrandRedTint = Color(0xFFFDE8E9)       // (est.) soft red surface, e.g. End conversation pill

// Neutrals
val Ink = Color(0xFF141414)                  // (sampled) text / dark controls on light screens
val InkMuted = Color(0xFF6B6568)             // (est.) secondary text on light screens
val Paper = Color(0xFFF6F4F3)               // (sampled) light screen background
val White = Color(0xFFFFFFFF)
val LineLight = Color(0xFFE7E3E2)            // (est.) dividers / borders on light screens
val LineGrey = Color(0xFF6B6868)
val PaperGray = Color(0xFFF6F4F3)


// Dark (Idle / attract) screens
val Night = Color(0xFF12090B)                // (sampled) dark screen background
val NightSurface = Color(0xFF251C1E)         // (sampled) chips, pills on dark
val NightCard = Color(0xFF331F22)            // (sampled) cards on dark (white ~14% over Night)
val NightMuted = Color(0xFFC2B7BB)           // (sampled) secondary text on dark
val LineDark = Color(0x1FFFFFFF)             // (est.) dividers on dark (white 12%)

// Status
// Premium (VIP) plan card
val GoldLight = Color(0xFFF4E1AE)              // (est.) gold highlight
val GoldMedium = Color(0xFFD9B66C)              // (est.) gold highlight
val Gold = Color(0xFFD8BE7C)                   // (est.) gold text / borders
val GoldDark = Color(0xFFB8904A)               // (est.) gold gradient end
val PremiumDark = Color(0xFF14100E)            // (est.) premium card background
val PremiumGlow = Color(0xFF4A3F2A)            // (est.) warm glow in the card corner
val OnlineGreen = Color(0xFF12B76A)          // (sampled) online dot
val PromoMagenta = Color(0xFFA61B5B)         // (sampled) promo artwork glow

// Overlays
val Scrim = Color(0x80000000)                // (est.) dim behind sheets and dialogs

// Promotional

val PromotionalBgColor = Color(0x12FFFFFF)
val PromotionalBorderColor = Color(0x1AFFFFFF)

val HomeBackgroundColor = Color(0xFFF6F4F3)
val CategoryTileColor = Color(0xFFFFFFFF)
val labelColor = Color(0xFF6F6664)
val BrandWhite = Color(0xFFFFFFFF)

val blackBorder = Color(0xFF141414)
val darkGrayBg = Color(0xFFE2DCDA)

val BrandOrange = Color(0xFFF79009)

val LoaderBackground = Color(0x8C141414)
val TabColor = Color(0xFFE5EFFF)
val TabTextColor = Color(0xFF0047BB)

/*
 * Legacy names used by OoredooHeader.kt. NOTE: these four values were overwritten while the
 * design system was written and are re-created here as best guesses mapped to the new tokens.
 * Restore the originals from Android Studio (Local History on this file) if they differed.
 */
val ooredooRed = BrandRed
val ooredooBackground = NightSurface   // guess: venue chip background on the dark header
val ooredooGreen = OnlineGreen         // guess: online dot
val clockBlack = Ink                   // guess: clock text colour
val toggleBackground = NightSurface    // guess: language toggle background
val PromotionBackground = PromotionalBgColor
val PromotionBorder = PromotionalBorderColor

// ---- Semantic roles -------------------------------------------------------------------------


@Immutable
data class OoredooColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,           // chips, pills, bubbles
    val surfaceStrong: Color,     // selected/inverse controls (dark pill on light, white on dark)
    val onSurfaceStrong: Color,
    val card: Color,              // content cards
    val onBackground: Color,      // primary text
    val onBackgroundMuted: Color, // secondary text
    val primary: Color,           // brand red
    val onPrimary: Color,
    val primaryTint: Color,       // soft red surface
    val accent: Color,            // red used for text/icons on this background
    val divider: Color,
    val online: Color,
    val scrim: Color
)

val LightOoredooColors = OoredooColors(
    isDark = false,
    background = Paper,
    surface = White,
    surfaceStrong = Ink,
    onSurfaceStrong = White,
    card = White,
    onBackground = Ink,
    onBackgroundMuted = InkMuted,
    primary = BrandRed,
    onPrimary = White,
    primaryTint = BrandRedTint,
    accent = BrandRed,
    divider = LineGrey,
    online = OnlineGreen,
    scrim = Scrim
)

val DarkOoredooColors = OoredooColors(
    isDark = true,
    background = Night,
    surface = NightSurface,
    surfaceStrong = White,
    onSurfaceStrong = Ink,
    card = NightCard,
    onBackground = White,
    onBackgroundMuted = NightMuted,
    primary = BrandRed,
    onPrimary = White,
    primaryTint = NightSurface,
    accent = BrandRedBright,
    divider = LineDark,
    online = OnlineGreen,
    scrim = Scrim
)
