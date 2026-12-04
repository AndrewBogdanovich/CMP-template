package com.pp.food.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import com.pp.food.app.ui.theme.FoodTheme

@Composable
fun FoodCard(
    modifier: Modifier = Modifier,
    accentColor: Color = FoodTheme.colors.primary,
    elevated: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    val shapes = FoodTheme.shapes
    val elevation = FoodTheme.elevation
    val shape = shapes.md
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .then(
                if (elevated) {
                    Modifier.shadow(
                        elevation = elevation.sm,
                        shape = shape,
                        clip = false,
                        ambientColor = colors.scrim.copy(alpha = 0.08f),
                        spotColor = colors.scrim.copy(alpha = 0.12f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(colors.surfaceRaised)
            .border(BorderStroke(spacing.hairline, colors.outlineSubtle), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Box(
            modifier = Modifier
                .width(spacing.cardAccent)
                .fillMaxHeight()
                .background(accentColor),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(spacing.lg),
        ) {
            content()
        }
    }
}
