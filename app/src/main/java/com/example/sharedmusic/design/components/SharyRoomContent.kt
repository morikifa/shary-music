package com.example.sharedmusic.design.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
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
import androidx.compose.ui.res.stringResource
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.navigation.LocalUserProfile
import com.example.sharedmusic.design.navigation.SongDuplicateGuard
import com.example.sharedmusic.design.room.RoomExtendedController
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyContour
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyFontFamily
import com.example.sharedmusic.design.theme.SharyThemeTokens
import com.example.sharedmusic.logic.core.FirebaseConfig
import com.example.sharedmusic.logic.model.RoomDevice
import com.example.sharedmusic.logic.model.RoomPermissionMode
import com.example.sharedmusic.logic.model.RoomRole
import com.example.sharedmusic.logic.model.RoomTrack
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.logic.room.RoomController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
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
        cleaned.equals("Вы вышли из комнаты.", ignoreCase = true) ||
        cleaned.equals("Вы вышли из комнаты", ignoreCase = true) ||
        cleaned.equals("Создайте комнату или войдите по коду.", ignoreCase = true)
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
                localProfile.displayName.ifBlank { "Вы" }
            } else {
                extendedRoom.resolveDisplayName(device)
            }

            val labelText = when {
                isMe && device.role == RoomRole.ADMIN ->
                    if (localProfile.displayName.isBlank()) "Вы (Хост)" else "$baseName (Хост)"
                isMe && device.role == RoomRole.MODERATOR ->
                    if (localProfile.displayName.isBlank()) "Вы (Подадмин)" else "$baseName (Подадмин)"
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
                                .border(SharyComic.ContourThin, surfaces.onAccent.copy(alpha = 0.32f), CircleShape)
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
                                .border(SharyComic.ContourThin, surfaces.onAccent.copy(alpha = 0.26f), CircleShape)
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
                        .fillMaxWidth()
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0.0f to Color.Black,
                                    0.78f to Color.Black,
                                    1.0f to Color.Transparent
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelText,
                        color = surfaces.textPrimary.copy(
                            alpha = if (isMe || device.role == RoomRole.ADMIN) 0.92f else 0.76f
                        ),
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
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
    onDownloadAndPlayRoomTrack: (RoomTrack) -> Unit,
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
                    onDownloadAndPlayRoomTrack = onDownloadAndPlayRoomTrack,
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
                    .background(surfaces.dialogFill)
                    .border(SharyComic.ContourThin, surfaces.dialogBorder, RoundedCornerShape(12.dp))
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
                text = "Совместное прослушивание",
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
                        .background(surfaces.songRowFill)
                        .border(SharyComic.ContourThin, surfaces.songRowBorder, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Пароль комнаты (необязательно):",
                        color = surfaces.textSecondary,
                        fontSize = 12.sp
                    )

                    MonochromeTextField(
                        value = createPassword,
                        onValueChange = { createPassword = it.take(32) },
                        placeholder = "Пароль комнаты",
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
                            text = "Изначально музыкой могут управлять только админы",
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
                    .border(SharyComic.ContourThin, surfaces.textPrimary.copy(alpha = 0.24f), RoundedCornerShape(18.dp))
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
                    text = "Создать комнату",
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
                text = "или войти по коду",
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
                placeholder = "6-значный код комнаты (например AB3K9P)",
                isPasswordField = false,
                capitalize = true,
                imeAction = ImeAction.Next,
                onImeAction = {}
            )

            MonochromeTextField(
                value = joinPassword,
                onValueChange = { joinPassword = it.take(32) },
                placeholder = "Пароль комнаты (если установлен)",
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
                    .border(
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
                    text = "Войти в комнату",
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
            .background(surfaces.fieldFill)
            .border(SharyComic.ContourThin, surfaces.fieldBorder, shape)
            .padding(start = 14.dp, end = if (isPasswordField) 6.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = surfaces.textSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
    onDownloadAndPlayRoomTrack: (RoomTrack) -> Unit,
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
    val requestedAutoDownloads = remember { mutableSetOf<String>() }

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

    var pendingAutoPlaySong by remember { mutableStateOf<Song?>(null) }

    LaunchedEffect(roomTracksSnapshot.size, connectionManager.isBusy, pendingAutoPlaySong?.id) {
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
    LaunchedEffect(roomTracksSnapshot.size, autoDownloadEnabled, connectionManager.isBusy) {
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
            onDownloadAndPlayRoomTrack(rt)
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
        ?: "Добавьте песню кнопкой «+»"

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
    val vinylRotationDeg = remember { mutableFloatStateOf(0f) }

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

    val rightSliderColumnWidth = 124.dp

    // Отфильтрованный по строке поиска список плашек для горизонтального слайдера в режиме поиска
    val searchFilteredItems = remember(
        plateItems,
        roomSearchQuery,
        roomSortModeName,
        metadataMap
    ) {
        val q = roomSearchQuery.trim()
        val filtered = if (q.isEmpty()) {
            plateItems
        } else {
            plateItems.filter { it.title.contains(q, ignoreCase = true) }
        }
        val sorted = when (roomSortMode) {
            SongSortMode.DATE_DESC -> filtered.sortedByDescending {
                metadataMap[it.localSong?.id]?.addedTimestampMs ?: 0L
            }
            SongSortMode.TITLE_ASC -> filtered.sortedWith { first, second ->
                compareSharySongTitles(first.title, second.title)
            }
        }
        sorted
    }

    val roomSearchPagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { max(searchFilteredItems.size, 1) }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // ЕДИНАЯ СЦЕНА: при обычном прослушивании — пластинка слева и вертикальный слайдер справа,
        // в режиме поиска — сверху строка поиска и сортировка, пластинка «ложится» вниз, а песни идут вбок.
        Column(modifier = Modifier.fillMaxSize()) {

            if (isRoomSearchOpen) {
                RoomSearchHeaderBar(
                    query = roomSearchQuery,
                    onQueryChange = { roomSearchQuery = it },
                    onClose = { isRoomSearchOpen = false },
                    sortMode = roomSortMode,
                    onSelectSortMode = { roomSortModeName = it.name },
                    onSetCoverArtClick = {
                        val targetSong = headerSong
                        if (targetSong != null) {
                            onSetCoverArtClick(targetSong)
                        } else {
                            extendedRoom.toastNotice = "Сначала выберите песню для обложки"
                        }
                    },
                    onAddMusicClick = onAddNewSongsToRoomClick
                )
            } else if (!isRoomSearchOpen) {
                // 1. ШАПКА С НАЗВАНИЕМ И ТАЙМЛАЙНАМИ
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, top = 12.dp, end = 66.dp)
                ) {
                    // Длинные названия бегут справа налево той же скоростью, что и в карточках музыки
                    RightToLeftFadingSongTitle(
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
                        RightToLeftFadingSongTitle(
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
                                "В комнате пока нет музыки"
                            } else {
                                "Ничего не найдено"
                            },
                            color = surfaces.textSecondary,
                            fontSize = 12.sp
                        )
                    } else {
                        val plateSize = SharyDimens.PlayerMiniPlateSize
                        val pageSlotSize = plateSize + SharyComic.ShadowOffset * 2
                        HorizontalPager(
                            state = roomSearchPagerState,
                            contentPadding = PaddingValues(horizontal = 26.dp),
                            pageSize = PageSize.Fixed(pageSlotSize),
                            pageSpacing = 12.dp,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val item = searchFilteredItems.getOrNull(page) ?: return@HorizontalPager
                            Box(
                                modifier = Modifier.size(pageSlotSize),
                                contentAlignment = Alignment.TopCenter
                            ) {
                            RoomSearchPlateCard(
                                item = item,
                                metadata = item.localSong?.let { metadataMap[it.id] },
                                isSelected = item.id == browsedPlateId,
                                onPlay = {
                                    browsedPlateId = item.id
                                    when {
                                        item.roomTrack != null && item.localSong != null ->
                                            onPlayRoomSong(item.localSong)
                                        item.roomTrack != null ->
                                            onDownloadAndPlayRoomTrack(item.roomTrack)
                                        item.localSong != null && connectionManager.canShareMusic() -> {
                                            pendingAutoPlaySong = item.localSong
                                            onShareSongToRoom(item.localSong)
                                        }
                                        else -> extendedRoom.toastNotice =
                                            "Отправлять свои песни в комнату могут только админы"
                                    }
                                }
                            )
                                // Стрелка вверх НАД плашкой поиска — добавление музыки
                                RoomPlateAddMusicArrow(
                                    onClick = {
                                        if (connectionManager.canShareMusic()) {
                                            onAddNewSongsToRoomClick()
                                        } else {
                                            extendedRoom.toastNotice = "Добавлять песни в комнату могут только админы"
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (isRoomSearchOpen) {
                // Название и таймлайн в режиме поиска лишь слегка «съезжают» вниз, к лежащей пластинке
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 32.dp, end = 32.dp, top = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        0.0f to Color.Transparent,
                                        0.10f to Color.Black,
                                        0.90f to Color.Black,
                                        1.0f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        RightToLeftFadingSongTitle(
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
            }

            // 2. НИЖНЯЯ ЧАСТЬ ОКНА: полупластинка.
            //    - обычный режим: большая половина пластинки занимает всё окно и слайдер песен справа;
            //    - режим поиска: пластинка «ложится» вниз окна, полукруг направлен вверх и слегка уменьшается,
            //      а над ней идёт горизонтальный слайдер названий песен.
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - 0.14f * searchTransition)
                    .clipToBounds()
            ) {
                val density = LocalDensity.current
                val stageW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val stageH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                val rightColPx = with(density) { rightSliderColumnWidth.toPx() }
                val arcGapPx = with(density) { 9.dp.toPx() }
                val edgeMarginPx = with(density) { 8.dp.toPx() }

                val maxRadiusByHeight = (stageH * 0.48f) - arcGapPx
                val maxRadiusByWidth = ((stageW - rightColPx - arcGapPx - edgeMarginPx) / 1.16f)
                val discRadiusPx = min(maxRadiusByHeight, maxRadiusByWidth).coerceAtLeast(60f)

                // В обычном режиме пластинка прижата влево («половина»), в режиме поиска —
                // «переворачивается» вниз окна по центру и УВЕЛИЧИВАЕТСЯ (по референсу),
                // ползунок-дуга поворачивается вместе с ней.
                val targetSearchRadiusPx = min(discRadiusPx * 1.14f, stageW * 0.47f)
                val searchDiscRadiusPx = discRadiusPx +
                    (targetSearchRadiusPx - discRadiusPx) * searchTransition
                val normalVinylCx = discRadiusPx * 0.16f
                val vinylCx = normalVinylCx + (stageW * 0.5f - normalVinylCx) * searchTransition
                // Пластинка плавно «ложится» к нижнему краю при открытии поиска.
                val normalVinylCy = stageH * 0.49f
                val targetVinylCy = stageH - searchDiscRadiusPx * 0.62f
                val vinylCy = normalVinylCy + (targetVinylCy - normalVinylCy) * searchTransition
                val arcRadiusPx = searchDiscRadiusPx + arcGapPx

                RoomHalfVinylWithArcScrubber(
                    songKey = headerSong?.id ?: headerTitle,
                    coverBitmap = headerMeta?.coverBitmap,
                    isSpinning = isHeaderSongCurrent && isPlaying,
                    canControlSeek = connectionManager.canControlPlayback() && headerSong != null,
                    totalDurationMs = totalDurMs,
                    currentProgressFraction = progressFraction,
                    rotationDeg = vinylRotationDeg,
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
                            extendedRoom.toastNotice = "Перематывать музыку могут только админы"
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
                .padding(top = 52.dp, bottom = 10.dp, end = 6.dp),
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
                            else -> MiniPlateBadge.IN_ROOM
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
                                    extendedRoom.toastNotice = "Дождитесь завершения текущей передачи..."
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
                                        onDownloadAndPlayRoomTrack(item.roomTrack)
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
                            // Стрелка вверх НАД плашкой — быстрое добавление музыки в комнату
                            // (полупрозрачная, как в простой комнате; обложка не перекрывается)
                            RoomPlateAddMusicArrow(
                                onClick = {
                                    if (connectionManager.canShareMusic()) {
                                        onAddNewSongsToRoomClick()
                                    } else {
                                        extendedRoom.toastNotice = "Добавлять песни в комнату могут только админы"
                                    }
                                }
                            )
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

            Spacer(modifier = Modifier.height(6.dp))

            // СНИЗУ СПРАВА В ОБЛАСТИ: ЗНАК ПЛЮС (+) И СЕРДЦЕ (♡)
            val favId = headerSong?.id ?: headerRoomTrack?.id
            val isFav = favId != null && favId in favoriteSongIds

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Кружок с лупой: слева от значка добавления музыки (для всех участников)
                RoomSearchCircleButton(
                    isActive = false,
                    onClick = { isRoomSearchOpen = true },
                    sizeDp = 34.dp
                )

                // Значок синхронизации: у всех, кроме единственного главного админа
                if (showSyncButton) {
                    RoomSyncButton(
                        isSyncEnabled = isSyncListeningEnabled,
                        onClick = onToggleSyncListening,
                        iconBoxSize = 34.dp
                    )
                }

                // Кнопка "+" добавления новых песен: чёрный круг с белой тенью и чёрным
                // контуром (в светлой теме — наоборот), чтобы тень читалась на любом фоне
                val addDesc = stringResource(R.string.action_add_songs)
                val addInteraction = remember { MutableInteractionSource() }
                val isAddPressed by addInteraction.collectIsPressedAsState()
                val addScale = rememberSharyInteractiveScaleState(isPressed = isAddPressed, pressedScale = 1.12f)

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .graphicsLayer {
                            val s = addScale.value
                            scaleX = s
                            scaleY = s
                        }
                        .semantics {
                            contentDescription = addDesc
                            role = Role.Button
                        }
                        .comicShadow(CircleShape, SharyComic.ShadowOffsetSmall)
                        .clip(CircleShape)
                        .background(surfaces.playerAccent)
                        .border(SharyComic.ContourBold, SharyContour, CircleShape)
                        .clickable(
                            interactionSource = addInteraction,
                            indication = null,
                            onClick = {
                                if (connectionManager.canShareMusic()) {
                                    onAddNewSongsToRoomClick()
                                } else {
                                    extendedRoom.toastNotice = "Добавлять песни в комнату могут только админы"
                                }
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    SharyPlusIcon(
                        tint = surfaces.onAccent,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Кнопка "♡" избранного: серый круг остаётся, сердце заливается цветом темы
                SharyHeartButton(
                    isFavorite = isFav,
                    onClick = { if (favId != null) onToggleFavoriteSong(favId) },
                    enabled = favId != null,
                    diameter = 38.dp,
                    iconSize = 20.dp
                )
            }
        }
        }

        // 3. ПРАВЫЙ ВЕРХНИЙ УГОЛОК 64.dp С БЕЛЫМ ЗНАЧКОМ ЧАТА
        RoomChatCornerTriangleButton(
            unreadCount = extendedRoom.unreadChatCount,
            showAlert = extendedRoom.hasPendingChatAlert,
            onClick = onOpenChatClick,
            modifier = Modifier.align(Alignment.TopEnd)
        )

    }
}

// Кружок с лупой: включает режим поиска музыки внутри комнаты
// Полупрозрачная стрелка вверх над плашкой комнаты — быстрое добавление музыки
// (как в «простой комнате»): маленький кружок над верхним краем плашки,
// обложка под ним почти не перекрывается.
@Composable
private fun RoomPlateAddMusicArrow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(isPressed = isPressed, pressedScale = 1.16f)
    val addDesc = stringResource(R.string.action_add_songs)

    Box(
        modifier = modifier
            .offset(y = -11.dp)
            .size(22.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .semantics {
                contentDescription = addDesc
                role = Role.Button
            }
            .clip(CircleShape)
            .background(surfaces.songRowFill.copy(alpha = 0.52f))
            .border(
                width = SharyComic.ContourThin,
                color = surfaces.textPrimary.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        SharyUpChevronsIcon(
            tint = surfaces.textPrimary.copy(alpha = 0.72f),
            modifier = Modifier.size(13.dp)
        )
    }
}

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
    val searchDesc = stringResource(R.string.action_search)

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
            .background(surfaces.songRowFill)
            .border(SharyComic.ContourThin, surfaces.songRowBorder, CircleShape)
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
                .border(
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
            text = "SYNC",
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
@Composable
private fun RoomSearchHeaderBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    sortMode: SongSortMode,
    onSelectSortMode: (SongSortMode) -> Unit,
    onSetCoverArtClick: () -> Unit,
    onAddMusicClick: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(SharyDimens.PanelInnerElementRadius)
    val focusManager = LocalFocusManager.current

    Column(modifier = Modifier.padding(start = 12.dp, top = 10.dp, end = 70.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .comicShadow(shape).clip(shape)
                .background(surfaces.songRowFill)
                .border(SharyComic.ContourThin, surfaces.songRowBorder, shape)
                .padding(start = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SharySearchIcon(
                tint = surfaces.textSecondary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Поиск музыки в комнате",
                        color = surfaces.textSecondary.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = SharyFontFamily,
                        color = surfaces.textPrimary,
                        fontSize = 12.sp
                    ),
                    cursorBrush = SolidColor(surfaces.textPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            // Значок «PNG»: добавить изображение-обложку к выбранной песне
            val coverDesc = "Добавить обложку песни (PNG)"
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .semantics {
                        contentDescription = coverDesc
                        role = Role.Button
                    }
                    .clip(CircleShape)
                    .clickable { onSetCoverArtClick() },
                contentAlignment = Alignment.Center
            ) {
                SharyPicturePlusIcon(
                    tint = surfaces.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            // Значок «добавления музыки»: быстрый выбор песен на устройстве
            val addMusicDesc = "Добавить музыку"
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .semantics {
                        contentDescription = addMusicDesc
                        role = Role.Button
                    }
                    .clip(CircleShape)
                    .clickable { onAddMusicClick() },
                contentAlignment = Alignment.Center
            ) {
                SharyMusicAddIcon(
                    tint = surfaces.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Кнопка сортировки значком (как в поиске на главном экране): каждое нажатие меняет
        // режим между «по дате добавления» и «по алфавиту», текст уезжает справа налево.
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .comicShadow(RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(surfaces.songRowFill)
                .border(SharyComic.ContourThin, surfaces.songRowBorder, RoundedCornerShape(12.dp))
                .padding(end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable { onSelectSortMode(sortMode.nextSafe()) },
                contentAlignment = Alignment.Center
            ) {
                SharySortModeIcon(
                    mode = sortMode,
                    tint = surfaces.textPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            // Смена режима анимируется движением справа налево
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = sortMode,
                    transitionSpec = {
                        slideInHorizontally(initialOffsetX = { it }) + fadeIn(tween(140)) togetherWith
                            slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(tween(110))
                    },
                    label = "roomSortLabelSlide"
                ) { mode ->
                    RightToLeftFadingSongTitle(
                        title = stringResource(mode.labelResId),
                        textColor = surfaces.textPrimary.copy(alpha = 0.92f),
                        modifier = Modifier.fillMaxWidth().height(16.dp),
                        fontSize = 10.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text("←", color = surfaces.textSecondary, fontSize = 13.sp, maxLines = 1)
        }
    }
}

// Карточка песни в горизонтальном слайдере режима поиска
@Composable
private fun RoomSearchPlateCard(
    item: RoomBrowsePlate,
    metadata: SongExtraMetadata?,
    isSelected: Boolean,
    onPlay: () -> Unit
) {
    val badge = when {
        item.roomTrack == null -> MiniPlateBadge.UPLOAD_PENDING
        item.localSong == null -> MiniPlateBadge.RECEIVING
        else -> MiniPlateBadge.IN_ROOM
    }
    MiniSongPlateCard(
        title = item.title,
        coverBitmap = metadata?.coverBitmap,
        isCentered = isSelected,
        isPlayingPlate = false,
        onClick = onPlay,
        modifier = Modifier.size(SharyDimens.PlayerMiniPlateSize),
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
    val desc = if (isAlreadySaved) "Убрать песню из своего списка" else stringResource(R.string.action_download_room_song)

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
private fun RoomChatCornerTriangleButton(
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
    val bgColorState = animateColorAsState(
        targetValue = if (isPressed) {
            surfaces.playerAccent.copy(alpha = 0.80f)
        } else {
            surfaces.playerAccent
        },
        animationSpec = tween(110),
        label = "roomChatCornerBg"
    )
    val chatDesc = stringResource(R.string.action_open_room_chat)

    Box(
        modifier = modifier
            .size(SharyDimens.PlayerCornerTriangleSize)
            .semantics {
                contentDescription = chatDesc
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
                tint = surfaces.onAccent,
                modifier = Modifier.size(20.dp)
            )

            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(surfaces.onAccent)
                )
            }

            // Пульсирующий «!» рядом со значком чата, когда уведомления выключены, но пришло сообщение
            if (showAlert) {
                // Лёгкая пульсация: используется ОБЩИЕ часы пульсации значков (а не свой цикл кадров),
                // значение читается только в фазе отрисовки — без рекомпозиций и лишнего нагрева
                val pulse = MiniPlatePulseClock.state
                MiniPlatePulseClock.keepRunning()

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
                        tint = surfaces.onAccent,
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
private fun RoomHalfVinylWithArcScrubber(
    songKey: String,
    coverBitmap: ImageBitmap?,
    isSpinning: Boolean,
    canControlSeek: Boolean,
    totalDurationMs: Long,
    currentProgressFraction: Float,
    rotationDeg: androidx.compose.runtime.MutableFloatState,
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

    val arcStartDeg = -66f
    val arcSweepTotalDeg = 132f

    var isUserScrubbing by remember { mutableStateOf(false) }

    val latestCanSeek by rememberUpdatedState(canControlSeek)
    val latestTotalDur by rememberUpdatedState(totalDurationMs)
    val latestProgress by rememberUpdatedState(currentProgressFraction)
    val latestOnPreview by rememberUpdatedState(onScratchPreviewMs)
    val latestOnCommit by rememberUpdatedState(onCommitSeekMs)

    // При открытии трека в паузе ориентируем сектор острых волн к текущему положению ползунка на дуге
    LaunchedEffect(songKey) {
        if (!isSpinning) {
            val targetAngle = arcStartDeg + arcSweepTotalDeg * latestProgress.coerceIn(0f, 1f)
            rotationDeg.floatValue = (targetAngle + 360f) % 360f
        }
    }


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

    val rimBrush = remember {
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

                val isOnArc = abs(dist0 - arcRadiusPx) <= arcHitSlopPx && dx0 > -discRadiusPx * 0.1f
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

                isUserScrubbing = true
                try {
                    drag(down.id) { change ->
                        val dx = change.position.x - vinylCx
                        val dy = change.position.y - vinylCy
                        val dist = hypot(dx, dy)

                        if (isOnArc) {
                            change.consume()
                            didMove = true
                            val angleDeg = (atan2(dy, dx) * radToDeg)
                                .coerceIn(arcStartDeg, arcStartDeg + arcSweepTotalDeg)
                            val newFrac = ((angleDeg - arcStartDeg) / arcSweepTotalDeg).coerceIn(0f, 1f)

                            // Вращаем пластинку и её сектор острых волн синхронно за ползунком дуги
                            rotationDeg.floatValue = (angleDeg + 360f) % 360f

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

                    if (!didMove && isOnArc) {
                        // ТАП по дуге без движения: вся пластина = 100%, поэтому диск
                        // мгновенно вращается на тапнутый процент (визуально — всегда,
                        // перемотка — если это разрешено)
                        rotationDeg.floatValue = (tapFrac * 360f) % 360f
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
                    color = surfaces.textPrimary.copy(alpha = 0.22f),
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
        val holeRadiusPx = discRadiusPx * 0.068f
        val holeDiameterDp = with(density) { (holeRadiusPx * 2f).toDp() }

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
                .border(SharyComic.ContourThin, surfaces.vinylGrooveStroke.copy(alpha = 0.18f), CircleShape),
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
                // Статичный серый логотип SHARY на тёмном фоне яблока (точь-в-точь как в режиме воспроизведения!)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val r = size.minDimension / 2f
                            drawCircle(color = surfaces.vinylDiscSurface)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to surfaces.playerAccent.copy(alpha = 0.72f),
                                    0.58f to surfaces.playerCenterGlow.copy(alpha = 0.44f),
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

            // Небольшой чёрный круг-отверстие с серой обводкой строго по центру пластинки
            Box(
                modifier = Modifier
                    .size(holeDiameterDp)
                    .clip(CircleShape)
                    .background(surfaces.vinylDiscSurface)
                    .border(
                        width = SharyComic.ContourThin,
                        color = surfaces.textPrimary.copy(alpha = 0.24f),
                        shape = CircleShape
                    )
            )
        }
    }
}
