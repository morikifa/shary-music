package com.example.sharedmusic.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens
import com.example.sharedmusic.logic.model.Song
import java.util.Locale

// Две подвкладки внутри 1-го окна (Библиотека): все загруженные треки и понравившиеся
private enum class LibraryFilterTab {
    ALL_SONGS,
    FAVORITES
}

// Содержимое средней области в 1-м окне (Библиотека):
// - сверху переключатель из 2 вкладок (нота с загрузкой / сердечко);
// - если список пуст — крупный значок с вопросом/крестиком и стрелкой на кнопку "+" внизу;
// - список треков с обложкой (или серым лого SHARY), названием, длительностью, весом в МБ, сердечком и корзиной
@Composable
fun SharyLibraryContent(
    songs: List<Song>,
    currentSongId: String?,
    favoriteSongIds: Set<String>,
    onSongClick: (Song) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onDeleteSong: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    var activeFilter by rememberSaveable { mutableStateOf(LibraryFilterTab.ALL_SONGS) }

    val displayedSongs = remember(songs, favoriteSongIds, activeFilter) {
        when (activeFilter) {
            LibraryFilterTab.ALL_SONGS -> songs
            LibraryFilterTab.FAVORITES -> songs.filter { it.id in favoriteSongIds }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        // Верхний переключатель из 2 подвкладок: [Нота + загрузка] и [Сердечко]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(SharyDimens.SubTabBarHeight),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LibrarySubTabButton(
                label = stringResource(R.string.tab_all_songs),
                isSelected = activeFilter == LibraryFilterTab.ALL_SONGS,
                onClick = { activeFilter = LibraryFilterTab.ALL_SONGS },
                modifier = Modifier.weight(1f)
            ) { tint ->
                SharyNoteDownloadedIcon(tint = tint)
            }

            LibrarySubTabButton(
                label = stringResource(R.string.tab_favorite_songs),
                isSelected = activeFilter == LibraryFilterTab.FAVORITES,
                onClick = { activeFilter = LibraryFilterTab.FAVORITES },
                modifier = Modifier.weight(1f)
            ) { tint ->
                SharyHeartIcon(
                    filled = activeFilter == LibraryFilterTab.FAVORITES,
                    tint = tint,
                    modifier = Modifier.size(SharyDimens.SubTabIconSize)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (displayedSongs.isEmpty()) {
            // Пустое состояние по центру экрана с указанием вниз на кнопку "+"
            val nothingInAppAtAll = songs.isEmpty()
            val showArrowDown = nothingInAppAtAll || activeFilter == LibraryFilterTab.ALL_SONGS
            val emptyTitle = if (activeFilter == LibraryFilterTab.FAVORITES && !nothingInAppAtAll) {
                stringResource(R.string.empty_favorites_title)
            } else {
                stringResource(R.string.empty_playlist_title)
            }
            val emptySubtitle = if (activeFilter == LibraryFilterTab.FAVORITES && !nothingInAppAtAll) {
                stringResource(R.string.empty_favorites_subtitle)
            } else {
                stringResource(R.string.empty_playlist_subtitle)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SharyEmptyPlaylistEmblem(
                        primaryTint = surfaces.textSecondary,
                        accentTint = surfaces.navSelectionCircleSelected,
                        showArrowToPlus = showArrowDown
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = emptyTitle,
                        color = surfaces.textPrimary.copy(alpha = 0.82f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = emptySubtitle,
                        color = surfaces.textSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Плейлист треков с отступом снизу, чтобы последняя песня легко прокручивалась выше круга "+"
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 2.dp, bottom = 28.dp)
            ) {
                items(
                    items = displayedSongs,
                    key = { song -> song.id }
                ) { song ->
                    SharySongRow(
                        song = song,
                        isCurrentSong = song.id == currentSongId,
                        isFavorite = song.id in favoriteSongIds,
                        onRowClick = { onSongClick(song) },
                        onFavoriteClick = { onToggleFavorite(song) },
                        onDeleteClick = { onDeleteSong(song) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LibrarySubTabButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable (tint: Color) -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val tabShape = RoundedCornerShape(SharyDimens.PanelInnerElementRadius)

    val containerColor by animateColorAsState(
        targetValue = when {
            isSelected -> surfaces.navSelectionCircleSelected
            isPressed -> surfaces.navSelectionCirclePressed
            else -> surfaces.songRowFill
        },
        animationSpec = tween(durationMillis = 150),
        label = "subTabFill"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isSelected || isPressed) {
            surfaces.navIconSelected
        } else {
            surfaces.navIconInactive
        },
        animationSpec = tween(durationMillis = 150),
        label = "subTabIconTint"
    )

    Box(
        modifier = modifier
            .height(SharyDimens.SubTabBarHeight)
            .semantics {
                contentDescription = label
                role = Role.Tab
                selected = isSelected
            }
            .clip(tabShape)
            .background(containerColor)
            .border(
                width = SharyDimens.GlassBorderWidth,
                color = surfaces.songRowBorder,
                shape = tabShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        iconContent(iconTint)
    }
}

// Строка отдельной песни в плейлисте:
// [Обложка трека или серое лого SHARY]  [Название + Длительность и МБ]  [Сердечко]  [Корзина]
@Composable
private fun SharySongRow(
    song: Song,
    isCurrentSong: Boolean,
    isFavorite: Boolean,
    onRowClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val metadata by rememberSongExtraMetadata(song)
    val rowShape = RoundedCornerShape(SharyDimens.PanelInnerElementRadius)
    val coverShape = RoundedCornerShape(SharyDimens.PanelInnerElementRadius)

    val rowBackground by animateColorAsState(
        targetValue = if (isCurrentSong) {
            surfaces.songRowActiveFill
        } else {
            surfaces.songRowFill
        },
        animationSpec = tween(durationMillis = 160),
        label = "songRowBackground"
    )

    val durationText = formatSongDuration(metadata.durationMs)
    val sizeMb = metadata.sizeBytes.toDouble() / (1024.0 * 1024.0)
    val sizeText = stringResource(
        R.string.song_size_mb_format,
        sizeMb.coerceAtLeast(0.1)
    )
    val metaSubtitle = if (metadata.sizeBytes > 0L) {
        "$durationText  •  $sizeText"
    } else {
        durationText
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(rowBackground)
            .border(
                width = SharyDimens.GlassBorderWidth,
                color = surfaces.songRowBorder,
                shape = rowShape
            )
            .clickable(onClick = onRowClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Обложка песни (если была вшита в файл) или серая заглушка с логотипом SHARY
        Box(
            modifier = Modifier
                .size(SharyDimens.SongCoverSize)
                .clip(coverShape)
                .background(surfaces.placeholderCoverFill),
            contentAlignment = Alignment.Center
        ) {
            val cover = metadata.coverBitmap
            if (cover != null) {
                Image(
                    bitmap = cover,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                SharyLogoMark(
                    primaryColor = surfaces.placeholderLogoPrimary,
                    secondaryColor = surfaces.placeholderLogoSecondary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Название песни + длительность и вес файла в МБ
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = song.title,
                color = surfaces.textPrimary,
                fontSize = 14.sp,
                fontWeight = if (isCurrentSong) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = metaSubtitle,
                color = surfaces.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Кнопка сердечка: при нажатии окрашивается и добавляет/убирает песню в «Понравившиеся»
        val favoriteLabel = if (isFavorite) {
            stringResource(R.string.action_favorite_remove)
        } else {
            stringResource(R.string.action_favorite_add)
        }
        val heartTint by animateColorAsState(
            targetValue = if (isFavorite) surfaces.heartActive else surfaces.navIconInactive,
            animationSpec = tween(durationMillis = 150),
            label = "songHeartTint"
        )
        SongRowIconButton(
            label = favoriteLabel,
            onClick = onFavoriteClick
        ) {
            SharyHeartIcon(
                filled = isFavorite,
                tint = heartTint,
                modifier = Modifier.size(SharyDimens.SongActionIconSize)
            )
        }

        // Кнопка корзины: удаляет песню из приложения
        SongRowIconButton(
            label = stringResource(R.string.action_delete_song),
            onClick = onDeleteClick
        ) {
            SharyTrashIcon(
                tint = surfaces.navIconInactive,
                modifier = Modifier.size(SharyDimens.SongActionIconSize)
            )
        }
    }
}

@Composable
private fun SongRowIconButton(
    label: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressCircleColor by animateColorAsState(
        targetValue = if (isPressed) {
            surfaces.navSelectionCirclePressed
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 120),
        label = "songRowActionCircle"
    )

    Box(
        modifier = Modifier
            .size(SharyDimens.SongActionTouchSize)
            .semantics {
                contentDescription = label
                role = Role.Button
            }
            .drawBehind {
                drawCircle(
                    color = pressCircleColor,
                    radius = size.minDimension / 2f
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        iconContent()
    }
}

private fun formatSongDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "0:00"
    val totalSeconds = (durationMs / 1_000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
}
