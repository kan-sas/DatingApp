package com.ubersoftink.datingapp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class SwipeDirection {
    Left, Right
}

class SwipeableCardController(
    private val scope: CoroutineScope,
    private val screenWidthPx: Float
) {
    val offsetX = Animatable(0f)

    fun swipe(direction: SwipeDirection, onSwiped: (SwipeDirection) -> Unit) {
        scope.launch {
            val targetX = when (direction) {
                SwipeDirection.Left -> -screenWidthPx * 1.5f
                SwipeDirection.Right -> screenWidthPx * 1.5f
            }
            offsetX.animateTo(
                targetValue = targetX,
                animationSpec = tween(durationMillis = 300)
            )
            onSwiped(direction)
        }
    }

    fun reset() {
        scope.launch {
            offsetX.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 250)
            )
        }
    }

    suspend fun snapToCenter() {
        offsetX.snapTo(0f)
    }
}

@Composable
fun rememberSwipeableCardController(
    scope: CoroutineScope,
    screenWidthPx: Float
): SwipeableCardController {
    return remember(screenWidthPx) {
        SwipeableCardController(scope, screenWidthPx)
    }
}
