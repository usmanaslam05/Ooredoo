package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.pointerInput
import com.ooredoo_robot_app.ui.logs.LocalOpenLogs
import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RubikFamily
import com.ooredoo_robot_app.utils.DateTimeManager
import com.ooredoo_robot_app.utils.LanguageManager

@Composable
fun OoredooHeader(
    context: Context = LocalContext.current,//FIXME remove default value.
    modifier: Modifier = Modifier,
    showVenue: Boolean = true,          // "Web Summit Qatar · Doha" chip (Idle screen)
    showHomeButton: Boolean = false,
    showAccessibility: Boolean = false, // round accessibility button at the end (Plans & Services screens)    // white "Home" pill at the end (Home screen)
    clockColor: Color = BrandWhite,
    onHomeClick: () -> Unit = {},
    sendLanguageChangeEvent: (AppLanguages) -> Unit
){
    val sideMargin = OoredooTheme.spacing.screenHorizontal

    Box(
        modifier = modifier.wrapContentSize()
            .background(Color.Transparent)
    ) {
        ConstraintLayout(
            modifier = Modifier.fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            val (ooredooLogo, actions) = createRefs()

            Icon(
                painter = painterResource(R.drawable.ooredoo_logo),
                contentDescription = stringResource(R.string.header_ooredoo_logo_description),
                modifier = Modifier
                    .wrapContentSize()
                    .onHeld(LocalOpenLogs.current)
                    .constrainAs(ooredooLogo) {
                        start.linkTo(parent.start, margin = sideMargin)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    },
                tint = OoredooTheme.colors.primary
            )

            Row(
                modifier = Modifier.constrainAs(actions) {
                    end.linkTo(parent.end, margin = sideMargin)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showVenue) {
                    SummitChip()
                    Spacer(modifier = Modifier.width(10.dp))
                }
                ClockPill(
                    clockColor = clockColor
                )
                Spacer(modifier = Modifier.width(10.dp))
                LanguageToggle(sendLanguageChangeEvent = sendLanguageChangeEvent,context = context)
                if (showAccessibility) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(OoredooTheme.colors.surface)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_accessibility),
                            contentDescription = stringResource(R.string.header_accessibility_description),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(OoredooTheme.sizes.iconSm)
                        )
                    }
                }
                if (showHomeButton) {
                    Spacer(modifier = Modifier.width(10.dp))
                    HomePill(onClick = onHomeClick)
                }
            }
        }
    }

}

@Composable
private fun SummitChip(){
//    Row(
//        modifier = Modifier
//            .wrapContentSize()
//            .clip(PillShape)
//            .background(BrandWhite)
//            .padding(top = 17.dp, bottom = 17.dp, end = 30.dp, start = 25.dp),
//        verticalAlignment = Alignment.CenterVertically,
//    ) {
////        Box(
////            modifier = Modifier
////                .size(10.dp)
////                .background(OoredooTheme.colors.online, CircleShape)
////        )
////        Spacer(modifier = Modifier.width(7.dp))
//        Text(
//            text = stringResource(R.string.header_summit_location),
//            color = Color.Black,
//            style = MaterialTheme.typography.labelMedium.copy(
//                fontFamily = FontFamily(Font(R.font.rubik_regular)),
//                fontWeight = FontWeight.Normal,
//                fontSize = 22.sp,
//                lineHeight = 30.sp,
//                letterSpacing = 0.sp
//            ),
//            maxLines = 1
//        )
//    }

    Row(
        modifier = Modifier
            .size(width = 202.dp, height = 42.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFE0E0E0))
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.header_summit_location),
            color = Color.Black,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily(Font(R.font.rubik_regular)),
                fontWeight = FontWeight.Normal,
                fontSize = 22.sp,
                lineHeight = 30.sp,
                letterSpacing = 0.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun ClockPill(
    clockColor: Color
) {
    Box(
        modifier = Modifier
            .wrapContentSize()
//            .clip(PillShape)
//            .background(OoredooTheme.colors.surfaceStrong)
            .padding(vertical = 15.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = DateTimeManager.getCurrentTime(),
            color = clockColor,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = FontFamily(Font(R.font.rubik_medium)),
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp,
                lineHeight = 36.sp,
                letterSpacing = 0.sp
            ),
            maxLines = 1
        )
    }
}

