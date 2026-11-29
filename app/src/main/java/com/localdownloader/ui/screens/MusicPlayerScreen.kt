package com.localdownloader.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.net.toUri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Launch
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.localdownloader.media.lyrics.LyricLine
import com.localdownloader.media.lyrics.LyricsDocument
import com.localdownloader.media.lyrics.LyricsParser
import com.localdownloader.media.lyrics.LyricsResolver
import com.localdownloader.media.lyrics.LyricsTrackOption
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.localdownloader.audio.AudioPlaybackState
import com.localdownloader.audio.AudioQueueItem
import com.localdownloader.audio.PlaylistRepeatMode
import com.localdownloader.domain.models.MusicLibraryTrack
import com.localdownloader.domain.models.MusicSourceType
import com.localdownloader.media.isLikelyAudioPath
import com.localdownloader.media.readAudioTrackMetadata
import com.localdownloader.ui.components.LocalVideoThumbnail
import com.localdownloader.ui.model.MediaKind
import com.localdownloader.ui.model.buildVideoLibraryItems
import com.localdownloader.ui.model.toReadableSize
import com.localdownloader.ui.model.formatMediaDate
import com.localdownloader.ui.model.formatPlaybackTime
import com.localdownloader.ui.model.toShortTimerLabel
import com.localdownloader.viewmodel.DownloadUiState
import com.localdownloader.viewmodel.MusicSourceUiState
import com.localdownloader.viewmodel.MusicTrimUiState
import java.io.File
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicPlayerScreen(
    uiState: DownloadUiState,
    audioPlaybackState: AudioPlaybackState,
    musicSourceState: MusicSourceUiState,
    onSelectMusicSource: (MusicSourceType) -> Unit,
    onMusicFolderSelected: (Uri) -> Unit,
    onRefreshMusicSource: () -> Unit,
    onDismissMusicSourceMessage: () -> Unit,
    onPlayAudioQueue: (List<AudioQueueItem>, String?, Boolean) -> Unit,
    onToggleAudioPlayback: () -> Unit,
    onSeekAudioBy: (Long) -> Unit,
    onSeekAudioTo: (Long) -> Unit,
    onSkipToPreviousAudio: () -> Unit,
    onSkipToNextAudio: () -> Unit,
    onToggleAudioShuffle: () -> Unit,
    onCycleAudioRepeatMode: () -> Unit,
    onSetAudioSleepTimer: (Long?) -> Unit,
    onStopAudioPlayback: () -> Unit,
    onDismissAudioError: () -> Unit,
    favoriteTaskIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onRenameAudioFile: (String, String) -> Unit,
    trimUiState: MusicTrimUiState,
    onTrimAudio: (String, String, String, String, Long, Long) -> Unit,
    onDismissTrimResult: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    fileExists: (String) -> Boolean = { path -> java.io.File(path).exists() },
    isVaultUnlocked: Boolean = false,
    onOpenVault: () -> Unit = {},
) {
    val context = LocalContext.current
    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
        onMusicFolderSelected(uri)
    }
    val deviceAudioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    val deviceAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        onSelectMusicSource(MusicSourceType.DEVICE_AUDIO)
    }

    val appDownloadTracks by produceState<List<MusicLibraryTrack>>(
        initialValue = emptyList(),
        key1 = uiState.tasks,
        key2 = fileExists,
    ) {
        value = withContext(Dispatchers.IO) {
            buildVideoLibraryItems(uiState.tasks, fileExists)
                .filter { it.exists && it.mediaKind == MediaKind.AUDIO }
                .map { item ->
                    val path = item.file?.absolutePath.orEmpty()
                    val metadata = readAudioTrackMetadata(context, path)
                    MusicLibraryTrack(
                        id = item.task.id,
                        title = metadata.title ?: item.displayTitle,
                        artist = metadata.artist,
                        album = metadata.album,
                        playbackUri = path,
                        filePath = item.file?.absolutePath,
                        fileName = item.file?.name,
                        folderName = item.file?.parentFile?.name,
                        displaySize = item.displaySize,
                        sizeBytes = item.file?.length(),
                        updatedAtEpochMs = item.task.updatedAtEpochMs,
                        durationMs = metadata.durationMs,
                        sourceType = MusicSourceType.APP_DOWNLOADS,
                        sourceUrl = item.task.url,
                        appTaskId = item.task.id,
                    )
                }
        }
    }
    val vaultTracks by produceState<List<MusicLibraryTrack>>(
        initialValue = emptyList(),
        key1 = uiState.tasks,
        key2 = fileExists,
    ) {
        value = withContext(Dispatchers.IO) {
            uiState.tasks
                .filter { it.status == com.localdownloader.domain.models.DownloadStatus.COMPLETED && it.isInVault }
                .sortedByDescending { it.updatedAtEpochMs }
                .map { task ->
                    val file = task.outputPath?.let(::File)
                    val fileExistsVal = task.outputPath?.let(fileExists) == true
                    val resolvedSize = file
                        ?.takeIf { fileExistsVal }
                        ?.length()
                        ?.toReadableSize()
                        .orEmpty()
                    val displayTitle = task.title.ifBlank { file?.nameWithoutExtension ?: file?.name ?: "Saved media" }
                    val path = file?.absolutePath.orEmpty()
                    val metadata = readAudioTrackMetadata(context, path)
                    MusicLibraryTrack(
                        id = task.id,
                        title = metadata.title ?: displayTitle,
                        artist = metadata.artist,
                        album = metadata.album,
                        playbackUri = path,
                        filePath = file?.absolutePath,
                        fileName = file?.name,
                        folderName = file?.parentFile?.name,
                        displaySize = resolvedSize,
                        sizeBytes = file?.length(),
                        updatedAtEpochMs = task.updatedAtEpochMs,
                        durationMs = metadata.durationMs,
                        sourceType = MusicSourceType.PRIVATE_VAULT,
                        sourceUrl = task.url,
                        appTaskId = task.id,
                    )
                }
                .filter { it.playbackUri.isNotBlank() && isLikelyAudioPath(it.fileName) }
        }
    }
    val isPlayingFromVault = remember(audioPlaybackState.queue, uiState.tasks) {
        audioPlaybackState.queue.isNotEmpty() && audioPlaybackState.queue.all { queueItem ->
            uiState.tasks.firstOrNull { it.id == queueItem.taskId }?.isInVault == true ||
                queueItem.filePath.contains("/vault/")
        }
    }
    val audioItems = remember(
        isPlayingFromVault,
        vaultTracks,
        musicSourceState.sourceType,
        appDownloadTracks,
        musicSourceState.externalTracks,
        isVaultUnlocked,
    ) {
        if (isPlayingFromVault) {
            if (isVaultUnlocked) vaultTracks else emptyList()
        } else {
            when (musicSourceState.sourceType) {
                MusicSourceType.APP_DOWNLOADS -> appDownloadTracks
                MusicSourceType.DEVICE_AUDIO,
                MusicSourceType.SELECTED_FOLDER -> musicSourceState.externalTracks
                MusicSourceType.PRIVATE_VAULT -> if (isVaultUnlocked) vaultTracks else emptyList()
            }
        }
    }
    val audioQueueItems = remember(audioItems) { audioItems.toAudioQueueItems() }
    val currentItem = audioItems.firstOrNull { it.id == audioPlaybackState.currentTaskId }
        ?: audioItems.firstOrNull()

    var isScrubbing by remember(audioPlaybackState.currentTaskId) { mutableStateOf(false) }
    var scrubPositionMs by remember(audioPlaybackState.currentTaskId) {
        mutableFloatStateOf(audioPlaybackState.positionMs.toFloat())
    }
    var activeSheet by remember { mutableStateOf<PlayerSheet?>(null) }
    var loopStartMs by remember(audioPlaybackState.currentTaskId) { mutableStateOf<Long?>(null) }
    var loopEndMs by remember(audioPlaybackState.currentTaskId) { mutableStateOf<Long?>(null) }
    LaunchedEffect(
        audioPlaybackState.currentTaskId,
        audioPlaybackState.positionMs,
        audioPlaybackState.durationMs,
        isScrubbing,
    ) {
        if (!isScrubbing) {
            scrubPositionMs = audioPlaybackState.positionMs.toFloat()
        }
    }

    LaunchedEffect(loopStartMs, loopEndMs, audioPlaybackState.positionMs, audioPlaybackState.isPlaying) {
        val startMs = loopStartMs
        val endMs = loopEndMs
        if (audioPlaybackState.isPlaying && startMs != null && endMs != null && audioPlaybackState.positionMs >= endMs) {
            onSeekAudioTo(startMs)
        }
    }

    val queueItemsForSelectedSource = remember(audioPlaybackState.queue, audioItems) {
        val byTaskId = audioItems.associateBy { it.id }
        audioPlaybackState.queue.mapNotNull { queueItem -> byTaskId[queueItem.taskId] }
    }
    val isPlaybackQueueForSelectedSource = audioPlaybackState.queue.isEmpty() ||
        queueItemsForSelectedSource.isNotEmpty()
    val queueDisplayItems = remember(audioPlaybackState.queue, audioItems) {
        if (audioPlaybackState.queue.isEmpty()) {
            audioItems
        } else {
            queueItemsForSelectedSource.ifEmpty { audioItems }
        }
    }
    val queueDisplayAudioItems = remember(queueDisplayItems) { queueDisplayItems.toAudioQueueItems() }

    val matchingTask = remember(currentItem, uiState.tasks) {
        currentItem?.let { item ->
            uiState.tasks.firstOrNull { it.id == item.appTaskId || it.id == item.id }
        }
    }
    val explicitSubtitlePaths = remember(matchingTask) {
        matchingTask?.subtitlePaths.orEmpty()
    }

    var discoveredLyricsTracks by remember(currentItem?.id) { mutableStateOf<List<LyricsTrackOption>>(emptyList()) }
    var selectedLyricsTrackId by remember(currentItem?.id) { mutableStateOf<String?>(null) }
    var customLyricsUri by remember(currentItem?.id) { mutableStateOf<Uri?>(null) }
    var lyricsDoc by remember(currentItem?.id, selectedLyricsTrackId, customLyricsUri) { mutableStateOf<LyricsDocument?>(null) }
    var isLyricsLoading by remember { mutableStateOf(false) }
    var lyricsSyncOffsetMs by remember(currentItem?.id) { mutableLongStateOf(0L) }

    LaunchedEffect(currentItem?.id, explicitSubtitlePaths) {
        val current = currentItem ?: return@LaunchedEffect
        val tracks = withContext(Dispatchers.IO) {
            LyricsResolver.discoverLyricsTracks(current, explicitSubtitlePaths)
        }
        discoveredLyricsTracks = tracks
        if (customLyricsUri == null && (selectedLyricsTrackId == null || tracks.none { it.id == selectedLyricsTrackId })) {
            selectedLyricsTrackId = tracks.firstOrNull()?.id
        }
    }

    LaunchedEffect(currentItem?.id, selectedLyricsTrackId, customLyricsUri) {
        val targetPath = when {
            customLyricsUri != null -> customLyricsUri.toString()
            selectedLyricsTrackId != null -> discoveredLyricsTracks.firstOrNull { it.id == selectedLyricsTrackId }?.filePath
            else -> null
        }
        if (targetPath != null) {
            isLyricsLoading = true
            lyricsDoc = withContext(Dispatchers.IO) {
                LyricsResolver.loadLyrics(context, targetPath)
            }
            isLyricsLoading = false
        } else {
            lyricsDoc = null
        }
    }

    val effectiveLyricsPosition = (audioPlaybackState.positionMs + lyricsSyncOffsetMs).coerceAtLeast(0L)
    val activeLyricIndex = remember(lyricsDoc, effectiveLyricsPosition) {
        lyricsDoc?.getActiveIndex(effectiveLyricsPosition) ?: -1
    }

    if (activeSheet == PlayerSheet.Source) {
        MusicSourceSheet(
            musicSourceState = musicSourceState,
            appTrackCount = appDownloadTracks.size,
            onSelectSource = { sourceType ->
                when (sourceType) {
                    MusicSourceType.APP_DOWNLOADS -> onSelectMusicSource(sourceType)
                    MusicSourceType.DEVICE_AUDIO -> {
                        if (musicSourceState.devicePermissionGranted) {
                            onSelectMusicSource(sourceType)
                        } else {
                            deviceAudioPermissionLauncher.launch(deviceAudioPermission)
                        }
                    }
                    MusicSourceType.SELECTED_FOLDER -> {
                        if (musicSourceState.folderUri.isNullOrBlank()) {
                            folderPicker.launch(null)
                        } else {
                            onSelectMusicSource(sourceType)
                        }
                    }
                    MusicSourceType.PRIVATE_VAULT -> {
                        if (isVaultUnlocked) {
                            onSelectMusicSource(sourceType)
                        } else {
                            onOpenVault()
                        }
                    }
                }
            },
            onPickFolder = { folderPicker.launch(null) },
            onRefresh = onRefreshMusicSource,
            onDismissMessage = onDismissMusicSourceMessage,
            onDismiss = { activeSheet = null },
        )
    }

    if (activeSheet != null && currentItem != null) {
        when (activeSheet) {
            PlayerSheet.Source -> Unit
            PlayerSheet.More -> PlayerOptionsSheet(
                item = currentItem,
                audioPlaybackState = audioPlaybackState,
                onDismiss = { activeSheet = null },
                onShowDetails = { activeSheet = PlayerSheet.Details },
                onRename = { activeSheet = PlayerSheet.Rename },
                onTrim = { activeSheet = PlayerSheet.Trim },
                onSleepTimer = { activeSheet = PlayerSheet.SleepTimer },
                onShare = {
                    shareAudioTrack(context, currentItem)
                    activeSheet = null
                },
                onSetAs = { activeSheet = PlayerSheet.SetAs },
                onStopPlayback = {
                    onStopAudioPlayback()
                    activeSheet = null
                },
            )
            PlayerSheet.Lyrics -> {
                LyricsSheet(
                    item = currentItem,
                    discoveredTracks = discoveredLyricsTracks,
                    selectedTrackId = selectedLyricsTrackId,
                    onSelectTrackId = {
                        customLyricsUri = null
                        selectedLyricsTrackId = it
                    },
                    lyricsDoc = lyricsDoc,
                    isLoading = isLyricsLoading,
                    syncOffsetMs = lyricsSyncOffsetMs,
                    onUpdateSyncOffsetMs = { lyricsSyncOffsetMs = it },
                    onImportLyricsUri = {
                        customLyricsUri = it
                        selectedLyricsTrackId = null
                    },
                    currentPositionMs = audioPlaybackState.positionMs,
                    isPlaying = audioPlaybackState.isPlaying,
                    onSeekAudioTo = onSeekAudioTo,
                    onDismiss = { activeSheet = null },
                )
            }
            PlayerSheet.Queue -> PlayingQueueSheet(
                audioItems = queueDisplayItems,
                audioPlaybackState = audioPlaybackState,
                onPlayTrack = { item ->
                    onPlayAudioQueue(queueDisplayAudioItems, item.id, audioPlaybackState.shuffleEnabled)
                    activeSheet = null
                },
                onDismiss = { activeSheet = null },
            )
            PlayerSheet.AudioTools -> AudioToolsSheet(
                audioPlaybackState = audioPlaybackState,
                loopStartMs = loopStartMs,
                loopEndMs = loopEndMs,
                onSetLoopStart = { loopStartMs = audioPlaybackState.positionMs },
                onSetLoopEnd = {
                    audioPlaybackState.positionMs
                        .takeIf { position -> loopStartMs?.let { position > it + 1_000L } == true }
                        ?.let { loopEndMs = it }
                },
                onClearLoop = {
                    loopStartMs = null
                    loopEndMs = null
                },
                onDismiss = { activeSheet = null },
            )
            PlayerSheet.Details -> TrackDetailsSheet(
                item = currentItem,
                audioPlaybackState = audioPlaybackState,
                isFavorite = currentItem.appTaskId?.let { it in favoriteTaskIds } == true,
                onDismiss = { activeSheet = null },
            )
            PlayerSheet.Rename -> RenameTrackSheet(
                item = currentItem,
                onRename = { newName ->
                    currentItem.appTaskId?.let { onRenameAudioFile(it, newName) }
                    activeSheet = null
                },
                onDismiss = { activeSheet = null },
            )
            PlayerSheet.Trim -> TrimTrackSheet(
                item = currentItem,
                audioPlaybackState = audioPlaybackState,
                trimUiState = trimUiState,
                onTrim = { startMs, endMs ->
                    currentItem.trimSourceLocation()?.let { sourcePath ->
                        onTrimAudio(
                            currentItem.appTaskId ?: currentItem.id,
                            currentItem.title,
                            currentItem.sourceUrl,
                            sourcePath,
                            startMs,
                            endMs,
                        )
                    }
                },
                onDismissResult = onDismissTrimResult,
                onDismiss = {
                    onDismissTrimResult()
                    activeSheet = null
                },
            )
            PlayerSheet.SleepTimer -> SleepTimerSheet(
                sleepTimerRemainingMs = audioPlaybackState.sleepTimerRemainingMs,
                onSetSleepTimer = { durationMs ->
                    onSetAudioSleepTimer(durationMs)
                    activeSheet = null
                },
                onDismiss = { activeSheet = null },
            )
            PlayerSheet.SetAs -> SetAsSheet(
                item = currentItem,
                onShare = {
                    shareAudioTrack(context, currentItem)
                    activeSheet = null
                },
                onOpenSoundSettings = {
                    openSoundSettings(context)
                    activeSheet = null
                },
                onDismiss = { activeSheet = null },
            )
            null -> Unit
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050709)),
    ) {
        currentItem?.let { item ->
            LocalVideoThumbnail(
                filePath = item.playbackUri,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(48.dp),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.54f),
                            Color(0xCC050709),
                            Color(0xFF050709),
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.26f),
                            Color.Transparent,
                        ),
                        radius = 900f,
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (audioItems.isEmpty()) {
                EmptyMusicState(
                    musicSourceState = musicSourceState,
                    onOpenSourcePicker = { activeSheet = PlayerSheet.Source },
                    onBack = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                )
                return@Column
            }

            NowPlayingDeck(
                item = currentItem,
                trackCount = audioItems.size,
                sourceLabel = if (isPlayingFromVault) "Private Vault" else musicSourceState.sourceType.label,
                audioPlaybackState = audioPlaybackState,
                accentColor = MaterialTheme.colorScheme.primary,
                scrubPositionMs = scrubPositionMs,
                loopStartMs = loopStartMs,
                loopEndMs = loopEndMs,
                onScrubbingChanged = { isScrubbing = it },
                onScrubPositionChanged = { scrubPositionMs = it },
                onSeekAudioTo = onSeekAudioTo,
                onToggleAudioPlayback = {
                    if (audioPlaybackState.hasQueue && isPlaybackQueueForSelectedSource) {
                        onToggleAudioPlayback()
                    } else {
                        onPlayAudioQueue(audioQueueItems, currentItem?.id, false)
                    }
                },
                onSkipToPreviousAudio = onSkipToPreviousAudio,
                onSkipToNextAudio = onSkipToNextAudio,
                onToggleAudioShuffle = {
                    if (audioPlaybackState.hasQueue && isPlaybackQueueForSelectedSource) {
                        onToggleAudioShuffle()
                    } else {
                        onPlayAudioQueue(audioQueueItems, null, true)
                    }
                },
                onCycleAudioRepeatMode = onCycleAudioRepeatMode,
                isFavorite = currentItem?.appTaskId?.let { it in favoriteTaskIds } == true,
                isAbLoopActive = loopStartMs != null && loopEndMs != null,
                onToggleFavorite = {
                    currentItem?.appTaskId?.let(onToggleFavorite)
                },
                onShare = {
                    currentItem?.let { shareAudioTrack(context, it) }
                },
                onSetAbLoopPoint = {
                    if (loopStartMs == null) {
                        loopStartMs = audioPlaybackState.positionMs
                    } else if (loopEndMs == null && audioPlaybackState.positionMs > loopStartMs.orEmptyMs() + 1_000L) {
                        loopEndMs = audioPlaybackState.positionMs
                    } else {
                        loopStartMs = null
                        loopEndMs = null
                    }
                },
                onOpenAudioTools = { activeSheet = PlayerSheet.AudioTools },
                onOpenLyrics = { activeSheet = PlayerSheet.Lyrics },
                onOpenQueue = { activeSheet = PlayerSheet.Queue },
                onOpenSourcePicker = { activeSheet = PlayerSheet.Source },
                onOptions = { activeSheet = PlayerSheet.More },
                onBack = onBack,
                onDismissAudioError = onDismissAudioError,
                lyricsDoc = lyricsDoc,
                activeLyricIndex = activeLyricIndex,
                lyricsSyncOffsetMs = lyricsSyncOffsetMs,
                isLyricsLoading = isLyricsLoading,
                showSourcePicker = !isPlayingFromVault,
            )

            QueueSection(
                audioItems = queueDisplayItems,
                audioPlaybackState = audioPlaybackState,
                onPlayTrack = { item ->
                    onPlayAudioQueue(queueDisplayAudioItems, item.id, audioPlaybackState.shuffleEnabled)
                },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun NowPlayingDeck(
    item: MusicLibraryTrack?,
    trackCount: Int,
    sourceLabel: String,
    audioPlaybackState: AudioPlaybackState,
    accentColor: Color,
    scrubPositionMs: Float,
    loopStartMs: Long?,
    loopEndMs: Long?,
    onScrubbingChanged: (Boolean) -> Unit,
    onScrubPositionChanged: (Float) -> Unit,
    onSeekAudioTo: (Long) -> Unit,
    onToggleAudioPlayback: () -> Unit,
    onSkipToPreviousAudio: () -> Unit,
    onSkipToNextAudio: () -> Unit,
    onToggleAudioShuffle: () -> Unit,
    onCycleAudioRepeatMode: () -> Unit,
    isFavorite: Boolean,
    isAbLoopActive: Boolean,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onSetAbLoopPoint: () -> Unit,
    onOpenAudioTools: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenSourcePicker: () -> Unit,
    onOptions: () -> Unit,
    onBack: () -> Unit,
    onDismissAudioError: () -> Unit,
    lyricsDoc: LyricsDocument?,
    activeLyricIndex: Int,
    lyricsSyncOffsetMs: Long,
    isLyricsLoading: Boolean,
    showSourcePicker: Boolean = true,
) {
    val title = item?.title ?: "Music player"
    val artist = item?.artist?.ifBlank { null }
        ?: item?.folderName?.ifBlank { null }
        ?: item?.sourceLabel
        ?: "Audio library"
    val trackLabel = audioPlaybackState.currentTaskId
        ?.takeIf { item?.id == it }
        ?.let {
            "Track ${audioPlaybackState.currentTrackNumber}/${audioPlaybackState.queueCount.coerceAtLeast(trackCount)}"
        } ?: "$trackCount tracks"

    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        color = Color.Transparent,
        tonalElevation = 8.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xDB070B0B)),
        ) {
            item?.let {
                LocalVideoThumbnail(
                    filePath = it.playbackUri,
                    contentDescription = null,
                    modifier = Modifier
                        .matchParentSize()
                        .blur(34.dp),
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                accentColor.copy(alpha = 0.30f),
                                Color(0xE8070B0B),
                                Color(0xF7070808),
                            ),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color.White.copy(alpha = 0.12f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.44f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close music player",
                            tint = Color.White,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share current track",
                            tint = Color.White,
                        )
                    }
                }

                VinylArtwork(
                    item = item,
                    isPlaying = audioPlaybackState.isPlaying,
                    accentColor = accentColor,
                    modifier = Modifier
                        .fillMaxWidth(0.74f)
                        .aspectRatio(1f),
                )

                Text(
                    text = trackLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.68f),
                )
                if (showSourcePicker) {
                    TextButton(onClick = onOpenSourcePicker) {
                        Icon(
                            imageVector = Icons.Outlined.QueueMusic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Source: $sourceLabel")
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QueueMusic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = Color.White.copy(alpha = 0.68f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Source: $sourceLabel",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.68f),
                        )
                    }
                }

                PlayerUtilityRow(
                    repeatMode = audioPlaybackState.repeatMode,
                    accentColor = accentColor,
                    isFavorite = isFavorite,
                    isAbLoopActive = isAbLoopActive,
                    onShuffle = onToggleAudioShuffle,
                    onRepeat = onCycleAudioRepeatMode,
                    onFavorite = onToggleFavorite,
                    onAbLoop = onSetAbLoopPoint,
                    onAudioTools = onOpenAudioTools,
                    onOptions = onOptions,
                )

                if (!audioPlaybackState.errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = audioPlaybackState.errorMessage,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            IconButton(onClick = onDismissAudioError) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Dismiss error",
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }
                }

                PremiumProgressSlider(
                    positionMs = scrubPositionMs,
                    durationMs = audioPlaybackState.durationMs,
                    accentColor = accentColor,
                    loopStartMs = loopStartMs,
                    loopEndMs = loopEndMs,
                    onPositionChanged = { updated ->
                        onScrubbingChanged(true)
                        onScrubPositionChanged(updated)
                    },
                    onPositionChangeFinished = { targetPositionMs ->
                        onScrubbingChanged(false)
                        onScrubPositionChanged(targetPositionMs)
                        onSeekAudioTo(targetPositionMs.toLong())
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatPlaybackTime(scrubPositionMs.toLong()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                    Text(
                        text = formatPlaybackTime(audioPlaybackState.durationMs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerIconButton(
                        icon = Icons.Outlined.Shuffle,
                        contentDescription = "Shuffle",
                        selected = audioPlaybackState.shuffleEnabled,
                        accentColor = accentColor,
                        onClick = onToggleAudioShuffle,
                    )
                    PlayerIconButton(
                        icon = Icons.Outlined.SkipPrevious,
                        contentDescription = "Previous",
                        accentColor = accentColor,
                        onClick = onSkipToPreviousAudio,
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color.White.copy(alpha = 0.92f)),
                        modifier = Modifier.size(82.dp),
                    ) {
                        IconButton(onClick = onToggleAudioPlayback, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = if (audioPlaybackState.isPlaying) {
                                    Icons.Outlined.PauseCircle
                                } else {
                                    Icons.Outlined.PlayCircle
                                },
                                contentDescription = if (audioPlaybackState.isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(52.dp),
                            )
                        }
                    }
                    PlayerIconButton(
                        icon = Icons.Outlined.SkipNext,
                        contentDescription = "Next",
                        accentColor = accentColor,
                        onClick = onSkipToNextAudio,
                    )
                    PlayerIconButton(
                        icon = repeatModeIcon(audioPlaybackState.repeatMode),
                        contentDescription = repeatModeLabel(audioPlaybackState.repeatMode),
                        selected = audioPlaybackState.repeatMode != PlaylistRepeatMode.OFF,
                        accentColor = accentColor,
                        onClick = onCycleAudioRepeatMode,
                    )
                }

                DockedLyricsCard(
                    lyricsDoc = lyricsDoc,
                    activeLyricIndex = activeLyricIndex,
                    syncOffsetMs = lyricsSyncOffsetMs,
                    isLoading = isLyricsLoading,
                    accentColor = accentColor,
                    onSeekAudioTo = onSeekAudioTo,
                    onOpenLyrics = onOpenLyrics,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FooterAction(
                        icon = Icons.Outlined.GraphicEq,
                        label = "Lyrics",
                        onClick = onOpenLyrics,
                    )
                    FooterAction(
                        icon = Icons.Outlined.QueueMusic,
                        label = "Playing queue",
                        onClick = onOpenQueue,
                    )
                }
            }
        }
    }
}

