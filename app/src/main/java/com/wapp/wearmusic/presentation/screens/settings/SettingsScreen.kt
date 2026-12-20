package com.wapp.wearmusic.presentation.screens.settings

import androidx.compose.foundation.layout.Arrangement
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
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.RadioButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.wapp.wearmusic.R
import com.wapp.wearmusic.core.data.model.PlayerStyle
import com.wapp.wearmusic.presentation.viewmodel.SettingsViewModel
import com.wapp.wearmusic.presentation.components.curvedListItem
import com.wapp.wearmusic.presentation.components.rememberCurvedListFlingBehavior

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    onBackClick: () -> Unit
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val listState = rememberScalingLazyListState()
    val flingBehavior = rememberCurvedListFlingBehavior()
    val configuration = LocalConfiguration.current
    val minScreenDp = minOf(configuration.screenWidthDp, configuration.screenHeightDp)
    val compact = minScreenDp <= 220
    val horizontalPadding = if (compact) 10.dp else 14.dp

    ScreenScaffold(
        scrollState = listState,
        edgeButton = {
            EdgeButton(
                onClick = onBackClick,
                buttonSize = if (compact) EdgeButtonSize.ExtraSmall else EdgeButtonSize.Small
            ) {
                Text(stringResource(R.string.back))
            }
        }
    ) {
        ScalingLazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.padding(horizontal = horizontalPadding),
            contentPadding = it,
            autoCentering = null,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                ListHeader(modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.settings))
                }
            }

            item {
                ListSubHeader(
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.player_appearance)) }
                )
            }
            item {
                SortOptionButton(
                    label = stringResource(R.string.player_style_classic),
                    selected = settings.playerStyle == PlayerStyle.CLASSIC,
                    onClick = { settingsViewModel.setPlayerStyle(PlayerStyle.CLASSIC) }, modifier = Modifier.curvedListItem(listState, 2)
                )
            }
            item {
                SortOptionButton(
                    label = stringResource(R.string.player_style_neon_wave),
                    selected = settings.playerStyle == PlayerStyle.NEON_WAVE,
                    onClick = { settingsViewModel.setPlayerStyle(PlayerStyle.NEON_WAVE) }, modifier = Modifier.curvedListItem(listState, 3)
                )
            }
            item {
                SortOptionButton(
                    label = stringResource(R.string.player_style_compact),
                    selected = settings.playerStyle == PlayerStyle.COMPACT,
                    onClick = { settingsViewModel.setPlayerStyle(PlayerStyle.COMPACT) }, modifier = Modifier.curvedListItem(listState, 4)
                )
            }
            item {
                SortOptionButton(
                    label = stringResource(R.string.player_style_neon_ring),
                    selected = settings.playerStyle == PlayerStyle.NEON_RING,
                    onClick = { settingsViewModel.setPlayerStyle(PlayerStyle.NEON_RING) }, modifier = Modifier.curvedListItem(listState, 5)
                )
            }

            item {
                SettingSwitchButton(
                    label = stringResource(R.string.show_album_art),
                    checked = settings.showAlbumArt,
                    onCheckedChange = settingsViewModel::setShowAlbumArt, modifier = Modifier.curvedListItem(listState, 6)
                )
            }
            item {
                SettingSwitchButton(
                    label = stringResource(R.string.haptic_feedback),
                    checked = settings.hapticFeedback,
                    onCheckedChange = settingsViewModel::setHapticFeedback, modifier = Modifier.curvedListItem(listState, 7)
                )
            }
            item {
                SettingSwitchButton(
                    label = stringResource(R.string.enable_complication),
                    checked = settings.enableComplication,
                    onCheckedChange = settingsViewModel::setEnableComplication, modifier = Modifier.curvedListItem(listState, 8)
                )
            }

            item {
                ListSubHeader(
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.sort_by)) }
                )
            }
            item {
                SortOptionButton(
                    label = stringResource(R.string.sort_by_title),
                    selected = settings.sortBy == "title",
                    onClick = { settingsViewModel.setSortBy("title") }, modifier = Modifier.curvedListItem(listState, 10)
                )
            }
            item {
                SortOptionButton(
                    label = stringResource(R.string.sort_by_artist),
                    selected = settings.sortBy == "artist",
                    onClick = { settingsViewModel.setSortBy("artist") }, modifier = Modifier.curvedListItem(listState, 11)
                )
            }
            item {
                SortOptionButton(
                    label = stringResource(R.string.sort_by_album),
                    selected = settings.sortBy == "album",
                    onClick = { settingsViewModel.setSortBy("album") }, modifier = Modifier.curvedListItem(listState, 12)
                )
            }
            item {
                SortOptionButton(
                    label = stringResource(R.string.sort_by_date_added),
                    selected = settings.sortBy == "dateAdded",
                    onClick = { settingsViewModel.setSortBy("dateAdded") }, modifier = Modifier.curvedListItem(listState, 13)
                )
            }

        }
    }
}

@Composable
private fun SettingSwitchButton(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        SettingIcon()
        Spacer(Modifier.width(10.dp))
        Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Start, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(if (checked) "On" else "Off", style = MaterialTheme.typography.labelSmall, color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SortOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        SettingIcon()
        Spacer(Modifier.width(10.dp))
        Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Start, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        if (selected) Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SettingIcon() {
    androidx.compose.foundation.layout.Box(Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
    }
}
