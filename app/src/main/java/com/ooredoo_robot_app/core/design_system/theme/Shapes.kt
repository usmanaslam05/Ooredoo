package com.ooredoo_robot_app.core.design_system.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val OoredooShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius().xs),
    small = RoundedCornerShape(Radius().sm),
    medium = RoundedCornerShape(Radius().md),
    large = RoundedCornerShape(Radius().lg),
    extraLarge = RoundedCornerShape(Radius().xl)
)

val PillShape = RoundedCornerShape(percent = 50)
val RoundShape = CircleShape
//val PromotionContainerShape = RoundedCornerShape(32.dp)