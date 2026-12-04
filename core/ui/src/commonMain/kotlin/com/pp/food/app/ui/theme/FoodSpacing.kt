package com.pp.food.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class FoodSpacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp,
    val iconSm: Dp = 16.dp,
    val iconMd: Dp = 24.dp,
    val iconLg: Dp = 28.dp,
    val touch: Dp = 48.dp,
    val buttonHeight: Dp = 52.dp,
    val cardAccent: Dp = 4.dp,
    val thumb: Dp = 64.dp,
    val productThumb: Dp = 72.dp,
    val suggestionPanel: Dp = 160.dp,
    val hairline: Dp = 1.dp,
)

val DefaultFoodSpacing = FoodSpacing()
