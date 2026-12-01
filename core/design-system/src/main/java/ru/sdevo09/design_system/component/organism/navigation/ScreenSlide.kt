package ru.sdevo09.design_system.component.organism.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds

@Composable
fun <State> ScreenSlide(
    state: State,
    depth: (State) -> Int,
    screenKey: (State) -> Any,
    modifier: Modifier = Modifier,
    content: @Composable (State) -> Unit,
) {
    AnimatedContent(
        targetState = state,
        modifier = modifier.clipToBounds(),
        contentKey = screenKey,
        transitionSpec = {
            val direction = if (depth(targetState) >= depth(initialState)) {
                SlideDirection.Left
            } else {
                SlideDirection.Right
            }
            (slideIntoContainer(direction, tween(150)) togetherWith slideOutOfContainer(direction, tween(150)))
                .using(null)
        },
        label = "Screen slide",
    ) { content(it) }
}