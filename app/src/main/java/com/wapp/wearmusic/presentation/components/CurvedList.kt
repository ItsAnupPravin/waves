package com.wapp.wearmusic.presentation.components

import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState

/** Adds the launcher’s horizontal C curve to a recycled Wear ScalingLazyColumn item.
 * Scaling and fading remain owned by ScalingLazyColumn so both effects share its
 * continuous position interpolation and natural drag/fling physics.
 */
fun Modifier.curvedListItem(state: ScalingLazyListState, index: Int): Modifier =
    graphicsLayer {
        val info = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
        if (info == null) {
            translationX = 0f
        } else {
            val viewportCenter = (state.layoutInfo.viewportStartOffset +
                state.layoutInfo.viewportEndOffset) / 2f
            val itemCenter = info.offset + info.size / 2f
            val halfViewport = ((state.layoutInfo.viewportEndOffset -
                state.layoutInfo.viewportStartOffset) / 2f).coerceAtLeast(1f)
            val distance = ((itemCenter - viewportCenter) / halfViewport).coerceIn(-1f, 1f)
            // The center sits leftmost; both ends of the visible arc roll toward
            // the display’s horizontal center, matching the stock Suunto launcher.
            translationX = 20.dp.toPx() * distance * distance
        }
    }

/** Slightly raises initial fling velocity while keeping the platform Wear decay curve. */
@Composable
fun rememberCurvedListFlingBehavior(): FlingBehavior {
    val platformBehavior = ScrollableDefaults.flingBehavior()
    return remember(platformBehavior) { ResponsiveFlingBehavior(platformBehavior, 1.22f) }
}

private class ResponsiveFlingBehavior(
    private val delegate: FlingBehavior,
    private val velocityBoost: Float
) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        val remaining = with(delegate) { performFling(initialVelocity * velocityBoost) }
        return remaining / velocityBoost
    }
}
