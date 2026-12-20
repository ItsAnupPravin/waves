package com.wapp.wearmusic.presentation.screens.library

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButton
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.OutlinedCard
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.wapp.wearmusic.presentation.components.LauncherRow
import com.wapp.wearmusic.R
import com.wapp.wearmusic.core.data.model.ArtistSummary
import com.wapp.wearmusic.core.data.model.Track
import com.wapp.wearmusic.presentation.viewmodel.MusicPlayerUiState
import com.wapp.wearmusic.presentation.viewmodel.MusicPlayerViewModel
import com.wapp.wearmusic.presentation.viewmodel.PaginationState
import com.wapp.wearmusic.presentation.viewmodel.SettingsViewModel
import com.wapp.wearmusic.presentation.components.CurvedWearRow
import com.wapp.wearmusic.presentation.components.CurvedWearableList
import com.wapp.wearmusic.presentation.screens.ErrorScreen
import com.wapp.wearmusic.presentation.screens.LoadingScreen
import com.wapp.wearmusic.presentation.screens.EmptyLibraryScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private enum class LibraryMode { TRACKS, ARTISTS }

@Composable
fun LibraryScreen(
    viewModel: MusicPlayerViewModel,
    settingsViewModel: SettingsViewModel,
    onTrackClick: (Int) -> Unit,
    onPlayArtistTrack: (List<Track>, Int) -> Unit,
    onBackClick: () -> Unit = {}
) {
    // 1) Observe ViewModel state
    val tracks by viewModel.tracks.collectAsStateWithLifecycle(initialValue = emptyList())
    val currentTrackId by viewModel.currentTrackId.collectAsStateWithLifecycle(initialValue = null)
    // val position = playbackState.position TODO: use this
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val paginationState by viewModel.paginationState.collectAsStateWithLifecycle()
    val hasMoreTracks by viewModel.hasMoreTracks.collectAsStateWithLifecycle()
    val artists by viewModel.artists.collectAsStateWithLifecycle(initialValue = emptyList())
    val artistsLoading by viewModel.artistsLoading.collectAsStateWithLifecycle()
    val selectedArtistTracks by viewModel.selectedArtistTracks.collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedArtistTracksLoading by viewModel.selectedArtistTracksLoading.collectAsStateWithLifecycle()
    val trackSearchResults by viewModel.trackSearchResults.collectAsStateWithLifecycle(initialValue = emptyList())
    val trackSearchLoading by viewModel.trackSearchLoading.collectAsStateWithLifecycle()
    val libraryRefreshing by viewModel.libraryRefreshing.collectAsStateWithLifecycle()

    var nearEnd by remember { mutableStateOf(false) }

    // 2) Observe settings (for showAlbumArt)
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val showArt = settings.showAlbumArt
    val configuration = LocalConfiguration.current
    val minScreenDp = minOf(configuration.screenWidthDp, configuration.screenHeightDp)
    val compact = minScreenDp <= 220
    val trackItemWidthFraction = if (compact) 0.98f else 0.96f

    var mode by rememberSaveable { mutableStateOf(LibraryMode.TRACKS) }
    var selectedArtistId by rememberSaveable { mutableLongStateOf(-1L) }
    var selectedArtistName by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(settings.sortBy) {
        viewModel.loadTracks()
    }

    LaunchedEffect(mode) {
        if (mode == LibraryMode.ARTISTS) {
            viewModel.loadArtists()
        } else {
            selectedArtistId = -1L
            selectedArtistName = ""
            viewModel.clearSelectedArtistTracks()
        }
    }

    LaunchedEffect(mode, selectedArtistId) {
        viewModel.setLibraryArtistDetailActive(mode == LibraryMode.ARTISTS && selectedArtistId >= 0)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.setLibraryArtistDetailActive(false)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.libraryInternalBackRequests.collectLatest {
            if (mode == LibraryMode.ARTISTS && selectedArtistId >= 0) {
                selectedArtistId = -1L
                selectedArtistName = ""
                query = ""
                viewModel.clearSelectedArtistTracks()
            }
        }
    }

    LaunchedEffect(mode, selectedArtistId) {
        if (mode == LibraryMode.ARTISTS && selectedArtistId >= 0) {
            viewModel.loadTracksForArtist(selectedArtistId)
        }
    }

    // 3) Filtered results
    val trackResults: List<Track> = remember(tracks, trackSearchResults, query) {
        if (query.isBlank()) {
            tracks
        } else {
            trackSearchResults
        }
    }

    val artistResults: List<ArtistSummary> = remember(artists, query) {
        if (query.isBlank()) {
            artists
        } else {
            val q = query.trim()
            artists.filter { it.name.contains(q, ignoreCase = true) }
        }
    }

    val artistTrackResults: List<Track> = remember(selectedArtistTracks, query) {
        if (query.isBlank()) {
            selectedArtistTracks
        } else {
            val q = query.trim()
            selectedArtistTracks.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.album.contains(q, ignoreCase = true)
            }
        }
    }

    LaunchedEffect(mode, selectedArtistId, query, settings.sortBy) {
        if (mode == LibraryMode.TRACKS && selectedArtistId < 0) {
            val trimmed = query.trim()
            if (trimmed.isBlank()) {
                viewModel.clearTrackSearch()
            } else {
                // Debounce search to reduce query churn while typing.
                delay(180)
                viewModel.searchTracks(trimmed)
            }
        } else {
            viewModel.clearTrackSearch()
        }
    }

    // Load the next page as the native Wear recycler approaches the end.
    LaunchedEffect(nearEnd, tracks.size, mode, selectedArtistId, query) {
        if (!nearEnd || mode != LibraryMode.TRACKS || selectedArtistId >= 0 || query.isNotBlank()) return@LaunchedEffect
        if (viewModel.paginationState.value is PaginationState.Idle && viewModel.hasMoreTracks.value) {
            delay(100)
            if (viewModel.paginationState.value is PaginationState.Idle && viewModel.hasMoreTracks.value) {
                viewModel.loadMoreTracks()
            }
        }
    }

    ScreenScaffold { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // 6) Show loading/empty/error if needed
            when (uiState) {
                is MusicPlayerUiState.Loading -> LoadingScreen()
                is MusicPlayerUiState.Empty -> EmptyLibraryScreen(
                    onBackClick = onBackClick,
                    onRefreshClick = { viewModel.refreshLibrary() },
                    isRefreshing = libraryRefreshing
                )
                is MusicPlayerUiState.Error -> ErrorScreen(
                    message = (uiState as MusicPlayerUiState.Error).message,
                    onBackClick = onBackClick,
                    onRetryClick = { viewModel.refreshLibrary() },
                    isRetrying = libraryRefreshing || paginationState is PaginationState.LoadingFirst
                )
                MusicPlayerUiState.Success -> {
                    val rows = buildList {
                        add(CurvedWearRow("library-heading") {
                            ListHeader(Modifier.fillMaxWidth()) { Text(stringResource(R.string.music_library)) }
                        })
                        add(CurvedWearRow("library-mode") {
                            ModeChipsRow(mode, { selected -> mode = selected; query = "" }, compact, Modifier.fillMaxWidth(trackItemWidthFraction))
                        })
                        val hintText = when {
                            mode == LibraryMode.TRACKS -> stringResource(R.string.search_tracks_hint)
                            selectedArtistId >= 0 -> stringResource(R.string.search_artist_tracks_hint)
                            else -> stringResource(R.string.search_artists_hint)
                        }
                        add(CurvedWearRow("library-search") {
                            SearchBox(query, { query = it }, hintText, compact, Modifier.fillMaxWidth(trackItemWidthFraction))
                        })
                        if (mode == LibraryMode.TRACKS) {
                            if (query.isNotBlank() && trackSearchLoading) add(CurvedWearRow("search-progress") { CircularProgressIndicator(Modifier.padding(12.dp)) })
                            if (trackResults.isEmpty()) {
                                add(CurvedWearRow("tracks-empty") {
                                    Text(if (query.isNotEmpty()) stringResource(R.string.no_music_found) else stringResource(R.string.empty_library), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(trackItemWidthFraction).padding(10.dp), textAlign = TextAlign.Center)
                                })
                            } else {
                                trackResults.forEach { track ->
                                    add(CurvedWearRow("track-${track.id}", LauncherRow(
                                        track.title, track.artist, art = if (showArt) track.albumArtUri else null,
                                        playing = track.id == currentTrackId
                                    ) {
                                            if (query.isBlank()) {
                                                val index = tracks.indexOfFirst { it.id == track.id }
                                                if (index >= 0) onTrackClick(index)
                                            } else {
                                                val index = trackResults.indexOfFirst { it.id == track.id }
                                                if (index >= 0) viewModel.playTrackList(trackResults, index)
                                            }
                                        }))
                                }
                                if (paginationState is PaginationState.LoadingMore) add(CurvedWearRow("pagination-progress") { CircularProgressIndicator(Modifier.padding(12.dp)) })
                            }
                        } else if (selectedArtistId < 0) {
                            if (artistsLoading && artistResults.isEmpty()) add(CurvedWearRow("artists-loading") { CircularProgressIndicator(Modifier.padding(10.dp)) })
                            else if (artistResults.isEmpty()) add(CurvedWearRow("artists-empty") {
                                Text(if (query.isNotEmpty()) stringResource(R.string.no_artists_found) else stringResource(R.string.no_artists_available), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(trackItemWidthFraction).padding(10.dp), textAlign = TextAlign.Center)
                            }) else artistResults.forEach { artist ->
                                add(CurvedWearRow("artist-${artist.id}", LauncherRow(
                                    artist.name,
                                    pluralStringResource(R.plurals.artist_track_count, artist.trackCount, artist.trackCount)
                                ) {
                                    selectedArtistId = artist.id
                                    selectedArtistName = artist.name
                                    query = ""
                                }))
                            }
                        } else {
                            add(CurvedWearRow("artist-header-$selectedArtistId") {
                                ArtistHeader(selectedArtistName, compact, trackItemWidthFraction) {
                                    selectedArtistId = -1L
                                    selectedArtistName = ""
                                    query = ""
                                    viewModel.clearSelectedArtistTracks()
                                }
                            })
                            if (selectedArtistTracksLoading && artistTrackResults.isEmpty()) add(CurvedWearRow("artist-tracks-loading") { CircularProgressIndicator(Modifier.padding(10.dp)) })
                            else if (artistTrackResults.isEmpty()) add(CurvedWearRow("artist-tracks-empty") {
                                Text(if (query.isNotEmpty()) stringResource(R.string.no_music_found) else stringResource(R.string.no_tracks_for_artist), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(trackItemWidthFraction).padding(10.dp), textAlign = TextAlign.Center)
                            }) else artistTrackResults.forEachIndexed { index, track ->
                                add(CurvedWearRow("artist-track-${track.id}", LauncherRow(
                                        track.title, track.artist, art = if (showArt) track.albumArtUri else null,
                                        playing = track.id == currentTrackId
                                    ) { onPlayArtistTrack(artistTrackResults, index) }))
                            }
                        }
                    }
                    CurvedWearableList(
                        rows = rows,
                        modifier = Modifier.fillMaxSize(),
                        onNearEndChanged = { nearEnd = it }
                    )
                }
            }

            // 8) Show initial loading indicator during first load
            if (paginationState is PaginationState.LoadingFirst) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun SearchBox(
    query: String,
    onQueryChange: (String) -> Unit,
    hint: String,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val kb = LocalSoftwareKeyboardController.current
    Box(
        modifier
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 4.dp else 5.dp)
    ) {
        if (query.isBlank()) {
            Text(
                hint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f),
                modifier = Modifier.padding(start = 24.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle.Default.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = MaterialTheme.typography.bodyMedium.fontSize
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { kb?.hide() }),
                modifier = Modifier.weight(1f)
            )

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = stringResource(R.string.clear),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeChipsRow(
    selectedMode: LibraryMode,
    onModeSelected: (LibraryMode) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(bottom = if (compact) 2.dp else 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ModeChip(
            label = stringResource(R.string.library_mode_tracks),
            selected = selectedMode == LibraryMode.TRACKS,
            compact = compact,
            modifier = Modifier.weight(1f),
            onClick = { onModeSelected(LibraryMode.TRACKS) }
        )
        ModeChip(
            label = stringResource(R.string.library_mode_artists),
            selected = selectedMode == LibraryMode.ARTISTS,
            compact = compact,
            modifier = Modifier.weight(1f),
            onClick = { onModeSelected(LibraryMode.ARTISTS) }
        )
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 2.dp else 3.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun ArtistHeader(
    artistName: String,
    compact: Boolean,
    itemWidthFraction: Float,
    onBackToArtists: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(itemWidthFraction)
            .clickable(onClick = onBackToArtists)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(if (compact) 30.dp else 34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.all_artists), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(artistName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
