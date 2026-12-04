package com.pp.food.app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.pp.food.app.ui.theme.FoodTheme

@Composable
fun FoodScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    containerColor: Color = FoodTheme.colors.background,
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    /**
     * Pass [rememberFoodAppBarScrollBehavior].nestedScrollConnection together with the same
     * behavior on [FoodTopAppBar] to hide the AppBar while content scrolls.
     */
    nestedScrollConnection: NestedScrollConnection? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = if (nestedScrollConnection != null) {
            modifier.nestedScroll(nestedScrollConnection)
        } else {
            modifier
        },
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        containerColor = containerColor,
        contentWindowInsets = contentWindowInsets,
        content = content,
    )
}