enum class AppLanguages(val languageTag: String, val labelRes: Int) {
    English("en", R.string.header_language_en),
    Arabic("ar", R.string.header_language_ar)
}




@Composable
private fun LanguageToggle(
    sendLanguageChangeEvent: (AppLanguages) -> Unit,
    context: Context
) {
    val appLanguage = LocalConfiguration.current.locales[0]?.language

    val selectedLanguage = AppLanguages.entries.firstOrNull {
        it.languageTag.substringBefore("-") == appLanguage
    } ?: AppLanguages.English

    val optionWidth = 64.dp
    val optionHeight = 44.dp
    val containerPadding = 4.dp

    Row(
        modifier = Modifier
            .size(width = 136.dp, height = 52.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White)
            .padding(containerPadding)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLanguages.entries.forEach { language ->

            val isSelected = language == selectedLanguage

            Box(
                modifier = Modifier
                    .size(
                        width = optionWidth,
                        height = optionHeight
                    )
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (isSelected) Color.Black else Color.White
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = {
                            if (!isSelected) {
                                sendLanguageChangeEvent(selectedLanguage)
                                LanguageManager.changeLanguage(
                                    context,
                                    language.languageTag
                                )
                            }
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(language.labelRes),
                    color = if (isSelected) Color.White else Color.Black,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily(Font(R.font.rubik_medium)),
                        fontWeight = FontWeight.Medium,
                        fontSize = 22.sp,
                        lineHeight = 30.sp,
                        letterSpacing = 0.sp
                    )
                )
            }
        }
    }
}


//@Composable
//private fun LanguageToggle(
//    context: Context
//)
//{
//    val appLanguage = LocalConfiguration.current.locales[0]?.language
//
//    val selectedLanguage = AppLanguages.Arabic
//
//
//    val selectedIndex = AppLanguages.entries.indexOf(selectedLanguage)
//
//    val optionWidth = 64.dp
//    val optionHeight = 44.dp
//    val containerPadding = 4.dp
//
//    val thumbOffset by animateDpAsState(
//        targetValue = optionWidth * selectedIndex,
//        animationSpec = tween(durationMillis = 220),
//        label = "languageSliderPosition"
//    )
//
//    Box(
//        modifier = Modifier
//            .size(width = 136.dp, height = 52.dp)
//            .clip(RoundedCornerShape(999.dp))
//            .background(Color(0xFFEBF0F0))
//    ) {
//        // Animated selected language background
//        Box(
//            modifier = Modifier
//                .offset(
//                    x = containerPadding + thumbOffset,
//                    y = containerPadding
//                )
//                .size(width = optionWidth, height = optionHeight)
//                .clip(RoundedCornerShape(999.dp))
//                .background(OoredooTheme.colors.background)
//        )
//
//        Row(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(containerPadding)
//                .selectableGroup(),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            AppLanguages.entries.forEach { language ->
//                val isSelected = language == selectedLanguage
//
//                Box(
//                    modifier = Modifier
//                        .size(
//                            width = optionWidth,
//                            height = optionHeight
//                        )
//                        .selectable(
//                            selected = isSelected,
//                            role = Role.RadioButton,
//                            onClick = {
//                                if (!isSelected) {
//                                    LanguageManager.changeLanguage(
//                                        context,
//                                        language.languageTag
//                                    )
//                                }
//                            }
//                        ),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = stringResource(language.labelRes),
//                        color = if (isSelected) {
//                            OoredooTheme.colors.onBackground
//                        } else {
//                            OoredooTheme.colors.onBackground
//                        },
//                        style = MaterialTheme.typography.labelMedium.copy(
//                            fontFamily = FontFamily(Font(R.font.rubik_medium)),
//                            fontWeight = FontWeight.Medium,
//                            fontSize = 22.sp,
//                            lineHeight = 30.sp,
//                            letterSpacing = 0.sp
//                        )
//                    )
//                }
//            }
//        }
//    }
//}


