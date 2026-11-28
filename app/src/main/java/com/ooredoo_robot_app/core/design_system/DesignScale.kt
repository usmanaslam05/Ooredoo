//package com.ooredoo_robot_app.core.design_system
//
//import androidx.compose.runtime.Immutable
//import androidx.compose.ui.unit.Dp
//import androidx.compose.ui.unit.TextUnit
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//
///** Width of the Figma frames (1080x1920 kiosk portrait). */
//const val DESIGN_WIDTH_PX = 1080f
//
///**
// * Converts pixel values read from the Figma frames (1080 px wide) into dp/sp so a screen
// * keeps the same proportions on any display density or size.
// *
// * Usage: `with(scale) { 76.dpx }` or `with(scale) { 44.spx }`.
// */
//@Immutable
//class DesignScale(private val factor: Float) {
//    val Int.dpx: Dp get() = (this * factor).dp
//    val Int.spx: TextUnit get() = (this * factor).sp
//}
//
///** Builds a [DesignScale] from the width the screen is actually drawn in. */
//fun designScaleFor(availableWidth: Dp): DesignScale = DesignScale(availableWidth.value / DESIGN_WIDTH_PX)
