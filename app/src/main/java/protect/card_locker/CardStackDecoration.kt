package protect.card_locker

import android.graphics.Rect
import android.util.TypedValue
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class CardStackDecoration(private val peekDp: Float) : RecyclerView.ItemDecoration() {
    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val position = parent.getChildAdapterPosition(view)
        if (position <= 0) {
            outRect.set(0, 0, 0, 0)
            return
        }
        val metrics = parent.resources.displayMetrics
        if ((parent.adapter as? LoyaltyCardCursorAdapter)?.isExpanded(position - 1) == true) {
            outRect.set(0, TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16f, metrics).toInt(), 0, 0)
            return
        }
        val rowMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 5f, metrics)
        val peek = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, peekDp, metrics)
        val cardWidth = parent.width - parent.paddingLeft - parent.paddingRight - 2 * rowMargin
        if (cardWidth <= 0) {
            outRect.set(0, 0, 0, 0)
            return
        }
        val cardHeight = cardWidth * CARD_RATIO + 2 * rowMargin
        outRect.set(0, -(cardHeight - peek).toInt().coerceAtLeast(0), 0, 0)
    }

    companion object {
        const val CARD_RATIO = 53.98f / 85.6f
    }
}
