package com.example.sharedmusic.design.components

import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens
import com.example.sharedmusic.logic.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

// Экран винилового проигрывателя внутри 2-й серой области:
// - острый зигзагообразный участок дорожек на пластинке;
// - вращение пластинки пальцем для перемотки песни вперёд/назад;
// - сердечко выровнено правее (над последними цифрами времени трека);
// - боковые кнопки Shuffle/Repeat слегка опущены дугой;
// - мини-пластинки снизу плавно огибают дугой опущенный центральный круг "+".
@Composable
fun SharyVinylPlayerContent(
    songs: List<Song>,
    selectedSongId: String?,
    currentSongId: String?,
    favoriteSongIds: Set<String>,
    isPlaying: Boolean,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    positionMsFlow: StateFlow<Long> = remember { MutableStateFlow(0L) },
    durationMsFlow: StateFlow<Long> = remember { MutableStateFlow(0L) },
    onCollapseToList: () -> Unit,
    onSelectSongOnly: (Song) -> Unit,
    onPlaySpecificSong: (Song) -> Unit,
    onPlayPauseSelected: (Song) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onSeekSelectedSong: (Song, Long) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    if (songs.isEmpty()) return

    val surfaces = SharyThemeTokens.surfaces
    val density = LocalDensity.current
    val metadataMap = rememberSongsMetadataMap(songs)

    val selectedIndex = remember(songs, selectedSongId, currentSongId) {
        val bySelected = songs.indexOfFirst { it.id == selectedSongId }
        if (bySelected >= 0) {
            bySelected
        } else {
            songs.indexOfFirst { it.id == currentSongId }.coerceAtLeast(0)
        }
    }
    val displayedSong = songs[selectedIndex]
    // Хук метаданных — БЕЗУСЛОВНО (условный вызов меняет структуру композиции и роняет приложение)
    val rememberedDisplayedMeta = rememberSongExtraMetadata(displayedSong).value
    val displayedMeta = metadataMap[displayedSong.id] ?: rememberedDisplayedMeta
    val isSelectedSongCurrent = displayedSong.id == currentSongId
    val isSelectedPlaying = isSelectedSongCurrent && isPlaying
    val isFavorite = displayedSong.id in favoriteSongIds
    val fallbackDurationMs = displayedMeta.durationMs.coerceAtLeast(displayedSong.durationMs)

    // Живое превью позиции в мс во время ручного вращения виниловой пластинки пальцем
    var vinylScratchPreviewMs by remember(displayedSong.id) { mutableStateOf<Long?>(null) }
    val vinylRotationDeg = remember { mutableFloatStateOf(0f) }

    val pagerState = rememberPagerState(
        initialPage = selectedIndex,
        pageCount = { songs.size.coerceAtLeast(1) }
    )
    val coroutineScope = rememberCoroutineScope()
    var programmaticScrollCount by remember { mutableIntStateOf(0) }
    val latestSelectedId by rememberUpdatedState(displayedSong.id)
    val latestOnSelectOnly by rememberUpdatedState(onSelectSongOnly)

    LaunchedEffect(selectedIndex, songs.size) {
        if (selectedIndex in songs.indices && selectedIndex != pagerState.currentPage) {
            programmaticScrollCount += 1
            try {
                pagerState.animateScrollToPage(selectedIndex)
            } finally {
                programmaticScrollCount = (programmaticScrollCount - 1).coerceAtLeast(0)
            }
        }
    }

    LaunchedEffect(pagerState, songs) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (programmaticScrollCount == 0 && page in songs.indices) {
                val settled = songs.getOrNull(page) ?: return@collect
                if (settled.id != latestSelectedId) {
                    latestOnSelectOnly(settled)
                }
            }
        }
    }

    val archLiftPx = with(density) { SharyDimens.PlayerMiniPlateArchLift.toPx() }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Вращающаяся виниловая пластинка (вращается сама при игре + можно крутить пальцем для перемотки)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                SharySpinningVinylDisc(
                    songId = displayedSong.id,
                    coverBitmap = displayedMeta.coverBitmap,
                    songTitle = displayedSong.title,
                    isSpinning = isSelectedPlaying,
                    isSelectedSongCurrent = isSelectedSongCurrent,
                    fallbackDurationMs = fallbackDurationMs,
                    rotationDeg = vinylRotationDeg,
                    positionMsFlow = positionMsFlow,
                    durationMsFlow = durationMsFlow,
                    onScratchPreviewMs = { previewMs -> vinylScratchPreviewMs = previewMs },
                    onCommitSeekMs = { targetMs -> onSeekSelectedSong(displayedSong, targetMs) },
                    modifier = Modifier
                        .fillMaxHeight()
                        .sizeIn(
                            maxWidth = SharyDimens.PlayerVinylMaxSize,
                            maxHeight = SharyDimens.PlayerVinylMaxSize
                        )
                        .aspectRatio(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2. Название трека + сердечко чуть правее (строго на уровне последних цифр длительности, например «04»)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0.0f to Color.Black,
                                    0.76f to Color.Black,
                                    1.0f to Color.Transparent
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = displayedSong.title,
                        color = surfaces.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip
                    )
                }

                // Название чуть короче от значка сердца: небольшой зазор, чтобы бегущая строка
                // не прикасалась к серому кругу сердечка (несколько dp)
                Spacer(modifier = Modifier.width(10.dp))

                // Сердце в сером круге: круг остаётся серым, само сердце заливается
                // контрастным цветом темы (молоко в тёмных темах, угольный в светлой)
                SharyHeartButton(
                    isFavorite = isFavorite,
                    onClick = { onToggleFavorite(displayedSong) },
                    diameter = 34.dp,
                    iconSize = 20.dp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 3. Таймлайн перемотки + текущая секунда слева и полная длительность справа
            PlayerTimelineSection(
                positionMsFlow = positionMsFlow,
                durationMsFlow = durationMsFlow,
                externalScratchMs = vinylScratchPreviewMs,
                isSelectedSongCurrent = isSelectedSongCurrent,
                fallbackDurationMs = fallbackDurationMs,
                onScrubRotateDegrees = { deltaDeg ->
                    val next = (vinylRotationDeg.floatValue + deltaDeg) % 360f
                    vinylRotationDeg.floatValue = if (next < 0f) next + 360f else next
                },
                onSetRotationForFraction = { fraction ->
                    vinylRotationDeg.floatValue = (fraction.coerceIn(0f, 1f) * 360f) % 360f
                },
                onSeekToMs = { targetMs -> onSeekSelectedSong(displayedSong, targetMs) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 4. Кнопки управления (боковые Shuffle и Repeat опущены дугой ниже центральных кнопок как на фото)
            PlayerTransportControlsRow(
                isPlaying = isSelectedPlaying,
                isShuffleEnabled = isShuffleEnabled,
                isRepeatEnabled = isRepeatEnabled,
                onShuffleClick = onShuffleClick,
                onPreviousClick = onPreviousClick,
                onPlayPauseClick = { onPlayPauseSelected(displayedSong) },
                onNextClick = onNextClick,
                onRepeatClick = onRepeatClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(2.dp))

            // 5. Слайдер мини-пластинок, огибающий дугой центральный круг "+" (центральная выше, боковые ниже по краям круга)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    // + ShadowOffset в высоту и снизу — жёсткая тень крайних плашек больше не обрезается
                    .height(SharyDimens.PlayerMiniPlateSize + SharyDimens.PlayerMiniPlateArchLift + 6.dp + SharyComic.ShadowOffset)
                    .padding(bottom = SharyComic.ShadowOffset),
                contentAlignment = Alignment.BottomCenter
            ) {
                val plateSize = SharyDimens.PlayerMiniPlateSize
                val sidePadding = ((maxWidth - plateSize) / 2).coerceAtLeast(0.dp)

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = sidePadding + SharyComic.ShadowOffset),
                    pageSize = PageSize.Fixed(plateSize),
                    pageSpacing = 14.dp,
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val plateSong = songs.getOrNull(page) ?: return@HorizontalPager
                    val plateMeta = metadataMap[plateSong.id]
                    val isCentered = pagerState.currentPage == page
                    val isCurrentlyPlayingPlate = plateSong.id == currentSongId && isPlaying

                    MiniSongPlateCard(
                        title = plateSong.title,
                        coverBitmap = plateMeta?.coverBitmap,
                        isCentered = isCentered,
                        isPlayingPlate = isCurrentlyPlayingPlate,
                        onClick = {
                            if (pagerState.currentPage != page || abs(pagerState.currentPageOffsetFraction) > 0.01f) {
                                coroutineScope.launch {
                                    programmaticScrollCount += 1
                                    try {
                                        pagerState.animateScrollToPage(page)
                                    } finally {
                                        programmaticScrollCount = (programmaticScrollCount - 1).coerceAtLeast(0)
                                    }
                                }
                            }
                            onPlaySpecificSong(plateSong)
                        },
                        modifier = Modifier
                            .size(plateSize)
                            .graphicsLayer {
                                val dist = abs(
                                    (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                ).coerceIn(0f, 1f)
                                // Плавная дуга огибания круга "+": в центре пластинка поднимается над "+", а по бокам опускается вокруг него
                                val archFactor = cos(dist * (PI / 2.0)).toFloat()
                                translationY = -archLiftPx * archFactor
                                val scale = 1.0f - 0.11f * dist
                                scaleX = scale
                                scaleY = scale
                            }
                    )
                }
            }
        }

        // Правый верхний уголок со стрелкой вниз
        PlayerTopRightCornerButton(
            onClick = onCollapseToList,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

internal object TopRightCornerTriangleShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
private fun PlayerTopRightCornerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val density = LocalDensity.current
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()

    val bobCenterPx = with(density) { 2.0.dp.toPx() }
    val bobAmplitudePx = with(density) { 2.2.dp.toPx() }
    val dipOffsetPx = bobCenterPx + bobAmplitudePx
    val arrowOffsetY = remember { Animatable(0f) }
    var everPressed by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            everPressed = true
            // В момент нажатия стрелка слегка и плавно опускается вниз
            arrowOffsetY.animateTo(
                targetValue = dipOffsetPx,
                animationSpec = tween(durationMillis = 95, easing = FastOutSlowInEasing)
            )
            // При зажиме стрелка плавно двигается вверх-вниз (без рывка из точки dipOffsetPx)
            var startNanos = 0L
            val omega = (2.0 * PI * 2.15).toFloat()
            while (true) {
                val targetY = withFrameNanos { frameNanos ->
                    if (startNanos == 0L) startNanos = frameNanos
                    val elapsedSec = (frameNanos - startNanos) / 1_000_000_000f
                    bobCenterPx + bobAmplitudePx * cos(omega * elapsedSec)
                }
                arrowOffsetY.snapTo(targetY)
            }
        } else if (everPressed) {
            if (arrowOffsetY.value < dipOffsetPx * 0.60f) {
                arrowOffsetY.animateTo(
                    targetValue = dipOffsetPx * 0.85f,
                    animationSpec = tween(durationMillis = 65, easing = FastOutSlowInEasing)
                )
            }
            arrowOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 130, easing = FastOutSlowInEasing)
            )
        }
    }

    val bgColorState = animateColorAsState(
        targetValue = if (isPressed) {
            surfaces.playerAccent.copy(alpha = 0.80f)
        } else {
            surfaces.playerAccent
        },
        animationSpec = tween(110),
        label = "cornerTriangleColor"
    )
    val collapseDesc = stringResource(R.string.action_collapse_player)

    Box(
        modifier = modifier
            .size(SharyDimens.PlayerCornerTriangleSize)
            .semantics {
                contentDescription = collapseDesc
                role = Role.Button
            }
            .clip(TopRightCornerTriangleShape)
            .drawBehind {
                drawRect(color = bgColorState.value)
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.TopEnd
    ) {
        Box(
            modifier = Modifier
                .padding(top = 10.dp, end = 10.dp)
                .size(22.dp)
                .graphicsLayer {
                    translationY = arrowOffsetY.value
                },
            contentAlignment = Alignment.Center
        ) {
            SharyChevronDownIcon(
                tint = surfaces.onAccent,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// Вращающаяся виниловая пластинка с острым участком зигзагов и ручным вращением пальцем для перемотки трека
@Composable
private fun SharySpinningVinylDisc(
    songId: String,
    coverBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    songTitle: String,
    isSpinning: Boolean,
    isSelectedSongCurrent: Boolean,
    fallbackDurationMs: Long,
    rotationDeg: androidx.compose.runtime.MutableFloatState,
    positionMsFlow: StateFlow<Long>,
    durationMsFlow: StateFlow<Long>,
    onScratchPreviewMs: (Long?) -> Unit,
    onCommitSeekMs: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val density = LocalDensity.current
    val minDeadZonePx = with(density) { 10.dp.toPx() }

    var isFingerScratching by remember { mutableStateOf(false) }

    val latestIsCurrent by rememberUpdatedState(isSelectedSongCurrent)
    val latestFallbackDur by rememberUpdatedState(fallbackDurationMs)
    val latestOnPreview by rememberUpdatedState(onScratchPreviewMs)
    val latestOnCommitSeek by rememberUpdatedState(onCommitSeekMs)


    // Пока экран не виден (приложение свёрнуто или погас), вращение не считается:
    // это убирает постоянную нагрузку на CPU/GPU в фоне и лишний нагрев устройства.
    val lifecycleOwnerForSpin = LocalLifecycleOwner.current
    var isScreenVisibleForSpin by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwnerForSpin) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isScreenVisibleForSpin = true
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> isScreenVisibleForSpin = false
                else -> Unit
            }
        }
        lifecycleOwnerForSpin.lifecycle.addObserver(observer)
        onDispose { lifecycleOwnerForSpin.lifecycle.removeObserver(observer) }
    }

    // Автоматическое вращение пластинки (останавливается, когда пользователь крутит пластинку пальцем или на паузе)
    LaunchedEffect(isSpinning, isFingerScratching, isScreenVisibleForSpin) {
        if (!isSpinning || isFingerScratching || !isScreenVisibleForSpin) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    rotationDeg.floatValue = (rotationDeg.floatValue + dt * 38f) % 360f
                }
                lastNanos = frameNanos
            }
        }
    }

    val discColor = surfaces.vinylDiscSurface
    val grooveColor = surfaces.textPrimary.copy(alpha = 0.82f)
    val glowColor = surfaces.playerCenterGlow
    val accentColor = surfaces.playerAccent

    Box(
        modifier = modifier
            .comicShadow(CircleShape, SharyComic.ShadowOffset, surfaces.comicShadow)
            .pointerInput(songId) {
                val twoPi = (2.0 * PI).toFloat()
                val radToDeg = (180.0 / PI).toFloat()

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    var prevAngle = atan2(down.position.y - cy, down.position.x - cx)

                    val liveDur = durationMsFlow.value
                    val totalDurMs = if (latestIsCurrent && liveDur > 0L) {
                        liveDur
                    } else {
                        latestFallbackDur.coerceAtLeast(0L)
                    }
                    // Один полный оборот пальцем (360°) перематывает примерно 20 секунд (или ~12% длинного трека)
                    val msPerFullTurn = if (totalDurMs > 0L) {
                        (totalDurMs * 0.12f).coerceIn(14_000f, 30_000f)
                    } else {
                        20_000f
                    }

                    var scrubbedMs = if (latestIsCurrent) {
                        positionMsFlow.value.coerceIn(0L, max(totalDurMs, 0L))
                    } else {
                        0L
                    }
                    var didRotate = false
                    var lastLiveSeekUptime = 0L

                    isFingerScratching = true
                    try {
                        drag(down.id) { change ->
                            val dx = change.position.x - cx
                            val dy = change.position.y - cy
                            if (hypot(dx, dy) >= minDeadZonePx) {
                                val curAngle = atan2(dy, dx)
                                var dRad = curAngle - prevAngle
                                if (dRad > PI.toFloat()) dRad -= twoPi
                                if (dRad < -PI.toFloat()) dRad += twoPi
                                prevAngle = curAngle

                                if (abs(dRad) > 0.001f) {
                                    didRotate = true
                                    change.consume()

                                    // Вращаем пластинку ровно за пальцем
                                    val nextDeg = (rotationDeg.floatValue + dRad * radToDeg) % 360f
                                    rotationDeg.floatValue = if (nextDeg < 0f) nextDeg + 360f else nextDeg

                                    if (totalDurMs > 0L) {
                                        val deltaMs = ((dRad / twoPi) * msPerFullTurn).toLong()
                                        scrubbedMs = (scrubbedMs + deltaMs).coerceIn(0L, totalDurMs)
                                        latestOnPreview(scrubbedMs)

                                        val now = SystemClock.uptimeMillis()
                                        if (now - lastLiveSeekUptime >= 85L) {
                                            lastLiveSeekUptime = now
                                            latestOnCommitSeek(scrubbedMs)
                                        }
                                    }
                                }
                            }
                        }
                    } finally {
                        isFingerScratching = false
                        if (didRotate && totalDurMs > 0L) {
                            latestOnCommitSeek(scrubbedMs)
                        }
                        latestOnPreview(null)
                    }
                }
            }
            .graphicsLayer {
                rotationZ = rotationDeg.floatValue
            }
            .drawWithCache {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension / 2f
                val grooveStrokePx = 1.4.dp.toPx()
                val rimStrokePx = 1.6.dp.toPx()

                // Острый зигзагообразный участок внизу пластинки (PI / 2), по ширине равный кругу в центре пластинки
                val zigzagCenterAngle = (PI / 2.0).toFloat()
                val zigzagHalfSpan = 0.48f

                val grooveCount = 6
                val groovePaths = Array(grooveCount) { idx ->
                    val baseR = outerR * (0.42f + idx * 0.088f)
                    buildSharpSpikyVinylGroove(
                        cx = cx,
                        cy = cy,
                        ringIndex = idx,
                        baseR = baseR,
                        waveAmp = outerR * 0.015f,
                        maxSpikeAmp = outerR * 0.036f,
                        zigzagCenterRad = zigzagCenterAngle,
                        zigzagHalfSpanRad = zigzagHalfSpan,
                        phaseOffset = idx * 0.35f
                    )
                }

                val centerHaloBrush = Brush.radialGradient(
                    0.0f to accentColor.copy(alpha = 0.80f),
                    0.55f to glowColor.copy(alpha = 0.50f),
                    0.82f to glowColor.copy(alpha = 0.18f),
                    1.0f to Color.Transparent,
                    center = Offset(cx, cy),
                    radius = outerR * 0.42f
                )

                val rimBrush = Brush.sweepGradient(
                    0.0f to surfaces.textPrimary.copy(alpha = 0.06f),
                    0.18f to surfaces.textPrimary.copy(alpha = 0.24f),
                    0.36f to surfaces.textPrimary.copy(alpha = 0.05f),
                    0.68f to surfaces.textPrimary.copy(alpha = 0.20f),
                    1.0f to surfaces.textPrimary.copy(alpha = 0.06f),
                    center = Offset(cx, cy)
                )

                onDrawBehind {
                    drawCircle(
                        color = discColor,
                        radius = outerR,
                        center = Offset(cx, cy)
                    )

                    drawCircle(
                        brush = rimBrush,
                        radius = outerR - rimStrokePx,
                        center = Offset(cx, cy),
                        style = Stroke(width = rimStrokePx)
                    )

                    // StrokeJoin.Miter с высоким miter создаёт по-настоящему острые пики на зигзаге без скругления вершин
                    val strokeStyle = Stroke(
                        width = grooveStrokePx,
                        cap = StrokeCap.Butt,
                        join = StrokeJoin.Miter,
                        miter = 10f
                    )
                    for (gp in groovePaths) {
                        drawPath(
                            path = gp,
                            color = grooveColor,
                            style = strokeStyle
                        )
                    }

                    drawCircle(
                        brush = centerHaloBrush,
                        radius = outerR * 0.42f,
                        center = Offset(cx, cy)
                    )
                }
            }
            .border(SharyComic.ContourHero, surfaces.textPrimary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(0.33f)
                .clip(CircleShape)
                .border(
                    width = SharyComic.ContourThin,
                    color = surfaces.vinylGrooveStroke.copy(alpha = 0.18f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (coverBitmap != null) {
                Image(
                    bitmap = coverBitmap,
                    contentDescription = songTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val r = size.minDimension / 2f
                            drawCircle(color = discColor)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to accentColor.copy(alpha = 0.72f),
                                    0.58f to glowColor.copy(alpha = 0.44f),
                                    1.0f to Color.Transparent,
                                    center = center,
                                    radius = r
                                ),
                                radius = r
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SharyLogoMark(
                        primaryColor = surfaces.textPrimary.copy(alpha = 0.46f),
                        secondaryColor = surfaces.textPrimary.copy(alpha = 0.70f),
                        modifier = Modifier.fillMaxSize(0.64f)
                    )
                }
            }
        }

        // Небольшой тёмный круг строго в центре пластинки
        Box(
            modifier = Modifier
                .fillMaxSize(0.068f)
                .clip(CircleShape)
                .background(discColor)
                .border(
                    width = SharyComic.ContourThin,
                    color = surfaces.textPrimary.copy(alpha = 0.22f),
                    shape = CircleShape
                )
        )
    }
}

