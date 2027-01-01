package com.ooredoo_robot_app.ui.robot

import androidx.compose.runtime.Composable

/** qa and uat builds: the robot itself. */
fun robotNavigator(): RobotNavigator = SdkRobotNavigator()

/** Only dev builds have a pretend robot to control. */
@Composable
fun FakeRobotPanel() = Unit
