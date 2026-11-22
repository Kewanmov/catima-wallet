package protect.card_locker.preferences

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.SweepGradient
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.OvalShape
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceViewHolder
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import protect.card_locker.AppBackgrounds
import protect.card_locker.CardStyleDrawable
import protect.card_locker.R
import protect.card_locker.shared.ForegroundColorHelper

private fun Context.dp(value: Float): Int = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics).toInt()

private fun View.attrColor(attr: Int): Int = MaterialColors.getColor(this, attr)

class SegmentedPreference(context: Context, attrs: AttributeSet?) : ListPreference(context, attrs) {
    init {
        layoutResource = R.layout.preference_segmented
    }

    override fun onClick() {}

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        holder.itemView.isClickable = false
        holder.itemView.background = null
        holder.findViewById(android.R.id.summary)?.visibility = View.GONE
        if (parent is PreferenceCategory && parent?.title?.toString() == title?.toString()) {
            holder.findViewById(android.R.id.title)?.visibility = View.GONE
        }
        val group = holder.findViewById(R.id.segmented_group) as LinearLayout
        group.removeAllViews()
        group.background = GradientDrawable().apply {
            cornerRadius = context.dp(12f).toFloat()
            setColor(group.attrColor(android.R.attr.colorBackground))
        }
        val values = entryValues ?: return
        val labels = entries ?: return
        val selectedBackground = GradientDrawable().apply {
            cornerRadius = context.dp(10f).toFloat()
            setColor(group.attrColor(com.google.android.material.R.attr.colorSurface))
        }
        values.forEachIndexed { index, rawValue ->
            val itemValue = rawValue.toString()
            val selected = itemValue == value
            val segment = TextView(context).apply {
                text = labels[index]
                gravity = Gravity.CENTER
                textSize = 14f
                maxLines = 1
                androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(this, 9, 14, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                minHeight = context.dp(40f)
                setPadding(context.dp(6f), context.dp(8f), context.dp(6f), context.dp(8f))
                setTextColor(group.attrColor(if (selected) com.google.android.material.R.attr.colorOnSurface else com.google.android.material.R.attr.colorOnSurfaceVariant))
                background = if (selected) selectedBackground.constantState?.newDrawable()?.mutate() else null
                if (selected) elevation = context.dp(1f).toFloat()
                isSelected = selected
                contentDescription = "${title}: ${labels[index]}"
                setOnClickListener {
                    if (itemValue != value && callChangeListener(itemValue)) {
                        value = itemValue
                    }
                }
            }
            group.addView(segment, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
    }
}

class ColorSwatchPreference(context: Context, attrs: AttributeSet?) : ListPreference(context, attrs) {
    init {
        layoutResource = R.layout.preference_swatches
    }

    override fun onClick() {}

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        holder.itemView.isClickable = false
        holder.itemView.background = null
        holder.findViewById(android.R.id.title)?.visibility = View.GONE
        holder.findViewById(android.R.id.summary)?.visibility = View.GONE
        val rows = holder.findViewById(R.id.swatch_rows) as LinearLayout
        val nameView = holder.findViewById(R.id.swatch_name) as TextView
        rows.removeAllViews()
        val values = entryValues ?: return
        val labels = entries ?: return
        val perRow = 7
        var row: LinearLayout? = null
        values.forEachIndexed { index, rawValue ->
            if (index % perRow == 0) {
                row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                rows.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            }
            val itemValue = rawValue.toString()
            row!!.addView(createSwatch(itemValue, labels[index].toString(), itemValue == value), LinearLayout.LayoutParams(0, context.dp(46f), 1f))
        }
        val selectedIndex = values.indexOfFirst { it.toString() == value }
        nameView.text = if (selectedIndex >= 0) labels[selectedIndex] else ""
    }

    private fun createSwatch(itemValue: String, label: String, selected: Boolean): View {
        val cell = FrameLayout(context)
        val size = context.dp(38f)
        val ring = View(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                if (selected) setStroke(context.dp(2.5f), cell.attrColor(com.google.android.material.R.attr.colorOnSurface))
            }
        }
        cell.addView(ring, FrameLayout.LayoutParams(context.dp(44f), context.dp(44f), Gravity.CENTER))

        val swatch: View = when (itemValue) {
            AppBackgrounds.CUSTOM -> View(context).apply {
                background = ShapeDrawable(OvalShape()).apply {
                    paint.shader = SweepGradient(size / 2f, size / 2f, intArrayOf(Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED), null)
                }
            }
            AppBackgrounds.PHOTO -> ImageView(context).apply {
                setImageResource(R.drawable.baseline_image_24)
                scaleType = ImageView.ScaleType.CENTER
                imageTintList = ColorStateList.valueOf(cell.attrColor(com.google.android.material.R.attr.colorOnSurfaceVariant))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(cell.attrColor(android.R.attr.colorBackground))
                    setStroke(context.dp(1f), cell.attrColor(com.google.android.material.R.attr.colorOutlineVariant))
                }
            }
            else -> View(context).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(when {
                        itemValue == "default" -> cell.attrColor(com.google.android.material.R.attr.colorOnSurface)
                        itemValue.startsWith("#") -> Color.parseColor(itemValue)
                        else -> AppBackgrounds.find(itemValue).lightBg
                    })
                    setStroke(context.dp(1f), Color.argb(30, 0, 0, 0))
                }
            }
        }
        cell.addView(swatch, FrameLayout.LayoutParams(size, size, Gravity.CENTER))
        cell.contentDescription = label
        cell.isSelected = selected
        cell.setOnClickListener {
            if (callChangeListener(itemValue)) {
                value = itemValue
            }
        }
        return cell
    }
}

