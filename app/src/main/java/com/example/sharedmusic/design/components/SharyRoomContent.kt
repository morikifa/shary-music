package com.example.sharedmusic.design.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.navigation.LocalUserProfile
import com.example.sharedmusic.design.navigation.SongDuplicateGuard
import com.example.sharedmusic.design.room.RoomExtendedController
import com.example.sharedmusic.design.theme.SharyBlack
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyMilk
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

// Верхняя полоса участников комнаты (между 1-й верхней и 2-й средней областями):
// - главный админ всегда крайний слева (сплошная линия Milk);
// - подадмин выделен пунктирной линией Milk;
// - загруженная аватарка пользователя или стандартная серая заглушка приложения;
// - справа снизу маленькая мусорка для удаления участника админом/подадмином.
@Composable
fun SharyRoomParticipantsStrip(
    extendedRoom: RoomExtendedController,
    localProfile: LocalUserProfile,
    onParticipantAvatarClick: (RoomDevice) -> Unit,
    onParticipantKickBadgeClick: (RoomDevice) -> Unit,
    modifier: Modifier = Modifier
) {
    val participants = extendedRoom.sortedParticipants()
    val myUid = extendedRoom.myUid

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
            val isMe = device.id == myUid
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

            val showAdminSelfBadge = isMe && device.role == RoomRole.ADMIN
            val showTrashBadge = !isMe && device.role != RoomRole.ADMIN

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

                    if (showAdminSelfBadge) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(SharyDimens.RoomParticipantBadgeSize)
                                .clip(CircleShape)
                                .background(lerp(SharyBlack, SharyMilk, 0.36f))
                                .border(1.dp, SharyMilk.copy(alpha = 0.35f), CircleShape)
                                .clickable { onParticipantAvatarClick(device) },
                            contentAlignment = Alignment.Center
                        ) {
                            SharySettingsIcon(
                                tint = SharyMilk,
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
                                    if (canKick) lerp(SharyBlack, SharyMilk, 0.38f)
                                    else lerp(SharyBlack, SharyMilk, 0.22f)
                                )
                                .border(1.dp, SharyMilk.copy(alpha = 0.28f), CircleShape)
                                .clickable { onParticipantKickBadgeClick(device) },
                            contentAlignment = Alignment.Center
                        ) {
                            SharyTrashIcon(
                                tint = if (canKick) SharyMilk else SharyMilk.copy(alpha = 0.55f),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Подпись участника с мягким затуханием справа как на референсе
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
                        color = SharyMilk.copy(alpha = if (isMe || device.role == RoomRole.ADMIN) 0.92f else 0.78f),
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

// Содержимое 2-й средней области на вкладке «Комната»:
// 1) при создании/входе (isBusy) — анимация логотипа SHARY со сменой цвета полосок снизу вверх;
// 2) если комната ещё не создана — экран создания (с вводом пароля) и входа по 6-значному коду + паролю;
// 3) в активной комнате — интерфейс с полупластинкой, дуговым ползунком, вертикальными мини-пластинками, загрузкой трека и уголком чата.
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
    onSeekRoomSong: (Song, Long) -> Unit,
    onSaveRoomTrackToLibrary: (RoomTrack?, Song?) -> Unit,
    onToggleFavoriteSong: (String) -> Unit,
    onOpenChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inRoom = connectionManager.currentRoomCode != null

    Box(modifier = modifier.fillMaxSize()) {
        when {
            !inRoom && connectionManager.isBusy -> {
                SharyRoomLoadingView(
                    statusMessage = connectionManager.statusMessage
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
                    onSeekRoomSong = onSeekRoomSong,
                    onSaveRoomTrackToLibrary = onSaveRoomTrackToLibrary,
                    onToggleFavoriteSong = onToggleFavoriteSong,
                    onOpenChatClick = onOpenChatClick
                )
            }
        }

        // Ненавязчивое всплывающее уведомление комнаты внизу средней области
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
                    .clip(RoundedCornerShape(10.dp))
                    .background(SharyBlack.copy(alpha = 0.88f))
                    .border(1.dp, SharyMilk.copy(alpha = 0.24f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = notice,
                    color = SharyMilk,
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SharyAnimatedLoadingLogo(
            lightColor = SharyMilk,
            darkColor = lerp(SharyBlack, SharyMilk, 0.26f),
            modifier = Modifier.size(112.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = statusMessage,
            color = SharyMilk.copy(alpha = 0.78f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

// Экран до создания/входа в комнату:
// - сверху кнопка «Создать комнату» -> открывает поле создания пароля -> повторное нажатие создаёт комнату;
// - снизу поле ввода 6-значного кода и пароля для входа + кнопка по центру со значком двух человечков с "+" и надписью «Войти в комнату».
@Composable
private fun SharyRoomLobbyView(
    connectionManager: RoomController
) {
    val surfaces = SharyThemeTokens.surfaces
    val focusManager = LocalFocusManager.current

    var isCreateExpanded by rememberSaveable { mutableStateOf(false) }
    var createPassword by rememberSaveable { mutableStateOf("") }
    var createCapacity by rememberSaveable { mutableIntStateOf(RoomController.DEFAULT_CAPACITY) }
    var createAdminOnly by rememberSaveable { mutableStateOf(true) }

    var joinCode by rememberSaveable { mutableStateOf("") }
    var joinPassword by rememberSaveable { mutableStateOf("") }
    var showPasswordsPlain by rememberSaveable { mutableStateOf(false) }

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
                fontWeight = FontWeight.SemiBold
            )

            AnimatedVisibility(
                visible = isCreateExpanded,
                enter = fadeIn(tween(160)) + expandVertically(tween(180)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SharyBlack.copy(alpha = 0.44f))
                        .border(1.dp, SharyMilk.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Придумайте пароль для комнаты (или оставьте пустым):",
                        color = surfaces.textSecondary,
                        fontSize = 12.sp
                    )

                    MonochromeTextField(
                        value = createPassword,
                        onValueChange = { createPassword = it.take(32) },
                        placeholder = "Пароль комнаты...",
                        isPassword = !showPasswordsPlain,
                        imeAction = ImeAction.Done,
                        onImeAction = { focusManager.clearFocus() }
                    )

                    // Настройки из реализации партнёра: вместимость 2..20 и режим управления
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Мест: $createCapacity",
                            color = SharyMilk.copy(alpha = 0.82f),
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MonochromeActionPill(
                                text = "−",
                                filled = false,
                                onClick = {
                                    if (createCapacity > RoomController.MIN_CAPACITY) {
                                        createCapacity -= 1
                                    }
                                }
                            )
                            MonochromeActionPill(
                                text = "+",
                                filled = false,
                                onClick = {
                                    if (createCapacity < RoomController.MAX_CAPACITY) {
                                        createCapacity += 1
                                    }
                                }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MonochromeActionPill(
                            text = "Управляют админы",
                            filled = createAdminOnly,
                            modifier = Modifier.weight(1f),
                            onClick = { createAdminOnly = true }
                        )
                        MonochromeActionPill(
                            text = "Управляют все",
                            filled = !createAdminOnly,
                            modifier = Modifier.weight(1f),
                            onClick = { createAdminOnly = false }
                        )
                    }
                }
            }

            // Кнопка «Создать комнату»:
            // 1-е нажатие раскрывает поле ввода пароля комнаты;
            // повторное нажатие запускает создание комнаты (с анимацией логотипа).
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
                    .clip(RoundedCornerShape(14.dp))
                    .background(surfaces.playerAccent)
                    .border(1.dp, SharyMilk.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = createInteraction,
                        indication = null
                    ) {
                        if (!isCreateExpanded) {
                            isCreateExpanded = true
                        } else {
                            focusManager.clearFocus()
                            connectionManager.createRoom(
                                maxCapacity = createCapacity,
                                password = createPassword,
                                permissionMode = if (createAdminOnly) {
                                    RoomPermissionMode.ADMIN_ONLY
                                } else {
                                    RoomPermissionMode.OPEN
                                }
                            )
                        }
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SharyPlusIcon(
                    tint = SharyMilk,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Создать комнату",
                    color = SharyMilk,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Разделительная линия
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(SharyMilk.copy(alpha = 0.12f))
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
                    .background(SharyMilk.copy(alpha = 0.12f))
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // НИЖНИЙ БЛОК: ПОЛЕ 6-ЗНАЧНОГО КОДА + ПАРОЛЯ + КНОПКА «ВОЙТИ В КОМНАТУ» ПОСЕРЕДИНЕ
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MonochromeTextField(
                value = joinCode,
                onValueChange = { raw ->
                    joinCode = raw
                        .uppercase( java.util.Locale.ROOT )
                        .filter { it in FirebaseConfig.ROOM_CHARACTERS }
                        .take(FirebaseConfig.ROOM_CODE_LENGTH)
                },
                placeholder = "6-значный код комнаты (например AB3K9P)",
                isPassword = false,
                capitalize = true,
                imeAction = ImeAction.Next,
                onImeAction = {}
            )

            MonochromeTextField(
                value = joinPassword,
                onValueChange = { joinPassword = it.take(32) },
                placeholder = "Пароль для входа (если установлен)",
                isPassword = !showPasswordsPlain,
                imeAction = ImeAction.Go,
                onImeAction = {
                    focusManager.clearFocus()
                    if (joinCode.length == FirebaseConfig.ROOM_CODE_LENGTH) {
                        connectionManager.joinRoom(joinCode, joinPassword)
                    }
                }
            )

            Text(
                text = if (showPasswordsPlain) "Скрыть символы пароля" else "Показать символы пароля",
                color = SharyMilk.copy(alpha = 0.54f),
                fontSize = 11.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { showPasswordsPlain = !showPasswordsPlain }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )

            // Статусная подсказка или сообщение об ошибке от RoomController
            if (
                connectionManager.statusMessage.isNotBlank() &&
                connectionManager.statusMessage != "Создайте комнату или войдите по коду."
            ) {
                Text(
                    text = connectionManager.statusMessage,
                    color = SharyMilk.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Кнопка снизу посередине: значок человечка + человечка сзади с "+" сверху справа + «Войти в комнату»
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
                        else SharyMilk.copy(alpha = 0.12f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (canJoin) SharyMilk.copy(alpha = 0.32f) else SharyMilk.copy(alpha = 0.14f),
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
                SharyJoinRoomPersonPlusIcon(
                    tint = if (canJoin) SharyMilk else SharyMilk.copy(alpha = 0.50f),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Войти в комнату",
                    color = if (canJoin) SharyMilk else SharyMilk.copy(alpha = 0.50f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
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
    isPassword: Boolean,
    capitalize: Boolean = false,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {}
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(shape)
            .background(SharyBlack.copy(alpha = 0.58f))
            .border(1.dp, SharyMilk.copy(alpha = 0.16f), shape)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = SharyMilk.copy(alpha = 0.44f),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (isPassword) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            textStyle = TextStyle(
                color = SharyMilk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            cursorBrush = SolidColor(SharyMilk),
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
}

// Активный экран Комнаты по референсу:
// - сверху слева: название песни + «0:15 | 0:55» + кнопка скачивания ⤓ в свою библиотеку (с защитой от дубликатов);
// - сверху справа: уголок 64.dp (как в плеере) с белым значком чата;
// - слева: половина большой вращающейся пластинки с острыми угольными волнами + дуговой ползунок перемотки;
// - справа: вертикальный изогнутый ряд мини-пластинок (листать могут все, отправлять и включать — админ/подадмин) + сердечко ♡.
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
    onSeekRoomSong: (Song, Long) -> Unit,
    onSaveRoomTrackToLibrary: (RoomTrack?, Song?) -> Unit,
    onToggleFavoriteSong: (String) -> Unit,
    onOpenChatClick: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val coroutineScope = rememberCoroutineScope()

    val metadataMap = rememberSongsMetadataMap(allLoadedSongs)

    // Сборка списка мини-пластинок справа:
    // сначала общий плейлист комнаты (roomTracks), затем локальные песни админа/подадмина для быстрой отправки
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

    // Ожидающий автозапуск трек после завершения отправки админом/подадмином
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

    var browsedPlateId by rememberSaveable { mutableStateOf<String?>(null) }

    // Синхронизируем выбранную мини-пластинку при смене текущего играющего трека комнаты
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

    // В шапке отображаем играющий сейчас трек комнаты, либо выбранную мини-пластинку
    val displayedPlate = plateItems.getOrNull(selectedPlateIndex)
    val headerSong: Song? = activeSongInPlayer ?: displayedPlate?.localSong
    val headerRoomTrack: RoomTrack? = remember(roomTracksSnapshot, headerSong?.id, displayedPlate) {
        if (headerSong != null) {
            roomTracksSnapshot.firstOrNull {
                it.id == headerSong.id ||
                    SongDuplicateGuard.normalizeSongTitle(it.title) ==
                    SongDuplicateGuard.normalizeSongTitle(headerSong.title)
            }
        } else {
            displayedPlate?.roomTrack
        }
    }

    val headerTitle = headerSong?.title
        ?: headerRoomTrack?.title
        ?: displayedPlate?.title
        ?: "Выберите трек справа"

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

    // Проверка: есть ли уже эта песня в личной библиотеке пользователя (защита от дубликатов!)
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
                browsedPlateId = plateItems[page].id
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. ШАПКА СЛЕВА СВЕРХУ: НАЗВАНИЕ ПЕСНИ + «0:15 | 0:55» + ЗАГРУЗКА В СВОЮ БИБЛИОТЕКУ
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, top = 16.dp, end = 68.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0.0f to Color.Black,
                                    0.72f to Color.Black,
                                    1.0f to Color.Transparent
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = headerTitle,
                        color = SharyMilk,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatSongDuration(shownPosMs),
                        color = SharyMilk.copy(alpha = 0.80f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "|",
                        color = SharyMilk.copy(alpha = 0.36f),
                        fontSize = 13.sp
                    )
                    Text(
                        text = formatSongDuration(totalDurMs),
                        color = SharyMilk.copy(alpha = 0.68f),
                        fontSize = 13.sp
                    )

                    if (canShowDownloadIcon) {
                        val dlDesc = if (isAlreadyInUserLibrary) {
                            stringResource(R.string.room_song_already_saved)
                        } else {
                            stringResource(R.string.action_download_room_song)
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .semantics {
                                    contentDescription = dlDesc
                                    role = Role.Button
                                }
                                .clip(CircleShape)
                                .clickable {
                                    if (isAlreadyInUserLibrary) {
                                        extendedRoom.toastNotice = "Эта песня уже есть в вашей библиотеке"
                                    } else {
                                        onSaveRoomTrackToLibrary(headerRoomTrack, headerSong)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            SharyDownloadTrackIcon(
                                isAlreadySaved = isAlreadyInUserLibrary,
                                tint = if (isAlreadyInUserLibrary) {
                                    SharyMilk.copy(alpha = 0.44f)
                                } else {
                                    SharyMilk.copy(alpha = 0.86f)
                                },
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                // Тонкий индикатор передачи/скачивания файла из RoomController партнёра
                if (connectionManager.isBusy && connectionManager.progressText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = connectionManager.progressText,
                        color = SharyMilk.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 2. ОСНОВНАЯ СЦЕНА: ПОЛУПЛАСТИНКА + ДУГОВОЙ ТАЙМЛАЙН СЛЕВА И ВЕРТИКАЛЬНЫЙ РЯД МИНИ-ПЛАСТИНОК СПРАВА
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clipToBounds()
            ) {
                val density = LocalDensity.current
                val stageW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val stageH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                val discDiameterPx = min(stageH * 0.88f, stageW * 0.84f)
                val discRadiusPx = discDiameterPx / 2f
                val vinylCx = discRadiusPx * 0.14f
                val vinylCy = stageH * 0.50f
                val arcRadiusPx = discRadiusPx + with(density) { 14.dp.toPx() }

                // СЛЕВА: ПОЛОВИНА БОЛЬШОЙ ПЛАСТИНКИ С ОСТРЫМИ УГОЛЬНЫМИ ВОЛНАМИ + ДУГОВОЙ ПОЛЗУНОК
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
                    discRadiusPx = discRadiusPx,
                    arcRadiusPx = arcRadiusPx,
                    onScratchPreviewMs = { preview -> scratchPreviewMs = preview },
                    onCommitSeekMs = { targetMs ->
                        val song = headerSong
                        if (song != null && connectionManager.canControlPlayback()) {
                            onSeekRoomSong(song, targetMs)
                        } else if (!connectionManager.canControlPlayback()) {
                            extendedRoom.toastNotice = "Перематывать музыку могут только админ и подадмин"
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // СПРАВА: ВЕРТИКАЛЬНЫЙ ИЗОГНУТЫЙ СЛАЙДЕР МИНИ-ПЛАСТИНОК
                if (plateItems.isNotEmpty()) {
                    val plateSize = SharyDimens.RoomMiniPlateSize
                    val plateSizePx = with(density) { plateSize.toPx() }
                    val verticalPad = with(density) {
                        ((stageH - plateSizePx) / 2f).coerceAtLeast(0f).toDp()
                    }
                    val curveShiftLeftPx = with(density) { 28.dp.toPx() }
                    val curveShiftRightPx = with(density) { 8.dp.toPx() }

                    VerticalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(vertical = verticalPad),
                        pageSize = PageSize.Fixed(plateSize),
                        pageSpacing = 14.dp,
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(126.dp)
                            .fillMaxHeight()
                            .padding(end = 14.dp)
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .drawWithContent {
                                drawContent()
                                // Мягкое затухание верхней и нижней выглядывающих мини-пластинок (точь-в-точь как на фото!)
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.13f to Color.Black,
                                        0.87f to Color.Black,
                                        1.0f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                    ) { page ->
                        val item = plateItems[page]
                        val itemMeta = item.localSong?.let { metadataMap[it.id] }
                        val isActiveTrack = (item.localSong != null && item.localSong.id == currentSongId) ||
                            item.id == currentSongId
                        val isInRoomAlready = item.roomTrack != null

                        RoomVerticalMiniPlate(
                            title = item.title,
                            coverBitmap = itemMeta?.coverBitmap,
                            isFocused = pagerState.currentPage == page,
                            isActivePlaying = isActiveTrack && isPlaying,
                            isSharedInRoom = isInRoomAlready,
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

                                // Листать могут все, но отправлять и воспроизводить — только админ и подадмин (или при OPEN)
                                if (!connectionManager.canControlPlayback() && !connectionManager.canShareMusic()) {
                                    extendedRoom.toastNotice =
                                        "Отправлять и включать музыку могут только админ и подадмин"
                                    return@RoomVerticalMiniPlate
                                }

                                if (connectionManager.isBusy) {
                                    extendedRoom.toastNotice = "Дождитесь завершения текущей передачи..."
                                    return@RoomVerticalMiniPlate
                                }

                                if (item.roomTrack != null) {
                                    // Трек уже есть в комнате — запускаем синхронное воспроизведение для всех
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
                                    // Трек из библиотеки админа/подадмина -> отправляем способом партнёра и запускаем всем!
                                    pendingAutoPlaySong = item.localSong
                                    connectionManager.shareSong(item.localSong)
                                }
                            },
                            modifier = Modifier
                                .size(plateSize)
                                .graphicsLayer {
                                    val signedOffset =
                                        (page - pagerState.currentPage) - pagerState.currentPageOffsetFraction
                                    val absDist = abs(signedOffset).coerceIn(0f, 2f)

                                    // Повторяем дугу с прикреплённого фото:
                                    // центральные пластинки правее (огибают середину дуги пластинки),
                                    // а нижняя пластинка уходит левее, освобождая справа место под значок сердечка ♡
                                    val curveX = when {
                                        signedOffset > 0.15f -> {
                                            val t = ((signedOffset - 0.15f) / 0.85f).coerceIn(0f, 1f)
                                            -curveShiftLeftPx * sin(t * (PI / 2.0)).toFloat()
                                        }
                                        else -> {
                                            curveShiftRightPx * (1f - (absDist / 2f))
                                        }
                                    }
                                    translationX = curveX - with(density) { 26.dp.toPx() }
                                    val s = 1f - 0.06f * absDist.coerceAtMost(1.4f)
                                    scaleX = s
                                    scaleY = s
                                }
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(126.dp)
                            .padding(end = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (canShare) "Добавьте треки через «+» в Библиотеке" else "Ожидание треков от админа",
                            color = SharyMilk.copy(alpha = 0.48f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // СПРАВА СНИЗУ РЯДОМ С НИЖНЕЙ МИНИ-ПЛАСТИНКОЙ: СЕРДЕЧКО ИЗБРАННОГО ♡ (как на фото)
                val favId = headerSong?.id ?: headerRoomTrack?.id
                val isFav = favId != null && favId in favoriteSongIds
                val heartTint by animateColorAsState(
                    targetValue = if (isFav) surfaces.heartActive else surfaces.navIconInactive,
                    animationSpec = tween(120),
                    label = "roomHeartTint"
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 52.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(enabled = favId != null) {
                            if (favId != null) {
                                onToggleFavoriteSong(favId)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SharyHeartIcon(
                        filled = isFav,
                        tint = heartTint,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }

        // ПРАВЫЙ ВЕРХНИЙ УГОЛОК 64.dp (ТОЧНО ТАКОГО ЖЕ РАЗМЕРА, КАК В РЕЖИМЕ ПРОСЛУШИВАНИЯ) С БЕЛЫМ ЗНАЧКОМ ЧАТА
        RoomChatCornerTriangleButton(
            unreadCount = extendedRoom.unreadChatCount,
            onClick = onOpenChatClick,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

@Composable
private fun RoomChatCornerTriangleButton(
    unreadCount: Int,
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
            // Строго белый (Milk) значок чата внутри уголка
            SharyChatBubbleIcon(
                tint = SharyMilk,
                modifier = Modifier.size(20.dp)
            )

            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(SharyMilk)
                )
            }
        }
    }
}

// Половина большой пластинки слева + изогнутый дуговой таймлайн вокруг неё:
// - те же угольные острые волны (buildSharpSpikyVinylGroove);
// - перематывается и вращается одинаково как по дуговому ползунку, так и прямым вращением пальцем по пластинке!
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

    var isUserScrubbing by remember { mutableStateOf(false) }

    val latestCanSeek by rememberUpdatedState(canControlSeek)
    val latestTotalDur by rememberUpdatedState(totalDurationMs)
    val latestProgress by rememberUpdatedState(currentProgressFraction)
    val latestOnPreview by rememberUpdatedState(onScratchPreviewMs)
    val latestOnCommit by rememberUpdatedState(onCommitSeekMs)

    // Авто-вращение пластинки во время воспроизведения
    LaunchedEffect(isSpinning, isUserScrubbing) {
        if (!isSpinning || isUserScrubbing) return@LaunchedEffect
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

    val arcStartDeg = -66f
    val arcSweepTotalDeg = 132f

    // Предварительно строим 6 дорожек с теми же острыми V-зубцами, что и в плеере Библиотеки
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
                var prevArcFrac = latestProgress
                var didMove = false
                var lastLiveCommit = 0L

                if (isOnArc && dur > 0L && latestCanSeek) {
                    val deg0 = (prevAngleRad * radToDeg).coerceIn(arcStartDeg, arcStartDeg + arcSweepTotalDeg)
                    val frac0 = ((deg0 - arcStartDeg) / arcSweepTotalDeg).coerceIn(0f, 1f)
                    prevArcFrac = frac0
                    scrubbedMs = (frac0 * dur).toLong()
                    latestOnPreview(scrubbedMs)
                    didMove = true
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
                            val deltaFrac = newFrac - prevArcFrac
                            prevArcFrac = newFrac

                            // Поворачиваем саму виниловую пластинку синхронно с движением ползунка!
                            val nextRot = (rotationDeg.floatValue + deltaFrac * 720f) % 360f
                            rotationDeg.floatValue = if (nextRot < 0f) nextRot + 360f else nextRot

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
                } finally {
                    isUserScrubbing = false
                    if (didMove) {
                        if (latestCanSeek && dur > 0L) {
                            latestOnCommit(scrubbedMs)
                        } else if (!latestCanSeek) {
                            latestOnCommit(0L)
                        }
                    }
                    latestOnPreview(null)
                }
            }
        }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rot = rotationDeg.floatValue
            val grooveStrokePx = 1.45.dp.toPx()
            val rimStrokePx = 1.6.dp.toPx()
            val arcStrokePx = 4.6.dp.toPx()
            val thumbRadiusPx = if (isUserScrubbing) 10.5.dp.toPx() else 9.0.dp.toPx()

            clipRect(0f, 0f, size.width, size.height) {
                // 1. Вращающаяся виниловая пластинка с острыми волнами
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
                        color = SharyMilk.copy(alpha = 0.16f),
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
                            color = surfaces.vinylGrooveStroke,
                            style = grooveStyle
                        )
                    }

                    // Центральное свечение вокруг яблока пластинки
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to surfaces.playerAccent.copy(alpha = 0.90f),
                            0.72f to surfaces.playerAccent.copy(alpha = 0.65f),
                            1.0f to Color.Transparent,
                            center = Offset.Zero,
                            radius = discRadiusPx * 0.42f
                        ),
                        radius = discRadiusPx * 0.42f,
                        center = Offset.Zero
                    )
                }

                // 2. Дуговой таймлайн справа вокруг пластинки (как на прикреплённом фото)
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
                        color = SharyMilk.copy(alpha = 0.86f),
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
                    color = SharyMilk.copy(alpha = 0.24f),
                    radius = thumbRadiusPx + 3.dp.toPx(),
                    center = thumbCenter
                )
                drawCircle(
                    color = lerp(SharyBlack, SharyMilk, 0.78f),
                    radius = thumbRadiusPx,
                    center = thumbCenter
                )
            }
        }

        // Центральный круг пластинки (обложка трека или нота SHARY как на фото)
        val labelDiameterDp = with(density) { (discRadiusPx * 0.68f).toDp() }
        val labelRadiusPx = discRadiusPx * 0.34f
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
                .background(surfaces.playerAccent)
                .border(1.dp, SharyMilk.copy(alpha = 0.24f), CircleShape),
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
                SharyVinylCenterNoteIcon(
                    lightTint = SharyMilk,
                    darkTint = SharyBlack,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun RoomVerticalMiniPlate(
    title: String,
    coverBitmap: ImageBitmap?,
    isFocused: Boolean,
    isActivePlaying: Boolean,
    isSharedInRoom: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = rememberSharyInteractiveScaleState(
        isSelected = isActivePlaying,
        isPressed = isPressed,
        selectedScale = 1.04f,
        pressedScale = 1.08f
    )

    val gradient = remember(isFocused, isSharedInRoom) {
        when {
            isFocused -> Brush.verticalGradient(
                colors = listOf(
                    lerp(SharyBlack, SharyMilk, 0.72f),
                    lerp(SharyBlack, SharyMilk, 0.44f)
                )
            )
            isSharedInRoom -> Brush.verticalGradient(
                colors = listOf(
                    lerp(SharyBlack, SharyMilk, 0.50f),
                    lerp(SharyBlack, SharyMilk, 0.24f)
                )
            )
            else -> Brush.verticalGradient(
                colors = listOf(
                    lerp(SharyBlack, SharyMilk, 0.30f),
                    lerp(SharyBlack, SharyMilk, 0.14f)
                )
            )
        }
    }

    val borderCol = when {
        isActivePlaying -> SharyMilk
        isFocused -> SharyMilk.copy(alpha = 0.45f)
        else -> SharyMilk.copy(alpha = 0.16f)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                val s = scaleState.value
                scaleX *= s
                scaleY *= s
            }
            .clip(shape)
            .background(brush = gradient)
            .border(1.dp, borderCol, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        if (coverBitmap != null) {
            Image(
                bitmap = coverBitmap,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            1.0f to SharyBlack.copy(alpha = 0.78f)
                        )
                    )
            )
        }

        // Компактная подпись трека внизу мини-пластинки
        Text(
            text = title,
            color = if (isFocused && coverBitmap == null) SharyBlack else SharyMilk.copy(alpha = 0.92f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 11.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 6.dp, vertical = 5.dp)
        )
    }
}
