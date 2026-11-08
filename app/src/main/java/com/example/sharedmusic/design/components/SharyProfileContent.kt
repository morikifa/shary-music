package com.example.sharedmusic.design.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.design.navigation.LocalUserProfile
import com.example.sharedmusic.design.theme.SharyBlack
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyMilk
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Экран профиля (4-я вкладка): загрузка собственной аватарки (или стандартная серая заглушка приложения) и имени для Комнаты и Чата
@Composable
fun SharyProfileContent(
    profile: LocalUserProfile,
    onPickAvatarClick: () -> Unit,
    onClearAvatarClick: () -> Unit,
    onSaveDisplayName: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val focusManager = LocalFocusManager.current
    var nameDraft by remember { mutableStateOf(profile.displayName) }

    LaunchedEffect(profile.displayName) {
        if (profile.displayName != nameDraft) {
            nameDraft = profile.displayName
        }
    }

    val cardShape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Профиль участника",
            color = surfaces.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Круглая аватарка пользователя: загруженное изображение или стандартная серая заглушка приложения
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .border(1.5.dp, SharyMilk.copy(alpha = 0.28f), CircleShape)
                .clickable(onClick = onPickAvatarClick),
            contentAlignment = Alignment.Center
        ) {
            if (profile.avatarBitmap != null) {
                Image(
                    bitmap = profile.avatarBitmap,
                    contentDescription = "Аватар профиля",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                SharyDefaultGrayAvatarIcon(
                    backgroundTint = lerp(SharyBlack, SharyMilk, 0.14f),
                    silhouetteTint = lerp(SharyBlack, SharyMilk, 0.56f),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(surfaces.playerAccent)
                    .border(1.dp, SharyMilk.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onPickAvatarClick)
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    text = if (profile.avatarBitmap == null) "Загрузить аватарку" else "Сменить аватарку",
                    color = SharyMilk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (profile.avatarBitmap != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(surfaces.songRowFill)
                        .border(1.dp, surfaces.songRowBorder, RoundedCornerShape(10.dp))
                        .clickable(onClick = onClearAvatarClick)
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "Сбросить",
                        color = surfaces.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(surfaces.songRowFill)
                .border(SharyDimens.GlassBorderWidth, surfaces.songRowBorder, cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Отображаемое имя в комнате и чате",
                color = surfaces.textSecondary,
                fontSize = 12.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SharyBlack.copy(alpha = 0.55f))
                        .border(1.dp, SharyMilk.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (nameDraft.isEmpty()) {
                        Text(
                            text = "Имя устройства по умолчанию",
                            color = surfaces.textSecondary.copy(alpha = 0.7f),
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it.take(24) },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = surfaces.textPrimary,
                            fontSize = 14.sp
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

                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(surfaces.playerAccent)
                        .clickable {
                            onSaveDisplayName(nameDraft)
                            focusManager.clearFocus()
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Сохранить",
                        color = SharyMilk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
