package com.ubersoftink.datingapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SwipeableProfileCard(
    controller: SwipeableCardController,
    onSwiped: (SwipeDirection) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val screenWidthPx = with(density) {
        LocalConfiguration.current.screenWidthDp.dp.toPx()
    }
    // Порог срабатывания свайпа (35% от ширины экрана)
    val swipeThreshold = screenWidthPx * 0.35f

    val currentOffsetX = controller.offsetX.value
    // Прогресс свайпа от 0f до 1f для плавного появления иконок
    val swipeProgress = (abs(currentOffsetX) / swipeThreshold).coerceIn(0f, 1f)
    val isSwipingRight = currentOffsetX > 0

    Box(
        modifier = modifier
            .offset { IntOffset(currentOffsetX.roundToInt(), 0) }
            .graphicsLayer {
                // Наклон карточки пропорционально сдвигу (максимум ~15 градусов)
                rotationZ = (currentOffsetX / screenWidthPx) * 15f
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        when {
                            currentOffsetX > swipeThreshold -> {
                                controller.swipe(SwipeDirection.Right, onSwiped)
                            }
                            currentOffsetX < -swipeThreshold -> {
                                controller.swipe(SwipeDirection.Left, onSwiped)
                            }
                            else -> {
                                controller.reset()
                            }
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            controller.offsetX.snapTo(controller.offsetX.value + dragAmount)
                        }
                    }
                )
            }
    ) {
        // Содержимое карточки (ProfilePhotoPager)
        content()

        // Индикатор ЛАЙКА / ДИЗЛАЙКА по центру карточки при перетаскивании
        if (abs(currentOffsetX) > 10f) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(84.dp)
                    .alpha(swipeProgress)
                    .shadow(elevation = 8.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSwipingRight) Icons.Default.Favorite else Icons.Default.Close,
                    contentDescription = null,
                    tint = if (isSwipingRight) Color(0xFFE94057) else Color(0xFFF27121),
                    modifier = Modifier.size(42.dp)
                )
            }
        }
    }
}
