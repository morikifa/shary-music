package com.example.sharedmusic.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.sharedmusic.R
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyFontFamily
import com.example.sharedmusic.design.theme.SharyThemeTokens
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.model.RoomDevice
import com.example.sharedmusic.logic.model.RoomPermissionMode
import com.example.sharedmusic.logic.model.RoomRole
import com.example.sharedmusic.logic.profile.LocalUserProfile
import com.example.sharedmusic.logic.room.RoomChatMessage
import com.example.sharedmusic.logic.room.RoomExtendedController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Универсальный кружок аватарки участника:
// - показывает загруженное фото пользователя или статичный серый логотип SHARY (если фото не загружено);
// - главный админ выделен сплошной линией, подадмин — пунктирной линией.
@Composable
fun SharyRoleAvatarRing(
    avatarBitmap: ImageBitmap?,
    role: RoomRole,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val ringColor = surfaces.textPrimary

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 2.0.dp.toPx()
            val radius = (this.size.minDimension - strokePx) / 2f
            when (role) {
                RoomRole.ADMIN -> {
                    drawCircle(
                        color = ringColor,
                        radius = radius,
                        style = Stroke(width = strokePx)
                    )
                }
                RoomRole.MODERATOR -> {
                    drawCircle(
                        color = ringColor.copy(alpha = 0.88f),
                        radius = radius,
                        style = Stroke(
                            width = strokePx,
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(11f, 7f),
                                0f
                            )
                        )
                    )
                }
                RoomRole.MEMBER -> {
                    drawCircle(
                        color = ringColor.copy(alpha = 0.18f),
                        radius = radius,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
        }

        val innerSize = (size - 7.dp).coerceAtLeast(18.dp)
        Box(
            modifier = Modifier
                .size(innerSize)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (avatarBitmap != null) {
                Image(
                    bitmap = avatarBitmap,
                    contentDescription = null,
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
    }
}

// Меню чата комнаты (открывается по значку чата в правом верхнем уголке 64.dp)
@Composable
fun SharyRoomChatDialog(
    roomCode: String,
    extendedRoom: RoomExtendedController,
    localProfile: LocalUserProfile,
    onDismiss: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    var draftText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val messages = extendedRoom.chatMessages
    val myUid = extendedRoom.myUid
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(min = 340.dp, max = 560.dp)
                .comicShadow(RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                .background(surfaces.dialogFill.copy(alpha = 0.88f))
                .inkBorder(SharyComic.ContourThin, surfaces.dialogBorder, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SharyChatBubbleIcon(tint = surfaces.textPrimary, modifier = Modifier.size(20.dp))
                    Text(
                        modifier = Modifier.weight(1f).songMarquee(),
                        maxLines = 1,
                        text = Strings.text(R.string.ui_room_chat, roomCode),
                        color = surfaces.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(surfaces.navSelectionCircleSelected)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    SharySmallCrossIcon(tint = surfaces.textPrimary, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = Strings.text(R.string.ui_no_messages_yet_start_the_conversation),
                        color = surfaces.textSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(items = messages, key = { it.id }) { msg ->
                        ChatMessageRow(
                            message = msg,
                            isMine = msg.senderUid == myUid,
                            senderRole = extendedRoom.roomController.connectedDevices
                                .firstOrNull { it.id == msg.senderUid }?.role
                                ?: if (msg.senderUid == extendedRoom.roomController.adminUid) {
                                    RoomRole.ADMIN
                                } else {
                                    RoomRole.MEMBER
                                },
                            senderAvatar = if (msg.senderUid == myUid && localProfile.avatarBitmap != null) {
                                localProfile.avatarBitmap
                            } else {
                                extendedRoom.participantProfiles[msg.senderUid]?.avatarBitmap
                            },
                            formattedTime = if (msg.timestampMs > 0L) {
                                timeFormatter.format(Date(msg.timestampMs))
                            } else {
                                ""
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .comicShadow(RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                        .background(surfaces.fieldFill.copy(alpha = 0.88f))
                        .inkBorder(SharyComic.ContourThin, surfaces.fieldBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (draftText.isEmpty()) {
                        Text(
                            text = Strings.text(R.string.ui_write_a_message),
                            color = surfaces.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = draftText,
                        onValueChange = { draftText = it.take(500) },
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = SharyFontFamily, color = surfaces.textPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(surfaces.textPrimary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (draftText.isNotBlank()) {
                                    extendedRoom.sendChatMessage(draftText, localProfile)
                                    draftText = ""
                                }
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val canSend = draftText.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) surfaces.playerAccent
                            else surfaces.navSelectionCircleSelected
                        )
                        .clickable(enabled = canSend) {
                            extendedRoom.sendChatMessage(draftText, localProfile)
                            draftText = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SharySendMessageIcon(
                        tint = if (canSend) surfaces.onAccent else surfaces.textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageRow(
    message: RoomChatMessage,
    isMine: Boolean,
    senderRole: RoomRole,
    senderAvatar: ImageBitmap?,
    formattedTime: String
) {
    val surfaces = SharyThemeTokens.surfaces
    val isModOrAdmin = senderRole == RoomRole.ADMIN || senderRole == RoomRole.MODERATOR
    val bubbleFill = if (isModOrAdmin || isMine) {
        surfaces.songRowActiveFill
    } else {
        surfaces.songRowFill
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        SharyRoleAvatarRing(
            avatarBitmap = senderAvatar,
            role = senderRole,
            size = 38.dp
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .comicShadow(RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                .background(bubbleFill)
                .inkBorder(
                    width = SharyComic.ContourThin,
                    color = if (isModOrAdmin) surfaces.textPrimary.copy(alpha = 0.28f) else surfaces.songRowBorder,
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(modifier = Modifier.songMarquee(),
                        text = if (isMine) Strings.text(R.string.ui_you_51, message.senderName) else message.senderName,
                        color = surfaces.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )

                    if (senderRole == RoomRole.ADMIN || senderRole == RoomRole.MODERATOR) {
                        val badgeLabel = if (senderRole == RoomRole.ADMIN) Strings.text(R.string.ui_admin) else Strings.text(R.string.ui_moderator_53)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(surfaces.navSelectionCircleSelected)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                color = surfaces.textPrimary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                if (formattedTime.isNotEmpty()) {
                    Text(
                        text = formattedTime,
                        color = surfaces.textSecondary,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = message.text,
                color = surfaces.textPrimary.copy(alpha = 0.94f),
                fontSize = 13.sp
            )
        }
    }
}

// Меню настроек комнаты при нажатии главного админа на самого себя:
// - заголовок «Настройки комнаты»;
// - поле «Новый пароль» + «Применить»;
// - «Управление музыкой»: «Админы» / «Права у всех»;
// - «Удалить всю комнату» (без вместимости и без кнопки отправки всех песен).
@Composable
fun SharyAdminSelfSettingsDialog(
    extendedRoom: RoomExtendedController,
    onRoomDeleted: () -> Unit,
    onOpenPersonalSettings: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val room = extendedRoom.roomController
    var newPassword by remember { mutableStateOf("") }
    var isNewPasswordVisible by remember { mutableStateOf(false) }
    val permissionMode = room.permissionMode
    var confirmDeleteRoom by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .comicShadow(RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                .background(surfaces.dialogFill.copy(alpha = 0.88f))
                .inkBorder(SharyComic.ContourThin, surfaces.dialogBorder, RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Strings.text(R.string.ui_room_settings),
                    color = surfaces.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(surfaces.navSelectionCircleSelected)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    SharySmallCrossIcon(tint = surfaces.textPrimary, modifier = Modifier.size(13.dp))
                }
            }

            // 1. Пароль комнаты
            Text(
                text = if (room.roomHasPassword) Strings.text(R.string.ui_room_password_set) else Strings.text(R.string.ui_no_room_password),
                color = surfaces.textSecondary,
                fontSize = 12.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(surfaces.fieldFill.copy(alpha = 0.88f))
                        .inkBorder(SharyComic.ContourThin, surfaces.fieldBorder, RoundedCornerShape(12.dp))
                        .padding(start = 10.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (newPassword.isEmpty()) {
                            Text(modifier = Modifier.songMarquee(),
                                text = Strings.text(R.string.ui_new_password),
                                color = surfaces.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        BasicTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it.take(32) },
                            singleLine = true,
                            visualTransformation = if (isNewPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            textStyle = TextStyle(fontFamily = SharyFontFamily, color = surfaces.textPrimary, fontSize = 13.sp),
                            cursorBrush = SolidColor(surfaces.textPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { isNewPasswordVisible = !isNewPasswordVisible },
                        contentAlignment = Alignment.Center
                    ) {
                        SharyPasswordEyeIcon(
                            crossedOut = isNewPasswordVisible,
                            tint = surfaces.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                MonochromeActionPill(
                    text = Strings.text(R.string.ui_apply),
                    filled = true,
                    onClick = {
                        extendedRoom.updateRoomPassword(newPassword)
                        newPassword = ""
                    }
                )
            }

            // 2. Режим управления музыкой («Админы» / «Права у всех»)
            Text(
                text = Strings.text(R.string.ui_playback_controls),
                color = surfaces.textSecondary,
                fontSize = 12.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_admins),
                    filled = permissionMode == RoomPermissionMode.ADMIN_ONLY,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        extendedRoom.updateRoomPermissionMode(RoomPermissionMode.ADMIN_ONLY)
                    }
                )
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_everyone),
                    filled = permissionMode == RoomPermissionMode.OPEN,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        extendedRoom.updateRoomPermissionMode(RoomPermissionMode.OPEN)
                    }
                )
            }

            if (extendedRoom.isHost) Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Strings.text(R.string.ui_all_room_members_can_upload_their_own),
                        color = surfaces.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = Strings.text(R.string.ui_does_not_change_playback_permissions),
                        color = surfaces.textSecondary,
                        fontSize = 10.sp
                    )
                }
                SharyMiniSwitch(
                    checked = room.participantsCanUploadSongs,
                    onCheckedChange = { enabled ->
                        extendedRoom.updateParticipantsCanUploadSongs(enabled)
                    }
                )
            }

            // 3. Удаление всей комнаты
            if (!confirmDeleteRoom) {
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_delete_entire_room),
                    filled = false,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { confirmDeleteRoom = true }
                )
                // Личные настройки главного админа (уведомления, автозагрузка, синхронизация)
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_my_preferences),
                    filled = false,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenPersonalSettings
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(surfaces.songRowFill.copy(alpha = 0.88f))
                        .inkBorder(SharyComic.ContourThin, surfaces.dialogBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = Strings.text(R.string.ui_delete_this_room_for_everyone),
                        color = surfaces.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MonochromeActionPill(
                            text = Strings.text(R.string.ui_cancel),
                            filled = false,
                            modifier = Modifier.weight(1f),
                            onClick = { confirmDeleteRoom = false }
                        )
                        MonochromeActionPill(
                            text = Strings.text(R.string.ui_delete_room),
                            filled = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                extendedRoom.deleteEntireRoom(onAfterLeave = onRoomDeleted)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

// Меню управления участником при нажатии админа или подадмина на кружок участника
@Composable
fun SharyManageParticipantDialog(
    targetDevice: RoomDevice,
    targetAvatar: ImageBitmap?,
    targetDisplayName: String,
    extendedRoom: RoomExtendedController,
    onDismiss: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val room = extendedRoom.roomController
    val isMainAdmin = room.myRole == RoomRole.ADMIN
    val canKick = extendedRoom.canKickParticipant(targetDevice)

    val roleTitle = when (targetDevice.role) {
        RoomRole.ADMIN -> Strings.text(R.string.ui_host_69)
        RoomRole.MODERATOR -> Strings.text(R.string.ui_moderator_53)
        RoomRole.MEMBER -> Strings.text(R.string.ui_member)
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .comicShadow(RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                .background(surfaces.dialogFill.copy(alpha = 0.88f))
                .inkBorder(SharyComic.ContourThin, surfaces.dialogBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SharyRoleAvatarRing(
                avatarBitmap = targetAvatar,
                role = targetDevice.role,
                size = 62.dp
            )

            Text(
                text = targetDisplayName,
                color = surfaces.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = Strings.text(R.string.ui_current_role, roleTitle),
                color = surfaces.textSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (isMainAdmin && targetDevice.role != RoomRole.ADMIN) {
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_transfer_host_privileges),
                    filled = true,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        extendedRoom.transferMainAdminRights(targetDevice)
                        onDismiss()
                    }
                )

                if (targetDevice.role == RoomRole.MEMBER) {
                    MonochromeActionPill(
                        text = Strings.text(R.string.ui_make_moderator),
                        filled = false,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            extendedRoom.setParticipantModerator(targetDevice, true)
                            onDismiss()
                        }
                    )
                } else if (targetDevice.role == RoomRole.MODERATOR) {
                    MonochromeActionPill(
                        text = Strings.text(R.string.ui_remove_moderator_privileges),
                        filled = false,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            extendedRoom.setParticipantModerator(targetDevice, false)
                            onDismiss()
                        }
                    )
                }
            }

            // Ограничение общения: запрет или разрешение писать в чат комнаты
            if (extendedRoom.canManageParticipant(targetDevice)) {
                val isMuted = extendedRoom.isParticipantChatMuted(targetDevice.id)
                MonochromeActionPill(
                    text = if (isMuted) Strings.text(R.string.ui_allow_chat_messages) else Strings.text(R.string.ui_mute_in_chat),
                    filled = false,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        extendedRoom.setParticipantChatMuted(targetDevice, !isMuted)
                        onDismiss()
                    }
                )
            }

            if (canKick) {
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_remove_member_from_room),
                    filled = false,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        extendedRoom.kickParticipant(targetDevice)
                        onDismiss()
                    }
                )
            }

            MonochromeActionPill(
                text = Strings.text(R.string.ui_close),
                filled = false,
                modifier = Modifier.fillMaxWidth(),
                onClick = onDismiss
            )
        }
    }
}

// Быстрое подтверждение удаления участника при нажатии на маленькую мусорку справа снизу его аватарки
@Composable
fun SharyKickParticipantConfirmDialog(
    targetDevice: RoomDevice,
    targetAvatar: ImageBitmap?,
    targetDisplayName: String,
    extendedRoom: RoomExtendedController,
    onDismiss: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .comicShadow(RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                .background(surfaces.dialogFill.copy(alpha = 0.88f))
                .inkBorder(SharyComic.ContourThin, surfaces.dialogBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SharyRoleAvatarRing(
                avatarBitmap = targetAvatar,
                role = targetDevice.role,
                size = 56.dp
            )

            Text(
                text = Strings.text(R.string.ui_remove_from_room),
                color = surfaces.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = Strings.text(R.string.ui_will_be_disconnected_from_the_room, targetDisplayName),
                color = surfaces.textSecondary,
                fontSize = 13.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_cancel),
                    filled = false,
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss
                )
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_remove),
                    filled = true,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        extendedRoom.kickParticipant(targetDevice)
                        onDismiss()
                    }
                )
            }
        }
    }
}

// Меню подтверждения выхода из комнаты
@Composable
fun SharyLeaveRoomConfirmDialog(
    extendedRoom: RoomExtendedController,
    onConfirmedLeave: () -> Unit,
    onDismiss: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val room = extendedRoom.roomController
    val myUid = extendedRoom.myUid
    val isMainAdmin = room.myRole == RoomRole.ADMIN
    val otherParticipants = remember(room.connectedDevices.toList(), myUid) {
        room.connectedDevices
            .filter { it.id != myUid }
            .sortedBy { if (it.role == RoomRole.MODERATOR) 0 else 1 }
    }
    var selectedSuccessorUid by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .comicShadow(RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                .background(surfaces.dialogFill.copy(alpha = 0.88f))
                .inkBorder(SharyComic.ContourThin, surfaces.dialogBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = Strings.text(R.string.ui_leave_this_room),
                color = surfaces.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            if (isMainAdmin && otherParticipants.isNotEmpty()) {
                val hasSubAdmins = otherParticipants.any { it.role == RoomRole.MODERATOR }
                Text(
                    text = if (hasSubAdmins) {
                        Strings.text(R.string.ui_you_are_the_host_a_random_moderator)
                    } else {
                        Strings.text(R.string.ui_you_are_the_host_there_are_no)
                    },
                    color = surfaces.textSecondary,
                    fontSize = 12.sp
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MonochromeActionPill(
                        text = if (hasSubAdmins) Strings.text(R.string.ui_automatic_random_moderator) else Strings.text(R.string.ui_automatic_random_member),
                        filled = selectedSuccessorUid == null,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { selectedSuccessorUid = null }
                    )

                    otherParticipants.take(5).forEach { candidate ->
                        val tag = if (candidate.role == RoomRole.MODERATOR) Strings.text(R.string.ui_moderator_87) else ""
                        MonochromeActionPill(
                            text = "${extendedRoom.resolveDisplayName(candidate)}$tag",
                            filled = selectedSuccessorUid == candidate.id,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { selectedSuccessorUid = candidate.id }
                        )
                    }
                }
            } else if (isMainAdmin && otherParticipants.isEmpty()) {
                Text(
                    text = Strings.text(R.string.ui_you_are_the_only_member_leaving_will),
                    color = surfaces.textSecondary,
                    fontSize = 12.sp
                )
            } else {
                Text(
                    text = Strings.text(R.string.ui_shared_playback_in_room_will_stop, room.currentRoomCode.orEmpty()),
                    color = surfaces.textSecondary,
                    fontSize = 12.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_stay),
                    filled = false,
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss
                )
                MonochromeActionPill(
                    text = Strings.text(R.string.ui_leave),
                    filled = true,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        extendedRoom.leaveRoomCleanly(
                            explicitSuccessorUid = selectedSuccessorUid,
                            onAfterLeave = onConfirmedLeave
                        )
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
internal fun MonochromeActionPill(
    text: String,
    filled: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(12.dp)
    val bg = when {
        !enabled -> surfaces.songRowFill.copy(alpha = 0.4f)
        filled -> surfaces.playerAccent
        else -> surfaces.fieldFill
    }
    val border = if (filled) {
        surfaces.textPrimary.copy(alpha = 0.26f)
    } else {
        surfaces.fieldBorder
    }
    val textColor = when {
        !enabled -> surfaces.textSecondary.copy(alpha = 0.5f)
        filled -> surfaces.onAccent
        else -> surfaces.textPrimary
    }

    Box(
        modifier = modifier
            .comicShadow(shape).clip(shape)
            .background(bg)
            .inkBorder(SharyComic.ContourThin, border, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(modifier = Modifier.songMarquee(),
            text = text,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (filled) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
