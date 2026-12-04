package com.pp.food.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography

/** Inline section title below AppBar — not a substitute for [FoodTopAppBar]. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Text(
            text = title,
            style = FoodTypography.headlineSmall,
            color = colors.onBackground,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = FoodTypography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