@Composable
private fun VinylArtwork(
    item: MusicLibraryTrack?,
    isPlaying: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val recordRotation = remember { Animatable(0f) }
    val tonearmProgress by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = LinearEasing),
        label = "tonearmProgress",
    )

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                recordRotation.animateTo(
                    targetValue = recordRotation.value + 360f,
                    animationSpec = tween(durationMillis = 9000, easing = LinearEasing),
                )
                recordRotation.snapTo(recordRotation.value % 360f)
            }
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height * 0.56f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.22f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = radius * 1.15f,
                ),
                radius = radius * 1.05f,
                center = center,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize(0.88f)
                .align(Alignment.BottomCenter)
                .rotate(recordRotation.value),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(Color(0xFF111414), radius = radius, center = center)
                drawCircle(Color(0xFF050505), radius = radius * 0.88f, center = center)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.22f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.58f),
                        ),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius * 0.88f,
                    center = center,
                )
                repeat(8) { index ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.038f),
                        radius = radius * (0.3f + index * 0.07f),
                        center = center,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                drawCircle(Color(0xFF1D2020), radius = radius * 0.2f, center = center)
            }

            LocalVideoThumbnail(
                filePath = item?.playbackUri,
                contentDescription = item?.title,
                modifier = Modifier
                    .fillMaxWidth(0.52f)
                    .aspectRatio(1f)
                    .border(2.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    .clip(CircleShape),
                fallbackContent = {
                    DefaultRecordArtwork(
                        accentColor = accentColor,
                        contentDescription = item?.title,
                    )
                },
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val base = Offset(size.width * 0.80f, size.height * 0.13f)
            fun lerp(start: Float, end: Float): Float = start + (end - start) * tonearmProgress

            val elbow = Offset(
                x = lerp(size.width * 0.90f, size.width * 0.72f),
                y = lerp(size.height * 0.31f, size.height * 0.29f),
            )
            val needle = Offset(
                x = lerp(size.width * 0.91f, size.width * 0.68f),
                y = lerp(size.height * 0.54f, size.height * 0.39f),
            )
            val cartridgeEnd = Offset(
                x = needle.x + size.width * 0.052f,
                y = needle.y + size.height * 0.032f,
            )
            drawCircle(Color.White.copy(alpha = 0.86f), radius = radius * 0.074f, center = base)
            drawCircle(Color(0xFF6D6F73), radius = radius * 0.044f, center = base)
            drawLine(
                color = Color.White.copy(alpha = 0.82f),
                start = base,
                end = elbow,
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color.White.copy(alpha = 0.82f),
                start = elbow,
                end = needle,
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFFE8EAEE),
                start = needle,
                end = cartridgeEnd,
                strokeWidth = 9.dp.toPx(),
                cap = StrokeCap.Square,
            )
            drawLine(
                color = Color.White.copy(alpha = 0.62f),
                start = cartridgeEnd,
                end = Offset(cartridgeEnd.x + size.width * 0.014f, cartridgeEnd.y + size.height * 0.016f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun DefaultRecordArtwork(
    accentColor: Color,
    contentDescription: String?,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.18f),
                        accentColor.copy(alpha = 0.34f),
                        Color(0xFF241E2F),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = Color.White.copy(alpha = 0.18f),
                radius = radius * 0.96f,
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.18f),
                radius = radius * 0.30f,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.12f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.34f)),
            modifier = Modifier.size(58.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Outlined.MusicNote,
                    contentDescription = contentDescription,
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(34.dp),
                )
            }
        }
    }
}

