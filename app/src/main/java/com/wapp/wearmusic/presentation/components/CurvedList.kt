package com.wapp.wearmusic.presentation.components

import android.content.Context
import android.graphics.Color
import kotlin.math.abs
import kotlin.math.roundToInt
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.runtime.key
import androidx.recyclerview.widget.DiffUtil
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.wear.widget.WearableLinearLayoutManager
import androidx.wear.widget.WearableRecyclerView

/** A Compose row hosted in the native Wear launcher recycler. */
data class CurvedWearRow(
    val key: Any,
    val native: LauncherRow? = null,
    val content: @Composable () -> Unit = {}
)

/**
 * Uses native RecyclerView drag and fling handling with a round display curve.
 * Compose is retained for Waves row visuals and click handling.
 */
@Composable
fun CurvedWearableList(
    rows: List<CurvedWearRow>,
    modifier: Modifier = Modifier,
    onNearEndChanged: (Boolean) -> Unit = {}
) {
    val latestNearEndCallback = rememberUpdatedState(onNearEndChanged)
    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            LauncherRecycler(viewContext).apply {
                setBackgroundColor(Color.BLACK)
                isEdgeItemsCenteringEnabled = true
                isCircularScrollingGestureEnabled = false
                layoutManager = WearableLinearLayoutManager(
                    viewContext,
                    LauncherCurve()
                )
                itemAnimator = null
                setItemViewCacheSize(6)
                adapter = CurvedComposeAdapter()
                val list = this
                val settle = Runnable {
                    if (list.scrollState == RecyclerView.SCROLL_STATE_IDLE) {
                        for (i in 0 until list.childCount) {
                            (list.getChildViewHolder(list.getChildAt(i)) as? LauncherHolder)
                                ?.loadVisibleArt()
                        }
                        val manager = list.layoutManager as LinearLayoutManager
                        val count = manager.itemCount
                        latestNearEndCallback.value(count > 0 &&
                            manager.findLastVisibleItemPosition() >= count - 4)
                    }
                }
                fun scheduleIdleWork() {
                    list.removeCallbacks(settle)
                    if (list.scrollState == RecyclerView.SCROLL_STATE_IDLE) {
                        list.postDelayed(settle, 100)
                    }
                }
                addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> scheduleIdleWork() }
                addOnScrollListener(object : RecyclerView.OnScrollListener() {
                    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                        if (dx == 0 && dy == 0) scheduleIdleWork()
                    }

                    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                        scheduleIdleWork()
                    }
                })
            }
        },
        update = { recyclerView ->
            (recyclerView.adapter as CurvedComposeAdapter).replaceRows(rows)
        }
    )
}

/** Boost release speed only. RecyclerView still handles dragging, bounds,
 * interruption by a second touch and the native deceleration curve.
 */
private class LauncherRecycler(context: Context) : WearableRecyclerView(context) {
    private val maxBoost = 320f * resources.displayMetrics.density

    override fun fling(velocityX: Int, velocityY: Int): Boolean {
        val speed = abs(velocityY.toFloat())
        if (speed < minFlingVelocity) return super.fling(velocityX, velocityY)
        val extra = ((speed - minFlingVelocity) * 0.65f).coerceAtMost(maxBoost)
        val adjusted = (speed + extra).coerceAtMost(maxFlingVelocity.toFloat()).roundToInt()
        return super.fling(velocityX, if (velocityY < 0) -adjusted else adjusted)
    }
}

/** Fit icon centres and diameters at the middle, adjacent and outer rows
 * of the 454 px drawer. Pivot on the left to avoid double translation.
 */
private class LauncherCurve : WearableLinearLayoutManager.LayoutCallback() {
    override fun onLayoutFinished(child: View, parent: RecyclerView) {
        val radius = (parent.height * 0.5f).coerceAtLeast(1f)
        val distance = (child.top + child.height * 0.5f - radius) / radius
        val squared = (distance * distance).coerceAtMost(1f)
        val scale = 1f - squared * (0.82f - 0.42f * squared)
        child.pivotX = 0f
        child.translationX = parent.width * squared * (0.31f + 0.075f * squared)
        child.scaleX = scale
        child.scaleY = scale
    }
}

private class CurvedComposeAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var rows: List<CurvedWearRow> = emptyList()

    fun replaceRows(newRows: List<CurvedWearRow>) {
        val previous = rows
        if (previous == newRows) return
        val changes = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = previous.size
            override fun getNewListSize() = newRows.size
            override fun areItemsTheSame(old: Int, new: Int) =
                previous[old].key == newRows[new].key
            override fun areContentsTheSame(old: Int, new: Int) =
                previous[old] == newRows[new]
        }, false)
        rows = newRows
        changes.dispatchUpdatesTo(this)
    }

    override fun getItemViewType(position: Int) = if (rows[position].native == null) 0 else 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (viewType == 1) return LauncherHolder(parent.context)
        val view = ComposeView(parent.context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool)
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return CurvedComposeHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val row = rows[position]
        if (holder is LauncherHolder) return holder.bind(requireNotNull(row.native))
        (holder as CurvedComposeHolder).composeView.setContent { key(row.key) { row.content() } }
    }

    override fun getItemCount(): Int = rows.size
}

private class CurvedComposeHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)
