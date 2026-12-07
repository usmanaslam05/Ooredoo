package com.ooredoo_robot_app.ui.test

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import com.ooredoo_robot_app.utils.PreviewDimen

@Composable
fun TestScreen(){
    ConstraintLayout(
        modifier = Modifier.fillMaxSize()
    ) {
        val (
            btnSpeakConstraint,
        ) = createRefs()

        Button(
            modifier = Modifier.wrapContentSize()
                .constrainAs(btnSpeakConstraint){
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                },
            onClick = {

            }
        ) {
            Text(
                text = "Tap and robot will greet"
            )
        }
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun TestScreenPreview(){
    TestScreen()
}