class ThemePresetsPreference(context: Context, attrs: AttributeSet?) : Preference(context, attrs) {
    init {
        layoutResource = R.layout.preference_theme_presets
        isSelectable = false
    }

    private val presetColors = listOf(
        intArrayOf(0xFFE44430.toInt(), 0xFF1E4FD0.toInt(), 0xFF16935F.toInt()),
        intArrayOf(0xFF16171B.toInt(), 0xFF6D2EE0.toInt(), 0xFFC6F432.toInt()),
        intArrayOf(0xFFF2C9BC.toInt(), 0xFFC7DCCB.toInt(), 0xFFC9CCF0.toInt()),
        intArrayOf(0xFF2E323A.toInt(), 0xFF8E939B.toInt(), 0xFFE3E5E8.toInt())
    )

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        holder.itemView.background = null
        holder.findViewById(android.R.id.summary)?.visibility = View.GONE
        val values = context.resources.getStringArray(R.array.theme_preset_values)
        val names = context.resources.getStringArray(R.array.theme_preset_value_strings)
        val current = sharedPreferences?.getString(key, null)
        val ids = intArrayOf(R.id.preset_0, R.id.preset_1, R.id.preset_2, R.id.preset_3)
        ids.forEachIndexed { index, id ->
            val card = holder.findViewById(id) as MaterialCardView
            val selected = values[index] == current
            card.strokeWidth = if (selected) context.dp(2f) else 0
            card.strokeColor = card.attrColor(androidx.appcompat.R.attr.colorPrimary)
            card.setCardBackgroundColor(card.attrColor(com.google.android.material.R.attr.colorSurface))
            card.isSelected = selected
            card.contentDescription = names[index]
            val content = card.getChildAt(0) as LinearLayout
            (content.getChildAt(1) as TextView).text = names[index]
            val dots = content.getChildAt(0) as LinearLayout
            dots.removeAllViews()
            presetColors[index].forEachIndexed { dotIndex, color ->
                val dot = View(context).apply {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(color)
                        val surface = card.attrColor(com.google.android.material.R.attr.colorSurface)
                        val lowContrast = androidx.core.graphics.ColorUtils.calculateContrast(color, surface or 0xFF000000.toInt()) < 1.6
                        setStroke(context.dp(if (lowContrast) 1.5f else 2f), if (lowContrast) card.attrColor(com.google.android.material.R.attr.colorOutline) else surface)
                    }
                }
                val params = LinearLayout.LayoutParams(context.dp(26f), context.dp(26f))
                if (dotIndex > 0) params.marginStart = -context.dp(6f)
                dots.addView(dot, params)
            }
            card.setOnClickListener { callChangeListener(values[index]) }
        }
    }
}

private fun Context.appFontTypeface(): android.graphics.Typeface? {
    val value = android.util.TypedValue()
    if (!theme.resolveAttribute(R.attr.appFont, value, true) || value.resourceId == 0) return null
    return try {
        androidx.core.content.res.ResourcesCompat.getFont(this, value.resourceId)
    } catch (e: android.content.res.Resources.NotFoundException) {
        null
    }
}

class MiniPreviewPreference(context: Context, attrs: AttributeSet?) : Preference(context, attrs) {
    init {
        layoutResource = R.layout.preference_mini_preview
        isSelectable = false
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        holder.itemView.background = null
        holder.itemView.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        val stack = holder.findViewById(R.id.mini_stack) as FrameLayout
        stack.removeAllViews()
        val settings = Settings(context)
        val names = context.resources.getStringArray(R.array.settings_preview_card_names)
        val colors = intArrayOf(0xFFE44430.toInt(), 0xFF1E4FD0.toInt(), 0xFF16935F.toInt())
        val density = context.resources.displayMetrics.density
        colors.forEachIndexed { index, color ->
            val card = MaterialCardView(context).apply {
                radius = context.dp(settings.cardRadiusDp * 0.8f).toFloat()
                cardElevation = if (settings.cardShadows) context.dp(3f).toFloat() else 0f
                strokeWidth = 0
            }
            val face = FrameLayout(context).apply {
                background = CardStyleDrawable(color, settings.cardStyle, settings.cardPattern, density, settings.cardRadiusDp * 0.8f)
            }
            val label = TextView(context).apply {
                text = names[index]
                textSize = 15f
                setTypeface(context.appFontTypeface(), android.graphics.Typeface.BOLD)
                setTextColor(if (ForegroundColorHelper.needsDarkForeground(color)) Color.BLACK else Color.WHITE)
                setPadding(context.dp(16f), context.dp(10f), context.dp(16f), 0)
            }
            face.addView(label)
            card.addView(face, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
            val params = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, context.dp(120f))
            params.topMargin = context.dp(40f) * index
            stack.addView(card, params)
        }
    }
}

