package com.example.sharedmusic.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.sharedmusic.design.theme.SharyCherry
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyMilk
import com.example.sharedmusic.design.theme.SharyThemeTokens
import com.example.sharedmusic.logic.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// Экран винилового проигрывателя внутри 2-й серой области (открывается при нажатии на трек в списке):
// - справа сверху треугольный уголок со стрелкой вниз (возврат к списку);
// - вращающаяся виниловая пластинка с волнистыми дорожками и малым зигзагообразным участком длиной с центральный круг;
// - в центре пластинки: обложка трека или серый логотип SHARY с бордовым свечением и тёмным кружком по центру;
// - название трека с затуханием + сердечко избранного;
// - интерактивный таймлайн с текущим временем слева и общей длительностью справа;
// - 5 кнопок: случайный порядок, назад, Play/Pause, вперёд, цикличность песни;
// - снизу центрированный слайдер мини-пластинок (пролистывание в центр выбирает, нажатие — запускает воспроизведение).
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
    val displayedMeta = metadataMap[displayedSong.id] ?: rememberSongExtraMetadata(displayedSong).value
    val isSelectedSongCurrent = displayedSong.id == currentSongId
    val isSelectedPlaying = isSelectedSongCurrent && isPlaying
    val isFavorite = displayedSong.id in favoriteSongIds

    val pagerState = rememberPagerState(
        initialPage = selectedIndex,
        pageCount = { songs.size }
    )
    val coroutineScope = rememberCoroutineScope()
    var programmaticScrollCount by remember { mutableIntStateOf(0) }
    val latestSelectedId by rememberUpdatedState(displayedSong.id)
    val latestOnSelectOnly by rememberUpdatedState(onSelectSongOnly)

    // Плавная прокрутка слайдера к выбранной песне при переключении кнопками / автопереходе / клике по боковой карточке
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

    // Если пользователь просто пролистнул мини-пластинку пальцем в центр ряда — она только выбирается, но НЕ начинает играть
    LaunchedEffect(pagerState, songs) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (programmaticScrollCount == 0 && page in songs.indices) {
                val settled = songs[page]
                if (settled.id != latestSelectedId) {
                    latestOnSelectOnly(settled)
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 18.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Вращающаяся виниловая пластинка в верхней части области
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                SharySpinningVinylDisc(
                    coverBitmap = displayedMeta.coverBitmap,
                    songTitle = displayedSong.title,
                    isSpinning = isSelectedPlaying,
                    modifier = Modifier
                        .fillMaxHeight()
                        .sizeIn(
                            maxWidth = SharyDimens.PlayerVinylMaxSize,
                            maxHeight = SharyDimens.PlayerVinylMaxSize
                        )
                        .aspectRatio(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Название выбранного трека с мягким затуханием справа + сердечко избранного
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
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
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip
                    )
                }

                val favLabel = if (isFavorite) {
                    stringResource(R.string.action_favorite_remove)
                } else {
                    stringResource(R.string.action_favorite_add)
                }
                val heartTint by animateColorAsState(
                    targetValue = if (isFavorite) surfaces.playerAccent else surfaces.navIconInactive,
                    animationSpec = tween(120),
                    label = "playerHeartTint"
                )
                PlayerSmallIconButton(
                    label = favLabel,
                    isSelected = isFavorite,
                    touchSize = 36.dp,
                    onClick = { onToggleFavorite(displayedSong) }
                ) {
                    SharyHeartIcon(
                        filled = isFavorite,
                        tint = heartTint,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3. Таймлайн перемотки + слева текущая позиция, справа общая длительность
            PlayerTimelineSection(
                positionMsFlow = positionMsFlow,
                durationMsFlow = durationMsFlow,
                isSelectedSongCurrent = isSelectedSongCurrent,
                fallbackDurationMs = displayedMeta.durationMs.coerceAtLeast(displayedSong.durationMs),
                onSeekToMs = { targetMs -> onSeekSelectedSong(displayedSong, targetMs) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Ряд из 5 кнопок управления: случайное воспроизведение, назад, Play/Pause, вперёд, цикличность песни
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
                    .padding(horizontal = 22.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Центрированный слайдер мини-пластинок (первая и последняя песни тоже встают строго по центру!)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SharyDimens.PlayerMiniPlateSize + 8.dp),
                contentAlignment = Alignment.Center
            ) {
                val plateSize = SharyDimens.PlayerMiniPlateSize
                val sidePadding = ((maxWidth - plateSize) / 2).coerceAtLeast(0.dp)

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = sidePadding),
                    pageSize = PageSize.Fixed(plateSize),
                    pageSpacing = 14.dp,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val plateSong = songs[page]
                    val plateMeta = metadataMap[plateSong.id]
                    val isCentered = pagerState.currentPage == page
                    val isCurrentlyPlayingPlate = plateSong.id == currentSongId && isPlaying

                    MiniSongPlateCard(
                        song = plateSong,
                        coverBitmap = plateMeta?.coverBitmap,
                        isCentered = isCentered,
                        isPlayingPlate = isCurrentlyPlayingPlate,
                        onClick = {
                            // При нажатии на мини-пластинку она центрируется и сразу воспроизводится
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
                                val scale = 1.0f - 0.12f * dist
                                scaleX = scale
                                scaleY = scale
                                alpha = 1.0f - 0.24f * dist
                            }
                    )
                }
            }
        }

        // Правый верхний уголок со стрелкой вниз (вплотную к острому углу средней панели)
        PlayerTopRightCornerButton(
            onClick = onCollapseToList,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

// Форма треугольного уголка в правом верхнем углу средней области
private object TopRightCornerTriangleShape : Shape {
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
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = false,
        isPressed = isPressed,
        pressedScale = 1.14f
    )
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
                    val s = scaleState.value
                    scaleX = s
                    scaleY = s
                },
            contentAlignment = Alignment.Center
        ) {
            SharyChevronDownIcon(
                tint = SharyMilk,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// Вращающаяся виниловая пластинка:
// - вращение через graphicsLayer { rotationZ } (0 рекомпозиций и 0 перестроений Path на кадре);
// - концентрические волнистые линии с небольшим участком зигзагов по длине равным кругу в центре пластинки;
// - в центре обложка трека или серый логотип приложения с бордовым свечением + маленький тёмный круг в центре.
@Composable
private fun SharySpinningVinylDisc(
    coverBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    songTitle: String,
    isSpinning: Boolean,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val rotationDeg = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isSpinning) {
        if (!isSpinning) return@LaunchedEffect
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
    val grooveColor = surfaces.vinylGrooveStroke
    val glowColor = surfaces.playerCenterGlow
    val accentColor = surfaces.playerAccent

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationZ = rotationDeg.floatValue
            }
            .drawWithCache {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension / 2f
                val grooveStrokePx = 1.35.dp.toPx()
                val rimStrokePx = 1.6.dp.toPx()

                // Радиус центрального круга ~ 0.31 * outerR (диаметр центрального круга D = 0.62 * outerR).
                // На среднем радиусе дорожек (0.64 * outerR) дуга длиной D занимает угол ~ 0.96 рад (~55 градусов).
                val zigzagCenterAngle = (-PI / 4.0).toFloat()
                val zigzagHalfSpan = 0.48f // полный сектор 0.96 рад — по длине равен кругу в центре пластинки

                val grooveCount = 6
                val groovePaths = Array(grooveCount) { idx ->
                    val baseR = outerR * (0.42f + idx * 0.088f)
                    buildVinylGrooveWithZigzagZone(
                        cx = cx,
                        cy = cy,
                        baseR = baseR,
                        waveAmp = outerR * 0.015f,
                        zigzagAmp = outerR * 0.021f,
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
                    0.0f to SharyMilk.copy(alpha = 0.06f),
                    0.18f to SharyMilk.copy(alpha = 0.24f),
                    0.36f to SharyMilk.copy(alpha = 0.05f),
                    0.68f to SharyMilk.copy(alpha = 0.20f),
                    1.0f to SharyMilk.copy(alpha = 0.06f),
                    center = Offset(cx, cy)
                )

                onDrawBehind {
                    // Чёрный диск пластинки
                    drawCircle(
                        color = discColor,
                        radius = outerR,
                        center = Offset(cx, cy)
                    )

                    // Блик по внешнему канту пластинки
                    drawCircle(
                        brush = rimBrush,
                        radius = outerR - rimStrokePx,
                        center = Offset(cx, cy),
                        style = Stroke(width = rimStrokePx)
                    )

                    // Концентрические волнистые дорожки с малым участком зигзагов
                    val strokeStyle = Stroke(
                        width = grooveStrokePx,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Miter
                    )
                    for (gp in groovePaths) {
                        drawPath(
                            path = gp,
                            color = grooveColor,
                            style = strokeStyle
                        )
                    }

                    // Мягкое бордовое круглое свечение из центра
                    drawCircle(
                        brush = centerHaloBrush,
                        radius = outerR * 0.42f,
                        center = Offset(cx, cy)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Центральное яблоко пластинки (диаметр ~33% диска)
        Box(
            modifier = Modifier
                .fillMaxSize(0.33f)
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    color = SharyMilk.copy(alpha = 0.18f),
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
                // Если фото нет — серый логотип приложения на фоне слегка бордового круглого свечения из центра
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
                        primaryColor = SharyMilk.copy(alpha = 0.46f),
                        secondaryColor = SharyMilk.copy(alpha = 0.70f),
                        modifier = Modifier.fillMaxSize(0.64f)
                    )
                }
            }
        }

        // Небольшой тёмный круг строго в центре пластинки (шпиндельное отверстие как на фото)
        Box(
            modifier = Modifier
                .fillMaxSize(0.068f)
                .clip(CircleShape)
                .background(discColor)
                .border(
                    width = 1.dp,
                    color = SharyMilk.copy(alpha = 0.22f),
                    shape = CircleShape
                )
        )
    }
}

// Строит замкнутую дорожку пластинки: плавные волны по кругу + малый зигзагообразный сектор длиной с центральный круг
private fun buildVinylGrooveWithZigzagZone(
    cx: Float,
    cy: Float,
    baseR: Float,
    waveAmp: Float,
    zigzagAmp: Float,
    zigzagCenterRad: Float,
    zigzagHalfSpanRad: Float,
    phaseOffset: Float
): Path {
    val path = Path()
    val twoPi = (2.0 * PI).toFloat()
    val totalSteps = 180 // шаг 2 градуса, в зоне зигзага даёт чёткие зубчики

    var zigzagToggle = 1f
    for (i in 0..totalSteps) {
        val theta = -PI.toFloat() + twoPi * (i.toFloat() / totalSteps)
        val angDiff = normalizeAngleDiff(theta, zigzagCenterRad)
        val absDiff = abs(angDiff)

        val r = if (absDiff <= zigzagHalfSpanRad) {
            // Небольшая область в виде чётких зигзагнутых линий (с плавным входом по краям сектора)
            val edgeTaper = ((zigzagHalfSpanRad - absDiff) / (zigzagHalfSpanRad * 0.22f))
                .coerceIn(0f, 1f)
            if (i % 2 == 0) zigzagToggle = -zigzagToggle
            val zigR = baseR + zigzagToggle * zigzagAmp
            val smoothR = baseR + waveAmp * sin(18f * theta + phaseOffset)
            smoothR + (zigR - smoothR) * edgeTaper
        } else {
            baseR + waveAmp * sin(18f * theta + phaseOffset)
        }

        val x = cx + r * cos(theta)
        val y = cy + r * sin(theta)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun normalizeAngleDiff(a: Float, b: Float): Float {
    val twoPi = (2.0 * PI).toFloat()
    var d = (a - b) % twoPi
    if (d > PI) d -= twoPi
    if (d < -PI) d += twoPi
    return d
}

// Изолированный компонент таймлайна: читает поток positionMs локально, не вызывая рекомпозиций остального плеера
@Composable
private fun PlayerTimelineSection(
    positionMsFlow: StateFlow<Long>,
    durationMsFlow: StateFlow<Long>,
    isSelectedSongCurrent: Boolean,
    fallbackDurationMs: Long,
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

    val currentPosMs = when {
        isDragging -> (dragFraction * totalDurationMs).toLong()
        isSelectedSongCurrent -> livePosMs.coerceIn(0L, max(totalDurationMs, livePosMs))
        else -> 0L
    }

    val progressFraction = if (totalDurationMs > 0L) {
        (currentPosMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val timelineDesc = stringResource(R.string.player_timeline_description)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .semantics { contentDescription = timelineDesc }
                .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / barWidthPx).coerceIn(0f, 1f)
                        val dur = latestTotalDuration
                        if (dur > 0L) {
                            latestOnSeek((frac * dur).toLong())
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isDragging = true
                            dragFraction = (startOffset.x / barWidthPx).coerceIn(0f, 1f)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            val dur = latestTotalDuration
                            if (dur > 0L) {
                                latestOnSeek((dragFraction * dur).toLong())
                            }
                            isDragging = false
                        },
                        onDragCancel = {
                            isDragging = false
                        }
                    )
                }
        ) {
            val trackHeight = 4.2.dp.toPx()
            val thumbRadius = if (isDragging) 7.5.dp.toPx() else 6.0.dp.toPx()
            val centerY = size.height / 2f
            val activeX = (size.width * progressFraction).coerceIn(0f, size.width)

            // Полная полоса длительности трека
            drawLine(
                color = surfaces.playerTrackInactive,
                start = Offset(0f, centerY),
                end = Offset(size.width, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )

            // Пройденная часть трека
            if (activeX > 0.5f) {
                drawLine(
                    color = surfaces.playerAccent,
                    start = Offset(0f, centerY),
                    end = Offset(activeX, centerY),
                    strokeWidth = trackHeight,
                    cap = StrokeCap.Round
                )
            }

            // Круглый бегунок текущей позиции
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
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Слева от перемотки: случайное воспроизведение
        val shuffleTint by animateColorAsState(
            targetValue = if (isShuffleEnabled) surfaces.transportPrimaryIcon else surfaces.transportSecondaryIcon,
            animationSpec = tween(120),
            label = "playerShuffleTint"
        )
        PlayerSmallIconButton(
            label = stringResource(R.string.action_shuffle),
            isSelected = isShuffleEnabled,
            touchSize = 40.dp,
            onClick = onShuffleClick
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
            onClick = onPreviousClick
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
                tint = SharyMilk,
                modifier = Modifier.size(26.dp)
            )
        }

        // Перемотка к следующему треку
        PlayerSmallIconButton(
            label = stringResource(R.string.action_next),
            isSelected = false,
            touchSize = 42.dp,
            onClick = onNextClick
        ) {
            SharySkipNextIcon(
                tint = surfaces.transportPrimaryIcon,
                modifier = Modifier.size(24.dp)
            )
        }

        // Справа от перемотки: цикличность песни (повтор текущего трека)
        val repeatTint by animateColorAsState(
            targetValue = if (isRepeatEnabled) surfaces.transportPrimaryIcon else surfaces.transportSecondaryIcon,
            animationSpec = tween(120),
            label = "playerRepeatTint"
        )
        PlayerSmallIconButton(
            label = stringResource(R.string.action_repeat),
            isSelected = isRepeatEnabled,
            touchSize = 40.dp,
            onClick = onRepeatClick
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
        modifier = Modifier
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

// Квадратная мини-пластинка песни в нижнем слайдере:
// - в центре обложка трека, а если фото нет — логотип SHARY;
// - снизу бегущее справа налево и плавно исчезающее название песни.
@Composable
private fun MiniSongPlateCard(
    song: Song,
    coverBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    isCentered: Boolean,
    isPlayingPlate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(SharyDimens.PlayerMiniPlateCornerRadius)
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val pressScaleState = rememberSharyInteractiveScaleState(
        isSelected = false,
        isPressed = isPressed,
        pressedScale = 1.07f
    )

    val plateBrush = remember(isCentered) {
        if (isCentered) {
            Brush.linearGradient(
                colors = listOf(
                    lerp(SharyCherry, SharyMilk, 0.34f).copy(alpha = 0.88f),
                    lerp(SharyCherry, SharyMilk, 0.52f).copy(alpha = 0.82f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    lerp(SharyCherry, SharyMilk, 0.24f).copy(alpha = 0.72f),
                    lerp(SharyCherry, SharyMilk, 0.10f).copy(alpha = 0.68f)
                )
            )
        }
    }

    val borderColor = when {
        isPlayingPlate -> SharyMilk.copy(alpha = 0.55f)
        isCentered -> SharyMilk.copy(alpha = 0.28f)
        else -> surfaces.songRowBorder
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                val s = pressScaleState.value
                scaleX = s
                scaleY = s
            }
            .clip(shape)
            .background(brush = plateBrush)
            .border(
                width = SharyDimens.GlassBorderWidth,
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
        // В центре мини-пластинки — обложка песни или логотип SHARY
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp)
                .size(54.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(surfaces.vinylDiscSurface.copy(alpha = 0.42f)),
            contentAlignment = Alignment.Center
        ) {
            if (coverBitmap != null) {
                Image(
                    bitmap = coverBitmap,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                SharyLogoMark(
                    primaryColor = SharyMilk.copy(alpha = 0.62f),
                    secondaryColor = SharyMilk.copy(alpha = 0.90f),
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // Бегущее справа налево и плавно исчезающее название песни в нижней части мини-пластинки
        RightToLeftFadingSongTitle(
            title = song.title,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(18.dp)
        )
    }
}

// Бегущая строка названия на мини-пластинке: плавно движется справа налево в graphicsLayer и исчезает у краёв
@Composable
private fun RightToLeftFadingSongTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val speedPxPerSec = with(density) { 26.dp.toPx() }

    var boxWidthPx by remember { mutableFloatStateOf(0f) }
    var textWidthPx by remember { mutableFloatStateOf(0f) }
    val offsetX = remember(title) { mutableFloatStateOf(0f) }

    LaunchedEffect(title, boxWidthPx, textWidthPx) {
        if (boxWidthPx <= 1f || textWidthPx <= 1f) return@LaunchedEffect
        offsetX.floatValue = boxWidthPx * 0.16f
        val wrapRight = boxWidthPx
        val endLeft = -textWidthPx

        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val next = offsetX.floatValue - speedPxPerSec * dt
                    offsetX.floatValue = if (next < endLeft) wrapRight else next
                }
                lastNanos = frameNanos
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
            color = SharyMilk.copy(alpha = 0.94f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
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
