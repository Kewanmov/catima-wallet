package protect.card_locker

import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.view.View
import androidx.core.view.WindowInsetsControllerCompat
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
        drawBehindNavigationBar(sheet)
        return sheet
    }

    @JvmStatic
    fun drawBehindNavigationBar(sheet: BottomSheetDialog) {
        val window = sheet.window ?: return
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightNavigationBars =
            !Utils.isDarkModeEnabled(sheet.context)
    }
}
