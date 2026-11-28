//package com.ooredoo_robot_app.ui.components
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.BoxWithConstraints
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.layout.wrapContentHeight
//import androidx.compose.foundation.layout.wrapContentSize
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.Icon
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.constraintlayout.compose.ConstraintLayout
//import androidx.constraintlayout.compose.Dimension
//import com.ooredoo_robot_app.R
//import com.ooredoo_robot_app.core.design_system.DesignScale
//import com.ooredoo_robot_app.core.design_system.theme.ooredooRed
//
///** Colour variant of the header: [Dark] sits on dark screens (Idle), [Light] on light screens. */
//enum class AppHeaderStyle { Dark, Light }
//
//enum class AppLanguage(val label: String) { English("EN"), Arabic("ع") }
//
//private const val HEADER_DESIGN_WIDTH = 928f
//
//private class HeaderColors(
//    val chipBackground: Color,
//    val chipText: Color,
//    val clockBackground: Color,
//    val clockText: Color,
//    val toggleBackground: Color,
//    val toggleSelectedBackground: Color,
//    val toggleSelectedText: Color,
//    val toggleUnselectedText: Color,
//    val circleBackground: Color,
//    val circleIcon: Color
//)
//
//// Sampled from the Figma "Header" instance on the Idle (dark) and Quick explore (light) frames.
//private val DarkHeaderColors = HeaderColors(
//    chipBackground = Color(0xFF251C1E),
//    chipText = Color.White,
//    clockBackground = Color.White,
//    clockText = Color(0xFF141414),
//    toggleBackground = Color(0xFF251C1E),
//    toggleSelectedBackground = Color.White,
//    toggleSelectedText = Color(0xFF141414),
//    toggleUnselectedText = Color.White,
//    circleBackground = Color(0xFF251C1E),
//    circleIcon = Color.White
//)
//
//private val LightHeaderColors = HeaderColors(
//    chipBackground = Color.White,
//    chipText = Color(0xFF141414),
//    clockBackground = Color(0xFF141414),
//    clockText = Color.White,
//    toggleBackground = Color.White,
//    toggleSelectedBackground = Color(0xFF141414),
//    toggleSelectedText = Color.White,
//    toggleUnselectedText = Color(0xFF141414),
//    circleBackground = Color.White,
//    circleIcon = Color(0xFF141414)
//)
//
//private val OnlineGreen = Color(0xFF12B76A)
//
///**
// * Top bar shown on every kiosk screen: Ooredoo logo on the start side, then venue chip, clock
// * and language toggle (plus an optional accessibility button) on the end side.
// *
// * The header is transparent; the screen provides the background. Sizes come from the 928 px
// * wide Figma "Header" instance and scale to the available width.
// */
//@Composable
//fun AppHeader(
//    modifier: Modifier = Modifier,
//    style: AppHeaderStyle = AppHeaderStyle.Dark,
//    venue: String = "Web Summit Qatar · Doha",
//    time: String = "10:30",
//    language: AppLanguage = AppLanguage.English,
//    onLanguageChange: (AppLanguage) -> Unit = {},
//    showAccessibility: Boolean = false,
//    onAccessibilityClick: () -> Unit = {}
//) {
//    val colors = if (style == AppHeaderStyle.Dark) DarkHeaderColors else LightHeaderColors
//
//    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
//        val scale = DesignScale(maxWidth.value / HEADER_DESIGN_WIDTH)
//
//        with(scale) {
//            ConstraintLayout(modifier = Modifier.fillMaxWidth().wrapContentHeight()
//                .padding(12.dp)) {
//                val (ooredooLogo, actions) = createRefs()
//
//                Icon(
//                    painter = painterResource(R.drawable.ooredoo_logo),
//                    contentDescription = "Ooredoo Logo",
//                    modifier = Modifier
//                        .wrapContentSize()
//                        .constrainAs(ooredooLogo) {
//                            start.linkTo(parent.start)
//                            top.linkTo(parent.top)
//                            bottom.linkTo(parent.bottom)
//                        },
//                    tint = ooredooRed
//                )
//
//                Row(
//                    modifier = Modifier.constrainAs(actions) {
//                        start.linkTo(ooredooLogo.end, margin = 130.dp)
//                        end.linkTo(parent.end)
//                        top.linkTo(parent.top)
//                        bottom.linkTo(parent.bottom)
//                        Dimension.fillToConstraints
//                    },
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.spacedBy(14.dpx)
//                ) {
//                    VenueChip(scale, venue, colors)
//                    ClockPill(scale, time, colors)
//                    LanguageToggle(scale, language, onLanguageChange, colors)
//                    if (showAccessibility) {
//                        AccessibilityButton(scale, onAccessibilityClick, colors)
//                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun VenueChip(scale: DesignScale, text: String, colors: HeaderColors) {
//    with(scale) {
//        Row(
//            modifier = Modifier
//                .wrapContentSize()
//                .clip(RoundedCornerShape(50))
//                .background(colors.chipBackground)
//                .padding(top = 17.dp, bottom = 17.dp, end = 30.dp, start = 25.dp),
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(12.dpx)
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(14.dpx)
//                    .background(OnlineGreen, CircleShape)
//            )
//            Spacer(modifier = Modifier.width(7.dp))
//            Text(
//                text = text,
//                color = colors.chipText,
//                fontSize = 24.spx,
//                fontWeight = FontWeight.Medium,
//                maxLines = 1
//            )
//        }
//    }
//}
//
//@Composable
//private fun ClockPill(scale: DesignScale, time: String, colors: HeaderColors) {
//    with(scale) {
//        Box(
//            modifier = Modifier
//                .height(64.dpx)
//                .clip(RoundedCornerShape(50))
//                .background(colors.clockBackground)
//                .padding(horizontal = 28.dpx),
//            contentAlignment = Alignment.Center
//        ) {
//            Text(
//                text = time,
//                color = colors.clockText,
//                fontSize = 28.spx,
//                fontWeight = FontWeight.Bold,
//                maxLines = 1
//            )
//        }
//    }
//}
//
//@Composable
//private fun LanguageToggle(
//    scale: DesignScale,
//    selected: AppLanguage,
//    onSelect: (AppLanguage) -> Unit,
//    colors: HeaderColors
//) {
//    with(scale) {
//        Row(
//            modifier = Modifier
//                .height(72.dpx)
//                .clip(RoundedCornerShape(50))
//                .background(colors.toggleBackground)
//                .padding(6.dpx),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            AppLanguage.entries.forEach { language ->
//                val isSelected = language == selected
//                Box(
//                    modifier = Modifier
//                        .height(60.dpx)
//                        .clip(RoundedCornerShape(50))
//                        .background(
//                            if (isSelected) colors.toggleSelectedBackground else Color.Transparent
//                        )
//                        .clickable { onSelect(language) }
//                        .padding(horizontal = 24.dpx),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = language.label,
//                        color = if (isSelected) colors.toggleSelectedText else colors.toggleUnselectedText,
//                        fontSize = 28.spx,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun AccessibilityButton(scale: DesignScale, onClick: () -> Unit, colors: HeaderColors) {
//    with(scale) {
//        Box(
//            modifier = Modifier
//                .size(72.dpx)
//                .clip(CircleShape)
//                .background(colors.circleBackground)
//                .clickable(onClick = onClick),
//            contentAlignment = Alignment.Center
//        ) {
//            Icon(
//                painter = painterResource(R.drawable.ic_accessibility),
//                contentDescription = "Accessibility",
//                modifier = Modifier.size(36.dpx),
//                tint = colors.circleIcon
//            )
//        }
//    }
//}
//
//@Preview(showBackground = true, backgroundColor = 0xFF12090B,
//    name = "21.5 Inch Tablet (1920x1080 mdpi)",
//    device = "spec:width=1920px,height=1080px,dpi=160"
//)
//@Composable
//fun AppHeaderDarkPreview() {
//    AppHeader(
//        style = AppHeaderStyle.Dark,
//        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
//    )
//}
//
//@Preview(showBackground = true, backgroundColor = 0xFFF6F4F3,
//    name = "21.5 Inch Tablet (1920x1080 mdpi)",
//    device = "spec:width=1920px,height=1080px,dpi=160")
//@Composable
//fun AppHeaderLightPreview() {
//    AppHeader(
//        style = AppHeaderStyle.Light,
//        showAccessibility = true,
//        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
//    )
//}