@Composable
private fun PlayerUtilityRow(
    repeatMode: PlaylistRepeatMode,
    accentColor: Color,
    isFavorite: Boolean,
    isAbLoopActive: Boolean,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onFavorite: () -> Unit,
    onAbLoop: () -> Unit,
    onAudioTools: () -> Unit,
    onOptions: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerIconButton(
            icon = Icons.Outlined.GraphicEq,
            contentDescription = "Equalizer",
            accentColor = accentColor,
            onClick = onAudioTools,
        )
        UtilityTextButton(
            label = "A-B",
            selected = isAbLoopActive,
            accentColor = accentColor,
            onClick = onAbLoop,
        )
        PlayerIconButton(
            icon = repeatModeIcon(repeatMode),
            contentDescription = repeatModeLabel(repeatMode),
            selected = repeatMode != PlaylistRepeatMode.OFF,
            accentColor = accentColor,
            onClick = onRepeat,
        )
        PlayerIconButton(
            icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
            selected = isFavorite,
            accentColor = accentColor,
            onClick = onFavorite,
        )
        PlayerIconButton(
            icon = Icons.Default.MoreVert,
            contentDescription = "More playback options",
            accentColor = accentColor,
            onClick = onOptions,
        )
    }
}

@Composable
private fun PremiumProgressSlider(
    positionMs: Float,
    durationMs: Long,
    accentColor: Color,
    loopStartMs: Long?,
    loopEndMs: Long?,
    onPositionChanged: (Float) -> Unit,
    onPositionChangeFinished: (Float) -> Unit,
) {
    val durationRange = durationMs.toFloat().coerceAtLeast(1f)
    val clampedPosition = positionMs.coerceIn(0f, durationRange)
    var latestSeekPosition by remember(durationMs) { mutableFloatStateOf(clampedPosition) }
    val progress = clampedPosition / durationRange

    LaunchedEffect(clampedPosition) {
        latestSeekPosition = clampedPosition
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerY = size.height / 2f
            val sidePadding = 4.dp.toPx()
            val startX = sidePadding
            val endX = size.width - sidePadding
            val activeEndX = startX + (endX - startX) * progress
            val loopStartProgress = loopStartMs
                ?.takeIf { durationMs > 0L }
                ?.let { it.toFloat().coerceIn(0f, durationRange) / durationRange }
            val loopEndProgress = loopEndMs
                ?.takeIf { durationMs > 0L }
                ?.let { it.toFloat().coerceIn(0f, durationRange) / durationRange }

            drawLine(
                color = Color.White.copy(alpha = 0.20f),
                start = Offset(startX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round,
            )
            if (loopStartProgress != null && loopEndProgress != null && loopEndProgress > loopStartProgress) {
                val loopStartX = startX + (endX - startX) * loopStartProgress
                val loopEndX = startX + (endX - startX) * loopEndProgress
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.34f),
                            accentColor.copy(alpha = 0.92f),
                            accentColor.copy(alpha = 0.34f),
                        ),
                        startX = loopStartX,
                        endX = loopEndX,
                    ),
                    start = Offset(loopStartX, centerY),
                    end = Offset(loopEndX, centerY),
                    strokeWidth = 14.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        accentColor.copy(alpha = 0.78f),
                        accentColor,
                    ),
                    startX = startX,
                    endX = activeEndX.coerceAtLeast(startX + 1f),
                ),
                start = Offset(startX, centerY),
                end = Offset(activeEndX, centerY),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.24f),
                radius = 8.dp.toPx(),
                center = Offset(activeEndX, centerY),
            )
            drawCircle(
                color = accentColor,
                radius = 4.dp.toPx(),
                center = Offset(activeEndX, centerY),
            )
            listOf(loopStartProgress, loopEndProgress).forEachIndexed { index, markerProgress ->
                if (markerProgress != null) {
                    val markerX = startX + (endX - startX) * markerProgress
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.48f),
                        radius = 8.dp.toPx(),
                        center = Offset(markerX, centerY),
                    )
                    drawCircle(
                        color = accentColor,
                        radius = 5.dp.toPx(),
                        center = Offset(markerX, centerY),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = if (index == 0) 0.86f else 0.66f),
                        radius = 2.dp.toPx(),
                        center = Offset(markerX, centerY),
                    )
                }
            }
        }

        Slider(
            value = clampedPosition,
            onValueChange = { updated ->
                latestSeekPosition = updated
                onPositionChanged(updated)
            },
            onValueChangeFinished = {
                onPositionChangeFinished(latestSeekPosition)
            },
            valueRange = 0f..durationRange,
            enabled = durationMs > 0L,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0f),
        )
    }
}

