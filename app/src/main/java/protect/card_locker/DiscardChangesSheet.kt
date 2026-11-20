package protect.card_locker

import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.view.View
import android.content.res.ColorStateList
import android.widget.Button
import com.google.android.material.button.MaterialButton
import com.google.android.material.color.MaterialColors
import android.widget.TextView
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
    @JvmOverloads
    fun confirm(
        activity: Activity,
        title: Int,
        message: Int,
        confirmText: Int,
        onConfirm: Runnable,
        destructive: Boolean = false,
        onCancel: Runnable? = null
    ): BottomSheetDialog {
        val sheet = BottomSheetDialog(activity)
        var confirmed = false
        val content = activity.layoutInflater.inflate(R.layout.discard_changes_sheet, null)
        content.findViewById<TextView>(R.id.discard_sheet_title).apply {
            setText(title)
            visibility = View.VISIBLE
        }
        content.findViewById<TextView>(R.id.discard_sheet_message).setText(message)
        content.findViewById<MaterialButton>(R.id.discard_sheet_save).apply {
            setText(confirmText)
            if (destructive) {
                backgroundTintList = ColorStateList.valueOf(MaterialColors.getColor(this, androidx.appcompat.R.attr.colorError))
                setTextColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnError))
            }
            setOnClickListener {
                confirmed = true
                sheet.dismiss()
                onConfirm.run()
            }
        }
        content.findViewById<Button>(R.id.discard_sheet_leave).apply {
            setText(R.string.cancel)
            setOnClickListener { sheet.dismiss() }
        }
        sheet.setOnDismissListener {
            if (!confirmed) onCancel?.run()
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
