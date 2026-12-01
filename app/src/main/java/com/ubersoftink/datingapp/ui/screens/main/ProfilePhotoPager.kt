package com.ubersoftink.datingapp.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ubersoftink.datingapp.ui.components.SwipeDirection
import com.ubersoftink.datingapp.ui.components.SwipeableCardController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ProfilePhotoPager(
    photos: List<String>,
    modifier: Modifier = Modifier,
    overlayContent: @Composable () -> Unit = {} // Сюда передаем плашку "1 km" и текст снизу
) {
    val pagerState = rememberPagerState(pageCount = { photos.size })
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.DarkGray)
    ) {
        // 1. Вертикальный пейджер с фотографиями
        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                // Переключение фото по тапу на верхнюю/нижнюю половину карточки
                .pointerInput(photos.size) {
                    detectTapGestures { offset ->
                        if (photos.size <= 1) return@detectTapGestures
                        val isTopHalf = offset.y < size.height / 2f
                        coroutineScope.launch {
                            if (isTopHalf && pagerState.currentPage > 0) {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            } else if (!isTopHalf && pagerState.currentPage < photos.lastIndex) {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    }
                }
        ) { page ->
            AsyncImage(
                model = photos[page],
                contentDescription = "Profile photo ${page + 1}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. Нижнее затемнение для читаемости белого текста (имя, возраст, профессия)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        ),
                        startY = 600f
                    )
                )
        )

        // 3. Кастомный вертикальный индикатор справа по центру (как на скриншоте)
        if (photos.size > 1) {
            VerticalPageIndicator(
                pageCount = photos.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }

        // 4. Поверх фото рендерим бейдж расстояния и имя пользователя
        overlayContent()
    }
}

@Composable
private fun VerticalPageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
            .background(Color.Black.copy(alpha = 0.25f))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) Color.White else Color.White.copy(alpha = 0.45f)
                    )
            )
        }
    }
}

@Composable
fun DistanceBadge(
    distance: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = distance,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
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

