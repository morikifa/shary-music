package com.example.sharedmusic.design.components

import com.example.sharedmusic.logic.player.seekRotation
import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.sharedmusic.R
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyFontFamily
import com.example.sharedmusic.design.theme.SharyThemeTokens
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.core.FirebaseConfig
import com.example.sharedmusic.logic.library.SongDuplicateGuard
import com.example.sharedmusic.logic.library.SongExtraMetadata
import com.example.sharedmusic.logic.library.SongSortMode
import com.example.sharedmusic.logic.library.compareSharySongTitles
import com.example.sharedmusic.logic.library.matchesTrack
import com.example.sharedmusic.logic.model.RoomDevice
import com.example.sharedmusic.logic.model.RoomPermissionMode
import com.example.sharedmusic.logic.model.RoomRole
import com.example.sharedmusic.logic.model.RoomTrack
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.logic.profile.LocalUserProfile
import com.example.sharedmusic.logic.room.RoomController
import com.example.sharedmusic.logic.room.RoomExtendedController
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Элемент вертикального слайдера мини-пластинок справа в Комнате
private data class RoomBrowsePlate(
    val id: String,
    val title: String,
    val roomTrack: RoomTrack?,
    val localSong: Song?
)

// Очищает системные сообщения RoomController партнёра от любых упоминаний вместимости/мест и фразы выхода
private fun sanitizeRoomStatusMessage(raw: String): String {
    if (raw.isBlank()) return ""
    val cleaned = raw
        .replace(Regex("\\s*\\(до\\s*\\d+\\s*чел\\.\\)"), "")
        .replace(Regex(",\\s*вместимость\\s*\\d+"), "")
        .replace(Regex("\\s*\\(\\d+/\\d+\\)"), "")
        .trim()
    return if (
        cleaned.equals(Strings.text(R.string.ui_you_left_the_room), ignoreCase = true) ||
        cleaned.equals(Strings.text(R.string.ui_you_left_the_room_22), ignoreCase = true) ||
        cleaned.equals(Strings.text(R.string.ui_create_a_room_or_join_with_a), ignoreCase = true)
    ) {
        ""
    } else {
        cleaned
    }
}

