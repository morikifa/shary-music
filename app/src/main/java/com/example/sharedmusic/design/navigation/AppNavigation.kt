package com.example.sharedmusic.design.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sharedmusic.design.screens.SharyShellScreen
import com.example.sharedmusic.design.theme.SharyTheme
import com.example.sharedmusic.logic.room.RoomController
import com.example.sharedmusic.logic.viewmodel.MusicViewModel

// Корневая точка входа интерфейса: связывает переключение 4 страниц и кнопку «+» с реальной логикой партнёра
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val musicViewModel: MusicViewModel = viewModel()

    // Контроллер комнаты сохраняется при переключении между вкладками нижней панели
    val connectionManager = remember(context) {
        RoomController(context.applicationContext)
    }

    // Системный выбор одного или сразу нескольких аудиофайлов по нажатию на круг «+»
    val musicPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            musicViewModel.addSongs(uris)
        }
    }

    // Поддерживаем рабочую связку синхронизации плеера и комнаты партнёра
    PartnerPlaybackBridge(
        musicViewModel = musicViewModel,
        connectionManager = connectionManager
    )

    // Активная вкладка нижней панели (сохраняется при повороте экрана)
    var selectedTab by rememberSaveable {
        mutableStateOf(SharyTab.LIBRARY)
    }

    SharyTheme {
        SharyShellScreen(
            selectedTab = selectedTab,
            onTabSelect = { tab ->
                selectedTab = tab
            },
            onAddSongsClick = {
                musicPickerLauncher.launch("audio/*")
            }
        )
    }
}
