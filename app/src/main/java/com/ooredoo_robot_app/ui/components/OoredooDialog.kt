package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.ResponsiveScale
import com.ooredoo_robot_app.core.design_system.theme.designSize
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * Dialog with the obot icon sitting half way over the top edge of a white rounded card.
 * [content] is shown inside the card.
 */
@Composable
fun OoredooDialog(
    onDismissRequest: () -> Unit = {},
    // usePlatformDefaultWidth = false so the dialog can use the full width we give it
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    obotIconSize: Dp = 180.dp,
    content: @Composable () -> Unit = {}
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        // A Dialog is a new window and gets the real screen density again,
        // so the responsive scale has to be applied inside it too.
        ResponsiveScale {
            OoredooDialogContent(
                obotIconSize = obotIconSize,
                content = content
            )
        }
    }
}

/** The dialog layout without the Dialog window, so it can also be previewed. */
@Composable
fun OoredooDialogContent(
    modifier: Modifier = Modifier,
    obotIconSize: Dp = 180.dp,
    content: @Composable () -> Unit = {}
) {
    // icon size: 220 px on the 1080 px wide design, scaled with the screen width
    val iconSize = designSize(220f)

    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 76.dp)
    ) {
        val (cardConstraint, obotIconConstraint) = createRefs()

        /* Card: starts half an icon below the top so the icon can overlap its edge */
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(48.dp))
                .background(Color.White)
                .padding(top = iconSize / 2)
                .constrainAs(cardConstraint) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    // the card starts at the vertical centre of the icon
                    top.linkTo(obotIconConstraint.top, margin = iconSize / 2)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                }
        ) {
            content()
        }

        /* Obot icon centred on the top edge of the card */
        Box(modifier = Modifier.size(iconSize).constrainAs(obotIconConstraint) {
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            top.linkTo(parent.top)
        }){
            ObotIcon(size = iconSize)
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFB0B0B0,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun OoredooDialogPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        OoredooDialogContent {
            EndSessionContent()
        }
    }
}
