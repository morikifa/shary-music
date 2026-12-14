package com.example.sharedmusic.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.design.navigation.AppSettingsState
import com.example.sharedmusic.design.theme.SharyComic
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Личные настройки участника комнаты (открываются его собственной шестерёнкой в кружочке).
// Каждый пользователь видит только свою шестерёнку и меняет только свои параметры.
@Composable
fun SharyRoomPersonalSettingsDialog(
    settings: AppSettingsState,
    isInActiveRoom: Boolean,
    onUpdateSettings: (AppSettingsState) -> Unit,
    onDismiss: () -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    val shape = RoundedCornerShape(18.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surfaces.dialogFill,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Мои настройки",
                    color = surfaces.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Влияют только на это устройство и не меняют настройки других участников",
                    color = surfaces.textSecondary,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                PersonalSettingsToggleRow(
                    title = "Уведомления чата",
                    subtitle = if (settings.chatNotificationsEnabled) {
                        "Новые сообщения отмечаются счётчиком у значка чата"
                    } else {
                        "У значка чата появится пульсирующий «!» о новых сообщениях"
                    },
                    checked = settings.chatNotificationsEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings(settings.copy(chatNotificationsEnabled = enabled))
                    }
                )

                PersonalSettingsToggleRow(
                    title = "Автозагрузка песен комнаты",
                    subtitle = if (settings.autoDownloadRoomTracks) {
                        "Песня админа сразу загружается и готова к прослушиванию"
                    } else {
                        "Песня ждёт вашего нажатия на значок получения файла"
                    },
                    checked = settings.autoDownloadRoomTracks,
                    onCheckedChange = { enabled ->
                        onUpdateSettings(settings.copy(autoDownloadRoomTracks = enabled))
                    }
                )

                if (isInActiveRoom) {
                    PersonalSettingsToggleRow(
                        title = "Синхронизация с админом",
                        subtitle = if (settings.syncListeningEnabled) {
                            "Песни, перемотка и пауза админа повторяются у вас"
                        } else {
                            "Вы слушаете независимо: на аватарке видна линия разрыва"
                        },
                        checked = settings.syncListeningEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSettings(settings.copy(syncListeningEnabled = enabled))
                        }
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .comicShadow(shape).clip(shape)
                        .background(surfaces.fieldFill)
                        .padding(horizontal = 11.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "Песни, полученные из комнаты, но не добавленные в свою библиотеку, " +
                            "считаются кэшем и очищаются при полном закрытии приложения.",
                        color = surfaces.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Готово",
                    color = surfaces.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}

@Composable
private fun PersonalSettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .comicShadow(RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
            .background(surfaces.songRowFill)
            .border(SharyComic.ContourThin, surfaces.songRowBorder, RoundedCornerShape(18.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = surfaces.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = surfaces.textSecondary,
                fontSize = 10.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        // Свой компактный переключатель в стиле приложения — без стандартной обводки Material 3
        SharyMiniSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
internal fun SharyMiniSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val surfaces = SharyThemeTokens.surfaces
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.size(width = 40.dp, height = 23.dp),
        colors = SwitchDefaults.colors(
            checkedThumbColor = surfaces.onAccent,
            checkedTrackColor = surfaces.playerAccent,
            checkedBorderColor = surfaces.onAccent.copy(alpha = 0.28f),
            uncheckedThumbColor = surfaces.textSecondary,
            uncheckedTrackColor = surfaces.fieldFill,
            uncheckedBorderColor = surfaces.fieldBorder
        )
    )
}
