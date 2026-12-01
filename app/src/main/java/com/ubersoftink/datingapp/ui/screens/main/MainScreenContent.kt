package com.ubersoftink.datingapp.ui.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ubersoftink.datingapp.R
import com.ubersoftink.datingapp.data.models.CatResponse
import com.ubersoftink.datingapp.ui.components.NavigateBackButton
import com.ubersoftink.datingapp.ui.components.SwipeDirection
import com.ubersoftink.datingapp.ui.components.SwipeableCardController
import com.ubersoftink.datingapp.ui.components.SwipeableProfileCard
import com.ubersoftink.datingapp.ui.components.rememberSwipeableCardController
import com.ubersoftink.datingapp.ui.theme.primaryContainerLight
import kotlin.math.abs

@Composable
fun MainScreenContent(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    profiles: List<ProfileCardUiModel>,
    isLoading: Boolean = false,
    onSwipeProfile: (ProfileCardUiModel, SwipeDirection) -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val screenWidthPx = with(density) {
        LocalConfiguration.current.screenWidthDp.dp.toPx()
    }
    val swipeController = rememberSwipeableCardController(scope, screenWidthPx)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Верхняя панель
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigateBackButton(
                navigateUp = onBackClick,
                contentDescription = stringResource(R.string.back_to_profile_details),
                modifier = Modifier.size(55.dp),
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Discover",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Chicago, IL",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Transparent)
                    .border(
                        border = BorderStroke(1.dp, Color.LightGray),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.SettingsInputComponent,
                    contentDescription = "Filters",
                    tint = primaryContainerLight,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // 2. Стопка карточек профилей
        ProfileCardStack(
            profiles = profiles,
            isLoading = isLoading,
            controller = swipeController,
            onSwipeProfile = onSwipeProfile,
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
        )

        // 3. Нижние кнопки управления
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Дизлайк
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 6.dp
            ) {
                IconButton(
                    onClick = {
                        profiles.firstOrNull()?.let { topProfile ->
                            swipeController.swipe(SwipeDirection.Left) { direction ->
                                onSwipeProfile(topProfile, direction)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dislike",
                        tint = Color(0xFFE94057),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Лайк
            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = primaryContainerLight,
                shadowElevation = 8.dp
            ) {
                IconButton(
                    onClick = {
                        profiles.firstOrNull()?.let { topProfile ->
                            swipeController.swipe(SwipeDirection.Right) { direction ->
                                onSwipeProfile(topProfile, direction)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Like",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Суперлайк
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 6.dp
            ) {
                IconButton(
                    onClick = {
                        profiles.firstOrNull()?.let { topProfile ->
                            swipeController.swipe(SwipeDirection.Right) { direction ->
                                onSwipeProfile(topProfile, direction)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Super Like",
                        tint = Color(0xFF8A2387),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}
@Composable
fun ProfileCardStack(
    profiles: List<ProfileCardUiModel>,
    isLoading: Boolean,
    controller: SwipeableCardController,
    onSwipeProfile: (ProfileCardUiModel, SwipeDirection) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val screenWidthPx = with(density) {
        LocalConfiguration.current.screenWidthDp.dp.toPx()
    }
    val swipeProgress = (abs(controller.offsetX.value) / (screenWidthPx * 0.35f)).coerceIn(0f, 1f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (profiles.isEmpty()) {
            if (isLoading) {
                CircularProgressIndicator(color = primaryContainerLight)} else {
                Text(
                    text = "Анкеты рядом закончились",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Gray
                )
            }
            return@Box
        }
        // 1. Задняя карточка (следующий аккаунт: profiles[1])
        if (profiles.size > 1) {
            val nextProfile = profiles[1]
            val scale = 0.92f + (0.08f * swipeProgress)
            val translateY = with(density) { (-16.dp.toPx()) * (1f - swipeProgress) }
            key(nextProfile.id) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationY = translateY
                        }
                ) {
                    ProfileCardContent(profile = nextProfile)
                }
            }
        }
        // 2. Передняя карточка (текущий аккаунт в фокусе: profiles[0])
        val topProfile = profiles.first()
        LaunchedEffect(topProfile.id) {
        // Мгновенно возвращаем смещение в 0 при появлении нового аккаунта на переднем плане
            controller.snapToCenter()
        }
        key(topProfile.id) {
            SwipeableProfileCard(
                controller = controller,
                onSwiped = { direction ->
                    onSwipeProfile(topProfile, direction)
                },
                modifier = Modifier.fillMaxSize()
            ) {
                ProfileCardContent(profile = topProfile)
            }
        }
    }
}
@Composable
private fun ProfileCardContent(
    profile: ProfileCardUiModel
) {
    ProfilePhotoPager(
        photos = profile.photos,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            DistanceBadge(
                distance = profile.distance,
                modifier = Modifier.align(Alignment.TopStart)
            )
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = "${profile.name}, ${profile.age}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = profile.profession,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}
@Composable
@Preview(showBackground = true)
fun MainScreenPreview() {
    MainScreenContent(
        profiles = listOf(
            ProfileCardUiModel(
                id = "1",
                name = "Jessica Parker",
                age = 23,
                profession = "Professional model",
                distance = "1 km",
                photos = listOf(
                    "thecatapi.com",
                    "thecatapi.com",
                    "thecatapi.com"
                )
            ),
            ProfileCardUiModel(
                id = "2",
                name = "Camila Snow",
                age = 25,
                profession = "Marketer",
                distance = "2 km",
                photos = listOf(
                    "thecatapi.com",
                    "thecatapi.com"
                )
            )
        ),
        onBackClick = {},
        onSwipeProfile = { _, _ -> }
    )
}