// Строит замкнутую дорожку пластинки: плавные волны по окружности + острый зубчатый зигзаг-импульс (без плоских полок!)
internal fun buildSharpSpikyVinylGroove(
    cx: Float,
    cy: Float,
    ringIndex: Int,
    baseR: Float,
    waveAmp: Float,
    maxSpikeAmp: Float,
    zigzagCenterRad: Float,
    zigzagHalfSpanRad: Float,
    phaseOffset: Float
): Path {
    val path = Path()
    val twoPi = (2.0 * PI).toFloat()
    val startSmoothTheta = zigzagCenterRad + zigzagHalfSpanRad
    val endSmoothTheta = zigzagCenterRad + twoPi - zigzagHalfSpanRad

    // 1. Плавная волнистая часть по остальной окружности
    val smoothSteps = 136
    for (i in 0..smoothSteps) {
        val frac = i.toFloat() / smoothSteps
        val theta = startSmoothTheta + (endSmoothTheta - startSmoothTheta) * frac
        val r = baseR + waveAmp * sin(18f * theta + phaseOffset)
        val x = cx + r * cos(theta)
        val y = cy + r * sin(theta)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }

    // 2. Острый зигзагообразный сектор: каждая вершина строго чередует верхний и нижний острый пик (V-образные зубцы)
    val spikeVertices = 17
    val zigStart = zigzagCenterRad - zigzagHalfSpanRad
    val zigEnd = zigzagCenterRad + zigzagHalfSpanRad
    // Идём в том же направлении обхода (от endSmoothTheta == zigStart + 2π к startSmoothTheta + 2π)
    for (k in 1 until spikeVertices) {
        val u = k.toFloat() / spikeVertices // 0..1 внутри зоны зигзага
        val theta = zigStart + (zigEnd - zigStart) * u
        val sign = if (k % 2 == 1) -1f else 1f
        // Куполообразная огибающая + разная высота острых зубцов как на эскизе звуковой волны
        val bellEnvelope = sin(u * PI).toFloat()
        val toothVariety = 0.58f + 0.42f * abs(sin(k * 2.15f + ringIndex * 0.95f))
        val spikeOffset = sign * maxSpikeAmp * bellEnvelope * toothVariety
        val r = baseR + spikeOffset
        path.lineTo(cx + r * cos(theta), cy + r * sin(theta))
    }

    path.close()
    return path
}

