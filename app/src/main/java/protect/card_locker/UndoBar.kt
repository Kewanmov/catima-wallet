package protect.card_locker

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar

object UndoBar {
    private const val DURATION_MS = 4000
    private const val BACKGROUND = 0xFF1B1B1F.toInt()
    private const val ACTION = 0xFF9DB8FF.toInt()

    @JvmStatic
    fun show(anchor: View, text: CharSequence, undo: Runnable?) {
        val density = anchor.resources.displayMetrics.density
        val bar = Snackbar.make(anchor, text, DURATION_MS)
        if (undo != null) {
            bar.setAction(R.string.undo) { undo.run() }
        }
        bar.setTextColor(Color.WHITE)
        bar.setActionTextColor(ACTION)
        bar.view.background = GradientDrawable().apply {
            cornerRadius = 16 * density
            setColor(BACKGROUND)
        }
        bar.setBackgroundTint(BACKGROUND)
        bar.view.elevation = 10 * density
        bar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)?.textSize = 15f
        bar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_action)?.apply {
            textSize = 15f
            isAllCaps = false
        }
        bar.show()
    }
}
