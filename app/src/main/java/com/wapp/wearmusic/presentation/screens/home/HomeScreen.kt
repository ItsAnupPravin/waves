package com.wapp.wearmusic.presentation.screens.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material3.ScreenScaffold
import com.wapp.wearmusic.presentation.components.LauncherRow
import com.wapp.wearmusic.R
import com.wapp.wearmusic.presentation.components.CurvedWearRow
import com.wapp.wearmusic.presentation.components.CurvedWearableList

/**
 * Home screen that serves as the entry point to the app
 * Shows buttons for Music Library, Settings, and About
 */
@Composable
fun HomeScreen(
    showNowPlaying: Boolean,
    onNowPlayingClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    val actions = buildList {
        if (showNowPlaying) add(LauncherRow(stringResource(R.string.now_playing),
            icon = android.R.drawable.ic_media_play, click = onNowPlayingClick))
        add(LauncherRow(stringResource(R.string.music_library), click = onLibraryClick))
        add(LauncherRow(stringResource(R.string.settings),
            icon = android.R.drawable.ic_menu_preferences, click = onSettingsClick))
        add(LauncherRow(stringResource(R.string.about),
            icon = android.R.drawable.ic_menu_info_details, click = onAboutClick))
    }

    ScreenScaffold { _ ->
        CurvedWearableList(
            rows = actions.map { CurvedWearRow(it.title, it) },
            modifier = Modifier.fillMaxSize()
        )
    }
}
