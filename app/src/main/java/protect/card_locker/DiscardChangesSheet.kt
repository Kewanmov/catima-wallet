package protect.card_locker

import android.app.Activity
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetDialog

object DiscardChangesSheet {
    @JvmStatic
    fun create(activity: Activity, onSave: Runnable, onLeave: Runnable): BottomSheetDialog {
        val sheet = BottomSheetDialog(activity)
        val content = activity.layoutInflater.inflate(R.layout.discard_changes_sheet, null)
        content.findViewById<View>(R.id.discard_sheet_save).setOnClickListener {
            sheet.dismiss()
            onSave.run()
        }
        content.findViewById<View>(R.id.discard_sheet_leave).setOnClickListener {
            sheet.dismiss()
            onLeave.run()
        }
        sheet.setContentView(content)
        return sheet
    }
}
