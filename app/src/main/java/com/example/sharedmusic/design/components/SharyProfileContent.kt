package com.example.sharedmusic.design.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyFontFamily
import com.example.sharedmusic.design.theme.SharyThemeTokens
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.library.SongExtraMetadata
import com.example.sharedmusic.logic.library.matchIndex
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.logic.profile.LocalUserProfile
import com.example.sharedmusic.logic.settings.SharyThemeMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlinx.coroutines.launch

// Экран 4-й вкладки «Профиль»:
// - смена аватарки (фото или статичный серый логотип SHARY) и ника;
// - переключение темы оформления: Тёмная, Серая (как сейчас) и Светлая;
// - нижний арочный слайдер мини-пластинок (огибающий круг "+", как в режиме прослушивания)
//   с кружочком удаления (мусоркой) справа снизу внутри каждой пластинки
//   и карточкой полной информации об отцентрованной песне (вес, длительность, тип файла, дата, поток и др.).
@Composable
fun SharyProfileContent(
    profile: LocalUserProfile,
    themeMode: SharyThemeMode,
    songs: List<Song>,
    currentSongId: String?,
    isPlaying: Boolean,
    onPickAvatarClick: () -> Unit,
    onClearAvatarClick: () -> Unit,
    onSaveDisplayName: (String) -> Unit,
    onSelectThemeMode: (SharyThemeMode) -> Unit,
    onDeleteSong: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    var nameDraft by remember { mutableStateOf(profile.displayName) }

    LaunchedEffect(profile.displayName) {
        if (profile.displayName != nameDraft) {
            nameDraft = profile.displayName
        }
    }

    val metadataMap = rememberSongsMetadataMap(songs)

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { songs.size.coerceAtLeast(1) }
    )
    var profileSongQuery by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(profileSongQuery, songs) {
        val query = profileSongQuery.trim()
        if (query.isNotEmpty() && songs.isNotEmpty()) {
            val matchingPage = songs.matchIndex(query) { it.title }
            if (matchingPage >= 0 && matchingPage != pagerState.currentPage) {
                pagerState.scrollToPage(matchingPage)
            }
        }
    }

    // Если после удаления песни индекс вышел за пределы, плавно корректируем страницу
    LaunchedEffect(songs.size) {
        if (songs.isNotEmpty() && pagerState.currentPage > songs.lastIndex) {
            pagerState.scrollToPage(songs.lastIndex)
        }
    }

    val centeredSong: Song? = if (songs.isNotEmpty()) {
        songs.getOrNull(pagerState.currentPage.coerceIn(0, songs.lastIndex))
    } else {
        null
    }
    val centeredMeta: SongExtraMetadata? = centeredSong?.let { metadataMap[it.id] }

    val cardShape = RoundedCornerShape(18.dp)
    val archLiftPx = with(density) { SharyDimens.PlayerMiniPlateArchLift.toPx() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ВЕРХНЯЯ ПРОКРУЧИВАЕМАЯ ОБЛАСТЬ ПРОФИЛЯ
        Column(
            modifier = Modifier
                .fillMaxWidth()

                .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. БЛОК АВАТАРКИ И НИКА
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .comicShadow(cardShape).clip(cardShape)
                    .background(surfaces.songRowFill.copy(alpha = 0.88f))
                    .inkBorder(SharyDimens.GlassBorderWidth, surfaces.songRowBorder, cardShape)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Круглая аватарка: фото пользователя или статичный серый логотип SHARY
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .inkBorder(SharyComic.ContourBold, surfaces.textPrimary.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = onPickAvatarClick),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profile.avatarBitmap != null) {
                            Image(
                                bitmap = profile.avatarBitmap,
                                contentDescription = Strings.text(R.string.ui_profile_picture),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            SharyDefaultGrayAvatarIcon(
                                backgroundTint = surfaces.placeholderCoverFill,
                                silhouetteTint = surfaces.placeholderLogoSecondary,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(modifier = Modifier.songMarquee(),
                            text = profile.displayName.ifBlank { Strings.text(R.string.ui_member_profile) },
                            color = surfaces.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MonochromeActionPill(
                                text = if (profile.avatarBitmap == null) Strings.text(R.string.ui_upload_photo) else Strings.text(R.string.ui_change_photo),
                                filled = true,
                                onClick = onPickAvatarClick
                            )
                            if (profile.avatarBitmap != null) {
                                MonochromeActionPill(
                                    text = Strings.text(R.string.ui_reset),
                                    filled = false,
                                    onClick = onClearAvatarClick
                                )
                            }
                        }
                    }
                }

                // Поле ввода и сохранения ника
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(surfaces.fieldFill.copy(alpha = 0.88f))
                            .inkBorder(SharyComic.ContourThin, surfaces.fieldBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (nameDraft.isEmpty()) {
                            Text(modifier = Modifier.songMarquee(),
                                text = Strings.text(R.string.ui_enter_your_nickname),
                                color = surfaces.textSecondary,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                        BasicTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it.take(24) },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = SharyFontFamily,
                                color = surfaces.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(surfaces.textPrimary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    onSaveDisplayName(nameDraft)
                                    focusManager.clearFocus()
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    MonochromeActionPill(
                        text = Strings.text(R.string.ui_save),
                        filled = true,
                        onClick = {
                            onSaveDisplayName(nameDraft)
                            focusManager.clearFocus()
                        }
                    )
                }
            }

            // 2. ВЫБОР ТЕМЫ ОФОРМЛЕНИЯ: ТЁМНАЯ / СЕРАЯ (КАК СЕЙЧАС) / СВЕТЛАЯ
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .comicShadow(cardShape).clip(cardShape)
                    .background(surfaces.songRowFill.copy(alpha = 0.88f))
                    .inkBorder(SharyDimens.GlassBorderWidth, surfaces.songRowBorder, cardShape)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = Strings.text(R.string.ui_theme),
                    color = surfaces.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SharyThemeMode.entries.forEach { mode ->
                        MonochromeActionPill(
                            text = Strings.text(mode.titleRes),
                            filled = themeMode == mode,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectThemeMode(mode) }
                        )
                    }
                }
            }
        }

        // 4. НИЖНИЙ АРОЧНЫЙ СЛАЙДЕР МИНИ-ПЛАСТИНОК (огибает центральный круг "+", как в режиме прослушивания)
        if (songs.isNotEmpty()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    // + ShadowOffset в высоту и снизу — тень крайних плашек слайдера не обрезается
                    .height(SharyDimens.PlayerMiniPlateSize + SharyDimens.PlayerMiniPlateArchLift + 24.dp)
                    .padding(bottom = 10.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                val plateSize = plateSizeFor(maxWidth)
                // Даём каждой странице отдельный слот под падающую тень, чтобы pager не обрезал
                // тень крайних карточек прямоугольной границей самой страницы.
                val pageSlotSize = plateSize + SharyComic.ShadowOffset * 2
                val sidePadding = ((maxWidth - pageSlotSize) / 2).coerceAtLeast(0.dp)

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = sidePadding),
                    pageSize = PageSize.Fixed(pageSlotSize),
                    pageSpacing = 14.dp,
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val plateSong = songs.getOrNull(page) ?: return@HorizontalPager
                    val plateMeta = metadataMap[plateSong.id]
                    val isCentered = pagerState.currentPage == page
                    val isCurrentlyPlaying = plateSong.id == currentSongId && isPlaying

                    Box(
                        modifier = Modifier.size(pageSlotSize),
                        contentAlignment = Alignment.Center
                    ) {
                        MiniSongPlateCard(
                            title = plateSong.title,
                            coverBitmap = plateMeta?.coverBitmap,
                            isCentered = isCentered,
                            isPlayingPlate = isCurrentlyPlaying,
                            onClick = {
                                if (pagerState.currentPage != page) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(page)
                                    }
                                }
                            },
                            onDeleteClick = if (isCentered) {
                                { onDeleteSong(plateSong) }
                            } else {
                                null
                            },
                            modifier = Modifier
                                .size(plateSize)
                                .graphicsLayer {
                                    val dist = abs(
                                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                    ).coerceIn(0f, 1f)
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
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = Strings.text(R.string.ui_use_the_button_below_to_add_songs),
                    color = surfaces.textSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 3. ИНСПЕКТОР ОТЦЕНТРОВАННОЙ ПЕСНИ: закреплён строго ПОД прокручиваемой областью
        // и ПЕРЕД слайдером пластинок — отцентрован по горизонтали, вытянут вниз,
        // а свободного места между ним и квадратиками музыки почти нет.
        if (centeredSong != null) {
            CenteredSongMetadataCard(
                song = centeredSong,
                metadata = centeredMeta,
                songIndex = pagerState.currentPage.coerceIn(0, songs.lastIndex) + 1,
                totalSongs = songs.size,
                filterQuery = profileSongQuery,
                onFilterQueryChange = { profileSongQuery = it },
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .padding(top = 4.dp, bottom = 8.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun CenteredSongMetadataCard(
    song: Song,
    metadata: SongExtraMetadata?,
    songIndex: Int,
    totalSongs: Int,
    filterQuery: String,
    onFilterQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(18.dp)
    val locale = Strings.locale
    val dateFormatter = remember(locale) { SimpleDateFormat("dd.MM.yyyy, HH:mm", locale) }

    // Поле поиска привязано к pager-state и выбирает совпавшую песню.
    val filterFocusManager = LocalFocusManager.current

    val durationMs = metadata?.durationMs?.takeIf { it > 0L } ?: song.durationMs
    val sizeBytes = metadata?.sizeBytes ?: 0L
    val sizeText = when {
        sizeBytes >= 1024L * 1024L -> {
            val mb = sizeBytes.toDouble() / (1024.0 * 1024.0)
            Strings.text(R.string.ui_2f_mb, mb)
        }
        sizeBytes > 0L -> {
            val kb = sizeBytes.toDouble() / 1024.0
            Strings.text(R.string.ui_0f_kb, kb)
        }
        else -> "—"
    }

    val formatUpper = metadata?.extension?.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT) ?: Strings.text(R.string.audio_format)
    val addedAtMs = metadata?.addedTimestampMs ?: 0L
    val dateText = if (addedAtMs > 0L) {
        dateFormatter.format(Date(addedAtMs))
    } else {
        "—"
    }

    val bitrateKbps = metadata?.bitrateKbps ?: 0
    val sampleRateHz = metadata?.sampleRateHz ?: 0
    val streamDetails = buildString {
        if (bitrateKbps > 0) {
            append(Strings.text(R.string.ui_kbps, bitrateKbps))
        }
        if (sampleRateHz > 0) {
            if (isNotEmpty()) append(" • ")
            val khz = sampleRateHz / 1000.0
            append(Strings.text(R.string.ui_1f_khz, khz))
        }
        if (isEmpty()) {
            append("—")
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .comicShadow(shape).clip(shape)
            .background(surfaces.songRowFill.copy(alpha = 0.88f))
            .inkBorder(SharyDimens.GlassBorderWidth, surfaces.songRowBorder, shape)
            .padding(horizontal = 12.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Название занимает лишь часть строки и бежит маркизой; справа — поле поиска с лупой и троеточием
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .height(19.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    MarqueeLabel(
                        title = song.title,
                        textColor = surfaces.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(modifier = Modifier.songMarquee(),
                    text = "$songIndex / $totalSongs",
                    color = surfaces.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Маленькое поле ввода песни: лупа слева, троеточие справа
            Box(
                modifier = Modifier
                    .weight(1.15f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(surfaces.fieldFill.copy(alpha = 0.88f))
                    .inkBorder(
                        width = SharyComic.ContourBold,
                        color = surfaces.fieldBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 7.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SharySearchIcon(
                        tint = surfaces.textSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (filterQuery.isEmpty()) {
                            Text(modifier = Modifier.songMarquee(),
                                text = Strings.text(R.string.ui_song),
                                color = surfaces.textSecondary.copy(alpha = 0.72f),
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                        BasicTextField(
                            value = filterQuery,
                            onValueChange = { onFilterQueryChange(it) },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = SharyFontFamily,
                                color = surfaces.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(surfaces.textPrimary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { filterFocusManager.clearFocus() }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (filterQuery.isNotEmpty()) {
                        Box(Modifier.size(28.dp).clickable { onFilterQueryChange("") }, contentAlignment = Alignment.Center) {
                            SharySmallCrossIcon(tint = surfaces.textPrimary, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            MetadataMiniCell(
                label = Strings.text(R.string.ui_size),
                value = sizeText,
                modifier = Modifier.weight(1f)
            )
            MetadataMiniCell(
                label = Strings.text(R.string.ui_duration),
                value = formatSongDuration(durationMs),
                modifier = Modifier.weight(1f)
            )
            MetadataMiniCell(
                label = Strings.text(R.string.ui_format),
                value = formatUpper,
                modifier = Modifier.weight(0.8f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            MetadataMiniCell(
                label = Strings.text(R.string.ui_date_added),
                value = dateText,
                modifier = Modifier.weight(1f)
            )
            MetadataMiniCell(
                label = Strings.text(R.string.ui_audio_details),
                value = streamDetails,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetadataMiniCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(surfaces.fieldFill.copy(alpha = 0.88f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        MarqueeLabel(
            title = label,
            textColor = surfaces.textSecondary,
            fontSize = 10.sp,
            modifier = Modifier.fillMaxWidth().height(14.dp)
        )
        MarqueeLabel(
            title = value,
            textColor = surfaces.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth().height(15.dp)
        )
    }
}