@Composable
private fun PlayerTimelineSection(
    positionMsFlow: StateFlow<Long>,
    durationMsFlow: StateFlow<Long>,
    externalScratchMs: Long?,
    isSelectedSongCurrent: Boolean,
    fallbackDurationMs: Long,
    onScrubRotateDegrees: (Float) -> Unit,
    onSetRotationForFraction: (Float) -> Unit,
    onSeekToMs: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val livePosMs by positionMsFlow.collectAsState()
    val liveDurMs by durationMsFlow.collectAsState()

    val totalDurationMs = if (isSelectedSongCurrent && liveDurMs > 0L) {
        liveDurMs
    } else {
        fallbackDurationMs.coerceAtLeast(0L)
    }

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }

    val latestTotalDuration by rememberUpdatedState(totalDurationMs)
    val latestOnSeek by rememberUpdatedState(onSeekToMs)
    val latestOnRotate by rememberUpdatedState(onScrubRotateDegrees)
    val latestSetRotation by rememberUpdatedState(onSetRotationForFraction)

    val currentPosMs = when {
        isDragging -> (dragFraction * totalDurationMs).toLong()
        externalScratchMs != null -> externalScratchMs.coerceIn(0L, max(totalDurationMs, externalScratchMs))
        isSelectedSongCurrent -> livePosMs.coerceIn(0L, max(totalDurationMs, livePosMs))
        else -> 0L
    }

    val progressFraction = if (totalDurationMs > 0L) {
        (currentPosMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val timelineDesc = stringResource(R.string.player_timeline_description)
    val activeThumb = isDragging || externalScratchMs != null

    // Таймлайн оформлен как комикс-карточка: контур темы + жёсткая тень справа снизу,
    // как у всех элементов интерфейса (в каждой теме — свой контраст)
    val timelineShape = RoundedCornerShape(SharyComic.RadiusMedium)
    Column(
        modifier = modifier
            .comicShadow(timelineShape)
            .clip(timelineShape)
            .background(surfaces.songRowFill)
            .border(SharyComic.ContourBold, surfaces.songRowBorder, timelineShape)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .semantics { contentDescription = timelineDesc }
                .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    // Единый жест: ТАП сразу ставит и позицию, и угол пластинки
                    // (0–100% ползунка = 0–360° пластины), а плавное перетаскивание пальцем
                    // сохраняет прежнюю анимацию — диск крутится за пальцем.
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var dragFractionLocal = (down.position.x / barWidthPx).coerceIn(0f, 1f)
                        var isDraggingLocal = false
                        var lastFrac = dragFractionLocal
                        try {
                            drag(down.id) { change ->
                                change.consume()
                                val nextFrac = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                                if (!isDraggingLocal && abs(nextFrac - dragFractionLocal) > 0.002f) {
                                    isDraggingLocal = true
                                    isDragging = true
                                    dragFraction = dragFractionLocal
                                }
                                if (isDraggingLocal) {
                                    latestOnRotate((nextFrac - lastFrac) * 720f)
                                    lastFrac = nextFrac
                                    dragFraction = nextFrac
                                }
                            }
                            if (!isDraggingLocal) {
                                // ТАП (палец поднят без движения): ползунок и пластинка — 100%,
                                // поэтому диск мгновенно поворачивается на тапнутый процент
                                val dur = latestTotalDuration
                                if (dur > 0L) {
                                    latestSetRotation(dragFractionLocal)
                                    latestOnSeek((dragFractionLocal * dur).toLong())
                                }
                            } else {
                                // Перетаскивание завершено: фиксируем последнюю позицию
                                val dur = latestTotalDuration
                                if (dur > 0L) {
                                    latestOnSeek((lastFrac * dur).toLong())
                                }
                            }
                        } finally {
                            isDragging = false
                        }
                    }
                }
        ) {
            val trackHeight = 4.2.dp.toPx()
            val thumbRadius = if (activeThumb) 7.5.dp.toPx() else 6.0.dp.toPx()
            val centerY = size.height / 2f
            val activeX = (size.width * progressFraction).coerceIn(0f, size.width)

            drawLine(
                color = surfaces.playerTrackInactive,
                start = Offset(0f, centerY),
                end = Offset(size.width, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )

            if (activeX > 0.5f) {
                drawLine(
                    color = surfaces.playerAccent,
                    start = Offset(0f, centerY),
                    end = Offset(activeX, centerY),
                    strokeWidth = trackHeight,
                    cap = StrokeCap.Round
                )
            }

            // Ползунок: контрастная заливка + чёрная/молочная окантовка, чтобы читался в любой теме
            drawCircle(
                color = surfaces.songRowBorder,
                radius = thumbRadius + 1.6.dp.toPx(),
                center = Offset(activeX, centerY)
            )
            drawCircle(
                color = surfaces.playerAccent,
                radius = thumbRadius,
                center = Offset(activeX, centerY)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatSongDuration(currentPosMs),
                color = surfaces.textSecondary,
                fontSize = 12.sp
            )
            Text(
                text = formatSongDuration(totalDurationMs),
                color = surfaces.textSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun PlayerTransportControlsRow(
    isPlaying: Boolean,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    onShuffleClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onRepeatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces

    val playInteraction = remember { MutableInteractionSource() }
    val isPlayPressed by playInteraction.collectIsPressedAsState()
    val playScaleState = rememberSharyInteractiveScaleState(
        isSelected = isPlaying,
        isPressed = isPlayPressed,
        selectedScale = 1.04f,
        pressedScale = 1.12f
    )
    val playBgState = animateColorAsState(
        targetValue = if (isPlayPressed) {
            surfaces.playerAccent.copy(alpha = 0.82f)
        } else {
            surfaces.playerAccent
        },
        animationSpec = tween(110),
        label = "playerPlayCircleBg"
    )
    val playLabel = if (isPlaying) {
        stringResource(R.string.action_pause)
    } else {
        stringResource(R.string.action_play)
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Боковая кнопка слева: случайный порядок (опущена чуть ниже относительно центрального ряда как на фото)
        val shuffleTint by animateColorAsState(
            targetValue = if (isShuffleEnabled) surfaces.transportPrimaryIcon else surfaces.transportSecondaryIcon,
            animationSpec = tween(120),
            label = "playerShuffleTint"
        )
        PlayerSmallIconButton(
            label = stringResource(R.string.action_shuffle),
            isSelected = isShuffleEnabled,
            touchSize = 42.dp,
            onClick = onShuffleClick,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            SharyShuffleIcon(
                tint = shuffleTint,
                modifier = Modifier.size(22.dp)
            )
        }

        // Перемотка к предыдущему треку
        PlayerSmallIconButton(
            label = stringResource(R.string.action_previous),
            isSelected = false,
            touchSize = 42.dp,
            onClick = onPreviousClick,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            SharySkipPreviousIcon(
                tint = surfaces.transportPrimaryIcon,
                modifier = Modifier.size(24.dp)
            )
        }

        // Центральная круглая кнопка Play / Pause
        Box(
            modifier = Modifier
                .size(SharyDimens.PlayerPlayButtonSize)
                .graphicsLayer {
                    val s = playScaleState.value
                    scaleX = s
                    scaleY = s
                }
                .semantics {
                    contentDescription = playLabel
                    role = Role.Button
                }
                .clip(CircleShape)
                .drawBehind {
                    drawRect(color = playBgState.value)
                }
                .clickable(
                    interactionSource = playInteraction,
                    indication = null,
                    onClick = onPlayPauseClick
                ),
            contentAlignment = Alignment.Center
        ) {
            SharyPlayPauseIcon(
                isPlaying = isPlaying,
                tint = surfaces.onAccent,
                modifier = Modifier.size(26.dp)
            )
        }

        // Перемотка к следующему треку
        PlayerSmallIconButton(
            label = stringResource(R.string.action_next),
            isSelected = false,
            touchSize = 42.dp,
            onClick = onNextClick,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            SharySkipNextIcon(
                tint = surfaces.transportPrimaryIcon,
                modifier = Modifier.size(24.dp)
            )
        }

        // Боковая кнопка справа: цикличность песни (опущена симметрично левой кнопке как на фото)
        val repeatTint by animateColorAsState(
            targetValue = if (isRepeatEnabled) surfaces.transportPrimaryIcon else surfaces.transportSecondaryIcon,
            animationSpec = tween(120),
            label = "playerRepeatTint"
        )
        PlayerSmallIconButton(
            label = stringResource(R.string.action_repeat),
            isSelected = isRepeatEnabled,
            touchSize = 42.dp,
            onClick = onRepeatClick,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            SharyRepeatIcon(
                tint = repeatTint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun PlayerSmallIconButton(
    label: String,
    isSelected: Boolean,
    touchSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = isSelected,
        isPressed = isPressed
    )
    val circleColorState = animateColorAsState(
        targetValue = when {
            isSelected -> surfaces.navSelectionCircleSelected
            isPressed -> surfaces.navSelectionCirclePressed
            else -> Color.Transparent
        },
        animationSpec = tween(110),
        label = "playerBtnCircle"
    )

    Box(
        modifier = modifier
            .size(touchSize)
            .semantics {
                contentDescription = label
                role = Role.Button
                selected = isSelected
            }
            .drawBehind {
                drawCircle(
                    color = circleColorState.value,
                    radius = size.minDimension / 2f
                )
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            },
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
    }
}

// Единые часы пульсации значков-статусов: один общий поток кадров на всё приложение.
// Все значки читают это значение в фазе отрисовки, рекомпозиций на кадр нет.
internal object MiniPlatePulseClock {
    val state = androidx.compose.runtime.mutableFloatStateOf(0f)
    val stopped = androidx.compose.runtime.mutableFloatStateOf(0f)

    @androidx.compose.runtime.Composable
    fun keepRunning() {
        androidx.compose.runtime.LaunchedEffect(Unit) {
            var lastNanos = 0L
            while (true) {
                androidx.compose.runtime.withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        state.floatValue = (state.floatValue + dt * 1.05f) % 1f
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }
}

// Статус карточки песни в слайдере комнаты (рисуется поверх самого изображения обложки)
enum class MiniPlateBadge {
    NONE,
    // Песня ещё не отправлена на сервер комнаты: пульсирующий значок отправки
    UPLOAD_PENDING,
    // Песня уже в комнате, но файл ещё не получен: пульсирующий значок получения файла
    RECEIVING,
    // Песня уже есть в комнате (значок человечков рядом, как при входе в комнату)
    IN_ROOM
}

@Composable
internal fun MiniSongPlateCard(
    title: String,
    coverBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    isCentered: Boolean,
    isPlayingPlate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDeleteClick: (() -> Unit)? = null,
    badge: MiniPlateBadge = MiniPlateBadge.NONE,
    // Показывать ли статус на карточке (вне комнаты значки не нужны)
    showStatusOverlay: Boolean = false
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(SharyDimens.PlayerMiniPlateCornerRadius)
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val pressScaleState = rememberSharyInteractiveScaleState(
        isSelected = false,
        isPressed = isPressed,
        pressedScale = 1.06f
    )

    // Плашка НЕ затемняется: сплошная заливка цвета темы (белая в светлой, серая в серой,
    // тёмная в тёмной), чтобы обложка песни нигде не тускнела
    val plateBrush = remember(isCentered, surfaces.songRowFill, surfaces.songRowActiveFill) {
        val fill = if (isCentered) surfaces.songRowActiveFill else surfaces.songRowFill
        Brush.linearGradient(colors = listOf(fill, fill))
    }

    val borderColor = when {
        isPlayingPlate -> surfaces.textPrimary.copy(alpha = 0.55f)
        isCentered -> surfaces.textPrimary.copy(alpha = 0.28f)
        else -> surfaces.songRowBorder
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                val s = pressScaleState.value
                scaleX = s
                scaleY = s
            }
            .comicShadow(shape).clip(shape)
            .background(brush = plateBrush)
            .border(
                width = SharyComic.ContourBold,
                color = borderColor,
                shape = shape
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .weight(1f, fill = false)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(surfaces.placeholderCoverFill),
                contentAlignment = Alignment.Center
            ) {
                if (coverBitmap != null) {
                    Image(
                        bitmap = coverBitmap,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Статичный серый логотип SHARY, если у песни нет собственного фото
                    SharyLogoMark(
                        primaryColor = surfaces.placeholderLogoPrimary,
                        secondaryColor = surfaces.placeholderLogoSecondary,
                        modifier = Modifier.fillMaxSize(0.64f)
                    )
                }

                if (showStatusOverlay && badge != MiniPlateBadge.NONE) {
                    MiniPlateStatusOverlay(badge = badge)
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            RightToLeftFadingSongTitle(
                title = title,
                textColor = surfaces.textPrimary.copy(alpha = 0.94f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = if (onDeleteClick != null) 24.dp else 0.dp)
                    .height(17.dp)
            )
        }

        // Кружочек удаления песни с мусоркой справа снизу внутри пластинки (используется в Профиле)
        if (onDeleteClick != null) {
            val delDesc = stringResource(R.string.action_delete_song)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .semantics {
                        contentDescription = delDesc
                        role = Role.Button
                    }
                    .clip(CircleShape)
                    .background(surfaces.playerAccent.copy(alpha = 0.92f))
                    .border(
                        width = 0.8.dp,
                        color = surfaces.onAccent.copy(alpha = 0.28f),
                        shape = CircleShape
                    )
                    .clickable(onClick = onDeleteClick),
                contentAlignment = Alignment.Center
            ) {
                SharyTrashIcon(
                    tint = surfaces.onAccent,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

// Значок статуса поверх изображения песни в слайдере комнаты:
// - отправка на сервер (круг + стрелка вверх) — слегка пульсирует;
// - получение файла из комнаты (круг + стрелка вниз) — слегка пульсирует;
// - песня уже в комнате — человечки рядом в правом верхнем углу.
@Composable
private fun BoxScope.MiniPlateStatusOverlay(
    badge: MiniPlateBadge
) {
    val surfaces = SharyThemeTokens.surfaces

    val isPulsing = badge == MiniPlateBadge.UPLOAD_PENDING || badge == MiniPlateBadge.RECEIVING
    // Одна общая «фаза» пульсации на всё приложение: все значки мигают синхронно,
    // а не по своему кадровому циклу на карточку. Это убирает десятки одновременных
    // бесконечных анимаций, которые грели корпус и вызывали просадки FPS.
    val pulseState = if (isPulsing) MiniPlatePulseClock.state else MiniPlatePulseClock.stopped
    if (isPulsing) MiniPlatePulseClock.keepRunning()

    when (badge) {
        MiniPlateBadge.UPLOAD_PENDING, MiniPlateBadge.RECEIVING -> {
            // Значок загрузки/получения — полупрозрачный, БЕЗ тёмной подложки:
            // сама обложка песни нигде не перекрывается и не затемняется
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val t = pulseState.value
                        val wave = kotlin.math.sin(t * 2f * PI.toFloat())
                        val s = 1f + 0.07f * wave
                        scaleX = s
                        scaleY = s
                        alpha = 0.55f + 0.18f * (1f - kotlin.math.abs(0.5f - t) * 2f)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (badge == MiniPlateBadge.UPLOAD_PENDING) {
                    SharyUploadToRoomIcon(
                        tint = surfaces.textPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    SharyReceiveFileIcon(
                        tint = surfaces.textPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        MiniPlateBadge.IN_ROOM -> {
            // Полупрозрачный значок «уже в комнате» в правом верхнем углу — тоже без затемнения обложки
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(18.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(surfaces.comicShadow.copy(alpha = 0.30f)),
                contentAlignment = Alignment.Center
            ) {
                SharyTogetherPeopleIcon(
                    tint = surfaces.textPrimary.copy(alpha = 0.94f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        MiniPlateBadge.NONE -> Unit
    }
}

// Бегущая строка названия (маркиза): текст уезжает влево, пропадает и стартует заново.
// Используется и в плашках песен, и в карточке информации профиля.
@Composable
internal fun RightToLeftFadingSongTitle(
    title: String,
    textColor: Color,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 11.sp,
    fontWeight: FontWeight = FontWeight.Medium
) {
    val density = LocalDensity.current
    // Скорость возвращена к прежней быстрой: текст уезжает влево заметно живее
    val speedPxPerSec = with(density) { 80.dp.toPx() }

    var boxWidthPx by remember { mutableFloatStateOf(0f) }
    var textWidthPx by remember { mutableFloatStateOf(0f) }
    val offsetX = remember(title) { mutableFloatStateOf(0f) }

    // Маркиза запускается только когда текст реально не помещается в свою плашку.
    // Раньше бесконечный цикл кадров крутился всегда — это грело устройство и давало лаги.
    val needsMarquee = textWidthPx > boxWidthPx + 1f

    // Маркиза двигается ~45 раз в секунду: плавно и при этом заметно быстрее прежнего,
    // кадры CPU/GPU остаются экономными.
    // ВАЖНО: дельта времени считается от последнего РЕАЛЬНО применённого кадра,
    // иначе скорость движения падала бы вдвое (кадр пропускается, а время — нет).
    val marqueeFrameIntervalNanos = 22_000_000L

    LaunchedEffect(title, boxWidthPx, textWidthPx, needsMarquee) {
        if (!needsMarquee) {
            offsetX.floatValue = 0f
            return@LaunchedEffect
        }
        offsetX.floatValue = boxWidthPx * 0.10f
        val wrapRight = boxWidthPx
        val endLeft = -textWidthPx

        var lastAppliedNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastAppliedNanos == 0L) {
                    lastAppliedNanos = frameNanos
                } else if (frameNanos - lastAppliedNanos >= marqueeFrameIntervalNanos) {
                    val dt = ((frameNanos - lastAppliedNanos) / 1_000_000_000f).coerceIn(0f, 0.10f)
                    val next = offsetX.floatValue - speedPxPerSec * dt
                    offsetX.floatValue = if (next < endLeft) wrapRight else next
                    lastAppliedNanos = frameNanos
                }
            }
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { boxWidthPx = it.width.toFloat() }
            .clipToBounds()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        0.18f to Color.Black,
                        0.84f to Color.Black,
                        1.0f to Color.Transparent
                    ),
                    blendMode = BlendMode.DstIn
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = title,
            color = textColor,
            fontSize = fontSize,
            fontWeight = fontWeight,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible,
            modifier = Modifier
                .wrapContentWidth(unbounded = true, align = Alignment.Start)
                .onSizeChanged { textWidthPx = it.width.toFloat() }
                .graphicsLayer {
                    translationX = offsetX.floatValue
                }
        )
    }
}