@Composable
private fun PlayerIconButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean = false,
    accentColor: Color = Color(0xFF56A9FF),
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(46.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) accentColor else Color.White,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun UtilityTextButton(
    label: String,
    selected: Boolean = false,
    accentColor: Color = Color(0xFF56A9FF),
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) accentColor else Color.White,
        )
    }
}

@Composable
private fun FooterAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MusicSourceSheet(
    musicSourceState: MusicSourceUiState,
    appTrackCount: Int,
    onSelectSource: (MusicSourceType) -> Unit,
    onPickFolder: () -> Unit,
    onRefresh: () -> Unit,
    onDismissMessage: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Audio source",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Choose where the music player builds its queue from.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
            PlayerOptionRow(
                icon = Icons.Outlined.QueueMusic,
                title = sourceOptionTitle(
                    sourceType = MusicSourceType.APP_DOWNLOADS,
                    selectedSourceType = musicSourceState.sourceType,
                ),
                subtitle = "$appTrackCount audio downloads tracked by the app.",
                onClick = { onSelectSource(MusicSourceType.APP_DOWNLOADS) },
            )
            PlayerOptionRow(
                icon = Icons.Outlined.MusicNote,
                title = sourceOptionTitle(
                    sourceType = MusicSourceType.DEVICE_AUDIO,
                    selectedSourceType = musicSourceState.sourceType,
                ),
                subtitle = if (musicSourceState.devicePermissionGranted) {
                    "${musicSourceState.externalTracks.size} device tracks available."
                } else {
                    "Requires audio permission to read your device music library."
                },
                onClick = { onSelectSource(MusicSourceType.DEVICE_AUDIO) },
            )
            PlayerOptionRow(
                icon = Icons.Outlined.GraphicEq,
                title = sourceOptionTitle(
                    sourceType = MusicSourceType.SELECTED_FOLDER,
                    selectedSourceType = musicSourceState.sourceType,
                ),
                subtitle = musicSourceState.folderLabel?.let { label ->
                    "$label folder, ${musicSourceState.externalTracks.size} tracks loaded."
                } ?: "Pick one folder and keep its access for later.",
                onClick = { onSelectSource(MusicSourceType.SELECTED_FOLDER) },
            )
            OutlinedButton(
                onClick = onPickFolder,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (musicSourceState.folderUri.isNullOrBlank()) "Pick music folder" else "Change music folder")
            }
            if (musicSourceState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            musicSourceState.message?.let { message ->
                SourceMessage(
                    message = message,
                    color = MaterialTheme.colorScheme.primary,
                    onDismiss = onDismissMessage,
                )
            }
            musicSourceState.errorMessage?.let { message ->
                SourceMessage(
                    message = message,
                    color = MaterialTheme.colorScheme.error,
                    onDismiss = onDismissMessage,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onRefresh) {
                    Text("Refresh")
                }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SourceMessage(
    message: String,
    color: Color,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onDismiss) {
            Text("Dismiss")
        }
    }
}

