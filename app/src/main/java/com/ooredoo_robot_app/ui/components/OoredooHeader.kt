package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape

@Composable
fun OoredooHeader(){
    val sideMargin = OoredooTheme.spacing.screenHorizontal

    Box(
        modifier = Modifier.wrapContentSize()
            .background(Color.Transparent)
    ) {
        ConstraintLayout(
            modifier = Modifier.fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            val (ooredooLogo, actions) = createRefs()

            Icon(
                painter = painterResource(R.drawable.ooredoo_logo),
                contentDescription = "Ooredoo Logo",
                modifier = Modifier
                    .wrapContentSize()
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
                SummitChip()
                Spacer(modifier = Modifier.width(20.dp))
                ClockPill()
                Spacer(modifier = Modifier.width(20.dp))
                LanguageToggle()
            }
        }
    }

}

@Composable
private fun SummitChip(){
    Row(
        modifier = Modifier
            .wrapContentSize()
            .clip(PillShape)
            .background(OoredooTheme.colors.surface)
            .padding(top = 17.dp, bottom = 17.dp, end = 30.dp, start = 25.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(OoredooTheme.colors.online, CircleShape)
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = "Web Summit Qatar · Doha",
            color = OoredooTheme.colors.onBackground,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1
        )
    }
}

@Composable
private fun ClockPill() {
    Box(
        modifier = Modifier
            .wrapContentSize()
            .clip(PillShape)
            .background(OoredooTheme.colors.surfaceStrong)
            .padding(vertical = 15.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "10:30",
            color = OoredooTheme.colors.onSurfaceStrong,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
    }
}

enum class AppLanguages(val label: String) { English("EN"), Arabic("ع") }

@Composable
private fun LanguageToggle(

) {
    val selected = AppLanguages.Arabic
    Row(
        modifier = Modifier
            .wrapContentSize()
            .clip(PillShape)
            .background(OoredooTheme.colors.surface)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLanguages.entries.forEach { language ->
            val isSelected = language == selected
            Box(
                modifier = Modifier
                    .size(
                        width = 61.dp,
                        height = 48.dp
                    )
                    .clip(PillShape)
                    .background(
                        if (isSelected) OoredooTheme.colors.surfaceStrong else Color.Transparent
                    )
                    .clickable {  },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = language.label,
                    color = if (isSelected) OoredooTheme.colors.onSurfaceStrong else OoredooTheme.colors.onBackground,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Preview(
    name = "21.5 Inch Tablet (1920x1080 mdpi)",
    device = "spec:width=1920px,height=1080px,dpi=160",
    showSystemUi = true
)
@Composable
fun OoredooHeaderPreview(){
    Ooredoo_Robot_AppTheme(darkTheme = true) {
        OoredooHeader()
    }
}
