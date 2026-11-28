package com.ooredoo_robot_app.ui.welcome

import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.components.AppHeaderLayout
import com.ooredoo_robot_app.ui.VoiceCommandViewModel
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.utils.SpeechToTextUtils
import com.ooredoo_robot_app.utils.TextToSpeechUtils

@Composable
fun GoBotWelcomeScreen(
    onStart: () -> Unit = {},
    // Shared, activity-scoped ViewModel so the socket is the same one every screen sees.
    screenViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
) {
    val uiState by screenViewModel.uiState.collectAsState()
    val connectionState by screenViewModel.connectionState.collectAsState()
    val latestMessage by screenViewModel.latestMessage.collectAsState()
    val context = LocalContext.current


//    LaunchedEffect(latestMessage) {
//        latestMessage?.let {
//            when {
//                it.msg?.contains("home") == true -> {
//                    onStart()
//                }
//                else -> {
//                    Toast.makeText(context,"No such screen exist", Toast.LENGTH_LONG).show()
//                }
//            }
//        }
//    }

    LaunchedEffect(uiState) {
        when(val response = uiState){
            is BaseUiState.Success<*> -> {
//                when(val message = response.response){
//                    is String -> {
//                        if (message.isEmpty()) {
//                            screenViewModel.onSpeechError("The welcome message is unavailable.")
//                        } else {
//                            SpeechToTextUtils.pauseListening()
//                            TextToSpeechUtils.speak(
//                                text = message,
//                                onComplete = SpeechToTextUtils::resumeListening,
//                                onError = { speechError ->
//                                    SpeechToTextUtils.resumeListening()
//                                    screenViewModel.onSpeechError(speechError)
//                                }
//                            )
//                        }
//                    }
//                    else -> {}
//                }


            }
            is BaseUiState.Error<*> -> {
                Toast.makeText(context, response.msg, Toast.LENGTH_LONG).show()
                screenViewModel.clearError()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Button(
            modifier = Modifier.width(200.dp),
            enabled = uiState !is BaseUiState.Loading,
            onClick = {
                screenViewModel.onConnectionButtonClicked()
            }
        ){
            Text(
                text = if (connectionState is WebSocketConnectionState.Connected) {
                    "Disconnect"
                } else {
                    "Connect"
                }
            )
        }

        Text(
            text = "Connection: ${
                when (val state = connectionState) {
                    WebSocketConnectionState.Connected -> "Connected"
                    WebSocketConnectionState.Connecting -> "Connecting"
                    WebSocketConnectionState.Disconnected -> "Disconnected"
                    is WebSocketConnectionState.Disconnecting -> "Disconnecting"
                    is WebSocketConnectionState.Failed -> "Failed: ${state.message}"
                }
            }"
        )

        Text(
            text = latestMessage?.let { "Last message: ${it.event}: ${it.payload ?: it.msg.orEmpty()}" }
                ?: "No message received"
        )

        Text(
            modifier = Modifier.size(200.dp),
            text = when(val response = uiState){
                is BaseUiState.Error<*> -> {
                    "Error: ${response.msg}"
                }
                BaseUiState.Idle -> {
                    "Idle"
                }
                BaseUiState.Loading -> {
                    "Loading"
                }
                is BaseUiState.Success<*> -> {
                    "Success: ${response.msg}"
                }
            }
        )
    }

//    GoBotWelcomeContent(
//        uiState = uiState,
//        onStart = {
////            Toast.makeText(context, "You can now record", Toast.LENGTH_SHORT).show()
////            screenViewModel.onStartClicked()
//            screenViewModel.establishWebSocketConnection()
//        }
//    )
}

@Composable
private fun GoBotWelcomeContent(
    uiState: BaseUiState,
    onStart: () -> Unit
) {

    AppHeaderLayout(
        statusText = "Web Summit Qatar · Doha",
        timerValue = "10:30"
    ) {

        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF100B12),
                            Color(0xFF190809),
                            Color(0xFF10080A)
                        )
                    )
                )
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {

            val (
                greeting,
                description,
                hintLabel,
                hint,
                offer,
                startButton
            ) = createRefs()

            // Percentage guidelines
            val greetingGuide = createGuidelineFromTop(0.24f)
            val hintGuide = createGuidelineFromTop(0.59f)
            val offerGuide = createGuidelineFromTop(0.75f)

            // Greeting
            Column(
                modifier = Modifier.constrainAs(greeting) {
                    top.linkTo(greetingGuide)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Hello, I'm",
                    color = Color.White,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "GoBot.",
                    color = Color(0xFFED1C2E),
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Description
            Text(
                text = "Your guide to Web Summit Qatar — booths, talks,\nplans and more.",
                modifier = Modifier.constrainAs(description) {
                    top.linkTo(greeting.bottom, 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
                color = Color(0xFFBDB5B7),
                fontSize = 15.sp,
                lineHeight = 23.sp,
                textAlign = TextAlign.Center
            )

            // Hint Label
            Text(
                text = "TRY SAYING",
                modifier = Modifier.constrainAs(hintLabel) {
                    top.linkTo(hintGuide)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
                color = Color(0xFF92898C),
                fontSize = 10.sp,
                letterSpacing = 1.sp
            )

            // Suggested Question
            Text(
                text = "“Where's the Ooredoo booth?”",
                modifier = Modifier.constrainAs(hint) {
                    top.linkTo(hintLabel.bottom, 12.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            // Promotional Banner
            Surface(
                modifier = Modifier.constrainAs(offer) {
                    top.linkTo(offerGuide)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
                color = Color(0xFF292024),
                shape = RoundedCornerShape(18.dp)
            ) {

                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Surface(
                        color = Color(0xFFED1C2E),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "NEW",
                            modifier = Modifier.padding(
                                horizontal = 9.dp,
                                vertical = 6.dp
                            ),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "iPhone 18 Pro Max",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Zero downpayment with any Shahry plan.",
                            color = Color(0xFFAAA0A3),
                            fontSize = 10.sp
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "QAR 249",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "/month",
                            color = Color(0xFFAAA0A3),
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Start Button
            Surface(
                modifier = Modifier.constrainAs(startButton) {
                    bottom.linkTo(parent.bottom, 55.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
                color = Color.White,
                shape = RoundedCornerShape(50.dp),
                enabled = uiState !is BaseUiState.Loading,
                onClick = onStart
            ) {

                Row(
                    modifier = Modifier.padding(
                        horizontal = 24.dp,
                        vertical = 17.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "☝",
                        color = Color(0xFFED1C2E),
                        fontSize = 20.sp
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = "Tap anywhere to start",
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "المس للبدء",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}



@Preview(showSystemUi = true)
@Composable
fun GoBotWelcomeScreenPreview(){
    GoBotWelcomeScreen()
//    GoBotWelcomeContent(
//        uiState = BaseUiState.Idle,
//        onStart = {}
//    )
}