package com.pp.food.app.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.pp.food.app.ui.theme.FoodTheme

/**
 * Default-height TopAppBar painted as [FoodColors.background] so chrome feels open
 * (same family as bottom nav), not a boxed “second strip”.
 *
 * Pair with [rememberFoodAppBarScrollBehavior] + [FoodScaffold] `scrollBehavior` to hide on scroll.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberFoodAppBarScrollBehavior(
    canScroll: () -> Boolean = { true },
): TopAppBarScrollBehavior =
    TopAppBarDefaults.enterAlwaysScrollBehavior(canScroll = canScroll)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
    onNavigationClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val colors = FoodTheme.colors
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (navigationIcon != null && onNavigationClick != null) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        imageVector = navigationIcon,
                        contentDescription = null,
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.background,
            scrolledContainerColor = colors.background,
            titleContentColor = colors.onBackground,
            navigationIconContentColor = colors.onBackground,
            actionIconContentColor = colors.onBackground,
        ),
        windowInsets = windowInsets,
        scrollBehavior = scrollBehavior,
    )
}
