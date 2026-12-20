package com.wapp.wearmusic.presentation.components

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.dispose
import coil.load
import com.wapp.wearmusic.R
import kotlin.math.roundToInt

data class LauncherRow(
    val title: String,
    val subtitle: String? = null,
    val icon: Int = R.drawable.ic_music_note,
    val art: Any? = null,
    val playing: Boolean = false,
    val click: () -> Unit
)

/** Keep the icon and text views alive while the recycler changes tracks. */
internal class LauncherHolder(context: Context) : RecyclerView.ViewHolder(LinearLayout(context)) {
    private val row = itemView as LinearLayout
    private fun dp(value: Int) = (value * row.resources.displayMetrics.density).roundToInt()
    private val icon = ImageView(context).apply {
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(0xff45434f.toInt())
        }
        clipToOutline = true
        scaleType = ImageView.ScaleType.CENTER_CROP
    }
    private fun label(size: Float) = TextView(row.context).apply {
        textSize = size
        setSingleLine()
        ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = false
        setTextColor(Color.LTGRAY)
    }
    private val title = label(14f)
    private val subtitle = label(11f)
    private var bound: LauncherRow? = null
    private var requestedArt: Any? = null
    private val accent = 0xff93e9ff.toInt()

    init {
        row.layoutParams = RecyclerView.LayoutParams(-1, dp(53))
        row.setOnClickListener { bound?.click?.invoke() }
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(dp(7), 0, dp(16), 0)
        row.addView(icon, dp(44), dp(44))
        row.addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
            addView(title)
            addView(subtitle)
        }, LinearLayout.LayoutParams(0, -2, 1f))
    }

    fun bind(data: LauncherRow) {
        title.text = if (data.playing) "▶  " + data.title else data.title
        title.setTextColor(if (data.playing) accent else Color.WHITE)
        subtitle.visibility = if (data.subtitle == null) View.GONE else View.VISIBLE
        subtitle.text = data.subtitle
        val previous = bound
        bound = data
        if (previous?.art != data.art || previous?.icon != data.icon) {
            if (requestedArt != null) icon.dispose()
            requestedArt = null
            val inset = dp(10)
            icon.setPadding(inset, inset, inset, inset)
            icon.setColorFilter(accent)
            icon.setImageResource(data.icon)
        }
    }

    fun loadVisibleArt() {
        val data = bound ?: return
        val art = data.art ?: return
        if (requestedArt == art) return
        requestedArt = art
        icon.clearColorFilter()
        icon.setPadding(0, 0, 0, 0)
        icon.load(art) {
            size(dp(44))
            crossfade(false)
            placeholder(data.icon)
            error(data.icon)
        }
    }
}
