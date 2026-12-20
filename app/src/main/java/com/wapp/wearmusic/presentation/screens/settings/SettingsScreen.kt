package com.wapp.wearmusic.presentation.screens.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.wapp.wearmusic.R
import com.wapp.wearmusic.core.data.model.PlayerStyle
import com.wapp.wearmusic.presentation.viewmodel.SettingsViewModel
import com.wapp.wearmusic.presentation.components.CurvedWearRow
import com.wapp.wearmusic.presentation.components.CurvedWearableList

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    onBackClick: () -> Unit
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val scaffoldScrollState = rememberScalingLazyListState()
    val configuration = LocalConfiguration.current
    val minScreenDp = minOf(configuration.screenWidthDp, configuration.screenHeightDp)
    val compact = minScreenDp <= 220
    val horizontalPadding = if (compact) 10.dp else 14.dp

    val rows = listOf(
        CurvedWearRow("settings-title") {
            androidx.wear.compose.material3.ListHeader(Modifier.fillMaxWidth()) { Text(stringResource(R.string.settings)) }
        },
        CurvedWearRow("appearance-heading") {
            Text(stringResource(R.string.player_appearance), modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        },
        CurvedWearRow("style-classic") { SortOptionButton(stringResource(R.string.player_style_classic), settings.playerStyle == PlayerStyle.CLASSIC) { settingsViewModel.setPlayerStyle(PlayerStyle.CLASSIC) } },
        CurvedWearRow("style-neon-wave") { SortOptionButton(stringResource(R.string.player_style_neon_wave), settings.playerStyle == PlayerStyle.NEON_WAVE) { settingsViewModel.setPlayerStyle(PlayerStyle.NEON_WAVE) } },
        CurvedWearRow("style-compact") { SortOptionButton(stringResource(R.string.player_style_compact), settings.playerStyle == PlayerStyle.COMPACT) { settingsViewModel.setPlayerStyle(PlayerStyle.COMPACT) } },
        CurvedWearRow("style-neon-ring") { SortOptionButton(stringResource(R.string.player_style_neon_ring), settings.playerStyle == PlayerStyle.NEON_RING) { settingsViewModel.setPlayerStyle(PlayerStyle.NEON_RING) } },
        CurvedWearRow("show-art") { SettingSwitchButton(stringResource(R.string.show_album_art), settings.showAlbumArt, settingsViewModel::setShowAlbumArt) },
        CurvedWearRow("haptics") { SettingSwitchButton(stringResource(R.string.haptic_feedback), settings.hapticFeedback, settingsViewModel::setHapticFeedback) },
        CurvedWearRow("complication") { SettingSwitchButton(stringResource(R.string.enable_complication), settings.enableComplication, settingsViewModel::setEnableComplication) },
        CurvedWearRow("sort-heading") {
            Text(stringResource(R.string.sort_by), modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        },
        CurvedWearRow("sort-title") { SortOptionButton(stringResource(R.string.sort_by_title), settings.sortBy == "title") { settingsViewModel.setSortBy("title") } },
        CurvedWearRow("sort-artist") { SortOptionButton(stringResource(R.string.sort_by_artist), settings.sortBy == "artist") { settingsViewModel.setSortBy("artist") } },
        CurvedWearRow("sort-album") { SortOptionButton(stringResource(R.string.sort_by_album), settings.sortBy == "album") { settingsViewModel.setSortBy("album") } },
        CurvedWearRow("sort-date") { SortOptionButton(stringResource(R.string.sort_by_date_added), settings.sortBy == "dateAdded") { settingsViewModel.setSortBy("dateAdded") } }
    )

    ScreenScaffold(
        scrollState = scaffoldScrollState,
        edgeButton = {
            EdgeButton(
                onClick = onBackClick,
                buttonSize = if (compact) EdgeButtonSize.ExtraSmall else EdgeButtonSize.Small
            ) {
                Text(stringResource(R.string.back))
            }
        }
    ) { contentPadding ->
        CurvedWearableList(rows, Modifier.padding(contentPadding).padding(horizontal = horizontalPadding))
    }
}

@Composable
private fun SettingSwitchButton(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        SettingIcon()
        Spacer(Modifier.width(10.dp))
        Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Start, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        Text(if (checked) "On" else "Off", style = MaterialTheme.typography.labelSmall, color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SortOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        SettingIcon()
        Spacer(Modifier.width(10.dp))
        Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Start, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        if (selected) Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SettingIcon() {
    androidx.compose.foundation.layout.Box(Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
    }
}