//@Composable
//private fun LanguageToggle(
//    context: Context
//)
//{
//    val appLanguage = LocalConfiguration.current.locales[0]?.language
//    val selectedLanguage =
//        AppLanguages.entries.firstOrNull { it.languageTag == appLanguage }
//            ?: AppLanguages.English
//    val selectedIndex = AppLanguages.entries.indexOf(selectedLanguage)
//    val optionWidth = 61.dp
//    val optionHeight = 48.dp
//    val horizontalInset = 6.dp
//    val verticalInset = 5.dp
//    val thumbOffset by animateDpAsState(
//        targetValue = optionWidth * selectedIndex,
//        animationSpec = tween(durationMillis = 220),
//        label = "languageSliderPosition"
//    )
//
//    Box(
//        modifier = Modifier
//            .size(
//                width = optionWidth * AppLanguages.entries.size + horizontalInset * 2,
//                height = optionHeight + verticalInset * 2
//            )
//            .clip(PillShape)
//            .background(OoredooTheme.colors.surface)
//    ) {
//        Box(
//            modifier = Modifier
//                .offset(
//                    x = horizontalInset + thumbOffset,
//                    y = verticalInset
//                )
//                .size(width = optionWidth, height = optionHeight)
//                .clip(PillShape)
//                .background(OoredooTheme.colors.surfaceStrong)
//        )
//
//        Row(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(horizontal = horizontalInset, vertical = verticalInset)
//                .selectableGroup(),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            AppLanguages.entries.forEach { language ->
//                val isSelected = language == selectedLanguage
//                Box(
//                    modifier = Modifier
//                        .size(width = optionWidth, height = optionHeight)
//                        .selectable(
//                            selected = isSelected,
//                            role = Role.RadioButton,
//                            onClick = {
//                                if (!isSelected) {
//                                    LanguageManager.changeLanguage(context, language.languageTag)
//                                }
//                            }
//                        ),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = stringResource(language.labelRes),
//                        color = if (isSelected) OoredooTheme.colors.onSurfaceStrong else OoredooTheme.colors.onBackground,
//                        style = MaterialTheme.typography.labelMedium
//                    )
//                }
//            }
//        }
//    }
//}

@Preview(
    name = "21.5 Inch Tablet (1920x1080 mdpi)",
    device = "spec:width=1920px,height=1080px,dpi=160",
    showSystemUi = true
)
@Composable
fun OoredooHeaderPreview(){
    val context = LocalContext.current
    Ooredoo_Robot_AppTheme(darkTheme = true) {
        OoredooHeader(context, sendLanguageChangeEvent = {})
    }
}


private const val HOLD_TO_OPEN_MS = 3_000L

/** Calls [action] after a 3 second hold, so a visitor does not open the hidden logs by accident. */
private fun Modifier.onHeld(action: () -> Unit): Modifier = pointerInput(action) {
    awaitEachGesture {
        awaitFirstDown().consume()
        // null only when the finger is still down after the hold time
        val released = withTimeoutOrNull(HOLD_TO_OPEN_MS) {
            waitForUpOrCancellation()?.consume()
            true
        }
        if (released == null) action()
    }
}

/** White "Home" pill with a home icon. */
@Composable
private fun HomePill(onClick: () -> Unit) {
//    Row(
//        modifier = Modifier
//            .size(width = 142.dp, height = 52.dp)
//            .clip(RoundedCornerShape(999.dp))
//            .background(Color.White)
//            .clickable(onClick = onClick)
//            .border(
//                width = 3.dp,
//                color = BrandRed,
//                shape = RoundedCornerShape(999.dp)
//            )
//            .padding(horizontal = 24.dp),
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.spacedBy(12.dp)
//    )
//    {
//        // FIXME: replace the Material home icon with the home icon from Figma
//        Icon(
//            painter = painterResource(R.drawable.ic_home_1),
//            contentDescription = null,
//            tint = Color.Unspecified,
//            modifier = Modifier.size(20.dp)
//        )
//        Spacer(modifier = Modifier.width(8.dp))
//        Text(
//            text = stringResource(R.string.header_home),
//            color = BrandRed,
//            style = MaterialTheme.typography.labelMedium,
//            maxLines = 1
//        )
//    }

    Row(
        modifier = Modifier
            .size(width = 142.dp, height = 52.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .border(
                width = 3.dp,
                color = BrandRed,
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_home_1),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(20.dp)
        )

        Text(
            text = stringResource(R.string.header_home),
            color = BrandRed,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily(Font(R.font.rubik_bold)),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.sp
            ),
            maxLines = 1
        )
    }
}
