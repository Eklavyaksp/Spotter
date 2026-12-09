package dev.yashksp.riff.ui.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp as lerpFloat
import androidx.compose.ui.zIndex
import coil.request.ImageRequest
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import dev.yashksp.riff.data.TopArtist

@Composable
fun TopArtistsCarousel(
    items: List<TopArtist>,
    modifier: Modifier = Modifier,
    onArtistClick: (TopArtist) -> Unit = {},
) {
    if (items.isEmpty()) return

    val pagerState = rememberPagerState(
        initialPage = if (items.size > 1) items.size / 2 else 0,
        pageCount = { items.size },
    )
    val scope = rememberCoroutineScope()
    val shape = RoundedCornerShape(20.dp)
    val density = LocalDensity.current.density
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .drop(1)
            .collect { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val cardSize = minOf(200.dp, maxWidth * 0.65f)
        val sidePadding = (maxWidth - cardSize) / 2

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = sidePadding),
            pageSize = PageSize.Fixed(cardSize),
            beyondViewportPageCount = 2,
            key = { page -> items[page].id },
        ) { page ->
            val item = items[page]
            val imageSizePx = (cardSize.value * density).roundToInt().coerceAtLeast(1)
            val imageRequest = remember(item.imageUrl, imageSizePx) {
                ImageRequest.Builder(context)
                    .data(item.imageUrl)
                    .size(imageSizePx)
                    .crossfade(true)
                    .build()
            }

            val pageOffset = (page - pagerState.currentPage) - pagerState.currentPageOffsetFraction
            val proximity = pageOffset.absoluteValue.coerceIn(0f, 1.5f)
            val signedOffset = pageOffset.coerceIn(-1.5f, 1.5f)

            Box(
                modifier = Modifier
                    .size(cardSize)
                    .zIndex(1f - proximity.coerceAtMost(1f))
                    .shadow(
                        elevation = lerpDp(16.dp, 0.dp, proximity.coerceAtMost(1f)),
                        shape = shape,
                        clip = false,
                    )
                    .graphicsLayer {
                        val scale = lerpFloat(1f, 0.75f, proximity.coerceAtMost(1f))
                        rotationY = lerpFloat(35f, -35f, (signedOffset + 1.5f) / 3f)
                        scaleX = scale
                        scaleY = scale
                        translationX = -signedOffset * size.width * 0.35f
                        cameraDistance = 14f * density
                        this.shape = shape
                        clip = true
                        alpha = lerpFloat(1f, 0.6f, proximity.coerceAtMost(1f))
                    }
                    .background(Color(0xFF282828), shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        if (page == pagerState.currentPage) {
                            onArtistClick(item)
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = page,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        }
                    },
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = "${item.name} artist photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.15f),
                                    Color.Transparent,
                                    Color.Transparent,
                                ),
                                start = Offset.Zero,
                                end = Offset.Infinite,
                            ),
                        ),
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.5f),
                                    Color.Black.copy(alpha = 0.95f),
                                ),
                                startY = 150f,
                            ),
                        ),
                )

                val textAlpha = (1f - proximity * 1.5f).coerceIn(0f, 1f)
                if (textAlpha > 0f) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                            .graphicsLayer { alpha = textAlpha },
                    ) {
                        Text(
                            text = item.name,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.listeners,
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .drawWithContent {
                    drawContent()
                    val fadeWidth = 48.dp.toPx().coerceAtMost(size.width / 2f)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent),
                            startX = 0f,
                            endX = fadeWidth,
                        ),
                        size = Size(fadeWidth, size.height),
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                            startX = size.width - fadeWidth,
                            endX = size.width,
                        ),
                        topLeft = Offset(size.width - fadeWidth, 0f),
                        size = Size(fadeWidth, size.height),
                    )
                },
        )
    }
}