private fun sourceOptionTitle(
    sourceType: MusicSourceType,
    selectedSourceType: MusicSourceType,
): String {
    return if (sourceType == selectedSourceType) {
        "${sourceType.label} - selected"
    } else {
        sourceType.label
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerOptionsSheet(
    item: MusicLibraryTrack,
    audioPlaybackState: AudioPlaybackState,
    onDismiss: () -> Unit,
    onShowDetails: () -> Unit,
    onRename: () -> Unit,
    onTrim: () -> Unit,
    onSleepTimer: () -> Unit,
    onShare: () -> Unit,
    onSetAs: () -> Unit,
    onStopPlayback: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LocalVideoThumbnail(
                    filePath = item.playbackUri,
                    contentDescription = item.title,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.artist?.ifBlank { null }
                            ?: item.folderName?.ifBlank { null }
                            ?: item.sourceLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

            PlayerOptionRow(
                icon = Icons.Outlined.Info,
                title = "Details",
                subtitle = "View file, source, download time, and playback details.",
                onClick = onShowDetails,
            )
            if (item.canRename) {
                PlayerOptionRow(
                    icon = Icons.Outlined.Edit,
                    title = "Rename",
                    subtitle = "Rename the audio file in the app and file manager.",
                    onClick = onRename,
                )
            }
            if (item.canTrim) {
                PlayerOptionRow(
                    icon = Icons.Outlined.GraphicEq,
                    title = "Trim audio",
                    subtitle = "Export a selected part as a new audio file.",
                    onClick = onTrim,
                )
            }
            PlayerOptionRow(
                icon = Icons.Outlined.AccessTime,
                title = "Sleep timer",
                subtitle = audioPlaybackState.sleepTimerRemainingMs?.let {
                    "Current timer: ${it.toShortTimerLabel()} remaining."
                } ?: "Set a custom timer or turn it off.",
                onClick = onSleepTimer,
            )
            PlayerOptionRow(
                icon = Icons.Outlined.Share,
                title = "Share",
                subtitle = "Send this audio file to another app.",
                onClick = onShare,
            )
            PlayerOptionRow(
                icon = Icons.Outlined.Alarm,
                title = "Set as",
                subtitle = "Use this audio with ringtone or alarm tools.",
                onClick = onSetAs,
            )
            PlayerOptionRow(
                icon = Icons.Outlined.PauseCircle,
                title = "Stop playback",
                subtitle = "Clear the queue and stop the music session.",
                onClick = onStopPlayback,
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DockedLyricsCard(
    lyricsDoc: LyricsDocument?,
    activeLyricIndex: Int,
    syncOffsetMs: Long,
    isLoading: Boolean,
    accentColor: Color,
    onSeekAudioTo: (Long) -> Unit,
    onOpenLyrics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        color = Color.White.copy(alpha = 0.07f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Lyrics",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    if (lyricsDoc?.isSynced == true) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accentColor.copy(alpha = 0.22f),
                        ) {
                            Text(
                                text = "Synced",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenLyrics)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "Full View",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.75f),
                        fontWeight = FontWeight.Medium,
                    )
                    Icon(
                        imageVector = Icons.Outlined.Launch,
                        contentDescription = "Expand lyrics",
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = accentColor,
                            strokeWidth = 2.dp,
                        )
                    }
                }
                lyricsDoc == null || lyricsDoc.isEmpty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenLyrics)
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "No synced lyrics available",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.60f),
                        )
                        Text(
                            text = "Tap to import or view full sheet",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                lyricsDoc.isSynced -> {
                    val window = lyricsDoc.getLyricWindow(centerIndex = activeLyricIndex, radius = 3)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        window.forEach { windowItem ->
                            val isCurrent = windowItem.relativeOffset == 0
                            val alpha = when (abs(windowItem.relativeOffset)) {
                                0 -> 1.0f
                                1 -> 0.60f
                                2 -> 0.38f
                                3 -> 0.20f
                                else -> 0.15f
                            }
                            val line = windowItem.line
                            val lineText = line?.text?.ifBlank { "♪  ♪  ♪" } ?: " "

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isCurrent) accentColor.copy(alpha = 0.26f)
                                        else Color.Transparent
                                    )
                                    .then(
                                        if (line != null) {
                                            Modifier.clickable {
                                                val target = (line.startTimeMs - syncOffsetMs).coerceAtLeast(0L)
                                                onSeekAudioTo(target)
                                            }
                                        } else Modifier
                                    )
                                    .padding(horizontal = 10.dp, vertical = if (isCurrent) 6.dp else 3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = lineText,
                                    style = if (isCurrent) {
                                        MaterialTheme.typography.titleMedium
                                    } else if (abs(windowItem.relativeOffset) == 1) {
                                        MaterialTheme.typography.bodyMedium
                                    } else {
                                        MaterialTheme.typography.bodySmall
                                    },
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCurrent) Color.White else Color.White.copy(alpha = alpha),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.alpha(if (isCurrent) 1.0f else alpha),
                                )
                            }
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenLyrics)
                            .padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        lyricsDoc.lines.take(5).forEach { line ->
                            Text(
                                text = line.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.70f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "Tap for full lyrics",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LyricsSheet(
    item: MusicLibraryTrack,
    discoveredTracks: List<LyricsTrackOption>,
    selectedTrackId: String?,
    onSelectTrackId: (String) -> Unit,
    lyricsDoc: LyricsDocument?,
    isLoading: Boolean,
    syncOffsetMs: Long,
    onUpdateSyncOffsetMs: (Long) -> Unit,
    onImportLyricsUri: (Uri) -> Unit,
    currentPositionMs: Long,
    isPlaying: Boolean,
    onSeekAudioTo: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var showOffsetControls by remember { mutableStateOf(false) }
    var showTrackMenu by remember { mutableStateOf(false) }
    var userScrolledManually by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val isDragged by listState.interactionSource.collectIsDraggedAsState()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        onImportLyricsUri(uri)
    }

    LaunchedEffect(isDragged) {
        if (isDragged) {
            userScrolledManually = true
        } else if (userScrolledManually) {
            delay(3000L)
            userScrolledManually = false
        }
    }

    val effectivePosition = (currentPositionMs + syncOffsetMs).coerceAtLeast(0L)
    val activeIndex = remember(lyricsDoc, effectivePosition) {
        lyricsDoc?.getActiveIndex(effectivePosition) ?: -1
    }

    LaunchedEffect(activeIndex, userScrolledManually, isPlaying) {
        if (!userScrolledManually && activeIndex >= 0 && lyricsDoc?.isSynced == true) {
            listState.animateScrollToItem(
                index = (activeIndex - 2).coerceAtLeast(0),
                scrollOffset = 0,
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SheetTrackHeader(item = item)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Lyrics",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (lyricsDoc?.isSynced == true) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "Synced",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (discoveredTracks.size > 1) {
                        Box {
                            val currentTrack = discoveredTracks.firstOrNull { it.id == selectedTrackId }
                            FilterChip(
                                selected = false,
                                onClick = { showTrackMenu = true },
                                label = {
                                    Text(
                                        text = currentTrack?.label ?: "Tracks",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Select track",
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                            )
                            DropdownMenu(
                                expanded = showTrackMenu,
                                onDismissRequest = { showTrackMenu = false },
                            ) {
                                discoveredTracks.forEach { track ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(track.label)
                                                if (track.id == selectedTrackId) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            onSelectTrackId(track.id)
                                            showTrackMenu = false
                                        },
                                    )
                                }
                            }
                        }
                    }

                    if (lyricsDoc?.isSynced == true) {
                        IconButton(
                            onClick = { showOffsetControls = !showOffsetControls },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Adjust sync offset",
                                tint = if (showOffsetControls || syncOffsetMs != 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            filePickerLauncher.launch(
                                arrayOf(
                                    "text/plain",
                                    "application/x-subrip",
                                    "text/vtt",
                                    "*/*",
                                )
                            )
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileOpen,
                            contentDescription = "Import lyrics file",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showOffsetControls && lyricsDoc?.isSynced == true) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Timing offset: ${if (syncOffsetMs >= 0) "+$syncOffsetMs" else "$syncOffsetMs"}ms",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (syncOffsetMs != 0L) {
                                TextButton(
                                    onClick = { onUpdateSyncOffsetMs(0L) },
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                ) {
                                    Text("Reset", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onUpdateSyncOffsetMs(syncOffsetMs - 500L) },
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            ) {
                                Text("-0.5s", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = { onUpdateSyncOffsetMs(syncOffsetMs - 100L) },
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            ) {
                                Text("-0.1s", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = { onUpdateSyncOffsetMs(syncOffsetMs + 100L) },
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            ) {
                                Text("+0.1s", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = { onUpdateSyncOffsetMs(syncOffsetMs + 500L) },
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            ) {
                                Text("+0.5s", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.size(36.dp))
                    }
                    lyricsDoc == null || lyricsDoc.isEmpty -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 24.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Subtitles,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                            Text(
                                text = "No lyrics found for this audio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Download music with subtitles/captions enabled, or import an external .lrc or .srt file.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            OutlinedButton(
                                onClick = {
                                    filePickerLauncher.launch(
                                        arrayOf(
                                            "text/plain",
                                            "application/x-subrip",
                                            "text/vtt",
                                            "*/*",
                                        )
                                    )
                                },
                            ) {
                                Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Import .lrc / .srt file")
                            }
                        }
                    }
                    lyricsDoc.isSynced -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                    top = 20.dp,
                                    bottom = 80.dp,
                                    start = 4.dp,
                                    end = 4.dp,
                                ),
                            ) {
                                itemsIndexed(lyricsDoc.lines) { index, line ->
                                    val isActive = index == activeIndex
                                    val alpha by animateFloatAsState(
                                        targetValue = if (isActive) 1.0f else 0.42f,
                                        label = "lyricAlpha",
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
                                                else Color.Transparent
                                            )
                                            .clickable {
                                                val target = (line.startTimeMs - syncOffsetMs).coerceAtLeast(0L)
                                                onSeekAudioTo(target)
                                                userScrolledManually = false
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = line.text,
                                            style = if (isActive) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.alpha(alpha),
                                        )
                                    }
                                }
                            }

                            if (userScrolledManually && activeIndex >= 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 12.dp)
                                        .clickable {
                                            userScrolledManually = false
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Sync,
                                            contentDescription = "Sync",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "Jump to current",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            lyricsDoc.lines.forEach { line ->
                                Text(
                                    text = line.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayingQueueSheet(
    audioItems: List<MusicLibraryTrack>,
    audioPlaybackState: AudioPlaybackState,
    onPlayTrack: (MusicLibraryTrack) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Playing queue",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = if (audioPlaybackState.shuffleEnabled) "Shuffled" else "${audioItems.size} tracks",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            audioItems.forEach { item ->
                QueueTrackRow(
                    item = item,
                    isActive = item.id == audioPlaybackState.currentTaskId,
                    isPlaying = item.id == audioPlaybackState.currentTaskId && audioPlaybackState.isPlaying,
                    onClick = { onPlayTrack(item) },
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioToolsSheet(
    audioPlaybackState: AudioPlaybackState,
    loopStartMs: Long?,
    loopEndMs: Long?,
    onSetLoopStart: () -> Unit,
    onSetLoopEnd: () -> Unit,
    onClearLoop: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Audio tools",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            PlayerOptionRow(
                icon = Icons.Outlined.GraphicEq,
                title = "Playback status",
                subtitle = listOf(
                    if (audioPlaybackState.shuffleEnabled) "Shuffle on" else "Shuffle off",
                    repeatModeLabel(audioPlaybackState.repeatMode),
                    "${formatPlaybackTime(audioPlaybackState.positionMs)} / ${formatPlaybackTime(audioPlaybackState.durationMs)}",
                ).joinToString(" | "),
                onClick = null,
            )
            PlayerOptionRow(
                icon = Icons.Outlined.AccessTime,
                title = "Set A point",
                subtitle = loopStartMs?.let { "A is ${formatPlaybackTime(it)}." }
                    ?: "Use the current playback time as loop start.",
                onClick = onSetLoopStart,
            )
            PlayerOptionRow(
                icon = Icons.Outlined.AccessTime,
                title = "Set B point",
                subtitle = loopEndMs?.let { "B is ${formatPlaybackTime(it)}." }
                    ?: "Use the current playback time as loop end after A.",
                onClick = onSetLoopEnd,
            )
            if (loopStartMs != null || loopEndMs != null) {
                PlayerOptionRow(
                    icon = Icons.Outlined.Close,
                    title = "Clear A-B loop",
                    subtitle = "Return to normal playback.",
                    onClick = onClearLoop,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrackDetailsSheet(
    item: MusicLibraryTrack,
    audioPlaybackState: AudioPlaybackState,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetTrackHeader(item = item)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
            DetailRow("Title", item.title)
            DetailRow("Artist", item.artist.orEmpty().ifBlank { "Unknown" })
            DetailRow("Album", item.album.orEmpty().ifBlank { "Unknown" })
            DetailRow("File name", item.fileName.orEmpty().ifBlank { "Unknown" })
            DetailRow("Folder", item.folderName.orEmpty().ifBlank { "Unknown" })
            DetailRow("Location", item.filePath ?: item.playbackUri)
            DetailRow("Size", item.displaySize.ifBlank { "Unknown" })
            DetailRow("Added", formatMediaDate(item.updatedAtEpochMs))
            DetailRow("Source", item.sourceLabel)
            DetailRow("Format", item.extension.ifBlank { "Audio" })
            DetailRow("Favorite", if (isFavorite) "Yes" else "No")
            if (audioPlaybackState.currentTaskId == item.id) {
                DetailRow(
                    label = "Playback",
                    value = "${formatPlaybackTime(audioPlaybackState.positionMs)} / ${formatPlaybackTime(audioPlaybackState.durationMs)}",
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RenameTrackSheet(
    item: MusicLibraryTrack,
    onRename: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(item.id) {
        mutableStateOf(item.fileName?.substringBeforeLast('.') ?: item.title)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetTrackHeader(item = item)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("File name") },
                supportingText = {
                    Text(
                        text = item.fileName
                            ?.substringAfterLast('.', missingDelimiterValue = "")
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "Extension .$it will be kept." }
                            ?: "Use a simple file name.",
                    )
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { onRename(name.trim()) },
                    enabled = name.isNotBlank(),
                ) {
                    Text("Rename")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrimTrackSheet(
    item: MusicLibraryTrack,
    audioPlaybackState: AudioPlaybackState,
    trimUiState: MusicTrimUiState,
    onTrim: (Long, Long) -> Unit,
    onDismissResult: () -> Unit,
    onDismiss: () -> Unit,
) {
    var startText by remember(item.id) { mutableStateOf("00:00") }
    var endText by remember(item.id, audioPlaybackState.durationMs) {
        mutableStateOf(
            audioPlaybackState.durationMs
                .takeIf { it > 0L }
                ?.let(::formatPlaybackTime)
                ?: "",
        )
    }
    val startMs = remember(startText) { parseFlexibleTimestamp(startText) }
    val endMs = remember(endText) { parseFlexibleTimestamp(endText) }
    val validationMessage = when {
        startMs == null -> "Enter a valid start time."
        endMs == null -> "Enter a valid end time."
        endMs < startMs + 1_000L -> "End time must be at least 1 second after start."
        audioPlaybackState.durationMs > 0L && endMs > audioPlaybackState.durationMs + 1_000L -> {
            "End time is beyond the track duration."
        }
        else -> null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetTrackHeader(item = item)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
            Text(
                text = "Trim audio",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Choose an exact range. This exports a new audio file and keeps the original untouched.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = startText,
                    onValueChange = {
                        startText = it
                        onDismissResult()
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("Start") },
                    supportingText = { Text("MM:SS") },
                )
                OutlinedTextField(
                    value = endText,
                    onValueChange = {
                        endText = it
                        onDismissResult()
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("End") },
                    supportingText = { Text("HH:MM:SS") },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        startText = formatPlaybackTime(audioPlaybackState.positionMs)
                        onDismissResult()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Use current start")
                }
                OutlinedButton(
                    onClick = {
                        endText = formatPlaybackTime(audioPlaybackState.positionMs)
                        onDismissResult()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Use current end")
                }
            }

            validationMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (trimUiState.isTrimming) {
                LinearProgressIndicator(
                    progress = { trimUiState.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "Exporting trimmed audio...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            trimUiState.message?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            trimUiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = {
                        val resolvedStart = startMs
                        val resolvedEnd = endMs
                        if (resolvedStart != null && resolvedEnd != null) {
                            onTrim(resolvedStart, resolvedEnd)
                        }
                    },
                    enabled = validationMessage == null && !trimUiState.isTrimming,
                ) {
                    Text("Export trim")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SleepTimerSheet(
    sleepTimerRemainingMs: Long?,
    onSetSleepTimer: (Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    var hours by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("30") }
    var seconds by remember { mutableStateOf("") }

    fun sanitizedDurationMs(): Long? {
        val totalSeconds =
            hours.toLongOrNull().orZero() * 3600L +
                minutes.toLongOrNull().orZero() * 60L +
                seconds.toLongOrNull().orZero()
        return totalSeconds.takeIf { it > 0L }?.times(1_000L)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Sleep timer",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = sleepTimerRemainingMs?.let { "Current timer: ${it.toShortTimerLabel()} remaining." }
                    ?: "Pause playback automatically after a custom duration.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TimerField("HH", hours, { hours = it.onlyDigits(2) }, Modifier.weight(1f))
                TimerField("MM", minutes, { minutes = it.onlyDigits(2) }, Modifier.weight(1f))
                TimerField("SS", seconds, { seconds = it.onlyDigits(2) }, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf(15, 30, 45).forEach { preset ->
                    OutlinedButton(
                        onClick = {
                            hours = ""
                            minutes = preset.toString()
                            seconds = ""
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("${preset}m")
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { onSetSleepTimer(null) }) {
                    Text("Never")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { onSetSleepTimer(sanitizedDurationMs()) },
                    enabled = sanitizedDurationMs() != null,
                ) {
                    Text("Set timer")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetAsSheet(
    item: MusicLibraryTrack,
    onShare: () -> Unit,
    onOpenSoundSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetTrackHeader(item = item)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
            PlayerOptionRow(
                icon = Icons.Outlined.Share,
                title = "Send to ringtone app",
                subtitle = "Share this file to a ringtone, alarm, or audio editor app.",
                onClick = onShare,
            )
            PlayerOptionRow(
                icon = Icons.Outlined.Alarm,
                title = "Open sound settings",
                subtitle = "Choose ringtone or alarm sound from Android settings.",
                onClick = onOpenSoundSettings,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun TimerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = true,
        label = { Text(label) },
    )
}

@Composable
private fun SheetTrackHeader(item: MusicLibraryTrack) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LocalVideoThumbnail(
            filePath = item.playbackUri,
            contentDescription = item.title,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.artist?.ifBlank { null }
                    ?: item.folderName?.ifBlank { null }
                    ?: item.sourceLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PlayerOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QueueSection(
    audioItems: List<MusicLibraryTrack>,
    audioPlaybackState: AudioPlaybackState,
    onPlayTrack: (MusicLibraryTrack) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Playing queue",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = audioItems.size.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        audioItems.forEach { item ->
            QueueTrackRow(
                item = item,
                isActive = item.id == audioPlaybackState.currentTaskId,
                isPlaying = item.id == audioPlaybackState.currentTaskId && audioPlaybackState.isPlaying,
                onClick = { onPlayTrack(item) },
            )
        }
    }
}

@Composable
private fun QueueTrackRow(
    item: MusicLibraryTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isActive) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.74f)
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LocalVideoThumbnail(
                filePath = item.playbackUri,
                contentDescription = item.title,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = listOf(item.displaySize.ifBlank { "--" }, formatMediaDate(item.updatedAtEpochMs))
                        .joinToString(" | "),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isActive) {
                        Color.White.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = if (isPlaying) Icons.Outlined.PauseCircle else Icons.Outlined.PlayCircle,
                contentDescription = null,
                tint = if (isActive) Color.White else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun EmptyMusicState(
    musicSourceState: MusicSourceUiState,
    onOpenSourcePicker: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
            )
        }
        Spacer(Modifier.height(40.dp))
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.QueueMusic,
                    contentDescription = null,
                    modifier = Modifier.size(62.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "No songs in ${musicSourceState.sourceType.label}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = when (musicSourceState.sourceType) {
                        MusicSourceType.APP_DOWNLOADS -> "Download audio from Home or choose another audio source."
                        MusicSourceType.DEVICE_AUDIO -> "Allow audio permission or refresh after adding music to your device."
                        MusicSourceType.SELECTED_FOLDER -> "Pick a folder with audio files or refresh this source."
                        MusicSourceType.PRIVATE_VAULT -> "Move audio files to your private vault first."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                OutlinedButton(onClick = onOpenSourcePicker) {
                    Text("Choose audio source")
                }
            }
        }
    }
}

private fun repeatModeLabel(mode: PlaylistRepeatMode): String {
    return when (mode) {
        PlaylistRepeatMode.OFF -> "Repeat off"
        PlaylistRepeatMode.ALL -> "Repeat all"
        PlaylistRepeatMode.ONE -> "Repeat one"
    }
}

private fun repeatModeIcon(mode: PlaylistRepeatMode): ImageVector {
    return when (mode) {
        PlaylistRepeatMode.ONE -> Icons.Outlined.RepeatOne
        PlaylistRepeatMode.ALL, PlaylistRepeatMode.OFF -> Icons.Outlined.Repeat
    }
}

private enum class PlayerSheet {
    More,
    Source,
    Lyrics,
    Queue,
    AudioTools,
    Details,
    Rename,
    Trim,
    SleepTimer,
    SetAs,
}

private fun Long?.orEmptyMs(): Long = this ?: 0L

private fun Long?.orZero(): Long = this ?: 0L

private fun String.onlyDigits(maxLength: Int): String {
    return filter { it.isDigit() }.take(maxLength)
}

private fun parseFlexibleTimestamp(rawValue: String): Long? {
    val parts = rawValue
        .trim()
        .split(":")
        .map { it.trim() }
        .filter { it.isNotBlank() }

    if (parts.isEmpty() || parts.size > 3) return null
    if (parts.any { part -> part.any { !it.isDigit() } }) return null

    val values = parts.map { it.toLongOrNull() ?: return null }
    val seconds = when (values.size) {
        1 -> values[0]
        2 -> values[0] * 60L + values[1]
        3 -> values[0] * 3_600L + values[1] * 60L + values[2]
        else -> return null
    }
    return seconds.takeIf { it >= 0L }?.times(1_000L)
}

private fun List<MusicLibraryTrack>.toAudioQueueItems(): List<AudioQueueItem> {
    return filter { it.playbackUri.isNotBlank() }
        .map { track ->
            AudioQueueItem(
                taskId = track.id,
                title = track.title,
                filePath = track.playbackUri,
            )
        }
}

private fun shareAudioTrack(context: android.content.Context, track: MusicLibraryTrack) {
    runCatching {
        val uri = track.filePath
            ?.let(::File)
            ?.takeIf { it.exists() }
            ?.let { file ->
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file,
                )
            }
            ?: track.playbackUri.toUri()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share audio"))
    }.onFailure {
        Toast.makeText(context, "Unable to share this audio file.", Toast.LENGTH_SHORT).show()
    }
}

private fun MusicLibraryTrack.trimSourceLocation(): String? {
    return filePath?.takeIf { it.isNotBlank() } ?: playbackUri.takeIf { it.isNotBlank() }
}

private fun openSoundSettings(context: android.content.Context) {
    runCatching {
        context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS))
    }.onFailure {
        Toast.makeText(context, "Unable to open sound settings.", Toast.LENGTH_SHORT).show()
    }
}
