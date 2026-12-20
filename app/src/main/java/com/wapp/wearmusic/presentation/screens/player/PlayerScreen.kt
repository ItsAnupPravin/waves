/*
 * PlayerScreen.kt  –  Wear OS Music Player
 */
package com.wapp.wearmusic.presentation.screens.player

import android.content.Context
import android.media.AudioManager
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.rotary.onPreRotaryScrollEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.CircularProgressIndicatorDefaults
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButton
import androidx.wear.compose.material3.IconToggleButton
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ProgressIndicatorDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wapp.wearmusic.R
import com.wapp.wearmusic.core.data.model.RepeatMode
import com.wapp.wearmusic.core.data.model.PlayerStyle
import com.wapp.wearmusic.core.data.model.Track
import com.wapp.wearmusic.presentation.viewmodel.MusicPlayerViewModel
import com.wapp.wearmusic.presentation.viewmodel.SettingsViewModel
import kotlin.math.min
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

/* -------------------------------------------------------------------------- */
/*                                SCREEN BODY                                 */
/* -------------------------------------------------------------------------- */

private enum class TimeMode { ELAPSED, REMAINING }

@Composable
fun PlayerScreen(
    viewModel: MusicPlayerViewModel,
    settingsViewModel: SettingsViewModel
) {
    /* 1 ─── Collect state (lifecycle-aware) */
    val playbackStateState = viewModel.playbackState.collectAsStateWithLifecycle()
    val playbackState = playbackStateState.value
    val track = playbackState.currentTrack
    val playing = playbackState.isPlaying
    val posMs = playbackState.position
    val durMs = playbackState.duration
    val shuffleOn  by viewModel.shuffleMode.collectAsStateWithLifecycle()
    val repeatMode by viewModel.repeatMode.collectAsStateWithLifecycle()
    val hapticEnabled by viewModel.hapticEnabled.collectAsStateWithLifecycle()

    LifecycleResumeEffect(viewModel) {
        viewModel.setProgressTrackingEnabled(true)
        onPauseOrDispose {
            viewModel.setProgressTrackingEnabled(false)
        }
    }

    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val showArt = settings.showAlbumArt
    val playerStyle = settings.playerStyle
    val haptic = LocalHapticFeedback.current

    val configuration = LocalConfiguration.current
    val minScreenDp = min(configuration.screenWidthDp, configuration.screenHeightDp)
    val isCompact = minScreenDp <= 240
    val screenPadding = if (isCompact) 1.dp else 5.dp
    val sectionSpacing = if (isCompact) 2.dp else 5.dp
    val transportSpacing = if (isCompact) 2.dp else 4.dp
    val modeButtonSize = if (isCompact) 36.dp else 42.dp
    val modeIconSize = if (isCompact) 15.dp else 17.dp

    var timeMode by rememberSaveable { mutableStateOf(TimeMode.ELAPSED) }
    val remainingMs = (durMs - posMs).coerceAtLeast(0L)
    val centerTimeText = when {
        durMs <= 0L -> null
        timeMode == TimeMode.ELAPSED -> formatTime(posMs)
        else -> "-${formatTime(remainingMs)}"
    }

    /* 3 ─── Rotary plumbing */
    val ctx       = LocalContext.current
    val audio     = remember { ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val focusReq  = remember { FocusRequester() }
    val volumeAdjustFlags = AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE
    val maxVolume = remember(audio) {
        audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    }
    var currentVolume by remember {
        mutableIntStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC))
    }
    var volumeHudVisible by remember { mutableStateOf(false) }
    var volumeHudTick by remember { mutableIntStateOf(0) }

    /* Accumulator for smoother, one-step-per-detent behaviour */
    var accumPx by remember { mutableFloatStateOf(0f) }
    val PIXELS_PER_STEP = 24f         // OnePlus crown sends relatively small deltas.

    LaunchedEffect(volumeHudTick) {
        if (volumeHudVisible) {
            delay(900)
            volumeHudVisible = false
        }
    }

    val screenScrollState = rememberScrollState()
    ScreenScaffold(
        scrollState = screenScrollState,
        scrollIndicator = null,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusReq)
                .onPreRotaryScrollEvent { ev ->
                    accumPx += ev.verticalScrollPixels     // +ve = clockwise on most watches
                    var changed = false
                    while (accumPx >= PIXELS_PER_STEP) {
                        audio.adjustStreamVolume(
                            AudioManager.STREAM_MUSIC,
                            AudioManager.ADJUST_RAISE,
                            volumeAdjustFlags
                        )
                        currentVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                        volumeHudVisible = true
                        volumeHudTick++
                        accumPx -= PIXELS_PER_STEP
                        changed = true
                    }
                    while (accumPx <= -PIXELS_PER_STEP) {
                        audio.adjustStreamVolume(
                            AudioManager.STREAM_MUSIC,
                            AudioManager.ADJUST_LOWER,
                            volumeAdjustFlags
                        )
                        currentVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                        volumeHudVisible = true
                        volumeHudTick++
                        accumPx += PIXELS_PER_STEP
                        changed = true
                    }
                    if (changed) Log.d("PlayerScreen", "Volume step, accum=$accumPx")
                    true
                }
                .focusable()
                .padding(screenPadding),
            contentAlignment = Alignment.Center
        ) {
            LaunchedEffect(Unit) { focusReq.requestFocus() }

            /* ----- Empty state ----- */
            if (track == null) {
                Text(
                    text      = stringResource(R.string.no_track_selected),
                    style     = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                return@Box
            }
            val currentTrack = track

            PlayerBackdrop(
                track = currentTrack,
                progressProvider = {
                    val state = playbackStateState.value
                    val duration = state.duration
                    if (duration > 0L) {
                        (state.position / duration.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                },
                showAlbumArt = showArt,
                compact = isCompact,
                neonRing = playerStyle == PlayerStyle.NEON_RING
            )
            if (volumeHudVisible) {
                VolumeSideHud(
                    volume = currentVolume,
                    maxVolume = maxVolume,
                    compact = isCompact,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = if (isCompact) 1.dp else 2.dp)
                )
            }

            /* ----- Main column ----- */
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
                    .padding(horizontal = if (isCompact) 8.dp else 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (playerStyle != PlayerStyle.NEON_RING) {
                    TrackTimeChip(
                        value = centerTimeText,
                        onClick = if (durMs > 0) {
                            {
                                timeMode = if (timeMode == TimeMode.ELAPSED) {
                                    TimeMode.REMAINING
                                } else {
                                    TimeMode.ELAPSED
                                }
                                if (hapticEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                }
                            }
                        } else {
                            null
                        },
                        compact = isCompact
                    )
                    Spacer(Modifier.height(sectionSpacing))
                }
                if (playerStyle != PlayerStyle.CLASSIC) {
                    WaveVisualizer(
                        playing = playing && (
                            playerStyle == PlayerStyle.NEON_WAVE || playerStyle == PlayerStyle.NEON_RING
                        ),
                        compact = isCompact || playerStyle == PlayerStyle.COMPACT,
                        logoRibbon = playerStyle == PlayerStyle.NEON_RING
                    )
                    Spacer(Modifier.height(sectionSpacing))
                }
                TrackInfo(track = currentTrack, compact = isCompact)
                if (playerStyle == PlayerStyle.NEON_RING) {
                    Spacer(Modifier.height(sectionSpacing))
                    NeonTrackProgress(
                        positionMs = posMs,
                        durationMs = durMs,
                        onSeek = viewModel::seekTo
                    )
                }
                Spacer(Modifier.height(sectionSpacing))
                TransportControls(
                    playing  = playing,
                    onPrev   = viewModel::skipPrevious,
                    onToggle = viewModel::togglePlayPause,
                    onNext   = viewModel::skipNext,
                    hapticEnabled = hapticEnabled,
                    spacing = transportSpacing
                )
                Spacer(Modifier.height(sectionSpacing))
                ModeButtons(
                    shuffleOn   = shuffleOn,
                    repeatMode  = repeatMode,
                    toggleShuffle   = viewModel::toggleShuffle,
                    toggleRepeatMode = viewModel::toggleRepeatMode,
                    hapticEnabled = hapticEnabled,
                    buttonSize = modeButtonSize,
                    iconSize = modeIconSize
                )
            }
        }
    }
}

