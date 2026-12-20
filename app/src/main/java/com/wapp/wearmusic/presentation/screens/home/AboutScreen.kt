package com.wapp.wearmusic.presentation.screens.home

import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.wapp.wearmusic.R
import com.wapp.wearmusic.presentation.components.CurvedWearRow
import com.wapp.wearmusic.presentation.components.CurvedWearableList

/**
 * About screen that shows information about the app
 */
@Composable
fun AboutScreen(
    onBackClick: () -> Unit
) {
    val scaffoldScrollState = rememberScalingLazyListState()
    val configuration = LocalConfiguration.current
    val minScreenDp = minOf(configuration.screenWidthDp, configuration.screenHeightDp)
    val compact = minScreenDp <= 220
    val horizontalPadding = if (compact) 8.dp else 12.dp
    val context = LocalContext.current
    val packageInfo = remember(context) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    android.content.pm.PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
        }.getOrNull()
    }
    val versionName = packageInfo?.versionName ?: "Not Specified"
    val versionCode = packageInfo?.let { PackageInfoCompat.getLongVersionCode(it).toString() } ?: "?"
    val versionLabel = stringResource(
        R.string.version_info_format,
        versionName,
        versionCode
    )

    val rows = listOf(
        CurvedWearRow("about-title") {
            ListHeader(modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.about)) }
        },
        CurvedWearRow("about-logo") {
            Column(Modifier.fillMaxWidth().padding(vertical = if (compact) 6.dp else 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(46.dp).clip(CircleShape).background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f), MaterialTheme.colorScheme.tertiary.copy(alpha = 0.85f)))), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(21.dp))
                }
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
            }
        },
        CurvedWearRow("about-description") { SurfaceInfo(stringResource(R.string.about_description), Modifier.fillMaxWidth(0.86f)) },
        CurvedWearRow("about-version") { SurfaceInfo(versionLabel, Modifier.fillMaxWidth(0.8f)) },
        CurvedWearRow("about-footer") {
            Text(stringResource(R.string.about_footer), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(0.86f).padding(top = 2.dp))
        }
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
        CurvedWearableList(rows, Modifier.fillMaxSize().padding(contentPadding).padding(horizontal = horizontalPadding))
    }
}

@Composable
private fun SurfaceInfo(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.padding(horizontal = 10.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview
@Composable
fun PreviewAboutScreen() {
    AboutScreen(
        onBackClick = { /* Do nothing */ }
    )
}
