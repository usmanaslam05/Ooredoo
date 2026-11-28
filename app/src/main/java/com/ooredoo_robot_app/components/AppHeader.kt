package com.ooredoo_robot_app.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp


@Composable
fun AppHeaderLayout(
    modifier: Modifier = Modifier,
    statusText: String = "Web Summit Qatar · Doha",
    timerValue: String = "10:30",
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {

        // Screen Content
        content()

        // App Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    horizontal = 32.dp,
                    vertical = 16.dp
                )
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Ooredoo Logo
            Text(
                text = "ooredoo",
                color = Color(0xFFED1C2E),
                fontSize = 29.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1.5).sp
            )

            // Status and Timer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                // Status Box
                Surface(
                    color = Color(0xFF292329).copy(alpha = 0.9f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 14.dp,
                            vertical = 10.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {

                        // Online Indicator
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(
                                    color = Color(0xFF00C98D),
                                    shape = CircleShape
                                )
                        )

                        Text(
                            text = statusText,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Timer Box
                Surface(
                    color = Color(0xFFF4F4F4),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = timerValue,
                        modifier = Modifier.padding(
                            horizontal = 15.dp,
                            vertical = 10.dp
                        ),
                        color = Color(0xFF171717),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun AppHeaderPreview(){
    AppHeaderLayout(
        statusText = "Online",
        timerValue = "00:00"
    ) {
        // Content goes here
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .background(Color.LightGray),
//            contentAlignment = Alignment.Center
//        ) {
//            Text(text = "This is the screen content behind the header")
//        }

    }

}