@Composable
private fun VolumeSideHud(
    volume: Int,
    maxVolume: Int,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val targetProgress = (volume.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f)
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 120),
        label = "volume_side_hud_progress"
    )
    val arcHeight = if (compact) 78.dp else 90.dp
    val arcWidth = if (compact) 16.dp else 18.dp
    val strokeWidth = if (compact) 5.dp else 6.dp
    val maxSweep = 84f // ~40% straighter than the previous 140-degree arc.
    val progressSweep = progress * maxSweep
    val progressStart = 42f - progressSweep
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
    val indicatorColor = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 3.dp)
    ) {
        Text(
            text = "$volume",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f))
                .padding(horizontal = if (compact) 4.dp else 5.dp, vertical = 2.dp)
        )
        Canvas(
            modifier = Modifier
                .width(arcWidth)
                .height(arcHeight)
        ) {
            val strokePx = strokeWidth.toPx()
            val diameter = size.height * 2.8f
            val topLeft = Offset(
                x = size.width - diameter - (strokePx / 2f),
                y = (size.height - diameter) / 2f
            )

            drawArc(
                color = trackColor,
                startAngle = -42f,
                sweepAngle = maxSweep,
                useCenter = false,
                topLeft = topLeft,
                size = androidx.compose.ui.geometry.Size(diameter, diameter),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (progressSweep > 0.5f) {
                drawArc(
                    color = indicatorColor,
                    startAngle = progressStart,
                    sweepAngle = progressSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(diameter, diameter),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*                           SUB-COMPOSABLES (unchanged)                      */
/* -------------------------------------------------------------------------- */

@Composable
private fun PlayerBackdrop(
    track: Track,
    progressProvider: () -> Float,
    showAlbumArt: Boolean,
    compact: Boolean,
    neonRing: Boolean
) {
    val ctx = LocalContext.current
    val edgePadding = CircularProgressIndicatorDefaults.FullScreenPadding
    val strokeWidth = if (compact) {
        CircularProgressIndicatorDefaults.smallStrokeWidth
    } else {
        CircularProgressIndicatorDefaults.largeStrokeWidth
    }
    val hasArt = showAlbumArt && track.albumArtUri != null
    val indicatorColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (hasArt) 0.88f else 0.74f)
    val overlayBase = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (hasArt) {
            AsyncImage(
                model = ImageRequest.Builder(ctx).data(track.albumArtUri).crossfade(true).build(),
                contentDescription = stringResource(R.string.album_art),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainer)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            overlayBase.copy(alpha = if (hasArt) 0.50f else 0.30f),
                            overlayBase.copy(alpha = if (hasArt) 0.72f else 0.56f)
                        )
                    )
                )
        )

        if (neonRing) {
            NeonRingProgress(progressProvider = progressProvider, compact = compact)
        } else {
            CircularProgressIndicator(
                progress = progressProvider,
                strokeWidth = strokeWidth,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(edgePadding),
                colors = ProgressIndicatorDefaults.colors(
                    indicatorColor = indicatorColor,
                    trackColor = trackColor
                )
            )
        }
    }
}

