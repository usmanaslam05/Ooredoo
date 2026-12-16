package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RubikFamily
import com.ooredoo_robot_app.core.design_system.theme.TabColor
import com.ooredoo_robot_app.core.design_system.theme.TabTextColor

enum class AccountType {
    Personal,
    Business
}

@Composable
fun OoredooTabs(
    modifier: Modifier = Modifier,
    selectedTab: AccountType = AccountType.Personal,
    onTabSelected: (AccountType) -> Unit = {}
) {
    val colors = OoredooTheme.colors

    // Outer white pill: 928 x 98 in Figma
    Row(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(928f / 98f) // 928 x 98 in Figma: height follows the width
            .clip(PillShape)
            .background(colors.surface)
            .border(1.dp, colors.divider, PillShape)
            .padding(9.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccountType.entries.forEach { accountType ->
            val isSelected = accountType == selectedTab

            // Each tab: 451 x 80
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(PillShape)
                    .background(if (isSelected) Color(0xFFE5EFFF)  else Color.Transparent)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { onTabSelected(accountType) }
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = stringResource(
                        when (accountType) {
                            AccountType.Personal -> R.string.all_services_personal_tab
                            AccountType.Business -> R.string.all_services_business_tab
                        }
                    ),
                    style = TextStyle(
                        fontFamily = RubikFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 28.sp,
                        lineHeight = 42.sp,
                        letterSpacing = 0.sp
                    ),
                    color = if (isSelected) Color(0xFF0047BB) else Color(0xFF595959)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F4F3, widthDp = 1080)
@Composable
fun OoredooTabsPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        OoredooTabs(modifier = Modifier.padding(horizontal = 76.dp, vertical = 24.dp))
    }
}
