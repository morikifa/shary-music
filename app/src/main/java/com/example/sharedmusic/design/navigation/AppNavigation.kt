package com.example.sharedmusic.design.navigation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sharedmusic.R
import com.example.sharedmusic.design.components.SharyAdminSelfSettingsDialog
import com.example.sharedmusic.design.components.SharyKickParticipantConfirmDialog
import com.example.sharedmusic.design.components.SharyLeaveRoomConfirmDialog
import com.example.sharedmusic.design.components.SharyManageParticipantDialog
import com.example.sharedmusic.design.components.SharyProfileContent
import com.example.sharedmusic.design.components.SharyRoomChatDialog
import com.example.sharedmusic.design.components.SharyRoomMiddleContent
import com.example.sharedmusic.design.components.SharyRoomParticipantsStrip
import com.example.sharedmusic.design.components.SharyRoomPersonalSettingsDialog
import com.example.sharedmusic.design.components.SharySettingsContent
import com.example.sharedmusic.design.room.rememberRoomExtendedController
import com.example.sharedmusic.design.screens.SharyShellScreen
import com.example.sharedmusic.design.theme.SharyTheme
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.library.FavoriteSongsStore
import com.example.sharedmusic.logic.library.RoomCacheCleaner
import com.example.sharedmusic.logic.library.SongDuplicateGuard
import com.example.sharedmusic.logic.model.RoomDevice
import com.example.sharedmusic.logic.model.RoomRole
import com.example.sharedmusic.logic.model.RoomTrack
import com.example.sharedmusic.logic.model.Song
import com.example.sharedmusic.design.bindings.SharyAudioEffectsBridge
import com.example.sharedmusic.logic.profile.UserProfileStore
import com.example.sharedmusic.design.bindings.PartnerPlaybackBridge
import com.example.sharedmusic.logic.room.playlist.localCopy
import com.example.sharedmusic.logic.room.playlist.skipTarget
import com.example.sharedmusic.logic.room.RoomController
import com.example.sharedmusic.logic.settings.AppSettingsState
import com.example.sharedmusic.logic.settings.AppSettingsStore
import com.example.sharedmusic.logic.viewmodel.MusicViewModel
import java.io.File
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Корневая точка входа UI SHARY:
// - 3 темы оформления: Тёмная, Серая (текущая) и Светлая на базе Milk (#FFFDF4) + Black (#222323);
// - защита от дубликатов, фильтр «Только безопасные MP3», режим «Только по Wi-Fi», работающий эквалайзер и таймер сна;
// - полная связка с RoomController и MusicViewModel партнёра.
@Composable
fun AppNavigation() {
    val activityContext = LocalContext.current
    val appContext = activityContext.applicationContext
    val musicViewModel: MusicViewModel = viewModel()
    val coroutineScope = rememberCoroutineScope()

    val connectionManager = remember { RoomController(appContext) }

    // Вкладка хранится ИМЕНЕМ строки: восстановление после обновлений приложения никогда
    // не роняет приложение (устаревшее имя enum мягко приводится к допустимому)
    var selectedTabName by rememberSaveable { mutableStateOf(SharyTab.LIBRARY.name) }
    val selectedTab = remember(selectedTabName) {
        SharyTab.entries.firstOrNull { it.name == selectedTabName } ?: SharyTab.LIBRARY
    }
    var isShuffleEnabled by rememberSaveable { mutableStateOf(false) }
    var isRepeatEnabled by rememberSaveable { mutableStateOf(false) }
    var isSearchActive by remember { mutableStateOf(false) }
    // Строка поиска намеренно НЕ сохраняется в Bundle: при восстановлении состояния после сбоя
    // устаревший текст больше не подставляется в новый список и не вызывает повторного падения.
    var searchQuery by remember { mutableStateOf("") }
    var isLibraryPlayerOpen by rememberSaveable { mutableStateOf(false) }
    var playerSelectedSongId by rememberSaveable { mutableStateOf<String?>(null) }

    var favoriteSongIds by rememberSaveable {
        mutableStateOf(FavoriteSongsStore.loadFavoriteIds(appContext))
    }
    var savedRemoteSongIds by rememberSaveable {
        mutableStateOf(FavoriteSongsStore.loadSavedRemoteIds(appContext))
    }
    var recentSearches by rememberSaveable {
        mutableStateOf(FavoriteSongsStore.loadRecentSearches(appContext))
    }
    var localProfile by remember {
        mutableStateOf(UserProfileStore.loadProfile(appContext))
    }
    var appSettings by remember {
        mutableStateOf(AppSettingsStore.load(appContext))
    }
    var sleepTimerRemainingSec by rememberSaveable { mutableIntStateOf(0) }
    // Значение из ползунка в Настройках применяется к обратному отсчёту только при его изменении
    // пользователем (стартовое значение при запуске приложения не перезаписывает идущий отсчёт)
    var appliedSleepMinutes by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(appSettings.sleepTimerMinutes) {
        if (appSettings.sleepTimerMinutes != appliedSleepMinutes) {
            appliedSleepMinutes = appSettings.sleepTimerMinutes
            sleepTimerRemainingSec = appSettings.sleepTimerMinutes * 60
        }
    }

    var tempCacheSizeBytes by remember { mutableLongStateOf(0L) }
    var isWifiConnectedNow by remember { mutableStateOf(AppSettingsStore.isWifiConnected(appContext)) }

    // Флаг: выбор песен запущен кнопкой "+" внутри активной Комнаты -> после импорта сразу отправляем в комнату
    var pickerRoomCode by rememberSaveable { mutableStateOf<String?>(null) }

    var globalBannerNotice by remember { mutableStateOf<String?>(null) }
    var externalReactionTrigger by rememberSaveable { mutableIntStateOf(0) }

    // Состояния модальных окон Комнаты
    var showAdminSelfSettings by remember { mutableStateOf(false) }
    var showPersonalSettings by remember { mutableStateOf(false) }
    // Открыт ли поиск музыки внутри комнаты (среднее окно перевернуто) — для обработки кнопки «назад»
    var isRoomSearchOpen by remember { mutableStateOf(false) }
    // Счётчик запросов закрытия поиска комнаты кнопкой «Комната» в нижней панели
    var roomSearchCloseRequests by remember { mutableIntStateOf(0) }
    // Синхронизация прослушивания с главным админом (локальное состояние, по умолчанию включена)
    var syncListening by rememberSaveable { mutableStateOf(appSettings.syncListeningEnabled) }
    var managedParticipant by remember { mutableStateOf<RoomDevice?>(null) }
    var kickConfirmParticipant by remember { mutableStateOf<RoomDevice?>(null) }
    var showLeaveRoomConfirm by remember { mutableStateOf(false) }

    val favoriteSongIdSet = remember(favoriteSongIds) { favoriteSongIds.toSet() }
    val savedRemoteIdSet = remember(savedRemoteSongIds) { savedRemoteSongIds.toSet() }

    val allSongs by musicViewModel.songs.collectAsState()
    val currentSong by musicViewModel.currentSong.collectAsState()
    val isPlaying by musicViewModel.isPlaying.collectAsState()
    val activeRoomCode = connectionManager.currentRoomCode

    // Личная библиотека пользователя: локально добавленные песни + песни, скачанные пользователем кнопкой ⤓ в Комнате
    val userLibrarySongs = remember(allSongs, savedRemoteIdSet) {
        allSongs.filter { song -> !song.isRemote || song.id in savedRemoteIdSet }
    }

    // Актуализируем размер временного кэша и статус Wi-Fi при открытии Настроек
    LaunchedEffect(selectedTab, connectionManager.isBusy) {
        if (selectedTab == SharyTab.SETTINGS) {
            isWifiConnectedNow = AppSettingsStore.isWifiConnected(appContext)
            tempCacheSizeBytes = withContext(Dispatchers.IO) {
                AppSettingsStore.calculateTempCacheBytes(appContext)
            }
        }
    }

    // Подключаем реальный системный эквалайзер, усиление баса, громкость и скорость к ExoPlayer
    SharyAudioEffectsBridge(
        musicViewModel = musicViewModel,
        settings = appSettings,
        isInActiveRoom = activeRoomCode != null
    )

    val cleanupTemporaryUnsavedRoomSongs: () -> Unit = {
        val snapshot = musicViewModel.songs.value
        val savedSet = FavoriteSongsStore.loadSavedRemoteIds(appContext).toSet()
        snapshot.filter { it.isRemote && it.id !in savedSet }.forEach { tempSong ->
            musicViewModel.removeSong(tempSong)
        }
    }

    val extendedRoom = rememberRoomExtendedController(
        roomController = connectionManager,
        localProfile = localProfile,
        onForcedExit = { reason ->
            cleanupTemporaryUnsavedRoomSongs()
            globalBannerNotice = reason
        }
    )

    val updateSettings: (AppSettingsState) -> Unit = { updated ->
        if (updated.language != appSettings.language) {
            Strings.select(appContext, updated.language)
            globalBannerNotice = null
            extendedRoom.toastNotice = null
            connectionManager.statusMessage = if (connectionManager.isBusy) Strings.text(R.string.working) else ""
            connectionManager.progressText = ""
        }
        appSettings = updated
        AppSettingsStore.save(appContext, updated)
    }

    // Полное выключение по таймеру сна: стоп музыки, выход из комнаты и закрытие приложения
    val triggerSleepTimerShutdown: (String) -> Unit = { message ->
        sleepTimerRemainingSec = 0
        appliedSleepMinutes = 0
        appSettings = appSettings.copy(sleepTimerMinutes = 0)
        AppSettingsStore.save(appContext, appSettings)
        if (musicViewModel.isPlaying.value) {
            musicViewModel.toggleMusic()
        }
        musicViewModel.stopMusic()
        if (connectionManager.currentRoomCode != null) {
            extendedRoom.leaveRoomCleanly()
        }
        globalBannerNotice = message
        val activity = activityContext as? android.app.Activity
        coroutineScope.launch {
            delay(650L)
            runCatching {
                activity?.finishAndRemoveTask()
                activity?.finish()
            }
        }
    }

    // Живой отсчёт таймера сна: по завершении музыка реально останавливается и приложение выключается
    LaunchedEffect(sleepTimerRemainingSec > 0) {
        while (sleepTimerRemainingSec > 0) {
            delay(1_000L)
            sleepTimerRemainingSec -= 1
            if (sleepTimerRemainingSec == 0) {
                triggerSleepTimerShutdown(Strings.text(R.string.ui_sleep_timer_ended_music_stopped))
            }
        }
    }

    val downloadRoomTrack: (RoomTrack, Boolean) -> Unit = downloadAndPlay@{ rt, playAfterDownload ->
        if (connectionManager.isBusy) {
            if (playAfterDownload) extendedRoom.toastNotice = Strings.text(R.string.ui_wait_for_the_current_transfer_to_finish)
            return@downloadAndPlay
        }
        if (playAfterDownload) externalReactionTrigger++
        val previousId = musicViewModel.currentSong.value?.id
        val sourceRoom = connectionManager.currentRoomCode ?: return@downloadAndPlay
        if (appSettings.wifiOnlyTransfers && !AppSettingsStore.isWifiConnected(appContext)) {
            extendedRoom.toastNotice = Strings.text(R.string.ui_wi_fi_only_downloads_enabled)
            return@downloadAndPlay
        }
        if (appSettings.onlySafeMp3Files && !AppSettingsStore.isSafeMp3RoomTrackMetadata(rt)) {
            extendedRoom.toastNotice = Strings.text(R.string.ui_track_rejected_only_safe_mp3_files_are)
            return@downloadAndPlay
        }
        connectionManager.downloadTrack(rt) { file ->
            if (sourceRoom != connectionManager.currentRoomCode) return@downloadTrack
            if (appSettings.onlySafeMp3Files && !AppSettingsStore.isSafeMp3File(file)) {
                runCatching { file.delete() }
                extendedRoom.toastNotice = Strings.text(R.string.ui_file_rejected_by_the_mp3_safety_check)
                return@downloadTrack
            }
            musicViewModel.addSongFromFile(
                file = file,
                title = rt.title,
                songId = rt.id
            )
            val loaded = musicViewModel.songs.value.firstOrNull { it.id == rt.id }
            if (playAfterDownload && previousId == musicViewModel.currentSong.value?.id && loaded != null) {
                musicViewModel.playSong(loaded)
            }
        }
    }

    var suggestedUpload by remember(activeRoomCode) { mutableStateOf<Song?>(null) }

    fun advanceRoom(anchor: Song?, backwards: Boolean, automatic: Boolean = false) {
        val tracks = connectionManager.roomTracks
        val target = tracks.skipTarget(anchor, backwards, isShuffleEnabled)
        val local = target?.localCopy(musicViewModel.songs.value)
        // A private track shown in the room carousel must not be published by autoplay.
        if (!automatic && (target == null || (local != null && local.id == anchor?.id))) {
            val candidates = if (connectionManager.canShareMusic()) {
                userLibrarySongs.filter { song ->
                    song.id != anchor?.id && tracks.none { it.localCopy(listOf(song)) != null }
                }
            } else emptyList()
            if (candidates.isNotEmpty()) {
                suggestedUpload = if (backwards) candidates.last() else candidates.first()
            } else {
                extendedRoom.toastNotice = Strings.text(R.string.no_other_room_tracks)
            }
            return
        }
        if (target == null) return
        if (local != null) musicViewModel.playSong(local) else downloadRoomTrack(target, true)
    }

    val toggleShuffle: () -> Unit = {
        if (selectedTab == SharyTab.ROOM && activeRoomCode != null && !connectionManager.canControlPlayback()) {
            extendedRoom.toastNotice = Strings.text(R.string.ui_admins_control_playback_mode)
        } else {
            isShuffleEnabled = !isShuffleEnabled
            if (isShuffleEnabled) isRepeatEnabled = false
        }
    }

    PartnerPlaybackBridge(
        musicViewModel = musicViewModel,
        connectionManager = connectionManager,
        userLibrarySongs = userLibrarySongs,
        onRoomTrackEnded = { advanceRoom(it, backwards = false, automatic = true) },
        isRepeatEnabled = isRepeatEnabled,
        isShuffleEnabled = isShuffleEnabled,
        wifiOnlyTransfers = appSettings.wifiOnlyTransfers,
        onlySafeMp3Files = appSettings.onlySafeMp3Files,
        isSyncListeningEnabled = syncListening,
        autoDownloadRoomTracks = appSettings.autoDownloadRoomTracks,
        onBlockedNotice = { msg -> extendedRoom.toastNotice = msg }
    )

    BackHandler(enabled = selectedTab == SharyTab.ROOM && activeRoomCode != null) {
        when {
            extendedRoom.isChatOpen -> extendedRoom.closeChat()
            isRoomSearchOpen -> roomSearchCloseRequests++
            else -> showLeaveRoomConfirm = true
        }
    }

    val recordRecent: (String) -> Unit = { rawText ->
        val updated = FavoriteSongsStore.recordRecentSearch(recentSearches, rawText)
        if (updated != recentSearches) {
            recentSearches = updated
            FavoriteSongsStore.saveRecentSearches(appContext, updated)
        }
    }

    val closeSearchCleanly: () -> Unit = {
        if (searchQuery.isNotBlank()) {
            recordRecent(searchQuery)
        }
        isSearchActive = false
        searchQuery = ""
    }

    val markRemoteSongSavedToLibrary: (String) -> Unit = { songId ->
        if (songId.isNotBlank() && songId !in savedRemoteSongIds) {
            val updated = savedRemoteSongIds + songId
            savedRemoteSongIds = updated
            FavoriteSongsStore.saveSavedRemoteIds(appContext, updated)
        }
    }

    LaunchedEffect(currentSong?.id) {
        val activeId = currentSong?.id
        if (activeId != null && userLibrarySongs.any { it.id == activeId }) {
            playerSelectedSongId = activeId
        }
    }

    LaunchedEffect(userLibrarySongs.size) {
        if (userLibrarySongs.isEmpty()) {
            isLibraryPlayerOpen = false
            playerSelectedSongId = null
        } else if (playerSelectedSongId != null && userLibrarySongs.none { it.id == playerSelectedSongId }) {
            playerSelectedSongId = currentSong?.id?.takeIf { id -> userLibrarySongs.any { it.id == id } }
                ?: userLibrarySongs.first().id
        }
    }

    LaunchedEffect(musicViewModel) {
        var lastSongId: String? = null
        var lastPosMs = 0L
        musicViewModel.positionMs.collect { posMs ->
            val activeId = musicViewModel.currentSong.value?.id
            if (activeId != null && activeId == lastSongId) {
                if (abs(posMs - lastPosMs) > 1_800L) {
                    externalReactionTrigger += 1
                }
            }
            lastSongId = activeId
            lastPosMs = posMs
        }
    }

    // Пульсирующий «!» у значка чата: приходят новые сообщения, а уведомления в личных настройках выключены
    LaunchedEffect(extendedRoom.unreadChatCount, appSettings.chatNotificationsEnabled, extendedRoom.isChatOpen) {
        if (!appSettings.chatNotificationsEnabled && !extendedRoom.isChatOpen && extendedRoom.unreadChatCount > 0) {
            extendedRoom.markIncomingChatAlert()
        }
    }
    LaunchedEffect(extendedRoom.isChatOpen) {
        if (extendedRoom.isChatOpen) {
            extendedRoom.clearChatAlert()
        }
    }

    // Сброс личного флага синхронизации при выходе из комнаты
    LaunchedEffect(activeRoomCode) {
        if (activeRoomCode == null) {
            syncListening = appSettings.syncListeningEnabled
            extendedRoom.setSyncListeningEnabled(appSettings.syncListeningEnabled)
        }
    }

    // Ручное действие слушателя (своя остановка/перемотка/запуск) выключает синхронизацию:
    // с этого момента он слушает независимо, пока снова не нажмёт SYNC.
    val disableSyncByUserAction: () -> Unit = {
        if (
            syncListening &&
            activeRoomCode != null &&
            connectionManager.myRole != RoomRole.ADMIN
        ) {
            syncListening = false
            extendedRoom.setSyncListeningEnabled(false)
            updateSettings(appSettings.copy(syncListeningEnabled = false))
            extendedRoom.toastNotice = Strings.text(R.string.ui_sync_off_you_are_listening_independently)
        }
    }

    // Очистка кэша при полном закрытии приложения: песни, полученные из комнаты,
    // но не добавленные в свою библиотеку, удаляются вместе со смахиванием вкладки.
    val latestSongsForCleanup by rememberUpdatedState(allSongs)
    val latestSavedIdsForCleanup by rememberUpdatedState(savedRemoteIdSet)
    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                RoomCacheCleaner.cleanupUnsavedRemoteSongs(
                    context = appContext,
                    songs = latestSongsForCleanup,
                    savedRemoteIds = latestSavedIdsForCleanup
                )
            }
        }
    }

    // Переключение синхронизации: включение возвращает пользователя к действиям админа,
    // выключение позволяет слушать независимо (на аватарке появляется линия разрыва)
    val toggleSyncListening: () -> Unit = {
        val next = !syncListening
        syncListening = next
        extendedRoom.setSyncListeningEnabled(next)
        updateSettings(appSettings.copy(syncListeningEnabled = next))
        if (next) {
            // Мгновенная ресинхронизация: пробуем подхватить текущее состояние админа
            extendedRoom.toastNotice = Strings.text(R.string.ui_sync_on_following_the_admin)
        } else {
            extendedRoom.toastNotice = Strings.text(R.string.ui_sync_off_independent_playback)
        }
    }

    // Безопасная отправка трека в Комнату с учётом настроек «Только по Wi-Fi» и «Только безопасные MP3»
    val shareSongWithGuards: (Song, () -> Unit) -> Unit = shareGuard@{ song, onPublished ->
        if (appSettings.wifiOnlyTransfers && !AppSettingsStore.isWifiConnected(appContext)) {
            extendedRoom.toastNotice = Strings.text(R.string.ui_wi_fi_only_transfers_enabled_connect_to)
            return@shareGuard
        }
        if (appSettings.onlySafeMp3Files) {
            val path = song.uri.path
            val localFile = if (!path.isNullOrBlank()) File(path) else null
            val ok = if (localFile != null && localFile.exists()) {
                AppSettingsStore.isSafeMp3File(localFile)
            } else {
                AppSettingsStore.isSafeMp3Uri(appContext, song.uri)
            }
            if (!ok) {
                extendedRoom.toastNotice = Strings.text(R.string.ui_upload_blocked_only_safe_mp3_files_are)
                return@shareGuard
            }
        }
        connectionManager.shareSong(song, onPublished)
    }

    // Системный выбор песен через "+" с проверкой на безопасный MP3 (если включено) и защитой от дубликатов
    val musicPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val targetRoom = pickerRoomCode
        pickerRoomCode = null

        if (uris.isNotEmpty()) {
            coroutineScope.launch {
                val (mp3FilteredUris, rejectedMp3Count) = if (appSettings.onlySafeMp3Files) {
                    withContext(Dispatchers.IO) {
                        AppSettingsStore.filterSafeMp3PickerUris(appContext, uris)
                    }
                } else {
                    uris to 0
                }

                val currentLib = musicViewModel.songs.value.filter {
                    !it.isRemote || it.id in FavoriteSongsStore.loadSavedRemoteIds(appContext).toSet()
                }
                val (uniqueUris, skippedDuplicates) = withContext(Dispatchers.IO) {
                    SongDuplicateGuard.filterNonDuplicatePickerUris(
                        context = appContext,
                        candidateUris = mp3FilteredUris,
                        existingLibrarySongs = currentLib
                    )
                }

                val idsBefore = musicViewModel.songs.value.map { it.id }.toSet()
                if (uniqueUris.isNotEmpty()) {
                    musicViewModel.addSongs(uniqueUris)
                }

                // Если "+" был нажат прямо в Комнате и у пользователя есть права — сразу отправляем добавленные песни в комнату
                if (
                    targetRoom != null &&
                    uniqueUris.isNotEmpty() &&
                    connectionManager.currentRoomCode == targetRoom &&
                    connectionManager.canShareMusic() &&
                    !connectionManager.isBusy
                ) {
                    val newlyAdded = musicViewModel.songs.value.filter { it.id !in idsBefore }
                    if (newlyAdded.isNotEmpty()) {
                        if (appSettings.wifiOnlyTransfers && !AppSettingsStore.isWifiConnected(appContext)) {
                            extendedRoom.toastNotice =
                                Strings.text(R.string.ui_songs_saved_locally_wi_fi_is_required)
                        } else {
                            connectionManager.shareSongs(newlyAdded)
                        }
                    }
                }

                when {
                    rejectedMp3Count > 0 && uniqueUris.isEmpty() -> {
                        globalBannerNotice = Strings.text(R.string.ui_only_safe_mp3_files_are_allowed_rejected, rejectedMp3Count)
                    }
                    skippedDuplicates > 0 && uniqueUris.isEmpty() -> {
                        globalBannerNotice = Strings.text(R.string.ui_this_song_is_already_in_your_library)
                    }
                    rejectedMp3Count > 0 || skippedDuplicates > 0 -> {
                        globalBannerNotice = buildString {
                            append(Strings.text(R.string.ui_added, uniqueUris.size))
                            if (skippedDuplicates > 0) append(Strings.text(R.string.ui_duplicates, skippedDuplicates))
                            if (rejectedMp3Count > 0) append(Strings.text(R.string.ui_non_mp3, rejectedMp3Count))
                        }
                    }
                }
            }
        }
    }

    val launchSongPicker: (forRoom: Boolean) -> Unit = { forRoom ->
        if (!forRoom || (connectionManager.currentRoomCode != null && connectionManager.canShareMusic())) {
            pickerRoomCode = if (forRoom) connectionManager.currentRoomCode else null
            val mimeFilter = if (appSettings.onlySafeMp3Files) "audio/mpeg" else "audio/*"
            musicPickerLauncher.launch(mimeFilter)
        }
    }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val updated = UserProfileStore.importAvatarFromUri(appContext, uri)
                if (updated != null) {
                    localProfile = updated
                    globalBannerNotice = Strings.text(R.string.ui_profile_picture_updated)
                }
            }
        }
    }

    // Сохранение трека из Комнаты в личную библиотеку пользователя (с защитой от дубликатов, проверкой Wi-Fi и MP3)
    val saveRoomTrackToPersonalLibrary: (RoomTrack?, Song?) -> Unit = saveGuard@{ roomTrack, songObj ->
        val candidateId = roomTrack?.id ?: songObj?.id.orEmpty()
        val candidateTitle = roomTrack?.title ?: songObj?.title.orEmpty()

        val alreadyExists = SongDuplicateGuard.isTrackAlreadyInLibrary(
            trackId = candidateId,
            trackTitle = candidateTitle,
            librarySongs = userLibrarySongs
        )
        if (alreadyExists) {
            extendedRoom.toastNotice = Strings.text(R.string.ui_this_song_is_already_in_your_library_147)
            return@saveGuard
        }

        if (songObj != null && allSongs.any { it.id == songObj.id }) {
            if (appSettings.onlySafeMp3Files) {
                val f = songObj.uri.path?.let { File(it) }
                if (f != null && f.exists() && !AppSettingsStore.isSafeMp3File(f)) {
                    extendedRoom.toastNotice = Strings.text(R.string.ui_save_blocked_by_the_safe_mp3_filter)
                    return@saveGuard
                }
            }
            markRemoteSongSavedToLibrary(songObj.id)
            extendedRoom.toastNotice = Strings.text(R.string.ui_added_to_your_library)
        } else if (roomTrack != null) {
            val cachedSong = allSongs.firstOrNull {
                it.id == roomTrack.id ||
                    SongDuplicateGuard.normalizeSongTitle(it.title) ==
                    SongDuplicateGuard.normalizeSongTitle(roomTrack.title)
            }
            if (cachedSong != null) {
                if (appSettings.onlySafeMp3Files) {
                    val f = cachedSong.uri.path?.let { File(it) }
                    if (f != null && f.exists() && !AppSettingsStore.isSafeMp3File(f)) {
                        extendedRoom.toastNotice = Strings.text(R.string.ui_save_blocked_the_file_is_not_a)
                        return@saveGuard
                    }
                }
                markRemoteSongSavedToLibrary(cachedSong.id)
                extendedRoom.toastNotice = Strings.text(R.string.ui_added_to_your_library)
            } else {
                if (appSettings.wifiOnlyTransfers && !AppSettingsStore.isWifiConnected(appContext)) {
                    extendedRoom.toastNotice = Strings.text(R.string.ui_wi_fi_only_downloads_enabled)
                    return@saveGuard
                }
                if (appSettings.onlySafeMp3Files && !AppSettingsStore.isSafeMp3RoomTrackMetadata(roomTrack)) {
                    extendedRoom.toastNotice = Strings.text(R.string.ui_download_blocked_only_safe_mp3_files_are)
                    return@saveGuard
                }
                connectionManager.downloadTrack(roomTrack) { downloadedFile ->
                    if (appSettings.onlySafeMp3Files && !AppSettingsStore.isSafeMp3File(downloadedFile)) {
                        runCatching { downloadedFile.delete() }
                        extendedRoom.toastNotice = Strings.text(R.string.ui_file_rejected_by_the_mp3_safety_check)
                        return@downloadTrack
                    }
                    musicViewModel.addSongFromFile(
                        file = downloadedFile,
                        title = roomTrack.title,
                        songId = roomTrack.id
                    )
                    markRemoteSongSavedToLibrary(roomTrack.id)
                    extendedRoom.toastNotice = Strings.text(R.string.ui_added_to_your_library)
                }
            }
        }
    }

    val deleteSongEverywhere: (Song) -> Unit = { songToDelete ->
        musicViewModel.removeSong(songToDelete)
        if (songToDelete.id in favoriteSongIds) {
            val updated = favoriteSongIds.filterNot { it == songToDelete.id }
            favoriteSongIds = updated
            FavoriteSongsStore.saveFavoriteIds(appContext, updated)
        }
        if (songToDelete.id in savedRemoteSongIds) {
            val updatedSaved = savedRemoteSongIds.filterNot { it == songToDelete.id }
            savedRemoteSongIds = updatedSaved
            FavoriteSongsStore.saveSavedRemoteIds(appContext, updatedSaved)
        }
    }

    SharyTheme(themeMode = appSettings.themeMode) {
        suggestedUpload?.let { song ->
            androidx.compose.material3.AlertDialog(
                containerColor = com.example.sharedmusic.design.theme.SharyThemeTokens.surfaces.dialogFill,
                onDismissRequest = { suggestedUpload = null },
                text = { androidx.compose.material3.Text(Strings.text(R.string.share_and_play_prompt, song.title)) },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        suggestedUpload = null
                        if (connectionManager.canShareMusic()) {
                            shareSongWithGuards(song) { musicViewModel.playSong(song) }
                        }
                    }) { androidx.compose.material3.Text(Strings.text(R.string.share_and_play)) }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { suggestedUpload = null }) {
                        androidx.compose.material3.Text(Strings.text(R.string.ui_cancel))
                    }
                }
            )
        }
        SharyShellScreen(
            selectedTab = selectedTab,
            onTabSelect = { tab ->
                if (tab == SharyTab.LIBRARY) {
                    if (selectedTab == SharyTab.LIBRARY) {
                        if (isLibraryPlayerOpen) {
                            isLibraryPlayerOpen = false
                        } else if (isSearchActive) {
                            closeSearchCleanly()
                        }
                    } else {
                        selectedTabName = SharyTab.LIBRARY.name
                        isLibraryPlayerOpen = false
                    }
                } else {
                    if (isSearchActive) closeSearchCleanly()
                    selectedTabName = tab.name
                    isRoomSearchOpen = false
                    // Кнопка «Комната» возвращает из поиска музыки обратно в комнату
                    if (tab == SharyTab.ROOM) {
                        roomSearchCloseRequests += 1
                    }
                }
            },
            onAddSongsClick = { launchSongPicker(false) },
            songs = userLibrarySongs,
            currentSongId = currentSong?.id,
            playerSelectedSongId = playerSelectedSongId,
            isLibraryPlayerOpen = isLibraryPlayerOpen,
            favoriteSongIds = favoriteSongIdSet,
            isSearchActive = isSearchActive,
            showRoomTransport = connectionManager.canControlPlayback() || isRoomSearchOpen,
            searchQuery = searchQuery,
            onSearchQueryChange = { newQuery -> searchQuery = newQuery },
            recentSearches = recentSearches,
            onSelectRecentSearch = { chosen ->
                searchQuery = chosen
                recordRecent(chosen)
            },
            onRemoveRecentSearch = { itemToRemove ->
                val updated = recentSearches.filterNot { it == itemToRemove }
                recentSearches = updated
                FavoriteSongsStore.saveRecentSearches(appContext, updated)
            },
            onClearRecentSearches = {
                recentSearches = emptyList()
                FavoriteSongsStore.saveRecentSearches(appContext, emptyList())
            },
            onCommitSearchEntry = { entry -> recordRecent(entry) },
            onCloseSearch = closeSearchCleanly,
            onCollapseLibraryPlayer = {
                isLibraryPlayerOpen = false
            },
            onSelectPlayerSongOnly = { browsedSong ->
                playerSelectedSongId = browsedSong.id
            },
            onPlaySpecificSong = { chosenSong ->
                if (activeRoomCode != null && !connectionManager.canControlPlayback()) {
                    // Своя песня — независимое прослушивание: синхронизация отключается
                    disableSyncByUserAction()
                }
                playerSelectedSongId = chosenSong.id
                if (currentSong?.id != chosenSong.id) {
                    musicViewModel.playSong(chosenSong)
                } else if (!isPlaying) {
                    musicViewModel.toggleMusic()
                }
            },
            onPlayPauseSelectedSong = { selectedSong ->
                if (activeRoomCode != null && !connectionManager.canControlPlayback()) {
                    disableSyncByUserAction()
                }
                playerSelectedSongId = selectedSong.id
                if (currentSong?.id == selectedSong.id) {
                    musicViewModel.toggleMusic()
                } else {
                    musicViewModel.playSong(selectedSong)
                }
            },
            onSeekSelectedSong = { song, targetMs ->
                if (activeRoomCode != null && !connectionManager.canControlPlayback()) {
                    // Своя перемотка — независимое прослушивание: синхронизация отключается
                    disableSyncByUserAction()
                }
                run {
                    if (currentSong?.id != song.id) {
                        val wasPlaying = isPlaying
                        playerSelectedSongId = song.id
                        musicViewModel.playSong(song)
                        if (!wasPlaying) {
                            musicViewModel.toggleMusic()
                        }
                    }
                    musicViewModel.seekTo(targetMs)
                }
            },
            positionMsFlow = musicViewModel.positionMs,
            durationMsFlow = musicViewModel.durationMs,
            onTopLogoClick = {
                if (isLibraryPlayerOpen) {
                    isLibraryPlayerOpen = false
                } else if (isSearchActive) {
                    closeSearchCleanly()
                }
            },
            onTopSearchClick = {
                when {
                    selectedTab != SharyTab.LIBRARY -> {
                        // Сначала сбрасываем состояние других экранов, затем открываем библиотеку.
                        // Это не даёт параллельно открытому поиску комнаты сохранить старое состояние.
                        isRoomSearchOpen = false
                        isLibraryPlayerOpen = false
                        searchQuery = ""
                        isSearchActive = true
                        selectedTabName = SharyTab.LIBRARY.name
                    }
                    isLibraryPlayerOpen -> {
                        isLibraryPlayerOpen = false
                        searchQuery = ""
                        isSearchActive = true
                    }
                    isSearchActive -> closeSearchCleanly()
                    else -> {
                        searchQuery = ""
                        isSearchActive = true
                    }
                }
            },
            activeRoomCode = activeRoomCode,
            onExitRoomClick = {
                showLeaveRoomConfirm = true
            },
            onCopyRoomCodeClick = {
                val code = activeRoomCode ?: return@SharyShellScreen
                val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText(Strings.text(R.string.room_code), code))
                extendedRoom.toastNotice = Strings.text(R.string.ui_room_code_copied, code)
            },
            onShareRoomCodeClick = {
                val code = activeRoomCode ?: return@SharyShellScreen
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        Strings.text(R.string.ui_join_my_listening_room_on_shary_room, code)
                    )
                }
                val chooser = Intent.createChooser(shareIntent, Strings.text(R.string.ui_share_room_code)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { activityContext.startActivity(chooser) }
            },
            globalBannerNotice = globalBannerNotice,
            onDismissBannerNotice = { globalBannerNotice = null },
            isPlaying = isPlaying,
            isShuffleEnabled = isShuffleEnabled,
            isRepeatEnabled = isRepeatEnabled,
            vibeMotionMultiplier = appSettings.vibeMotionLevel.multiplier,
            externalReactionTrigger = externalReactionTrigger,
            onSongClick = { clickedSong ->
                playerSelectedSongId = clickedSong.id
                isLibraryPlayerOpen = true
                if (activeRoomCode == null || connectionManager.canControlPlayback()) {
                    if (currentSong?.id != clickedSong.id) {
                        musicViewModel.playSong(clickedSong)
                        musicViewModel.toggleMusic()
                    } else if (isPlaying) {
                        musicViewModel.toggleMusic()
                    }
                }
            },
            onDeleteSong = deleteSongEverywhere,
            onPlayPauseClick = {
                if (selectedTab == SharyTab.ROOM && activeRoomCode != null) {
                    // Обычный участник может слушать независимо: его действие выключает синхронизацию
                    if (!connectionManager.canControlPlayback()) {
                        disableSyncByUserAction()
                    }
                    val firstTrack = connectionManager.roomTracks.firstOrNull()
                    if (currentSong != null) {
                        musicViewModel.toggleMusic()
                    } else if (firstTrack != null) {
                        firstTrack.localCopy(allSongs)?.let(musicViewModel::playSong) ?: downloadRoomTrack(firstTrack, true)
                    } else if (userLibrarySongs.isNotEmpty() && connectionManager.canShareMusic()) {
                        extendedRoom.toastNotice = Strings.text(R.string.ui_choose_a_record_on_the_right_to)
                    }
                } else {
                    if (currentSong != null) {
                        musicViewModel.toggleMusic()
                    } else if (userLibrarySongs.isNotEmpty()) {
                        musicViewModel.playSong(userLibrarySongs.first())
                    }
                }
            },
            onPreviousClick = {
                if (selectedTab == SharyTab.ROOM && activeRoomCode != null) {
                    if (!connectionManager.canControlPlayback()) {
                        disableSyncByUserAction()
                    }
                    advanceRoom(musicViewModel.currentSong.value, backwards = true)
                } else if (userLibrarySongs.isNotEmpty()) {
                    val anchorId = if (selectedTab == SharyTab.LIBRARY && isLibraryPlayerOpen) {
                        playerSelectedSongId ?: currentSong?.id
                    } else {
                        currentSong?.id
                    }
                    val currentPosMs = musicViewModel.positionMs.value
                    if (anchorId == currentSong?.id && currentPosMs > 3_000L && currentSong != null) {
                        musicViewModel.seekTo(0L)
                    } else {
                        val currentIdx = userLibrarySongs.indexOfFirst { it.id == anchorId }
                        val prevIdx = if (currentIdx <= 0) userLibrarySongs.lastIndex else currentIdx - 1
                        val prevSong = userLibrarySongs[prevIdx]
                        playerSelectedSongId = prevSong.id
                        musicViewModel.playSong(prevSong)
                    }
                }
            },
            onNextClick = {
                if (selectedTab == SharyTab.ROOM && activeRoomCode != null) {
                    if (!connectionManager.canControlPlayback()) {
                        disableSyncByUserAction()
                    }
                    advanceRoom(musicViewModel.currentSong.value, backwards = false)
                } else if (userLibrarySongs.isNotEmpty()) {
                    val anchorId = if (selectedTab == SharyTab.LIBRARY && isLibraryPlayerOpen) {
                        playerSelectedSongId ?: currentSong?.id
                    } else {
                        currentSong?.id
                    }
                    val currentIdx = userLibrarySongs.indexOfFirst { it.id == anchorId }
                    val nextSong = when {
                        isShuffleEnabled && userLibrarySongs.size > 1 -> {
                            userLibrarySongs.filter { it.id != anchorId }.randomOrNull() ?: userLibrarySongs.first()
                        }
                        isRepeatEnabled && anchorId != null && userLibrarySongs.size == 1 -> {
                            if (currentSong?.id == anchorId) {
                                musicViewModel.seekTo(0L)
                                if (!isPlaying) musicViewModel.toggleMusic()
                                null
                            } else {
                                userLibrarySongs.first()
                            }
                        }
                        else -> {
                            val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % userLibrarySongs.size
                            userLibrarySongs[nextIdx]
                        }
                    }
                    if (nextSong != null) {
                        playerSelectedSongId = nextSong.id
                        musicViewModel.playSong(nextSong)
                    }
                }
            },
            onShuffleClick = toggleShuffle,
            onRepeatClick = {
                if (selectedTab == SharyTab.ROOM && activeRoomCode != null && !connectionManager.canControlPlayback()) {
                    extendedRoom.toastNotice = Strings.text(R.string.ui_admins_control_playback_mode)
                } else {
                    isRepeatEnabled = !isRepeatEnabled
                    if (isRepeatEnabled) isShuffleEnabled = false
                }
            },
            onSeekToMs = { targetMs ->
                externalReactionTrigger += 1
                musicViewModel.seekTo(targetMs)
            },
            onToggleFavoriteSong = { songId ->
                val wasFavorite = songId in favoriteSongIds
                val updated = if (wasFavorite) {
                    favoriteSongIds.filterNot { it == songId }
                } else {
                    favoriteSongIds + songId
                }
                favoriteSongIds = updated
                FavoriteSongsStore.saveFavoriteIds(appContext, updated)
            },
            roomParticipantsStrip = {
                SharyRoomParticipantsStrip(
                    extendedRoom = extendedRoom,
                    localProfile = localProfile,
                    isSyncListeningActive = syncListening,
                    onParticipantAvatarClick = { device ->
                        val myId = extendedRoom.myUid ?: "local_self"
                        val isMe = device.id == myId || device.id == "local_self"
                        when {
                            // Шестерёнка ГЛАВНОГО админа на самом себе открывает настройки комнаты
                            // (пароль, управление музыкой, загрузка песен участниками, удаление комнаты)
                            isMe && connectionManager.myRole == RoomRole.ADMIN -> {
                                showAdminSelfSettings = true
                            }
                            // Своя шестерёнка в кружочке открывает ЛИЧНЫЕ настройки каждому участнику
                            isMe -> {
                                showPersonalSettings = true
                            }
                            connectionManager.myRole == RoomRole.ADMIN ||
                                connectionManager.myRole == RoomRole.MODERATOR -> {
                                managedParticipant = device
                            }
                            else -> {
                                val roleDesc = when (device.role) {
                                    RoomRole.ADMIN -> Strings.text(R.string.ui_host_69)
                                    RoomRole.MODERATOR -> Strings.text(R.string.ui_moderator_53)
                                    RoomRole.MEMBER -> Strings.text(R.string.ui_member)
                                }
                                extendedRoom.toastNotice =
                                    "${extendedRoom.resolveDisplayName(device)} • $roleDesc"
                            }
                        }
                    },
                    onParticipantKickBadgeClick = { device ->
                        if (extendedRoom.canKickParticipant(device)) {
                            kickConfirmParticipant = device
                        } else {
                            extendedRoom.toastNotice =
                                Strings.text(R.string.ui_only_admins_can_remove_members)
                        }
                    }
                )
            },
            roomMiddleContent = { triggerVibe ->
                SharyRoomMiddleContent(
                    connectionManager = connectionManager,
                    extendedRoom = extendedRoom,
                    allLoadedSongs = allSongs,
                    userLibrarySongs = userLibrarySongs,
                    currentSongId = currentSong?.id,
                    favoriteSongIds = favoriteSongIdSet,
                    isPlaying = isPlaying,
                    positionMsFlow = musicViewModel.positionMs,
                    durationMsFlow = musicViewModel.durationMs,
                    onPlayRoomSong = { song ->
                        triggerVibe()
                        if (currentSong?.id != song.id) {
                            musicViewModel.playSong(song)
                        } else if (!isPlaying) {
                            musicViewModel.toggleMusic()
                        }
                    },
                    onDownloadRoomTrack = downloadRoomTrack,
                    onShareSongToRoom = { song ->
                        triggerVibe()
                        shareSongWithGuards(song) {}
                    },
                    onAddNewSongsToRoomClick = {
                        triggerVibe()
                        launchSongPicker(true)
                    },
                    onSeekRoomSong = { song, targetMs ->
                        if (currentSong?.id != song.id) {
                            val wasPlaying = isPlaying
                            musicViewModel.playSong(song)
                            if (!wasPlaying) {
                                musicViewModel.toggleMusic()
                            }
                        }
                        musicViewModel.seekTo(targetMs)
                    },
                    onSaveRoomTrackToLibrary = { rt, songObj ->
                        triggerVibe()
                        saveRoomTrackToPersonalLibrary(rt, songObj)
                    },
                    onRemoveRoomTrackFromLibrary = { rt, songObj ->
                        triggerVibe()
                        // Удаление из своего списка: трек снова считается кэшем и очистится при полном закрытии
                        val targetId = rt?.id ?: songObj?.id
                        val targetTitle = rt?.title ?: songObj?.title.orEmpty()
                        if (targetId != null) {
                            val updatedSaved = savedRemoteSongIds.filterNot { it == targetId }
                            savedRemoteSongIds = updatedSaved
                            FavoriteSongsStore.saveSavedRemoteIds(appContext, updatedSaved)
                        }
                        val libraryMatch = songObj ?: userLibrarySongs.firstOrNull {
                            it.id == targetId ||
                                SongDuplicateGuard.normalizeSongTitle(it.title) ==
                                SongDuplicateGuard.normalizeSongTitle(targetTitle)
                        }
                        if (libraryMatch != null) {
                            deleteSongEverywhere(libraryMatch)
                        }
                        extendedRoom.toastNotice = Strings.text(R.string.ui_removed_from_your_library)
                    },
                    onToggleFavoriteSong = { favId ->
                        triggerVibe()
                        val wasFav = favId in favoriteSongIds
                        val updated = if (wasFav) favoriteSongIds.filterNot { it == favId } else favoriteSongIds + favId
                        favoriteSongIds = updated
                        FavoriteSongsStore.saveFavoriteIds(appContext, updated)
                    },
                    onOpenChatClick = {
                        triggerVibe()
                        extendedRoom.openChat()
                        extendedRoom.clearChatAlert()
                    },
                    isSyncListeningEnabled = syncListening,
                    onToggleSyncListening = {
                        triggerVibe()
                        toggleSyncListening()
                    },
                    onSearchExpandedChange = { expanded -> isRoomSearchOpen = expanded },
                    forceSearchClosed = selectedTab != SharyTab.ROOM,
                    autoDownloadRoomTracks = appSettings.autoDownloadRoomTracks,
                    isShuffleEnabled = isShuffleEnabled,
                    onShuffleClick = toggleShuffle,
                    searchCloseRequests = roomSearchCloseRequests
                )
            },
            middleContent = { triggerVibe ->
                when (selectedTab) {
                    SharyTab.PROFILE -> {
                        SharyProfileContent(
                            profile = localProfile,
                            themeMode = appSettings.themeMode,
                            songs = userLibrarySongs,
                            currentSongId = currentSong?.id,
                            isPlaying = isPlaying,
                            onPickAvatarClick = { avatarPickerLauncher.launch("image/*") },
                            onClearAvatarClick = {
                                localProfile = UserProfileStore.clearAvatar(appContext)
                                globalBannerNotice = Strings.text(R.string.ui_profile_picture_removed)
                            },
                            onSaveDisplayName = { name ->
                                localProfile = UserProfileStore.saveDisplayName(appContext, name)
                                globalBannerNotice = Strings.text(R.string.ui_nickname_saved)
                            },
                            onSelectThemeMode = { chosenMode ->
                                triggerVibe()
                                updateSettings(appSettings.copy(themeMode = chosenMode))
                            },
                            onDeleteSong = { song ->
                                triggerVibe()
                                deleteSongEverywhere(song)
                            }
                        )
                    }

                    SharyTab.SETTINGS -> {
                        SharySettingsContent(
                            settings = appSettings,
                            isWifiCurrentlyConnected = isWifiConnectedNow,
                            sleepTimerRemainingSec = sleepTimerRemainingSec,
                            tempCacheSizeBytes = tempCacheSizeBytes,
                            onUpdateSettings = { next ->
                                isWifiConnectedNow = AppSettingsStore.isWifiConnected(appContext)
                                updateSettings(next)
                            },
                            onSelectSleepTimerMinutes = { mins ->
                                updateSettings(appSettings.copy(sleepTimerMinutes = mins))
                            },
                            onClearTempCacheClick = {
                                coroutineScope.launch {
                                    val freed = withContext(Dispatchers.IO) {
                                        AppSettingsStore.clearTempCache(appContext)
                                    }
                                    tempCacheSizeBytes = withContext(Dispatchers.IO) {
                                        AppSettingsStore.calculateTempCacheBytes(appContext)
                                    }
                                    val mb = freed.toDouble() / (1024.0 * 1024.0)
                                    globalBannerNotice = String.format(
                                        java.util.Locale.US,
                                        Strings.text(R.string.ui_cache_cleared_2f_mb_freed),
                                        mb
                                    )
                                }
                            }
                        )
                    }

                    else -> {}
                }
            }
        )

        // 1. Окно чата комнаты
        if (extendedRoom.isChatOpen && activeRoomCode != null) {
            SharyRoomChatDialog(
                roomCode = activeRoomCode,
                extendedRoom = extendedRoom,
                localProfile = localProfile,
                onDismiss = { extendedRoom.closeChat() }
            )
        }

        // 2. Окно настроек комнаты при нажатии главного админа на себя
        if (showAdminSelfSettings && activeRoomCode != null) {
            SharyAdminSelfSettingsDialog(
                extendedRoom = extendedRoom,
                onRoomDeleted = {
                    cleanupTemporaryUnsavedRoomSongs()
                },
                onOpenPersonalSettings = {
                    showAdminSelfSettings = false
                    showPersonalSettings = true
                },
                onDismiss = { showAdminSelfSettings = false }
            )
        }

        // 2.5 Личные настройки участника (своя шестерёнка в кружочке — у каждого своя)
        if (showPersonalSettings && activeRoomCode != null) {
            SharyRoomPersonalSettingsDialog(
                settings = appSettings.copy(syncListeningEnabled = syncListening),
                isInActiveRoom = true,
                onUpdateSettings = { next ->
                    val syncChanged = next.syncListeningEnabled != syncListening
                    updateSettings(next)
                    if (syncChanged) {
                        syncListening = next.syncListeningEnabled
                        extendedRoom.setSyncListeningEnabled(next.syncListeningEnabled)
                    }
                },
                onDismiss = { showPersonalSettings = false }
            )
        }

        // 3. Окно управления участником
        val targetDevice = managedParticipant
        if (targetDevice != null && activeRoomCode != null) {
            SharyManageParticipantDialog(
                targetDevice = targetDevice,
                targetAvatar = extendedRoom.participantProfiles[targetDevice.id]?.avatarBitmap,
                targetDisplayName = extendedRoom.resolveDisplayName(targetDevice),
                extendedRoom = extendedRoom,
                onDismiss = { managedParticipant = null }
            )
        }

        // 4. Быстрое подтверждение кика по нажатию на маленькую мусорку участника
        val kickDevice = kickConfirmParticipant
        if (kickDevice != null && activeRoomCode != null) {
            SharyKickParticipantConfirmDialog(
                targetDevice = kickDevice,
                targetAvatar = extendedRoom.participantProfiles[kickDevice.id]?.avatarBitmap,
                targetDisplayName = extendedRoom.resolveDisplayName(kickDevice),
                extendedRoom = extendedRoom,
                onDismiss = { kickConfirmParticipant = null }
            )
        }

        // 5. Окно подтверждения выхода из комнаты
        if (showLeaveRoomConfirm && activeRoomCode != null) {
            SharyLeaveRoomConfirmDialog(
                extendedRoom = extendedRoom,
                onConfirmedLeave = {
                    cleanupTemporaryUnsavedRoomSongs()
                },
                onDismiss = { showLeaveRoomConfirm = false }
            )
        }
    }
}