/**
 * Lightweight decorative waveform inspired by the Waves player mockup.
 * It follows the playback state but does not analyze audio samples.
 */
@Composable
private fun WaveVisualizer(
    playing: Boolean,
    compact: Boolean,
    logoRibbon: Boolean = false
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var screenResumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> screenResumed = true
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> screenResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playing, screenResumed) {
        if (playing && screenResumed) {
            while (true) {
                phase = (phase + 0.18f) % (2f * PI.toFloat())
                delay(80L)
            }
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth(0.78f)
            .height(if (compact) 30.dp else 36.dp)
    ) {
        val centerY = size.height / 2f
        val strokeWidth = (size.height * 0.075f).coerceAtLeast(2.dp.toPx())
        val amplitude = size.height * if (playing) 0.38f else 0.22f
        val layerCount = if (logoRibbon) 3 else if (compact) 1 else 3
        val sampleCount = if (compact) 24 else 40

        for (layer in 0 until layerCount) {
            val path = Path()
            val layerPhase = phase * (1f - layer * 0.08f) + layer * if (logoRibbon) 2.45f else 1.65f
            val frequency = if (logoRibbon) 1.9f + layer * 0.12f else 1.65f + layer * 0.16f
            val ribbonAmplitude = if (logoRibbon) size.height * 0.43f else amplitude

            for (sample in 0..sampleCount) {
                val xFraction = sample.toFloat() / sampleCount
                val envelope = sin(xFraction * PI).toFloat()
                val angle = (xFraction * frequency * 2f * PI.toFloat() + layerPhase).toDouble()
                val wave = sin(angle).toFloat()
                val y = centerY + wave * ribbonAmplitude * envelope
                val x = xFraction * size.width
                if (sample == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }

            val alpha = if (logoRibbon) 0.46f + layer * 0.16f else 0.42f + layer * 0.22f
            val waveBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF087CFF).copy(alpha = alpha),
                    Color(0xFF00E8FF).copy(alpha = alpha),
                    Color(0xFF137BFF).copy(alpha = alpha)
                )
            )
            if (logoRibbon) {
                val ribbon = Path()
                val ribbonHalfWidth = size.height * (0.10f - layer * 0.012f)
                for (sample in 0..sampleCount) {
                    val xFraction = sample.toFloat() / sampleCount
                    val envelope = sin(xFraction * PI).toFloat()
                    val angle = (xFraction * frequency * 2f * PI.toFloat() + layerPhase).toDouble()
                    val waveY = centerY + sin(angle).toFloat() * ribbonAmplitude * envelope
                    val y = waveY - ribbonHalfWidth * envelope
                    val x = xFraction * size.width
                    if (sample == 0) ribbon.moveTo(x, y) else ribbon.lineTo(x, y)
                }
                for (sample in sampleCount downTo 0) {
                    val xFraction = sample.toFloat() / sampleCount
                    val envelope = sin(xFraction * PI).toFloat()
                    val angle = (xFraction * frequency * 2f * PI.toFloat() + layerPhase).toDouble()
                    val waveY = centerY + sin(angle).toFloat() * ribbonAmplitude * envelope
                    val y = waveY + ribbonHalfWidth * envelope
                    ribbon.lineTo(xFraction * size.width, y)
                }
                ribbon.close()
                drawPath(ribbon, waveBrush)
            }
            drawPath(
                path = path,
                color = Color(0xFF00DFFF).copy(alpha = alpha * 0.16f),
                style = Stroke(width = strokeWidth * if (logoRibbon) 2.3f else 3f, cap = StrokeCap.Round)
            )
            drawPath(
                path = path,
                brush = waveBrush,
                style = Stroke(width = strokeWidth * if (logoRibbon) 1.35f else 1f, cap = StrokeCap.Round)
            )
        }
    }
}

