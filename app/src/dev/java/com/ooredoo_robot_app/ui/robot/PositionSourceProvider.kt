package com.ooredoo_robot_app.ui.robot

import android.content.Context

private var source: PositionSource? = null

/** dev build: the phone. Kept for the life of the app, so the position survives leaving the screen. */
fun positionSource(context: Context): PositionSource =
    source ?: PhonePositionSource(context.applicationContext).also { source = it }
