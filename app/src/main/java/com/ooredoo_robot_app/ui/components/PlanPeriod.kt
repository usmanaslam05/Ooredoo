package com.ooredoo_robot_app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ooredoo_robot_app.R

/** The plans API gives the period as "/month", the visitor sees it in the app language. */
@Composable
fun periodLabel(period: String): String =
    if (period == "/month") stringResource(R.string.per_month) else period