/** Blue-to-cyan segmented progress ring inspired by the supplied Waves mark. */
@Composable
private fun NeonRingProgress(
    progressProvider: () -> Float,
    compact: Boolean
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f - 10.dp.toPx()
        val strokeWidth = if (compact) 1.5.dp.toPx() else 2.2.dp.toPx()
        val progress = progressProvider().coerceIn(0f, 1f)
        val segments = 72
        val segmentSweep = 2.5f
        val segmentStep = 360f / segments

        drawCircle(
            color = Color(0xFF087CFF).copy(alpha = 0.10f),
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth * 2.8f)
        )
        drawCircle(
            color = Color(0xFF06223B).copy(alpha = 0.82f),
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth * 0.72f)
        )

        for (index in 0 until segments) {
            val fraction = index.toFloat() / segments
            val active = fraction < progress
            val blueHalf = fraction < 0.5f
            val color = when {
                active && blueHalf -> Color(0xFF078BFF)
                active -> Color(0xFF00E8F2)
                blueHalf -> Color(0xFF087CFF).copy(alpha = 0.82f)
                else -> Color(0xFF00BFD5).copy(alpha = 0.82f)
            }
            drawArc(
                color = color,
                startAngle = -90f + index * segmentStep,
                sweepAngle = segmentSweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun NeonTrackProgress(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit
) {
    val progress = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    Row(
        modifier = Modifier.fillMaxWidth(0.84f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(formatTime(positionMs), style = MaterialTheme.typography.labelSmall)
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(16.dp)
                .pointerInput(durationMs) {
                    detectTapGestures { tap ->
                        if (durationMs > 0L && size.width > 0) {
                            onSeek((durationMs * (tap.x / size.width).coerceIn(0f, 1f)).toLong())
                        }
                    }
                }
        ) {
            val centerY = size.height / 2f
            val startX = 0f
            val endX = size.width
            val progressX = endX * progress
            val stroke = 2.dp.toPx()
            drawLine(
                color = Color(0xFF29404C),
                start = Offset(startX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            if (progressX > 0f) {
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF078BFF), Color(0xFF00E8F2)),
                        startX = startX,
                        endX = progressX.coerceAtLeast(1f)
                    ),
                    start = Offset(startX, centerY),
                    end = Offset(progressX, centerY),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = Offset(progressX.coerceIn(0f, endX), centerY)
            )
        }
        Text(formatTime(durationMs), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun TrackTimeChip(
    value: String?,
    onClick: (() -> Unit)?,
    compact: Boolean
) {
    if (value == null) return

    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f),
                shape = CircleShape
            )
            .clip(CircleShape)
            .semantics { role = Role.Button }
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 4.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun TrackInfo(track: Track, compact: Boolean) {
    Text(
        text       = track.title,
        style      = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
        textAlign  = TextAlign.Center,
        maxLines   = 1,
        overflow   = TextOverflow.Ellipsis
    )
    Text(
        text       = track.artist,
        style      = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
        textAlign  = TextAlign.Center,
        maxLines   = 1,
        overflow   = TextOverflow.Ellipsis,
        color      = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ModeButtons(
    shuffleOn: Boolean,
    repeatMode: RepeatMode,
    toggleShuffle: () -> Unit,
    toggleRepeatMode: () -> Unit,
    hapticEnabled: Boolean,
    buttonSize: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp
) {
    val haptic = LocalHapticFeedback.current

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconToggleButton(
            checked = shuffleOn,
            onCheckedChange = { checked ->
                toggleShuffle()
                if (hapticEnabled){
                    haptic.performHapticFeedback(
                        if (checked) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff
                    )
                }
            },
            modifier = Modifier
                .size(buttonSize)
                .clip(CircleShape),        // keep it circular
        ) {
            Icon(
                Icons.Default.Shuffle,
                contentDescription = stringResource(R.string.shuffle),
                modifier = Modifier.size(iconSize)
            )
        }

        IconToggleButton(
            checked = repeatMode != RepeatMode.OFF,
            onCheckedChange = {
                val nextMode = when (repeatMode) {
                    RepeatMode.OFF -> RepeatMode.ALL
                    RepeatMode.ALL -> RepeatMode.ONE
                    RepeatMode.ONE -> RepeatMode.OFF
                }
                toggleRepeatMode()
                if (hapticEnabled){
                    haptic.performHapticFeedback(
                        if (nextMode == RepeatMode.OFF) {
                            HapticFeedbackType.ToggleOff
                        } else {
                            HapticFeedbackType.ToggleOn
                        }
                    )
                }
            },
            modifier = Modifier
                .size(buttonSize)
                .clip(CircleShape),
        ) {
            Icon(
                if (repeatMode == RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                contentDescription = stringResource(R.string.repeat),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun TransportControls(
    playing: Boolean,
    onPrev: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    hapticEnabled: Boolean,
    spacing: androidx.compose.ui.unit.Dp
) {
    val haptic = LocalHapticFeedback.current
    Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
        IconButton(onClick = {
            if (hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.Reject)
            }
            onPrev()
        }) {
            Icon(Icons.Default.SkipPrevious, contentDescription = stringResource(R.string.previous_track))
        }
        FilledTonalIconButton(onClick = {
            if (hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            }
            onToggle()
        }) {
            Icon(
                imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (playing) {
                    stringResource(R.string.pause)
                } else {
                    stringResource(R.string.play)
                }
            )
        }
        IconButton(onClick = {
            if (hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.Reject)
            }
            onNext()
        }) {
            Icon(Icons.Default.SkipNext, contentDescription = stringResource(R.string.next_track))
        }
    }
}

/* -------------------------------------------------------------------------- */
/*                                  UTILS                                     */
/* -------------------------------------------------------------------------- */

private fun formatTime(ms: Long): String {
    val seconds = (ms / 1000) % 60
    val minutes = (ms / 1000) / 60
    return "%d:%02d".format(minutes, seconds)
}