class ResetAppearancePreference(context: Context, attrs: AttributeSet?) : Preference(context, attrs) {
    init {
        layoutResource = R.layout.preference_reset_button
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        holder.itemView.background = null
        holder.findViewById(android.R.id.title)?.visibility = View.GONE
        holder.findViewById(android.R.id.summary)?.visibility = View.GONE
        holder.itemView.setOnClickListener(null)
        holder.itemView.isClickable = false
        holder.itemView.isFocusable = false
        val button = holder.findViewById(R.id.reset_button)
        button.setOnClickListener { onPreferenceClickListener?.onPreferenceClick(this) }
    }
}

class SettingsGroupDecoration(private val context: Context, private val rootProvider: () -> PreferenceGroup?) : RecyclerView.ItemDecoration() {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val divider = Paint(Paint.ANTI_ALIAS_FLAG)
    private val radius = context.dp(20f).toFloat()
    private val gap = context.dp(16f)
    private val dividerInset = context.dp(16f).toFloat()

    private fun flatten(group: PreferenceGroup, out: MutableList<Preference>) {
        for (i in 0 until group.preferenceCount) {
            val preference = group.getPreference(i)
            if (!preference.isVisible) continue
            out.add(preference)
            if (preference is PreferenceGroup && preference !is androidx.preference.PreferenceScreen) {
                flatten(preference, out)
            }
        }
    }

    private fun items(): List<Preference> {
        val root = rootProvider() ?: return emptyList()
        val list = mutableListOf<Preference>()
        flatten(root, list)
        return list
    }

    private fun isBoxed(preference: Preference?): Boolean =
        preference != null && preference !is PreferenceCategory && preference !is ThemePresetsPreference && preference !is ResetAppearancePreference

    private fun isSolo(preference: Preference?): Boolean = preference is MiniPreviewPreference

    private fun startsGroup(list: List<Preference>, position: Int): Boolean {
        val current = list.getOrNull(position)
        val previous = list.getOrNull(position - 1)
        return !isBoxed(previous) || isSolo(current) || isSolo(previous)
    }

    private fun endsGroup(list: List<Preference>, position: Int): Boolean {
        val current = list.getOrNull(position)
        val next = list.getOrNull(position + 1)
        return !isBoxed(next) || isSolo(current) || isSolo(next)
    }

    override fun getItemOffsets(outRect: android.graphics.Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val position = parent.getChildAdapterPosition(view)
        if (position == RecyclerView.NO_POSITION) return
        val list = items()
        val preference = list.getOrNull(position) ?: return
        if (isBoxed(preference) && endsGroup(list, position) && position < list.size - 1) {
            outRect.bottom = gap
        }
    }

    override fun onDraw(canvas: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        val list = items()
        fill.color = MaterialColors.getColor(parent, com.google.android.material.R.attr.colorSurface)
        divider.color = MaterialColors.getColor(parent, com.google.android.material.R.attr.colorOutlineVariant)
        divider.strokeWidth = context.resources.displayMetrics.density
        val left = parent.paddingLeft.toFloat()
        val right = (parent.width - parent.paddingRight).toFloat()
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            val position = parent.getChildAdapterPosition(child)
            if (position == RecyclerView.NO_POSITION) continue
            val preference = list.getOrNull(position)
            if (!isBoxed(preference)) continue
            val first = startsGroup(list, position)
            val last = endsGroup(list, position)
            val top = child.top + child.translationY
            val bottom = child.bottom + child.translationY
            val topRadius = if (first) radius else 0f
            val bottomRadius = if (last) radius else 0f
            val path = Path()
            path.addRoundRect(
                RectF(left, top, right, bottom),
                floatArrayOf(topRadius, topRadius, topRadius, topRadius, bottomRadius, bottomRadius, bottomRadius, bottomRadius),
                Path.Direction.CW
            )
            canvas.drawPath(path, fill)
            if (!last) {
                canvas.drawLine(left + dividerInset, bottom, right - dividerInset, bottom, divider)
            }
        }
    }
}