// Верхняя полоса участников комнаты (между 1-й верхней и 2-й средней областями):
// - никогда не пустеет в активной комнате (гарантирует присутствие самого пользователя и авто-восстановление после скачков сети);
// - главный админ всегда крайний слева (сплошная линия);
// - подадмин выделен пунктирной линией;
// - загруженная аватарка пользователя или статичный серый логотип SHARY (если фото нет).
@Composable
fun SharyRoomParticipantsStrip(
    extendedRoom: RoomExtendedController,
    localProfile: LocalUserProfile,
    isSyncListeningActive: Boolean,
    onParticipantAvatarClick: (RoomDevice) -> Unit,
    onParticipantKickBadgeClick: (RoomDevice) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val participants = extendedRoom.sortedParticipants(localProfile)
    val myUid = extendedRoom.myUid ?: "local_self"

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .height(SharyDimens.RoomParticipantsStripHeight),
        contentPadding = PaddingValues(horizontal = SharyDimens.ScreenOuterMargin + 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(
            items = participants,
            key = { it.id }
        ) { device ->
            val isMe = device.id == myUid || device.id == "local_self"
            val avatarBmp: ImageBitmap? = if (isMe && localProfile.avatarBitmap != null) {
                localProfile.avatarBitmap
            } else {
                extendedRoom.participantProfiles[device.id]?.avatarBitmap
            }

            val baseName = if (isMe) {
                localProfile.displayName.ifBlank { Strings.text(R.string.ui_you) }
            } else {
                extendedRoom.resolveDisplayName(device)
            }

            val labelText = when {
                isMe && device.role == RoomRole.ADMIN ->
                    if (localProfile.displayName.isBlank()) Strings.text(R.string.ui_you_host) else Strings.text(R.string.ui_host, baseName)
                isMe && device.role == RoomRole.MODERATOR ->
                    if (localProfile.displayName.isBlank()) Strings.text(R.string.ui_you_moderator) else Strings.text(R.string.ui_moderator, baseName)
                else -> baseName
            }

            // Каждый видит СВОЮ шестерёнку в кружочке (личные настройки),
            // а админ и подадмин видят шестерёнки и у остальных участников (управление правами).
            val showSelfGear = isMe
            val showManageGear = !isMe && extendedRoom.canManageParticipant(device)
            val showAdminSelfBadge = showSelfGear
            val showTrashBadge = showManageGear
            // Линия разрыва синхронизации поверх аватарки — только у себя, когда синхронизация выключена
            val showSyncBreak = isMe && !isSyncListeningActive

            Column(
                modifier = Modifier.width(78.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(SharyDimens.RoomParticipantAvatarSize + 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SharyRoleAvatarRing(
                        avatarBitmap = avatarBmp,
                        role = device.role,
                        size = SharyDimens.RoomParticipantAvatarSize,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onParticipantAvatarClick(device) }
                    )

                    // Полупрозрачная линия «разрыва соединения» под 45° поверх своей аватарки
                    if (showSyncBreak) {
                        Canvas(
                            modifier = Modifier
                                .size(SharyDimens.RoomParticipantAvatarSize)
                                .clip(CircleShape)
                        ) {
                            val sw = 2.2.dp.toPx()
                            val start = Offset(size.width * 0.12f, size.height * 0.88f)
                            val end = Offset(size.width * 0.88f, size.height * 0.12f)
                            // Первые 60% линии сплошные
                            drawLine(
                                color = surfaces.textPrimary.copy(alpha = 0.62f),
                                start = start,
                                end = Offset(
                                    start.x + (end.x - start.x) * 0.60f,
                                    start.y + (end.y - start.y) * 0.60f
                                ),
                                strokeWidth = sw,
                                cap = StrokeCap.Round
                            )
                            // Оставшиеся 40% — пунктир (разрыв связи)
                            drawLine(
                                color = surfaces.textPrimary.copy(alpha = 0.62f),
                                start = Offset(
                                    start.x + (end.x - start.x) * 0.62f,
                                    start.y + (end.y - start.y) * 0.62f
                                ),
                                end = end,
                                strokeWidth = sw,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(3.4.dp.toPx(), 2.6.dp.toPx()),
                                    0f
                                )
                            )
                        }
                    }

                    if (showAdminSelfBadge) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(SharyDimens.RoomParticipantBadgeSize)
                                .clip(CircleShape)
                                .background(surfaces.playerAccent)
                                .inkBorder(SharyComic.ContourThin, surfaces.onAccent.copy(alpha = 0.32f), CircleShape)
                                .clickable { onParticipantAvatarClick(device) },
                            contentAlignment = Alignment.Center
                        ) {
                            SharySettingsIcon(
                                tint = surfaces.onAccent,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    } else if (showTrashBadge) {
                        val canKick = extendedRoom.canKickParticipant(device)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(SharyDimens.RoomParticipantBadgeSize)
                                .clip(CircleShape)
                                .background(
                                    if (canKick) surfaces.playerAccent
                                    else surfaces.playerAccent.copy(alpha = 0.55f)
                                )
                                .inkBorder(SharyComic.ContourThin, surfaces.onAccent.copy(alpha = 0.26f), CircleShape)
                                .clickable { onParticipantKickBadgeClick(device) },
                            contentAlignment = Alignment.Center
                        ) {
                            SharyTrashIcon(
                                tint = if (canKick) surfaces.onAccent else surfaces.onAccent.copy(alpha = 0.55f),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(modifier = Modifier.songMarquee(),
                        text = labelText,
                        color = surfaces.textPrimary.copy(
                            alpha = if (isMe || device.role == RoomRole.ADMIN) 0.92f else 0.76f
                        ),
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// Содержимое 2-й средней области на вкладке «Комната»
@Composable
fun SharyRoomMiddleContent(
    connectionManager: RoomController,
    extendedRoom: RoomExtendedController,
    allLoadedSongs: List<Song>,
    userLibrarySongs: List<Song>,
    currentSongId: String?,
    favoriteSongIds: Set<String>,
    isPlaying: Boolean,
    positionMsFlow: StateFlow<Long>,
    durationMsFlow: StateFlow<Long>,
    onPlayRoomSong: (Song) -> Unit,
    onDownloadRoomTrack: (RoomTrack, Boolean) -> Unit,
    onShareSongToRoom: (Song) -> Unit,
    onAddNewSongsToRoomClick: () -> Unit,
    onSeekRoomSong: (Song, Long) -> Unit,
    onSaveRoomTrackToLibrary: (RoomTrack?, Song?) -> Unit,
    onRemoveRoomTrackFromLibrary: (RoomTrack?, Song?) -> Unit,
    onToggleFavoriteSong: (String) -> Unit,
    onOpenChatClick: () -> Unit,
    isSyncListeningEnabled: Boolean = true,
    onToggleSyncListening: () -> Unit = {},
    onSearchExpandedChange: (Boolean) -> Unit = {},
    forceSearchClosed: Boolean = false,
    autoDownloadRoomTracks: Boolean = true,
    onSetCoverArtClick: (Song) -> Unit = {},
    searchCloseRequests: Int = 0,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val inRoom = connectionManager.currentRoomCode != null

    Box(modifier = modifier.fillMaxSize()) {
        when {
            !inRoom && connectionManager.isBusy -> {
                SharyRoomLoadingView(
                    statusMessage = sanitizeRoomStatusMessage(connectionManager.statusMessage)
                )
            }
            !inRoom -> {
                SharyRoomLobbyView(
                    connectionManager = connectionManager
                )
            }
            else -> {
                SharyActiveRoomPlayerView(
                    connectionManager = connectionManager,
                    extendedRoom = extendedRoom,
                    allLoadedSongs = allLoadedSongs,
                    userLibrarySongs = userLibrarySongs,
                    currentSongId = currentSongId,
                    favoriteSongIds = favoriteSongIds,
                    isPlaying = isPlaying,
                    positionMsFlow = positionMsFlow,
                    durationMsFlow = durationMsFlow,
                    onPlayRoomSong = onPlayRoomSong,
                    onDownloadRoomTrack = onDownloadRoomTrack,
                    onShareSongToRoom = onShareSongToRoom,
                    onAddNewSongsToRoomClick = onAddNewSongsToRoomClick,
                    onSeekRoomSong = onSeekRoomSong,
                    onSaveRoomTrackToLibrary = onSaveRoomTrackToLibrary,
                    onRemoveRoomTrackFromLibrary = onRemoveRoomTrackFromLibrary,
                    onToggleFavoriteSong = onToggleFavoriteSong,
                    onOpenChatClick = onOpenChatClick,
                    isSyncListeningEnabled = isSyncListeningEnabled,
                    onToggleSyncListening = onToggleSyncListening,
                    onSearchExpandedChange = onSearchExpandedChange,
                    forceSearchClosed = forceSearchClosed,
                    autoDownloadRoomTracks = autoDownloadRoomTracks,
                    onSetCoverArtClick = onSetCoverArtClick,
                    searchCloseRequests = searchCloseRequests
                )
            }
        }

        val notice = extendedRoom.toastNotice
        if (notice != null) {
            LaunchedEffect(notice) {
                delay(2_600L)
                if (extendedRoom.toastNotice == notice) {
                    extendedRoom.toastNotice = null
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(surfaces.dialogFill.copy(alpha = 0.88f))
                    .inkBorder(SharyComic.ContourThin, surfaces.dialogBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = notice,
                    color = surfaces.textPrimary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SharyRoomLoadingView(
    statusMessage: String
) {
    val surfaces = SharyThemeTokens.surfaces
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SharyAnimatedLoadingLogo(
            lightColor = surfaces.logoSecondaryBar,
            darkColor = surfaces.logoPrimaryBar.copy(alpha = 0.45f),
            modifier = Modifier.size(112.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = statusMessage,
            color = surfaces.textSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

// Экран до создания/входа в комнату (без механики выбора мест/вместимости)
@Composable
private fun SharyRoomLobbyView(
    connectionManager: RoomController
) {
    val surfaces = SharyThemeTokens.surfaces
    val focusManager = LocalFocusManager.current

    var isCreateExpanded by rememberSaveable { mutableStateOf(false) }
    var createPassword by rememberSaveable { mutableStateOf("") }
    var isCreatePasswordVisible by rememberSaveable { mutableStateOf(false) }

    var joinCode by rememberSaveable { mutableStateOf("") }
    var joinPassword by rememberSaveable { mutableStateOf("") }
    var isJoinPasswordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // ВЕРХНИЙ БЛОК: СОЗДАНИЕ КОМНАТЫ
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = Strings.text(R.string.ui_listen_together),
                color = surfaces.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            AnimatedVisibility(
                visible = isCreateExpanded,
                enter = fadeIn(tween(160)) + expandVertically(tween(180)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(surfaces.songRowFill.copy(alpha = 0.88f))
                        .inkBorder(SharyComic.ContourThin, surfaces.songRowBorder, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = Strings.text(R.string.ui_room_password_optional),
                        color = surfaces.textSecondary,
                        fontSize = 12.sp
                    )

                    MonochromeTextField(
                        value = createPassword,
                        onValueChange = { createPassword = it.take(32) },
                        placeholder = Strings.text(R.string.ui_room_password),
                        isPasswordField = true,
                        isPasswordVisible = isCreatePasswordVisible,
                        onTogglePasswordVisibility = {
                            isCreatePasswordVisible = !isCreatePasswordVisible
                        },
                        imeAction = ImeAction.Done,
                        onImeAction = { focusManager.clearFocus() }
                    )

                    // Выбор «админ / права у всех» убран: комната всегда создаётся в режиме с админом
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        SharySettingsIcon(
                            tint = surfaces.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = Strings.text(R.string.ui_initially_only_admins_can_control_the_music),
                            color = surfaces.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            val createInteraction = remember { MutableInteractionSource() }
            val isCreatePressed by createInteraction.collectIsPressedAsState()
            val createScale = rememberSharyInteractiveScaleState(isPressed = isCreatePressed, pressedScale = 1.04f)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .graphicsLayer {
                        val s = createScale.value
                        scaleX = s
                        scaleY = s
                    }
                    .clip(RoundedCornerShape(18.dp))
                    .background(surfaces.playerAccent)
                    .inkBorder(SharyComic.ContourThin, surfaces.textPrimary.copy(alpha = 0.24f), RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = createInteraction,
                        indication = null
                    ) {
                        if (!isCreateExpanded) {
                            isCreateExpanded = true
                        } else {
                            focusManager.clearFocus()
                            connectionManager.createRoom(
                                maxCapacity = RoomController.MAX_CAPACITY,
                                password = createPassword,
                                permissionMode = RoomPermissionMode.ADMIN_ONLY
                            )
                        }
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SharyPlusIcon(
                    tint = surfaces.onAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = Strings.text(R.string.ui_create_room),
                    color = surfaces.onAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(surfaces.songRowBorder)
            )
            Text(
                text = Strings.text(R.string.ui_or_join_with_a_code),
                color = surfaces.textSecondary,
                fontSize = 12.sp
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(surfaces.songRowBorder)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // НИЖНИЙ БЛОК: ВХОД В КОМНАТУ ПО 6-ЗНАЧНОМУ КОДУ
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MonochromeTextField(
                value = joinCode,
                onValueChange = { raw ->
                    joinCode = raw
                        .uppercase(Locale.ROOT)
                        .filter { it in FirebaseConfig.ROOM_CHARACTERS }
                        .take(FirebaseConfig.ROOM_CODE_LENGTH)
                },
                placeholder = Strings.text(R.string.ui_6_character_room_code_e_g_ab3k9p),
                isPasswordField = false,
                capitalize = true,
                imeAction = ImeAction.Next,
                onImeAction = {}
            )

            MonochromeTextField(
                value = joinPassword,
                onValueChange = { joinPassword = it.take(32) },
                placeholder = Strings.text(R.string.ui_room_password_if_set),
                isPasswordField = true,
                isPasswordVisible = isJoinPasswordVisible,
                onTogglePasswordVisibility = {
                    isJoinPasswordVisible = !isJoinPasswordVisible
                },
                imeAction = ImeAction.Go,
                onImeAction = {
                    focusManager.clearFocus()
                    if (joinCode.length == FirebaseConfig.ROOM_CODE_LENGTH) {
                        connectionManager.joinRoom(joinCode, joinPassword)
                    }
                }
            )

            val cleanedStatus = sanitizeRoomStatusMessage(connectionManager.statusMessage)
            if (cleanedStatus.isNotBlank()) {
                Text(
                    text = cleanedStatus,
                    color = surfaces.textSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            val canJoin = joinCode.length == FirebaseConfig.ROOM_CODE_LENGTH && !connectionManager.isBusy
            val joinInteraction = remember { MutableInteractionSource() }
            val isJoinPressed by joinInteraction.collectIsPressedAsState()
            val joinScale = rememberSharyInteractiveScaleState(isPressed = isJoinPressed, pressedScale = 1.05f)

            Row(
                modifier = Modifier
                    .height(48.dp)
                    .graphicsLayer {
                        val s = joinScale.value
                        scaleX = s
                        scaleY = s
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (canJoin) surfaces.playerAccent
                        else surfaces.songRowFill
                    )
                    .inkBorder(
                        width = SharyComic.ContourThin,
                        color = if (canJoin) surfaces.textPrimary.copy(alpha = 0.28f) else surfaces.songRowBorder,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable(
                        interactionSource = joinInteraction,
                        indication = null,
                        enabled = canJoin
                    ) {
                        focusManager.clearFocus()
                        connectionManager.joinRoom(joinCode, joinPassword)
                    }
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                val contentTint = if (canJoin) surfaces.onAccent else surfaces.textSecondary
                SharyJoinRoomPersonPlusIcon(
                    tint = contentTint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = Strings.text(R.string.ui_join_room),
                    color = contentTint,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MonochromeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPasswordField: Boolean,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: () -> Unit = {},
    capitalize: Boolean = false,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .comicShadow(shape).clip(shape)
            .background(surfaces.fieldFill.copy(alpha = 0.88f))
            .inkBorder(SharyComic.ContourThin, surfaces.fieldBorder, shape)
            .padding(start = 14.dp, end = if (isPasswordField) 6.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(modifier = Modifier.songMarquee(),
                    text = placeholder,
                    color = surfaces.textSecondary,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = if (isPasswordField && !isPasswordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                textStyle = TextStyle(
                    fontFamily = SharyFontFamily,
                    color = surfaces.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(surfaces.textPrimary),
                keyboardOptions = KeyboardOptions(
                    capitalization = if (capitalize) {
                        KeyboardCapitalization.Characters
                    } else {
                        KeyboardCapitalization.None
                    },
                    imeAction = imeAction
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onImeAction() },
                    onGo = { onImeAction() },
                    onNext = { onImeAction() }
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (isPasswordField) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onTogglePasswordVisibility),
                contentAlignment = Alignment.Center
            ) {
                SharyPasswordEyeIcon(
                    crossedOut = isPasswordVisible,
                    tint = surfaces.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// Активный экран Комнаты:
// - слева: увеличенная половина виниловой пластинки (с чёрным кругом-отверстием внутри, статичным логотипом без фото, угольными волнами и дуговым ползунком);
// - справа снизу: кнопки "+" (добавление новых песен) и "♡" (избранное);
// - справа над ними: прямой вертикальный слайдер мини-пластинок (как в воспроизведении, только с увеличением без смещения/подъёма),
//   плавно затухающий сверху перед названием/уголком чата и снизу перед "+" и "♡".
@Composable
private fun SharyActiveRoomPlayerView(
    connectionManager: RoomController,
    extendedRoom: RoomExtendedController,
    allLoadedSongs: List<Song>,
    userLibrarySongs: List<Song>,
    currentSongId: String?,
    favoriteSongIds: Set<String>,
    isPlaying: Boolean,
    positionMsFlow: StateFlow<Long>,
    durationMsFlow: StateFlow<Long>,
    onPlayRoomSong: (Song) -> Unit,
    onDownloadRoomTrack: (RoomTrack, Boolean) -> Unit,
    onShareSongToRoom: (Song) -> Unit,
    onAddNewSongsToRoomClick: () -> Unit,
    onSeekRoomSong: (Song, Long) -> Unit,
    onSaveRoomTrackToLibrary: (RoomTrack?, Song?) -> Unit,
    onRemoveRoomTrackFromLibrary: (RoomTrack?, Song?) -> Unit,
    onToggleFavoriteSong: (String) -> Unit,
    onOpenChatClick: () -> Unit,
    isSyncListeningEnabled: Boolean,
    onToggleSyncListening: () -> Unit,
    onSearchExpandedChange: (Boolean) -> Unit,
    forceSearchClosed: Boolean = false,
    autoDownloadRoomTracks: Boolean = true,
    onSetCoverArtClick: (Song) -> Unit = {},
    searchCloseRequests: Int = 0
) {
    val surfaces = SharyThemeTokens.surfaces
    val coroutineScope = rememberCoroutineScope()
    // Поиск по музыке внутри комнаты: среднее окно переворачивается (пластинка «ложится» вниз),
    // сверху строка поиска, а названия песен уходят в горизонтальный слайдер.
    // Настройка автозагрузки: когда включена, полученные из комнаты песни автоматически
    // подгружаются в библиотеку устройства и не ждут нажатия значка получения файла.
    val autoDownloadEnabled = autoDownloadRoomTracks
    val requestedAutoDownloads = remember(connectionManager.currentRoomCode, autoDownloadEnabled) { mutableSetOf<String>() }

    var isRoomSearchOpen by rememberSaveable { mutableStateOf(false) }
    var roomSearchQuery by rememberSaveable { mutableStateOf("") }
    // Сортировка в режиме поиска комнаты — только «по дате добавления» и «по алфавиту»;
    // восстановление имени после обновлений безопасно (устаревшие значения приводятся к новым)
    var roomSortModeName by rememberSaveable { mutableStateOf(SongSortMode.Default.name) }
    val roomSortMode = remember(roomSortModeName) {
        SongSortMode.fromNameOr(roomSortModeName)
    }
    // Плавный, но быстрый переход в режим поиска (≈0.22 c): окно «переворачивается» без рывков
    val searchTransition by animateFloatAsState(
        targetValue = if (isRoomSearchOpen) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "roomSearchTransition"
    )

    LaunchedEffect(isRoomSearchOpen) {
        if (!isRoomSearchOpen) roomSearchQuery = ""
        onSearchExpandedChange(isRoomSearchOpen)
    }
    LaunchedEffect(forceSearchClosed) {
        if (forceSearchClosed) isRoomSearchOpen = false
    }
    // Возврат из поиска в комнату кнопкой «Комната» в нижней панели:
    // каждый счётчик-запрос закрывает открытый поиск музыки
    LaunchedEffect(searchCloseRequests) {
        if (searchCloseRequests > 0) isRoomSearchOpen = false
    }

    // Локальное состояние «моя библиотека → комната»: по нему видно, какие карточки уже на сервере
    val myUid = extendedRoom.myUid
    val myRole = connectionManager.myRole
    val iAmSoleAdmin = myRole == RoomRole.ADMIN &&
        extendedRoom.sortedParticipants().count { it.role == RoomRole.ADMIN } == 1
    val showSyncButton = !iAmSoleAdmin

    val metadataMap = rememberSongsMetadataMap(allLoadedSongs)

    val canShare = connectionManager.canShareMusic()
    val roomTracksSnapshot = connectionManager.roomTracks.toList()

    val plateItems = remember(roomTracksSnapshot, userLibrarySongs, allLoadedSongs, canShare) {
        val list = ArrayList<RoomBrowsePlate>()
        val usedNormTitles = HashSet<String>()
        val usedIds = HashSet<String>()

        for (rt in roomTracksSnapshot) {
            val matchedLocal = allLoadedSongs.firstOrNull { s ->
                s.id == rt.id ||
                    SongDuplicateGuard.normalizeSongTitle(s.title) ==
                    SongDuplicateGuard.normalizeSongTitle(rt.title)
            }
            list.add(
                RoomBrowsePlate(
                    id = rt.id,
                    title = rt.title,
                    roomTrack = rt,
                    localSong = matchedLocal
                )
            )
            usedIds.add(rt.id)
            usedNormTitles.add(SongDuplicateGuard.normalizeSongTitle(rt.title))
        }

        if (canShare) {
            for (local in userLibrarySongs) {
                val norm = SongDuplicateGuard.normalizeSongTitle(local.title)
                if (local.id !in usedIds && norm !in usedNormTitles) {
                    list.add(
                        RoomBrowsePlate(
                            id = local.id,
                            title = local.title,
                            roomTrack = null,
                            localSong = local
                        )
                    )
                    usedIds.add(local.id)
                    usedNormTitles.add(norm)
                }
            }
        }

        list
    }

    if (extendedRoom.hasPendingChatAlert || plateItems.any { it.localSong == null || it.roomTrack == null }) {
        MiniPlatePulseClock.keepRunning()
    }

    var pendingAutoPlaySong by remember(connectionManager.currentRoomCode) { mutableStateOf<Song?>(null) }

    LaunchedEffect(roomTracksSnapshot, connectionManager.isBusy, pendingAutoPlaySong?.id) {
        val target = pendingAutoPlaySong ?: return@LaunchedEffect
        val uploaded = roomTracksSnapshot.any {
            it.id == target.id ||
                SongDuplicateGuard.normalizeSongTitle(it.title) ==
                SongDuplicateGuard.normalizeSongTitle(target.title)
        }
        if (uploaded && !connectionManager.isBusy) {
            pendingAutoPlaySong = null
            onPlayRoomSong(target)
        }
    }

    // Автозагрузка треков комнаты (если включена в личных настройках и мы не админ):
    // каждый новый трек с сервера скачивается один раз и появляется в правом слайдере как готовый к прослушиванию
    LaunchedEffect(roomTracksSnapshot, autoDownloadEnabled, connectionManager.isBusy) {
        if (!autoDownloadEnabled || connectionManager.isBusy) return@LaunchedEffect
        if (connectionManager.canControlPlayback()) return@LaunchedEffect

        for (rt in roomTracksSnapshot) {
            val hasLocal = allLoadedSongs.any {
                it.id == rt.id ||
                    SongDuplicateGuard.normalizeSongTitle(it.title) ==
                    SongDuplicateGuard.normalizeSongTitle(rt.title)
            }
            if (hasLocal || rt.id in requestedAutoDownloads) continue
            requestedAutoDownloads.add(rt.id)
            onDownloadRoomTrack(rt, false)
            break
        }
    }

    var browsedPlateId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(currentSongId) {
        if (currentSongId != null && plateItems.any { it.id == currentSongId || it.localSong?.id == currentSongId }) {
            browsedPlateId = currentSongId
        }
    }

    val activeSongInPlayer = remember(allLoadedSongs, currentSongId) {
        allLoadedSongs.firstOrNull { it.id == currentSongId }
    }

    val selectedPlateIndex = remember(plateItems, browsedPlateId, currentSongId) {
        if (plateItems.isEmpty()) {
            0
        } else {
            val byBrowse = plateItems.indexOfFirst {
                it.id == browsedPlateId || it.localSong?.id == browsedPlateId
            }
            if (byBrowse >= 0) {
                byBrowse
            } else {
                val byCurrent = plateItems.indexOfFirst {
                    it.id == currentSongId || it.localSong?.id == currentSongId
                }
                byCurrent.coerceAtLeast(0)
            }
        }
    }

    // В шапке отображаем выбранную мини-пластинку или играющий трек
    val displayedPlate = plateItems.getOrNull(selectedPlateIndex)
    val headerSong: Song? = displayedPlate?.localSong ?: activeSongInPlayer
    val headerRoomTrack: RoomTrack? = remember(roomTracksSnapshot, headerSong?.id, displayedPlate) {
        displayedPlate?.roomTrack ?: if (headerSong != null) {
            roomTracksSnapshot.firstOrNull {
                it.id == headerSong.id ||
                    SongDuplicateGuard.normalizeSongTitle(it.title) ==
                    SongDuplicateGuard.normalizeSongTitle(headerSong.title)
            }
        } else {
            null
        }
    }

    val headerTitle = headerSong?.title
        ?: headerRoomTrack?.title
        ?: displayedPlate?.title
        ?: Strings.text(if (canShare) R.string.ui_use_to_add_a_song else R.string.room_no_tracks)

    val headerMeta = headerSong?.let { metadataMap[it.id] }
    val fallbackDurMs = headerMeta?.durationMs ?: headerSong?.durationMs ?: 0L
    val isHeaderSongCurrent = headerSong != null && headerSong.id == currentSongId

    val livePosMs by positionMsFlow.collectAsState()
    val liveDurMs by durationMsFlow.collectAsState()
    val totalDurMs = if (isHeaderSongCurrent && liveDurMs > 0L) {
        liveDurMs
    } else {
        fallbackDurMs.coerceAtLeast(0L)
    }

    var scratchPreviewMs by remember(headerSong?.id, headerTitle) { mutableStateOf<Long?>(null) }
    val motion = rememberVinylMotion(headerSong?.id ?: headerTitle)

    val shownPosMs = when {
        scratchPreviewMs != null -> scratchPreviewMs!!.coerceIn(0L, max(totalDurMs, scratchPreviewMs!!))
        isHeaderSongCurrent -> livePosMs.coerceIn(0L, max(totalDurMs, livePosMs))
        else -> 0L
    }
    val progressFraction = if (totalDurMs > 0L) {
        (shownPosMs.toFloat() / totalDurMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val targetTrackId = headerRoomTrack?.id ?: headerSong?.id.orEmpty()
    val isAlreadyInUserLibrary = remember(targetTrackId, headerTitle, userLibrarySongs) {
        targetTrackId.isNotEmpty() && SongDuplicateGuard.isTrackAlreadyInLibrary(
            trackId = targetTrackId,
            trackTitle = headerTitle,
            librarySongs = userLibrarySongs
        )
    }
    val canShowDownloadIcon = headerRoomTrack != null || headerSong != null

    val pagerState = rememberPagerState(
        initialPage = selectedPlateIndex,
        pageCount = { max(plateItems.size, 1) }
    )
    var programmaticScrollCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedPlateIndex, plateItems.size) {
        if (plateItems.isNotEmpty() && selectedPlateIndex in plateItems.indices && selectedPlateIndex != pagerState.currentPage) {
            programmaticScrollCount += 1
            try {
                pagerState.animateScrollToPage(selectedPlateIndex)
            } finally {
                programmaticScrollCount = (programmaticScrollCount - 1).coerceAtLeast(0)
            }
        }
    }

    LaunchedEffect(pagerState, plateItems) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (programmaticScrollCount == 0 && page in plateItems.indices) {
                browsedPlateId = plateItems.getOrNull(page)?.id ?: return@collect
            }
        }
    }

    val rightSliderColumnWidth = 116.dp

    // Отфильтрованный по строке поиска список плашек для горизонтального слайдера в режиме поиска
    var shuffleSeed by remember { mutableIntStateOf(0) }
    val searchFilteredItems = remember(
        shuffleSeed,
        plateItems,
        roomSearchQuery,
        roomSortModeName,
        metadataMap
    ) {
        val q = roomSearchQuery.trim()
        val filtered = if (q.isEmpty()) {
            plateItems
        } else {
            plateItems.filter { it.title.matchesTrack(q) }
        }
        val sorted = when (roomSortMode) {
            SongSortMode.DATE_DESC -> filtered.sortedByDescending {
                it.roomTrack?.addedAt ?: metadataMap[it.localSong?.id]?.addedTimestampMs ?: 0L
            }
            SongSortMode.TITLE_ASC -> filtered.sortedWith { first, second ->
                compareSharySongTitles(first.title, second.title)
            }
        }
        if (shuffleSeed == 0) sorted else sorted.shuffled(kotlin.random.Random(shuffleSeed))
    }

    val roomSearchPagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { max(searchFilteredItems.size, 1) }
    )

    LaunchedEffect(isRoomSearchOpen, searchFilteredItems) {
        if (isRoomSearchOpen && searchFilteredItems.isNotEmpty()) {
            val index = searchFilteredItems.indexOfFirst { it.id == displayedPlate?.id }
            roomSearchPagerState.scrollToPage(index.coerceAtLeast(0))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // ЕДИНАЯ СЦЕНА: при обычном прослушивании — пластинка слева и вертикальный слайдер справа,
        // в режиме поиска — сверху строка поиска и сортировка, пластинка «ложится» вниз, а песни идут вбок.
        Column(modifier = Modifier.fillMaxSize()) {

            if (isRoomSearchOpen) {
                Column(Modifier.fillMaxWidth().padding(start = 14.dp, top = 12.dp, end = 64.dp)) {
                    val cycle = {
                        shuffleSeed = 0
                        roomSortModeName = roomSortMode.nextSafe().name
                    }
                    MergedSearchHeaderBar(
                        query = roomSearchQuery,
                        onQueryChange = { roomSearchQuery = it },
                        onSubmitQuery = {},
                        sortMode = roomSortMode,
                        onCycleSortMode = cycle,
                        placeholder = Strings.text(R.string.ui_search_music_in_the_room)
                    )
                    Row(Modifier.fillMaxWidth().padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SharyComicChip(Modifier.weight(1.35f), onClick = cycle) {
                            MarqueeLabel(Strings.text(roomSortMode.labelResId), surfaces.textPrimary, Modifier.padding(horizontal = 8.dp))
                        }
                        SharyComicChip(Modifier.weight(1f), onClick = { shuffleSeed++ }) {
                            Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                SharyShuffleIcon(surfaces.textPrimary, Modifier.size(17.dp))
                                MarqueeLabel(Strings.text(R.string.ui_shuffle), surfaces.textPrimary, Modifier.padding(start = 4.dp))
                            }
                        }
                    }
                }
            } else {
                // 1. ШАПКА С НАЗВАНИЕМ И ТАЙМЛАЙНАМИ
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, top = 12.dp, end = 66.dp)
                ) {
                    // Длинные названия бегут справа налево той же скоростью, что и в карточках музыки
                    MarqueeLabel(
                        title = headerTitle,
                        textColor = surfaces.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(25.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatSongDuration(shownPosMs),
                            color = surfaces.textPrimary.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "|",
                            color = surfaces.textSecondary.copy(alpha = 0.6f),
                            fontSize = 13.sp
                        )
                        Text(
                            text = formatSongDuration(totalDurMs),
                            color = surfaces.textSecondary,
                            fontSize = 13.sp
                        )

                        if (canShowDownloadIcon) {
                            RoomLibraryStateButton(
                                isAlreadySaved = isAlreadyInUserLibrary,
                                onClick = {
                                    if (isAlreadyInUserLibrary) {
                                        onRemoveRoomTrackFromLibrary(headerRoomTrack, headerSong)
                                    } else {
                                        onSaveRoomTrackToLibrary(headerRoomTrack, headerSong)
                                    }
                                }
                            )
                        }
                    }

                    if (connectionManager.isBusy && connectionManager.progressText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        MarqueeLabel(
                            title = connectionManager.progressText,
                            textColor = surfaces.textSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.fillMaxWidth().height(15.dp)
                        )
                    }
                }
            }

            if (isRoomSearchOpen) {
                // В режиме поиска песни идут вбок: горизонтальный слайдер плашек на всю ширину окна
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (searchFilteredItems.isEmpty()) {
                        Text(
                            text = if (roomSearchQuery.isBlank()) {
                                Strings.text(R.string.ui_no_music_in_this_room_yet)
                            } else {
                                Strings.text(R.string.ui_no_results)
                            },
                            color = surfaces.textSecondary,
                            fontSize = 12.sp
                        )
                    } else {
                        val plateSize = (maxHeight - 38.dp).coerceIn(60.dp, plateSizeFor(maxWidth))
                        val pageSlotSize = plateSize + SharyComic.ShadowOffset * 2
                        HorizontalPager(
                            state = roomSearchPagerState,
                            contentPadding = PaddingValues(
                                start = ((maxWidth - pageSlotSize) / 2).coerceAtLeast(0.dp),
                                end = ((maxWidth - pageSlotSize) / 2).coerceAtLeast(0.dp),
                                top = 20.dp, bottom = 8.dp
                            ),
                            pageSize = PageSize.Fixed(pageSlotSize),
                            pageSpacing = 12.dp,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val item = searchFilteredItems.getOrNull(page) ?: return@HorizontalPager
                            Box(
                                modifier = Modifier.size(pageSlotSize).graphicsLayer {
                                    val distance = abs(page - roomSearchPagerState.currentPage - roomSearchPagerState.currentPageOffsetFraction)
                                    translationY = -14.dp.toPx() * (1f - distance.coerceIn(0f, 1f))
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                RoomSearchPlateCard(
                                    plateSize = plateSize,
                                    item = item,
                                    metadata = item.localSong?.let { metadataMap[it.id] },
                                    isSelected = item.id == browsedPlateId,
                                    onPlay = {
                                        browsedPlateId = item.id
                                        when {
                                            item.roomTrack != null && item.localSong != null ->
                                                onPlayRoomSong(item.localSong)
                                            item.roomTrack != null ->
                                                onDownloadRoomTrack(item.roomTrack, true)
                                            item.localSong != null && connectionManager.canShareMusic() -> {
                                                pendingAutoPlaySong = item.localSong
                                                onShareSongToRoom(item.localSong)
                                            }
                                            else -> extendedRoom.toastNotice =
                                                Strings.text(R.string.ui_only_admins_can_share_songs_in_this)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (isRoomSearchOpen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f).padding(start = 16.dp, end = 8.dp, top = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            MarqueeLabel(
                                title = headerTitle,
                                textColor = surfaces.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth().height(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = formatSongDuration(shownPosMs),
                                color = surfaces.textPrimary.copy(alpha = 0.82f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "/",
                                color = surfaces.textSecondary.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                            Text(
                                text = formatSongDuration(totalDurMs),
                                color = surfaces.textSecondary,
                                fontSize = 11.sp
                            )
                            if (canShowDownloadIcon) {
                                RoomLibraryStateButton(
                                    isAlreadySaved = isAlreadyInUserLibrary,
                                    onClick = {
                                        if (isAlreadyInUserLibrary) {
                                            onRemoveRoomTrackFromLibrary(headerRoomTrack, headerSong)
                                        } else {
                                            onSaveRoomTrackToLibrary(headerRoomTrack, headerSong)
                                        }
                                    }
                                )
                            }
                        }
                    }
                    if (headerSong != null) {
                        Box(Modifier.size(44.dp).clickable(onClickLabel = Strings.text(R.string.cover_action)) { onSetCoverArtClick(headerSong) }, contentAlignment = Alignment.Center) {
                            SharyPicturePlusIcon(surfaces.textPrimary, Modifier.size(22.dp))
                        }
                    }
                    if (canShare) {
                        Box(Modifier.size(44.dp).clickable(onClickLabel = Strings.text(R.string.action_add_songs)) { onAddNewSongsToRoomClick() }, contentAlignment = Alignment.Center) {
                            SharyMusicAddIcon(surfaces.textPrimary, Modifier.size(22.dp))
                        }
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f + 0.7f * searchTransition)
                    .clipToBounds()
            ) {
                val density = LocalDensity.current
                val stageW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val stageH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                val rightColPx = with(density) { rightSliderColumnWidth.toPx() }
                val arcGapPx = with(density) { 9.dp.toPx() }
                val edgeMarginPx = with(density) { 8.dp.toPx() }

                val maxRadiusByHeight = (stageH * 0.43f) - arcGapPx
                val maxRadiusByWidth = ((stageW - rightColPx - arcGapPx - edgeMarginPx) / 1.16f)
                val discRadiusPx = min(maxRadiusByHeight, maxRadiusByWidth).coerceAtLeast(60f)

                // В обычном режиме пластинка прижата влево («половина»), в режиме поиска —
                // «переворачивается» вниз окна по центру и УВЕЛИЧИВАЕТСЯ (по референсу),
                // ползунок-дуга поворачивается вместе с ней.
                val targetSearchRadiusPx = min(
                    (stageH - arcGapPx * 2) / 1.24f,
                    stageW * 0.5f - arcGapPx * 2
                ).coerceAtLeast(8f)
                val searchDiscRadiusPx = discRadiusPx +
                    (targetSearchRadiusPx - discRadiusPx) * searchTransition
                val normalVinylCx = discRadiusPx * 0.16f
                val vinylCx = normalVinylCx + (stageW * 0.5f - normalVinylCx) * searchTransition
                // Пластинка плавно «ложится» к нижнему краю при открытии поиска.
                val normalVinylCy = stageH * 0.46f
                val targetVinylCy = stageH - searchDiscRadiusPx * 0.24f
                val vinylCy = normalVinylCy + (targetVinylCy - normalVinylCy) * searchTransition
                val arcRadiusPx = searchDiscRadiusPx + arcGapPx

                RoomHalfVinylWithArcScrubber(
                    songKey = headerSong?.id ?: headerTitle,
                    coverBitmap = headerMeta?.coverBitmap,
                    isSpinning = isHeaderSongCurrent && isPlaying,
                    canControlSeek = connectionManager.canControlPlayback() && headerSong != null,
                    totalDurationMs = totalDurMs,
                    currentProgressFraction = progressFraction,
                    motion = motion,
                    searchProgress = searchTransition,
                    vinylCx = vinylCx,
                    vinylCy = vinylCy,
                    discRadiusPx = searchDiscRadiusPx,
                    arcRadiusPx = arcRadiusPx,
                    onScratchPreviewMs = { preview -> scratchPreviewMs = preview },
                    onCommitSeekMs = { targetMs ->
                        val song = headerSong
                        if (song != null && connectionManager.canControlPlayback()) {
                            onSeekRoomSong(song, targetMs)
                        } else if (!connectionManager.canControlPlayback()) {
                            extendedRoom.toastNotice = Strings.text(R.string.ui_only_admins_can_seek)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (!isRoomSearchOpen) {
            // 2. ПРАВАЯ КОЛОНКА: ВЕРТИКАЛЬНЫЙ СЛАЙДЕР ПЕСЕН НАД ЗНАЧКАМИ "+" И "♡"
            // Слайдер пропадает сверху перед названием/уголком чата и снизу перед значками "+" и "♡"
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(rightSliderColumnWidth)
                    .fillMaxHeight()
                    .padding(top = 64.dp, bottom = 68.dp, end = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (plateItems.isNotEmpty()) {
                        val density = LocalDensity.current
                        val plateSize = SharyDimens.RoomMiniPlateSize
                        // Each page gets a transparent gutter around its card so the hard shadow remains
                        // rounded instead of being clipped to the pager's square page bounds.
                        val pageSlotSize = plateSize + SharyComic.ShadowOffset * 2
                        val pageSlotPx = with(density) { pageSlotSize.toPx() }
                        val sliderHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                        val verticalPad = with(density) {
                            ((sliderHeightPx - pageSlotPx) / 2f).coerceAtLeast(0f).toDp()
                        }

                        VerticalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(vertical = verticalPad),
                            pageSize = PageSize.Fixed(pageSlotSize),
                            pageSpacing = 12.dp,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val item = plateItems.getOrNull(page) ?: return@VerticalPager
                            val itemMeta = item.localSong?.let { metadataMap[it.id] }
                            val isCentered = pagerState.currentPage == page
                            val isActiveTrack = (item.localSong != null && item.localSong.id == currentSongId) ||
                                item.id == currentSongId

                            // Статус карточки: отправлена ли песня на сервер комнаты и получен ли файл
                            val plateBadge = when {
                                item.roomTrack == null -> MiniPlateBadge.UPLOAD_PENDING
                                item.localSong == null -> MiniPlateBadge.RECEIVING
                                else -> MiniPlateBadge.NONE
                            }

                            Box(
                                modifier = Modifier.size(pageSlotSize),
                                contentAlignment = Alignment.TopCenter
                            ) {
                            MiniSongPlateCard(
                                title = item.title,
                                coverBitmap = itemMeta?.coverBitmap,
                                isCentered = isCentered,
                                isPlayingPlate = isActiveTrack && isPlaying,
                                badge = plateBadge,
                                showStatusOverlay = true,
                                onClick = {
                                    browsedPlateId = item.id
                                    if (pagerState.currentPage != page) {
                                        coroutineScope.launch {
                                            programmaticScrollCount += 1
                                            try {
                                                pagerState.animateScrollToPage(page)
                                            } finally {
                                                programmaticScrollCount = (programmaticScrollCount - 1).coerceAtLeast(0)
                                            }
                                        }
                                    }

                                    if (connectionManager.isBusy) {
                                        extendedRoom.toastNotice = Strings.text(R.string.ui_wait_for_the_current_transfer_to_finish)
                                        return@MiniSongPlateCard
                                    }

                                    // Не-админ нажатием на карточку «принимает» песню к себе:
                                    // файл скачивается из комнаты, и только после этого её можно слушать.
                                    // Если автозагрузка включена, файл к этому моменту уже локально.
                                    if (item.roomTrack != null) {
                                        val localMatch = item.localSong ?: allLoadedSongs.firstOrNull {
                                            it.id == item.roomTrack.id ||
                                                SongDuplicateGuard.normalizeSongTitle(it.title) ==
                                                SongDuplicateGuard.normalizeSongTitle(item.roomTrack.title)
                                        }
                                        if (localMatch != null) {
                                            onPlayRoomSong(localMatch)
                                        } else {
                                            onDownloadRoomTrack(item.roomTrack, true)
                                        }
                                    } else if (item.localSong != null && connectionManager.canShareMusic()) {
                                        pendingAutoPlaySong = item.localSong
                                        onShareSongToRoom(item.localSong)
                                    } else if (item.localSong != null) {
                                        // Своя песня не из комнаты: синхронизация с админом отключается,
                                        // слушаем независимо (вернуться можно повторным нажатием SYNC)
                                        if (isSyncListeningEnabled) {
                                            onToggleSyncListening()
                                        }
                                        onPlayRoomSong(item.localSong)
                                    }
                                },
                                modifier = Modifier
                                    .size(plateSize)
                                    .graphicsLayer {
                                        // Строго прямой вертикальный слайдер без бокового сдвига и без подъёма:
                                        // только плавное увеличение отцентрованной пластинки!
                                        val dist = abs(
                                            (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                        ).coerceIn(0f, 1.5f)
                                        val scale = 1.0f - 0.14f * dist
                                        scaleX = scale
                                        scaleY = scale
                                    }
                            )
                                // (полупрозрачная, как в простой комнате; обложка не перекрывается)
                            }
                        }
                    } else {
                        SharyLogoMark(
                            primaryColor = surfaces.placeholderLogoPrimary.copy(alpha = 0.28f),
                            secondaryColor = surfaces.placeholderLogoSecondary.copy(alpha = 0.42f),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

            }

            // СНИЗУ СПРАВА В ОБЛАСТИ: ЗНАК ПЛЮС (+) И СЕРДЦЕ (♡)
            val favId = headerSong?.id ?: headerRoomTrack?.id
            val isFav = favId != null && favId in favoriteSongIds

            Row(
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Кружок с лупой: слева от значка добавления музыки (для всех участников)
                RoomSearchCircleButton(
                    isActive = false,
                    onClick = { isRoomSearchOpen = true },
                    sizeDp = 42.dp
                )

                // Значок синхронизации: у всех, кроме единственного главного админа
                if (showSyncButton) {
                    RoomSyncButton(
                        isSyncEnabled = isSyncListeningEnabled,
                        onClick = onToggleSyncListening,
                        iconBoxSize = 42.dp
                    )
                }

                // Кнопка "+" добавления новых песен: чёрный круг с белой тенью и чёрным
                // контуром (в светлой теме — наоборот), чтобы тень читалась на любом фоне
                if (canShare) {
                    val addDesc = Strings.text(R.string.action_add_songs)
                    val addInteraction = remember { MutableInteractionSource() }
                    val isAddPressed by addInteraction.collectIsPressedAsState()
                    val addScale = rememberSharyInteractiveScaleState(isPressed = isAddPressed, pressedScale = 1.12f)

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .graphicsLayer {
                                val s = addScale.value
                                scaleX = s
                                scaleY = s
                            }
                            .semantics {
                                contentDescription = addDesc
                                role = Role.Button
                            }
                            .comicShadow(CircleShape, SharyComic.ShadowOffset, Color.White)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .inkBorder(SharyComic.ContourBold, Color.White, CircleShape)
                            .clickable(
                                interactionSource = addInteraction,
                                indication = null,
                                onClick = {
                                    if (connectionManager.canShareMusic()) {
                                        onAddNewSongsToRoomClick()
                                    } else {
                                        extendedRoom.toastNotice = Strings.text(R.string.ui_only_admins_can_add_songs_to_this)
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        SharyPlusIcon(
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                // Кнопка "♡" избранного: серый круг остаётся, сердце заливается цветом темы
                SharyHeartButton(
                    isFavorite = isFav,
                    onClick = { if (favId != null) onToggleFavoriteSong(favId) },
                    enabled = favId != null,
                    diameter = 42.dp,
                    iconSize = 20.dp
                )
            }
        }

        // Folded chat corner stays available while browsing tracks.
        RoomChatCornerButton(
            unreadCount = extendedRoom.unreadChatCount,
            showAlert = extendedRoom.hasPendingChatAlert,
            onClick = onOpenChatClick,
            modifier = Modifier.align(Alignment.TopEnd)
        )

    }
}

// Кружок с лупой: включает режим поиска музыки внутри комнаты
@Composable
private fun RoomSearchCircleButton(
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 38.dp
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = isActive,
        isPressed = isPressed,
        pressedScale = 1.12f
    )
    val searchDesc = Strings.text(R.string.action_search)

    Box(
        modifier = modifier
            .size(sizeDp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .semantics {
                contentDescription = searchDesc
                role = Role.Button
            }
            .clip(CircleShape)
            .background(surfaces.songRowFill.copy(alpha = 0.88f))
            .inkBorder(SharyComic.ContourThin, surfaces.songRowBorder, CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        SharySearchIcon(
            tint = surfaces.textPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}

// Значок SYNC в стиле приложения: включает и выключает синхронизацию прослушивания с главным админом
@Composable
private fun RoomSyncButton(
    isSyncEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconBoxSize: Dp = 38.dp
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = isSyncEnabled,
        isPressed = isPressed,
        pressedScale = 1.12f
    )
    val tint by animateColorAsState(
        targetValue = if (isSyncEnabled) surfaces.textPrimary else surfaces.textSecondary,
        animationSpec = tween(130),
        label = "roomSyncTint"
    )

    Column(
        modifier = modifier
            .width(iconBoxSize)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconBoxSize)
                .clip(CircleShape)
                .background(if (isSyncEnabled) surfaces.navSelectionCircleSelected else surfaces.songRowFill)
                .inkBorder(
                    width = SharyComic.ContourThin,
                    color = if (isSyncEnabled) surfaces.textPrimary.copy(alpha = 0.28f) else surfaces.songRowBorder,
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            SharySyncIcon(
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = Strings.text(R.string.sync_label),
            color = if (isSyncEnabled) surfaces.textPrimary.copy(alpha = 0.9f) else surfaces.textSecondary,
            fontSize = 8.sp,
            fontWeight = if (isSyncEnabled) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// Строка поиска режима поиска музыки в комнате (по референсу):
// лупа + поле ввода, справа — значок «PNG» (добавить обложку песни) и значок «добавления музыки».
// Закрытие поиска — кнопка «Комната» в нижней панели или системная «назад».
// Ниже — сортировка значком (как в поиске на главном экране): только «по дате добавления»
// и «по алфавиту» (цифры перед буквами); смена режима анимируется справа налево.
// Карточка песни в горизонтальном слайдере режима поиска
@Composable
private fun RoomSearchPlateCard(
    plateSize: androidx.compose.ui.unit.Dp,
    item: RoomBrowsePlate,
    metadata: SongExtraMetadata?,
    isSelected: Boolean,
    onPlay: () -> Unit
) {
    val badge = when {
        item.roomTrack == null -> MiniPlateBadge.UPLOAD_PENDING
        item.localSong == null -> MiniPlateBadge.RECEIVING
        else -> MiniPlateBadge.NONE
    }
    MiniSongPlateCard(
        title = item.title,
        coverBitmap = metadata?.coverBitmap,
        isCentered = isSelected,
        isPlayingPlate = false,
        onClick = onPlay,
        modifier = Modifier.size(plateSize),
        badge = badge,
        showStatusOverlay = true
    )
}

// Кнопка справа от таймлайна: нота с плюсом добавляет песню в свою библиотеку,
// а после добавления превращается в «кирпич» (кружок с горизонтальной палкой) для удаления из своего списка.
@Composable
private fun RoomLibraryStateButton(
    isAlreadySaved: Boolean,
    onClick: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = isAlreadySaved,
        isPressed = isPressed,
        pressedScale = 1.12f
    )
    val desc = if (isAlreadySaved) Strings.text(R.string.ui_remove_song_from_my_library) else Strings.text(R.string.action_download_room_song)

    Box(
        modifier = Modifier
            .size(28.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .semantics {
                contentDescription = desc
                role = Role.Button
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isAlreadySaved) {
            SharyInLibraryBrickIcon(
                tint = surfaces.textSecondary,
                modifier = Modifier.size(17.dp)
            )
        } else {
            SharyNotePlusIcon(
                tint = surfaces.textPrimary,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun RoomChatCornerButton(
    unreadCount: Int,
    showAlert: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = unreadCount > 0,
        isPressed = isPressed,
        pressedScale = 1.14f
    )
    val corner = RoundedCornerShape(topStart = 9.dp, topEnd = 20.dp, bottomEnd = 9.dp, bottomStart = 42.dp)
    val chatDesc = Strings.text(R.string.action_open_room_chat)

    Box(
        modifier = modifier
            .padding(2.dp).size(48.dp)
            .semantics {
                contentDescription = chatDesc
                role = Role.Button
            }
            .comicShadow(corner, 2.dp)
            .clip(corner)
            .background(surfaces.songRowFill.copy(alpha = 0.88f))
            .inkBorder(SharyComic.ContourThin, surfaces.songRowBorder, corner)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.TopEnd
    ) {
        Box(
            modifier = Modifier
                .padding(top = 9.dp, end = 9.dp)
                .size(23.dp)
                .graphicsLayer {
                    val s = scaleState.value
                    scaleX = s
                    scaleY = s
                },
            contentAlignment = Alignment.Center
        ) {
            SharyChatBubbleIcon(
                tint = surfaces.textPrimary,
                modifier = Modifier.size(20.dp)
            )

            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(surfaces.textPrimary)
                )
            }

            // Пульсирующий «!» рядом со значком чата, когда уведомления выключены, но пришло сообщение
            if (showAlert) {
                // Лёгкая пульсация: используется ОБЩИЕ часы пульсации значков (а не свой цикл кадров),
                // значение читается только в фазе отрисовки — без рекомпозиций и лишнего нагрева
                val pulse = MiniPlatePulseClock.state

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-7).dp, y = (-6).dp)
                        .size(13.dp)
                        .graphicsLayer {
                            val t = pulse.floatValue
                            val s = 0.82f + 0.18f * kotlin.math.sin(t * 2f * PI.toFloat())
                            scaleX = s
                            scaleY = s
                            alpha = 0.72f + 0.28f * (1f - kotlin.math.abs(0.5f - t) * 2f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SharyAlertDotIcon(
                        tint = surfaces.textPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

// Половина большой пластинки слева + изогнутый дуговой таймлайн вокруг неё:
// полностью совпадает по виду с пластинкой из режима воспроизведения:
// - металлическая фаска обода + 6 дорожек с острыми угольными волнами;
// - статичный серый логотип SHARY, если у песни нет обложки;
// - чёрный круг-отверстие с тонкой серой окантовкой строго в центре пластинки!
@Composable
internal fun RoomHalfVinylWithArcScrubber(
    songKey: String,
    coverBitmap: ImageBitmap?,
    isSpinning: Boolean,
    canControlSeek: Boolean,
    totalDurationMs: Long,
    currentProgressFraction: Float,
    motion: VinylMotion,
    searchProgress: Float,
    vinylCx: Float,
    vinylCy: Float,
    discRadiusPx: Float,
    arcRadiusPx: Float,
    onScratchPreviewMs: (Long?) -> Unit,
    onCommitSeekMs: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val density = LocalDensity.current
    val arcHitSlopPx = with(density) { 24.dp.toPx() }
    val minDeadZonePx = with(density) { 10.dp.toPx() }

    val rotationDeg = motion.degrees
    val arcStartDeg = -66f - 98f * searchProgress
    val arcSweepTotalDeg = 132f + 16f * searchProgress

    var isUserScrubbing by remember { mutableStateOf(false) }

    val latestCanSeek by rememberUpdatedState(canControlSeek)
    val latestTotalDur by rememberUpdatedState(totalDurationMs)
    val latestProgress by rememberUpdatedState(currentProgressFraction)
    val latestOnPreview by rememberUpdatedState(onScratchPreviewMs)
    val latestOnCommit by rememberUpdatedState(onCommitSeekMs)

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

    // Авто-вращение пластинки во время воспроизведения
    LaunchedEffect(isSpinning, isUserScrubbing, isScreenVisibleForSpin) {
        if (!isSpinning || isUserScrubbing || !isScreenVisibleForSpin) return@LaunchedEffect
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

    val groovePaths = remember(discRadiusPx) {
        Array(6) { idx ->
            val baseR = discRadiusPx * (0.42f + idx * 0.088f)
            buildSharpSpikyVinylGroove(
                cx = 0f,
                cy = 0f,
                ringIndex = idx,
                baseR = baseR,
                waveAmp = discRadiusPx * 0.015f,
                maxSpikeAmp = discRadiusPx * 0.036f,
                zigzagCenterRad = 0f,
                zigzagHalfSpanRad = 0.48f,
                phaseOffset = idx * 0.35f
            )
        }
    }

    val rimBrush = remember(surfaces) {
        Brush.sweepGradient(
            0.0f to surfaces.textPrimary.copy(alpha = 0.06f),
            0.18f to surfaces.textPrimary.copy(alpha = 0.24f),
            0.36f to surfaces.textPrimary.copy(alpha = 0.05f),
            0.68f to surfaces.textPrimary.copy(alpha = 0.20f),
            1.0f to surfaces.textPrimary.copy(alpha = 0.06f),
            center = Offset.Zero
        )
    }

    Box(
        modifier = modifier.pointerInput(songKey, vinylCx, vinylCy, discRadiusPx, arcRadiusPx) {
            val twoPi = (2.0 * PI).toFloat()
            val radToDeg = (180.0 / PI).toFloat()

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val dx0 = down.position.x - vinylCx
                val dy0 = down.position.y - vinylCy
                val dist0 = hypot(dx0, dy0)

                val angle = atan2(dy0, dx0) * radToDeg
                val isOnArc = abs(dist0 - arcRadiusPx) <= arcHitSlopPx &&
                    angle in (arcStartDeg - 12f)..(arcStartDeg + arcSweepTotalDeg + 12f)
                val isOnDisc = dist0 < discRadiusPx - arcHitSlopPx * 0.35f

                if (!isOnArc && !isOnDisc) return@awaitEachGesture

                var prevAngleRad = atan2(dy0, dx0)
                val dur = latestTotalDur
                val msPerTurn = if (dur > 0L) (dur * 0.12f).coerceIn(14_000f, 30_000f) else 20_000f
                var scrubbedMs = (latestProgress * dur).toLong().coerceIn(0L, max(dur, 0L))
                var didMove = false
                var lastLiveCommit = 0L

                // Стартовая доля касания по дуге: ТАП ставит пластинку на этот процент
                // (весь ползунок = вся пластина = 100% = 360°), а плавное перетаскивание
                // сохраняет прежнюю анимацию — диск идёт за пальцем вдоль дуги.
                val tapFrac = if (isOnArc) {
                    val deg0 = (prevAngleRad * radToDeg).coerceIn(arcStartDeg, arcStartDeg + arcSweepTotalDeg)
                    ((deg0 - arcStartDeg) / arcSweepTotalDeg).coerceIn(0f, 1f)
                } else {
                    0f
                }

                var lastFraction = tapFrac
                motion.interrupt()
                isUserScrubbing = true
                try {
                    val completed = drag(down.id) { change ->
                        val dx = change.position.x - vinylCx
                        val dy = change.position.y - vinylCy
                        val dist = hypot(dx, dy)

                        if (isOnArc) {
                            if (!didMove && (change.position - down.position).getDistance() < 3.dp.toPx()) return@drag
                            change.consume()
                            didMove = true
                            val rawAngle = atan2(dy, dx) * radToDeg
                            val angleDeg = (if (arcStartDeg < -120f && rawAngle > 90f) rawAngle - 360f else rawAngle)
                                .coerceIn(arcStartDeg, arcStartDeg + arcSweepTotalDeg)
                            val newFrac = ((angleDeg - arcStartDeg) / arcSweepTotalDeg).coerceIn(0f, 1f)

                            // Вращаем пластинку и её сектор острых волн синхронно за ползунком дуги
                            rotationDeg.floatValue += seekRotation(lastFraction, newFrac)
                            lastFraction = newFrac

                            if (dur > 0L && latestCanSeek) {
                                scrubbedMs = (newFrac * dur).toLong().coerceIn(0L, dur)
                                latestOnPreview(scrubbedMs)
                                val now = SystemClock.uptimeMillis()
                                if (now - lastLiveCommit >= 90L) {
                                    lastLiveCommit = now
                                    latestOnCommit(scrubbedMs)
                                }
                            }
                        } else if (isOnDisc && dist >= minDeadZonePx) {
                            val curAngle = atan2(dy, dx)
                            var dRad = curAngle - prevAngleRad
                            if (dRad > PI.toFloat()) dRad -= twoPi
                            if (dRad < -PI.toFloat()) dRad += twoPi
                            prevAngleRad = curAngle

                            if (abs(dRad) > 0.001f) {
                                change.consume()
                                didMove = true

                                val nextRot = (rotationDeg.floatValue + dRad * radToDeg) % 360f
                                rotationDeg.floatValue = if (nextRot < 0f) nextRot + 360f else nextRot

                                if (dur > 0L && latestCanSeek) {
                                    val deltaMs = ((dRad / twoPi) * msPerTurn).toLong()
                                    scrubbedMs = (scrubbedMs + deltaMs).coerceIn(0L, dur)
                                    latestOnPreview(scrubbedMs)
                                    val now = SystemClock.uptimeMillis()
                                    if (now - lastLiveCommit >= 90L) {
                                        lastLiveCommit = now
                                        latestOnCommit(scrubbedMs)
                                    }
                                }
                            }
                        }
                    }

                    if (!completed) return@awaitEachGesture
                    if (!didMove && isOnArc) {
                        // ТАП по дуге без движения: вся пластина = 100%, поэтому диск
                        // мгновенно вращается на тапнутый процент (визуально — всегда,
                        // перемотка — если это разрешено)
                        if (dur > 0L && latestCanSeek) motion.tap(latestProgress, tapFrac)
                        if (dur > 0L && latestCanSeek) {
                            scrubbedMs = (tapFrac * dur).toLong().coerceIn(0L, dur)
                            latestOnPreview(scrubbedMs)
                            latestOnCommit(scrubbedMs)
                        }
                    } else if (didMove) {
                        // Перетаскивание завершено (в т.ч. отменой): фиксируем последнюю позицию
                        if (latestCanSeek && dur > 0L) {
                            latestOnCommit(scrubbedMs)
                        } else if (!latestCanSeek) {
                            latestOnCommit(0L)
                        }
                    }
                } finally {
                    isUserScrubbing = false
                    latestOnPreview(null)
                }
            }
        }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rot = rotationDeg.floatValue
            val grooveStrokePx = 1.4.dp.toPx()
            val rimStrokePx = 1.6.dp.toPx()
            val arcStrokePx = 4.4.dp.toPx()
            val thumbRadiusPx = if (isUserScrubbing) 9.5.dp.toPx() else 8.0.dp.toPx()

            clipRect(0f, 0f, size.width, size.height) {
                // 1. Вращающаяся виниловая пластинка (точно как в SharySpinningVinylDisc)
                withTransform({
                    translate(left = vinylCx, top = vinylCy)
                    rotate(degrees = rot, pivot = Offset.Zero)
                }) {
                    drawCircle(
                        color = surfaces.vinylDiscSurface,
                        radius = discRadiusPx,
                        center = Offset.Zero
                    )
                    drawCircle(
                        brush = rimBrush,
                        radius = discRadiusPx - rimStrokePx,
                        center = Offset.Zero,
                        style = Stroke(width = rimStrokePx)
                    )

                    val grooveStyle = Stroke(
                        width = grooveStrokePx,
                        cap = StrokeCap.Butt,
                        join = StrokeJoin.Miter,
                        miter = 10f
                    )
                    for (gp in groovePaths) {
                        drawPath(
                            path = gp,
                            color = surfaces.textPrimary.copy(alpha = 0.82f),
                            style = grooveStyle
                        )
                    }

                    // Центральное свечение вокруг яблока пластинки (как в режиме воспроизведения)
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to surfaces.playerAccent.copy(alpha = 0.80f),
                            0.55f to surfaces.playerCenterGlow.copy(alpha = 0.50f),
                            0.82f to surfaces.playerCenterGlow.copy(alpha = 0.18f),
                            1.0f to Color.Transparent,
                            center = Offset.Zero,
                            radius = discRadiusPx * 0.42f
                        ),
                        radius = discRadiusPx * 0.42f,
                        center = Offset.Zero
                    )
                }

                // 2. Дуговой таймлайн справа вокруг пластинки
                val arcRect = Rect(
                    left = vinylCx - arcRadiusPx,
                    top = vinylCy - arcRadiusPx,
                    right = vinylCx + arcRadiusPx,
                    bottom = vinylCy + arcRadiusPx
                )
                drawArc(
                    color = surfaces.playerTrackInactive,
                    startAngle = arcStartDeg,
                    sweepAngle = arcSweepTotalDeg,
                    useCenter = false,
                    topLeft = arcRect.topLeft,
                    size = arcRect.size,
                    style = Stroke(width = arcStrokePx, cap = StrokeCap.Round)
                )

                val activeSweep = arcSweepTotalDeg * currentProgressFraction.coerceIn(0f, 1f)
                if (activeSweep > 0.4f) {
                    drawArc(
                        color = surfaces.textPrimary.copy(alpha = 0.88f),
                        startAngle = arcStartDeg,
                        sweepAngle = activeSweep,
                        useCenter = false,
                        topLeft = arcRect.topLeft,
                        size = arcRect.size,
                        style = Stroke(width = arcStrokePx, cap = StrokeCap.Round)
                    )
                }

                val thumbAngleRad = ((arcStartDeg + activeSweep) * (PI / 180.0)).toFloat()
                val thumbCenter = Offset(
                    x = vinylCx + arcRadiusPx * cos(thumbAngleRad),
                    y = vinylCy + arcRadiusPx * sin(thumbAngleRad)
                )
                drawCircle(
                    color = surfaces.onAccent,
                    radius = thumbRadiusPx + 3.dp.toPx(),
                    center = thumbCenter
                )
                drawCircle(
                    color = surfaces.textPrimary,
                    radius = thumbRadiusPx,
                    center = thumbCenter
                )
            }
        }

        // Яблоко пластинки (0.33 от диаметра = 0.66 от радиуса * 2 -> радиус 0.33 * discRadiusPx)
        // + чёрный круг-отверстие с тонкой серой окантовкой строго в центре пластинки (как в режиме воспроизведения!)
        val labelRadiusPx = discRadiusPx * 0.33f
        val labelDiameterDp = with(density) { (labelRadiusPx * 2f).toDp() }


        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (vinylCx - labelRadiusPx).roundToInt(),
                        y = (vinylCy - labelRadiusPx).roundToInt()
                    )
                }
                .size(labelDiameterDp)
                .graphicsLayer {
                    rotationZ = rotationDeg.floatValue
                }
                .clip(CircleShape)
                .inkBorder(SharyComic.ContourThin, surfaces.vinylGrooveStroke.copy(alpha = 0.18f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (coverBitmap != null) {
                Image(
                    bitmap = coverBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    Modifier.fillMaxSize().background(Color.White, CircleShape)
                        .inkBorder(2.dp, Color.Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    SharyVinylCenterNoteIcon(Color.Black, Color.DarkGray, Modifier.fillMaxSize(0.66f))
                }
            }
        }
    }
}
