package protect.card_locker.preferences

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.MenuItem
import android.view.ViewGroup
import android.graphics.drawable.GradientDrawable
import com.google.android.material.color.MaterialColors
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import androidx.activity.result.contract.ActivityResultContracts
import com.jaredrummler.android.colorpicker.ColorPickerDialog
import com.jaredrummler.android.colorpicker.ColorPickerDialogListener
import protect.card_locker.AboutActivity
import protect.card_locker.AppBackgroundPhoto
import protect.card_locker.BuildConfig
import protect.card_locker.ImportExportActivity
import protect.card_locker.ManageGroupsActivity
import protect.card_locker.CatimaAppCompatActivity
import protect.card_locker.MainActivity
import protect.card_locker.R
import protect.card_locker.Utils
import protect.card_locker.databinding.SettingsActivityBinding
import protect.card_locker.shared.BluetoothPermissionHelper
import protect.card_locker.shared.WearBluetoothSecurity
import protect.card_locker.wearos.BluetoothPairingNotificationManager
import protect.card_locker.wearos.WearSyncPermissionRequester

class SettingsActivity : CatimaAppCompatActivity(), ColorPickerDialogListener {

    private lateinit var binding: SettingsActivityBinding
    var reloadMain: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = SettingsActivityBinding.inflate(layoutInflater)
        setTitle(R.string.settings)
        setContentView(binding.root)
        Utils.applyWindowInsets(binding.root)
        val toolbar = binding.toolbar
        setSupportActionBar(toolbar)
        enableToolbarBackButton()
        toolbar.isTitleCentered = true

        if (Utils.isPhotoBackground(this)) {
            val container = binding.settingsContainer
            val margin = (16 * resources.displayMetrics.density).toInt()
            (container.layoutParams as ViewGroup.MarginLayoutParams).apply {
                leftMargin = margin
                rightMargin = margin
                bottomMargin = margin
            }
            container.background = GradientDrawable().apply {
                setColor(MaterialColors.getColor(container, com.google.android.material.R.attr.colorSurface))
                cornerRadius = 20 * resources.displayMetrics.density
            }
            container.clipToOutline = true
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.settings_container, SettingsFragment.newInstance(R.xml.preferences, R.string.settings))
                .commit()
        } else {
            reloadMain = savedInstanceState.getBoolean(RELOAD_MAIN_STATE)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateBack()
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(RELOAD_MAIN_STATE, reloadMain)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId

        if (id == android.R.id.home) {
            navigateBack()
            return true
        }

        return super.onOptionsItemSelected(item)
    }

    private fun navigateBack() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        } else {
            finishSettingsActivity()
        }
    }

    override fun onColorSelected(dialogId: Int, color: Int) {
        val prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(this)
        prefs.edit()
            .putInt(getString(R.string.settings_key_bg_custom_color), color)
            .putString(getString(R.string.settings_key_app_background), getString(R.string.settings_key_bg_custom))
            .apply()
        reloadMain = true
        recreate()
    }

    override fun onDialogDismissed(dialogId: Int) {}

    fun openSection(xmlRes: Int, titleRes: Int) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.settings_container, SettingsFragment.newInstance(xmlRes, titleRes))
            .addToBackStack(null)
            .commit()
    }

    private fun finishSettingsActivity() {
        if (reloadMain) {
            val intent = Intent()
            intent.putExtra(MainActivity.RESTART_ACTIVITY_INTENT, true)
            setResult(RESULT_OK, intent)
        } else {
            setResult(RESULT_OK)
        }
        finish()
    }

    class SettingsFragment : PreferenceFragmentCompat() {
        private lateinit var wearSyncPermissionRequester: WearSyncPermissionRequester
        private var currentDevicesDialog: AlertDialog? = null
        private var currentDevicesDialogIsBlocked: Boolean = false
        private val devicesChangedReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action != BluetoothPairingNotificationManager.ACTION_DEVICES_CHANGED) {
                    return
                }
                findPreference<Preference>(getString(R.string.settings_key_wear_sync_devices))?.let { updateWearSyncAllowedDevicesSummary(it) }
                findPreference<Preference>(getString(R.string.settings_key_wear_sync_blocked_devices))?.let { updateWearSyncBlockedDevicesSummary(it) }
                if (currentDevicesDialog?.isShowing != true) {
                    return
                }
                val isBlocked = currentDevicesDialogIsBlocked
                currentDevicesDialog?.dismiss()
                if (isBlocked) {
                    showWearSyncBlockedDevicesDialog()
                } else {
                    showWearSyncAllowedDevicesDialog()
                }
            }
        }

        override fun onResume() {
            super.onResume()
            wearSyncPermissionRequester.synchronize()
            requireActivity().setTitle(requireArguments().getInt(ARG_TITLE))
            updateSectionSummaries()
            findPreference<Preference>(getString(R.string.settings_key_wear_sync_devices))?.let { updateWearSyncAllowedDevicesSummary(it) }
            findPreference<Preference>(getString(R.string.settings_key_wear_sync_blocked_devices))?.let { updateWearSyncBlockedDevicesSummary(it) }
            ContextCompat.registerReceiver(
                requireContext(),
                devicesChangedReceiver,
                IntentFilter(BluetoothPairingNotificationManager.ACTION_DEVICES_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        override fun onPause() {
            super.onPause()
            requireContext().unregisterReceiver(devicesChangedReceiver)
        }

        override fun onCreateRecyclerView(inflater: LayoutInflater, parent: ViewGroup, savedInstanceState: Bundle?): RecyclerView {
            val recyclerView = super.onCreateRecyclerView(inflater, parent, savedInstanceState)
            val horizontal = (16 * resources.displayMetrics.density).toInt()
            val vertical = (8 * resources.displayMetrics.density).toInt()
            recyclerView.setPadding(horizontal, vertical, horizontal, vertical)
            recyclerView.clipToPadding = false
            recyclerView.addItemDecoration(SettingsGroupDecoration(requireContext()) { preferenceScreen })
            return recyclerView
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
            setDivider(null)
        }

        private fun refreshPreviews() {
            view?.post { listView?.adapter?.notifyDataSetChanged() }
        }

        private fun setupResetAppearance() {
            findPreference<Preference>("settings_reset_appearance")?.setOnPreferenceClickListener {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.settings_reset_appearance_title)
                    .setMessage(R.string.settings_reset_appearance_message)
                    .setPositiveButton(R.string.settings_reset) { _, _ ->
                        val keys = listOf(
                            R.string.settings_key_theme,
                            R.string.settings_key_oled_dark,
                            R.string.settings_key_dynamic_colors,
                            R.string.settings_key_app_background,
                            R.string.settings_key_bg_custom_color,
                            R.string.settings_key_bg_photo_dim,
                            R.string.settings_key_card_style,
                            R.string.settings_key_card_pattern,
                            R.string.settings_key_card_list_style,
                            R.string.settings_key_stack_density,
                            R.string.settings_key_theme_preset,
                            R.string.settings_key_accent,
                            R.string.settings_key_font_size,
                            R.string.settings_key_font_family,
                            R.string.settings_key_card_radius,
                            R.string.settings_key_card_shadows,
                            R.string.settings_key_animations,
                            R.string.settings_key_show_balance,
                            R.string.settings_key_show_number,
                            R.string.settings_key_show_search,
                            R.string.settings_key_show_tabs,
                            R.string.settings_key_large_barcode,
                            R.string.settings_key_show_note
                        )
                        val editor = preferenceManager.sharedPreferences!!.edit()
                        keys.forEach { editor.remove(getString(it)) }
                        editor.apply()
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                        refreshActivity()
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
                true
            }
        }

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            wearSyncPermissionRequester = WearSyncPermissionRequester(this, requireContext())

            addPreferencesFromResource(requireArguments().getInt(ARG_XML))

            setupSections()
            setupResetAppearance()
            setupHomeLinks()
            setupCardStylePreferences()
            setupDataLinks()
            setupThemePreference()
            setupOledDarkPreference()
            setupDynamicColorsPreference()
            setupAppearancePreferences()
            setupLocalePreference()
            setupCrashReporterPreference()
            setupWearSyncPreference()
            setupWearSyncDevicePreferences()
        }

        private fun setupThemePreference() {
            val themePreference = findPreference<ListPreference>(getString(R.string.settings_key_theme))
            themePreference?.setOnPreferenceChangeListener { _, o ->
                when (o.toString()) {
                    getString(R.string.settings_key_light_theme) -> {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                    }
                    getString(R.string.settings_key_dark_theme) -> {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                    }
                    else -> {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                    }
                }
                true
            }
        }

        private fun setupOledDarkPreference() {
            val oledDarkPreference = findPreference<Preference>(getString(R.string.settings_key_oled_dark))
            oledDarkPreference?.setOnPreferenceChangeListener { _, _ ->
                refreshActivity()
                true
            }
        }

        private fun setupAppearancePreferences() {
            findPreference<Preference>(getString(R.string.settings_key_app_background))?.setOnPreferenceChangeListener { _, value ->
                when (value.toString()) {
                    getString(R.string.settings_key_bg_custom) -> {
                        showBackgroundColorPicker()
                        false
                    }
                    getString(R.string.settings_key_bg_photo) -> {
                        pickBackgroundPhoto.launch("image/*")
                        false
                    }
                    else -> {
                        refreshActivity()
                        true
                    }
                }
            }
            findPreference<Preference>(getString(R.string.settings_key_bg_custom_color))?.setOnPreferenceClickListener {
                showBackgroundColorPicker()
                true
            }
            findPreference<Preference>("settings_bg_photo_pick")?.setOnPreferenceClickListener {
                pickBackgroundPhoto.launch("image/*")
                true
            }
            findPreference<Preference>(getString(R.string.settings_key_bg_photo_dim))?.setOnPreferenceChangeListener { _, _ ->
                view?.post { refreshActivity() }
                true
            }
            val background = preferenceManager.sharedPreferences?.getString(getString(R.string.settings_key_app_background), null)
            findPreference<Preference>(getString(R.string.settings_key_bg_custom_color))?.isVisible = background == getString(R.string.settings_key_bg_custom)
            findPreference<Preference>("settings_bg_photo_pick")?.isVisible = background == getString(R.string.settings_key_bg_photo)
            findPreference<Preference>(getString(R.string.settings_key_bg_photo_dim))?.isVisible = background == getString(R.string.settings_key_bg_photo)

            findPreference<Preference>(getString(R.string.settings_key_theme_preset))?.setOnPreferenceChangeListener { _, value ->
                val prefs = preferenceManager.sharedPreferences!!
                val theme: Int
                val background: Int
                val listStyle: Int
                val density: Int
                val accent: String
                val radius: Int
                val shadows: Boolean
                val cardStyle: Int
                val pattern: Int
                when (value.toString()) {
                    getString(R.string.settings_key_preset_night) -> {
                        theme = R.string.settings_key_dark_theme
                        background = R.string.settings_key_bg_graphite
                        listStyle = R.string.settings_key_card_list_style_stack
                        density = R.string.settings_key_density_normal
                        accent = "#6B2BD9"
                        radius = 24
                        shadows = true
                        cardStyle = R.string.settings_key_card_style_glass
                        pattern = R.string.settings_key_card_pattern_none
                    }
                    getString(R.string.settings_key_preset_soft) -> {
                        theme = R.string.settings_key_light_theme
                        background = R.string.settings_key_bg_lavender
                        listStyle = R.string.settings_key_card_list_style_stack
                        density = R.string.settings_key_density_loose
                        accent = "#0E8F5A"
                        radius = 30
                        shadows = false
                        cardStyle = R.string.settings_key_card_style_gradient
                        pattern = R.string.settings_key_card_pattern_dots
                    }
                    getString(R.string.settings_key_preset_strict) -> {
                        theme = R.string.settings_key_light_theme
                        background = R.string.settings_key_bg_steel
                        listStyle = R.string.settings_key_card_list_style_grid
                        density = R.string.settings_key_density_compact
                        accent = "default"
                        radius = 8
                        shadows = false
                        cardStyle = R.string.settings_key_card_style_outline
                        pattern = R.string.settings_key_card_pattern_lines
                    }
                    else -> {
                        theme = R.string.settings_key_system_theme
                        background = R.string.settings_key_bg_steel
                        listStyle = R.string.settings_key_card_list_style_stack
                        density = R.string.settings_key_density_normal
                        accent = "default"
                        radius = 20
                        shadows = true
                        cardStyle = R.string.settings_key_card_style_flat
                        pattern = R.string.settings_key_card_pattern_none
                    }
                }
                prefs.edit()
                    .putString(getString(R.string.settings_key_theme), getString(theme))
                    .putString(getString(R.string.settings_key_app_background), getString(background))
                    .putString(getString(R.string.settings_key_card_list_style), getString(listStyle))
                    .putString(getString(R.string.settings_key_stack_density), getString(density))
                    .putString(getString(R.string.settings_key_accent), accent)
                    .putInt(getString(R.string.settings_key_card_radius), radius)
                    .putBoolean(getString(R.string.settings_key_card_shadows), shadows)
                    .putString(getString(R.string.settings_key_card_style), getString(cardStyle))
                    .putString(getString(R.string.settings_key_card_pattern), getString(pattern))
                    .putString(getString(R.string.settings_key_theme_preset), value.toString())
                    .apply()
                AppCompatDelegate.setDefaultNightMode(
                    when (theme) {
                        R.string.settings_key_light_theme -> AppCompatDelegate.MODE_NIGHT_NO
                        R.string.settings_key_dark_theme -> AppCompatDelegate.MODE_NIGHT_YES
                        else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                    }
                )
                refreshActivity()
                false
            }
        }

        private fun setupDynamicColorsPreference() {
            val dynamicColorsPreference = findPreference<Preference>(getString(R.string.settings_key_dynamic_colors)) ?: return
            dynamicColorsPreference.isVisible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            dynamicColorsPreference.setOnPreferenceChangeListener { _, _ ->
                refreshActivity()
                true
            }
        }

        private fun setupLocalePreference() {
            val localePreference =
                findPreference<ListPreference>(getString(R.string.settings_key_locale)) ?: return
            localePreference.let {
                val entryValues = it.entryValues
                val entries = entryValues.map { entry ->
                    if (entry.isEmpty()) {
                        getString(R.string.settings_system_locale)
                    } else {
                        val entryLocale = Utils.stringToLocale(entry.toString())
                        entryLocale.getDisplayName(entryLocale)
                    }
                }
                it.entries = entries.toTypedArray()

                // Make locale picker preference in sync with system settings
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val sysLocale = AppCompatDelegate.getApplicationLocales()[0]
                    if (sysLocale == null) {
                        // Corresponds to "System"
                        it.value = ""
                    } else {
                        // Need to set preference's value to one of localePreference.getEntryValues() to match the locale.
                        // Locale.toLanguageTag() theoretically should be one of the values in localePreference.getEntryValues()...
                        // But it doesn't work for some locales. so trying something more heavyweight.

                        // Obtain all locales supported by the app.
                        val appLocales = entryValues.map { entry -> Utils.stringToLocale(entry.toString()) }
                        // Get the app locale that best matches the system one
                        val bestMatchLocale = Utils.getBestMatchLocale(appLocales, sysLocale)
                        // Get its index in supported locales
                        val index = appLocales.indexOf(bestMatchLocale)
                        // Set preference value to entry value at that index
                        it.value = entryValues[index].toString()
                    }
                }
            }

            localePreference.setOnPreferenceChangeListener { _, newValue ->
                // See corresponding comment in Utils.updateBaseContextLocale for Android 6- notes
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                    refreshActivity()
                    return@setOnPreferenceChangeListener true
                }
                val newLocale = newValue as String
                // If newLocale is empty, that means "System" was selected
                AppCompatDelegate.setApplicationLocales(if (newLocale.isEmpty()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.create(Utils.stringToLocale(newLocale)))
                true
            }
        }

        private fun setupCrashReporterPreference() {
            // Hide crash reporter settings on builds it's not enabled on
            val crashReporterPreference = findPreference<Preference>("acra.enable")
            crashReporterPreference?.isVisible = BuildConfig.useAcraCrashReporter
        }

        private fun setupWearSyncPreference() {
            val wearSyncPreference = findPreference<SwitchPreferenceCompat>(getString(R.string.settings_key_wear_sync))
            wearSyncPreference?.setOnPreferenceChangeListener { preference, newValue ->
                val enabled = newValue as Boolean
                if (enabled) {
                    wearSyncPermissionRequester.onWearSyncChanged(true) { granted ->
                        if (granted) {
                            (preference as? SwitchPreferenceCompat)?.isChecked = true
                        } else {
                            showWearSyncPermissionDeniedSnackbar()
                        }
                    }
                    false
                } else {
                    wearSyncPermissionRequester.onWearSyncChanged(false)
                    true
                }
            }
        }

        private fun setupWearSyncDevicePreferences() {
            val allowedPreference = findPreference<Preference>(getString(R.string.settings_key_wear_sync_devices)) ?: return
            allowedPreference.setOnPreferenceClickListener {
                showWearSyncAllowedDevicesDialog()
                true
            }
            updateWearSyncAllowedDevicesSummary(allowedPreference)

            val blockedPreference = findPreference<Preference>(getString(R.string.settings_key_wear_sync_blocked_devices)) ?: return
            blockedPreference.setOnPreferenceClickListener {
                showWearSyncBlockedDevicesDialog()
                true
            }
            updateWearSyncBlockedDevicesSummary(blockedPreference)
        }

        private fun updateWearSyncAllowedDevicesSummary(preference: Preference) {
            val count = WearBluetoothSecurity.listTrustedDevices(requireContext()).size
            preference.summary = if (count == 0) {
                getString(R.string.settings_wear_sync_no_devices)
            } else {
                resources.getQuantityString(R.plurals.settings_wear_sync_devices_summary_count, count, count)
            }
        }

        private fun updateWearSyncBlockedDevicesSummary(preference: Preference) {
            val count = WearBluetoothSecurity.listBlockedDevices(requireContext()).size
            preference.summary = if (count == 0) {
                getString(R.string.settings_wear_sync_no_blocked_devices)
            } else {
                resources.getQuantityString(R.plurals.settings_wear_sync_blocked_devices_summary_count, count, count)
            }
        }

        @SuppressLint("MissingPermission")
        private fun showWearSyncDeviceListDialog(
            titleRes: Int,
            noDevicesRes: Int,
            messageRes: Int,
            addresses: Set<String>,
            isBlocked: Boolean,
            onRemove: (String, String) -> Unit
        ) {
            val context = requireContext()
            if (!BluetoothPermissionHelper.isBluetoothConnectGranted(context)) {
                showWearSyncPermissionDeniedSnackbar()
                return
            }
            val knownAddresses = addresses.toList()
            currentDevicesDialog?.dismiss()
            currentDevicesDialogIsBlocked = isBlocked
            if (knownAddresses.isEmpty()) {
                currentDevicesDialog = MaterialAlertDialogBuilder(context)
                    .setTitle(titleRes)
                    .setMessage(noDevicesRes)
                    .setOnDismissListener {
                        currentDevicesDialog = null
                        currentDevicesDialogIsBlocked = false
                    }
                    .setPositiveButton(android.R.string.ok) { dialog, _ -> dialog.dismiss() }
                    .show()
                return
            }

            val adapter = context.getSystemService(BLUETOOTH_SERVICE) as? BluetoothManager
            val bondedDevices = try {
                adapter?.adapter?.bondedDevices ?: emptySet()
            } catch (_: SecurityException) {
                emptySet<BluetoothDevice>()
            }
            val deviceMap = bondedDevices.associateBy { it.address }

            val content = View.inflate(context, R.layout.wear_sync_device_list, null)
            content.findViewById<TextView>(R.id.wear_sync_device_list_message).text = getString(messageRes)
            val container = content.findViewById<LinearLayout>(R.id.wear_sync_device_list_container)

            knownAddresses.forEach { address ->
                val name = deviceName(deviceMap[address], address)
                val itemView = LayoutInflater.from(context).inflate(R.layout.wear_sync_device_list_item, container, false) as TextView
                itemView.text = getString(R.string.settings_wear_sync_device_name, name, address)
                itemView.setOnClickListener { onRemove(address, name) }
                container.addView(itemView)
            }

            currentDevicesDialog = MaterialAlertDialogBuilder(context)
                .setTitle(titleRes)
                .setView(content)
                .setOnDismissListener {
                    currentDevicesDialog = null
                    currentDevicesDialogIsBlocked = false
                }
                .setNegativeButton(android.R.string.cancel) { dialog, _ -> dialog.dismiss() }
                .show()
        }

        private fun showWearSyncAllowedDevicesDialog() {
            showWearSyncDeviceListDialog(
                R.string.settings_wear_sync_devices,
                R.string.settings_wear_sync_no_devices,
                R.string.settings_wear_sync_tap_to_remove,
                WearBluetoothSecurity.listTrustedDevices(requireContext()),
                isBlocked = false
            ) { address, name -> confirmRemoveAllowedDevice(address, name) }
        }

        private fun showWearSyncBlockedDevicesDialog() {
            showWearSyncDeviceListDialog(
                R.string.settings_wear_sync_blocked_devices,
                R.string.settings_wear_sync_no_blocked_devices,
                R.string.settings_wear_sync_tap_to_remove,
                WearBluetoothSecurity.listBlockedDevices(requireContext()),
                isBlocked = true
            ) { address, name -> confirmRemoveBlockedDevice(address, name) }
        }

        private fun confirmRemoveAllowedDevice(address: String, name: String) {
            confirmRemoveDevice(
                address,
                name,
                R.string.settings_wear_sync_unpair_message,
                onRemove = { WearBluetoothSecurity.untrustDevice(requireContext(), address) }
            )
        }

        private fun confirmRemoveBlockedDevice(address: String, name: String) {
            confirmRemoveDevice(
                address,
                name,
                R.string.settings_wear_sync_unblock_message,
                onRemove = { WearBluetoothSecurity.unblockDevice(requireContext(), address) }
            )
        }

        private fun confirmRemoveDevice(address: String, name: String, messageRes: Int, onRemove: () -> Unit) {
            val context = requireContext()
            MaterialAlertDialogBuilder(context)
                .setTitle(R.string.settings_wear_sync_unpair_title)
                .setMessage(getString(messageRes, name))
                .setPositiveButton(R.string.settings_wear_sync_unpair) { dialog, _ ->
                    onRemove()
                    BluetoothPairingNotificationManager.cancel(context, address)
                    BluetoothPairingNotificationManager.notifyDevicesChanged(context)
                    findPreference<Preference>(getString(R.string.settings_key_wear_sync_devices))?.let { updateWearSyncAllowedDevicesSummary(it) }
                    findPreference<Preference>(getString(R.string.settings_key_wear_sync_blocked_devices))?.let { updateWearSyncBlockedDevicesSummary(it) }
                    dialog.dismiss()
                }
                .setNegativeButton(android.R.string.cancel) { dialog, _ -> dialog.dismiss() }
                .show()
        }

        private fun deviceName(device: BluetoothDevice?, fallback: String): String {
            return try { device?.name } catch (_: SecurityException) { null } ?: fallback
        }

        private fun showWearSyncPermissionDeniedSnackbar() {
            Snackbar.make(
                requireView(),
                R.string.wear_sync_permission_required,
                Snackbar.LENGTH_LONG
            ).setAction(R.string.open_settings) {
                startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", requireContext().packageName, null)
                    )
                )
            }.show()
        }

        private val pickBackgroundPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri == null) return@registerForActivityResult
            val saved = try {
                AppBackgroundPhoto.save(requireContext(), uri)
            } catch (_: Exception) {
                false
            }
            if (!saved) {
                Snackbar.make(requireView(), R.string.settings_bg_photo_error, Snackbar.LENGTH_LONG).show()
                return@registerForActivityResult
            }
            preferenceManager.sharedPreferences?.edit()
                ?.putString(getString(R.string.settings_key_app_background), getString(R.string.settings_key_bg_photo))
                ?.apply()
            refreshActivity()
        }

        private fun showBackgroundColorPicker() {
            val color = Settings(requireContext()).appBackgroundCustomColor
            ColorPickerDialog.newBuilder().setColor(color).create()
                .show(requireActivity().supportFragmentManager, "background-color-picker")
        }

        private fun refreshActivity() {
            (activity as? SettingsActivity)?.reloadMain = true
            activity?.recreate()
        }

        private fun setupCardStylePreferences() {
            listOf(R.string.settings_key_accent, R.string.settings_key_font_size, R.string.settings_key_font_family).forEach { key ->
                findPreference<Preference>(getString(key))?.setOnPreferenceChangeListener { _, _ ->
                    view?.post { refreshActivity() }
                    true
                }
            }
            listOf(
                R.string.settings_key_card_style,
                R.string.settings_key_card_pattern,
                R.string.settings_key_card_radius,
                R.string.settings_key_card_shadows,
                R.string.settings_key_animations,
                R.string.settings_key_show_balance,
                R.string.settings_key_show_number,
                R.string.settings_key_show_search,
                R.string.settings_key_show_tabs
            ).forEach { key ->
                findPreference<Preference>(getString(key))?.setOnPreferenceChangeListener { _, _ ->
                    (activity as? SettingsActivity)?.reloadMain = true
                    refreshPreviews()
                    true
                }
            }
        }

        private fun setupSections() {
            val sections = listOf(
                Triple("settings_section_look", R.xml.preferences_look, R.string.settings_category_title_appearance),
                Triple("settings_section_cards", R.xml.preferences_cards, R.string.settings_section_cards),
                Triple("settings_section_home", R.xml.preferences_home, R.string.settings_section_home),
                Triple("settings_section_show", R.xml.preferences_show, R.string.settings_section_show),
                Triple("settings_section_data", R.xml.preferences_data, R.string.settings_section_data)
            )
            sections.forEach { (key, xml, title) ->
                findPreference<Preference>(key)?.setOnPreferenceClickListener {
                    (activity as? SettingsActivity)?.openSection(xml, title)
                    true
                }
            }
        }

        private fun setupDataLinks() {
            mapOf(
                "settings_link_groups" to ManageGroupsActivity::class.java,
                "settings_link_reorder_cards" to protect.card_locker.ReorderCardsActivity::class.java,
                "settings_link_import_export" to ImportExportActivity::class.java,
                "settings_link_about" to AboutActivity::class.java
            ).forEach { (key, cls) ->
                findPreference<Preference>(key)?.setOnPreferenceClickListener {
                    startActivity(Intent(requireContext(), cls))
                    true
                }
            }
        }

        private fun setupHomeLinks() {
            findPreference<Preference>("settings_link_sort")?.let { preference ->
                updateSortSummary(preference)
                preference.setOnPreferenceClickListener {
                    showSortDialog(preference)
                    true
                }
            }
            findPreference<Preference>("settings_link_display_options")?.setOnPreferenceClickListener {
                (activity as? SettingsActivity)?.reloadMain = true
                protect.card_locker.LoyaltyCardListDisplayOptionsManager(requireContext(), {}, null).showDisplayOptionsDialog()
                true
            }
        }

        private fun updateSortSummary(preference: Preference) {
            val orders = protect.card_locker.DBHelper.LoyaltyCardOrder.entries
            val names = resources.getStringArray(R.array.sort_types_array)
            val index = orders.indexOf(Utils.getLoyaltyCardOrder(requireContext()))
            val name = if (index in names.indices) names[index] else ""
            val reversed = Utils.getLoyaltyCardOrderDirection(requireContext()) == protect.card_locker.DBHelper.LoyaltyCardOrderDirection.Descending
            preference.summary = if (reversed) "$name, ${getString(R.string.reverse)}" else name
        }

        private fun showSortDialog(preference: Preference) {
            val context = requireContext()
            val orders = protect.card_locker.DBHelper.LoyaltyCardOrder.entries
            var selected = orders.indexOf(Utils.getLoyaltyCardOrder(context)).coerceAtLeast(0)
            val sortingBinding = protect.card_locker.databinding.SortingOptionBinding.inflate(LayoutInflater.from(context), null, false)
            sortingBinding.checkBoxReverse.isChecked =
                Utils.getLoyaltyCardOrderDirection(context) == protect.card_locker.DBHelper.LoyaltyCardOrderDirection.Descending
            MaterialAlertDialogBuilder(context)
                .setTitle(R.string.sort_by)
                .setView(sortingBinding.root)
                .setSingleChoiceItems(R.array.sort_types_array, selected) { _, which -> selected = which }
                .setPositiveButton(R.string.sort) { dialog, _ ->
                    context.getSharedPreferences(getString(R.string.sharedpreference_sort), Context.MODE_PRIVATE).edit()
                        .putString(getString(R.string.sharedpreference_sort_order), orders[selected].name)
                        .putString(
                            getString(R.string.sharedpreference_sort_direction),
                            (if (sortingBinding.checkBoxReverse.isChecked) protect.card_locker.DBHelper.LoyaltyCardOrderDirection.Descending else protect.card_locker.DBHelper.LoyaltyCardOrderDirection.Ascending).name
                        )
                        .apply()
                    protect.card_locker.ListWidget().updateAll(context)
                    updateSortSummary(preference)
                    dialog.dismiss()
                }
                .setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                .show()
        }

        private fun listEntry(keyRes: Int, defaultRes: Int, valuesRes: Int, namesRes: Int): String {
            val prefs = preferenceManager.sharedPreferences ?: return ""
            val value = prefs.getString(getString(keyRes), getString(defaultRes))
            val index = resources.getStringArray(valuesRes).indexOf(value)
            val names = resources.getStringArray(namesRes)
            return if (index in names.indices) names[index] else ""
        }

        private fun updateSectionSummaries() {
            val prefs = preferenceManager.sharedPreferences ?: return
            findPreference<Preference>("settings_section_look")?.summary = listOf(
                listEntry(R.string.settings_key_theme, R.string.settings_key_system_theme, R.array.theme_values, R.array.theme_value_strings),
                listEntry(R.string.settings_key_app_background, R.string.settings_key_bg_steel, R.array.app_background_values, R.array.app_background_value_strings)
            ).filter { it.isNotEmpty() }.joinToString(", ")
            val wearOn = prefs.getBoolean(getString(R.string.settings_key_wear_sync), false)
            findPreference<Preference>("settings_section_cards")?.summary = listOf(
                listEntry(R.string.settings_key_card_style, R.string.settings_key_card_style_flat, R.array.card_style_values, R.array.card_style_value_strings),
                if (prefs.getString(getString(R.string.settings_key_card_pattern), getString(R.string.settings_key_card_pattern_none)) == getString(R.string.settings_key_card_pattern_none)) "" else listEntry(R.string.settings_key_card_pattern, R.string.settings_key_card_pattern_none, R.array.card_pattern_values, R.array.card_pattern_value_strings),
                getString(R.string.settings_section_cards_summary, getString(if (wearOn) R.string.settings_state_on else R.string.settings_state_off))
            ).filter { it.isNotEmpty() }.joinToString(", ")
            findPreference<Preference>("settings_section_home")?.summary = listOf(
                listEntry(R.string.settings_key_card_list_style, R.string.settings_key_card_list_style_stack, R.array.card_list_style_values, R.array.card_list_style_value_strings),
                listEntry(R.string.settings_key_stack_density, R.string.settings_key_density_normal, R.array.stack_density_values, R.array.stack_density_value_strings)
            ).filter { it.isNotEmpty() }.joinToString(", ")
            val showParts = mutableListOf<String>()
            if (prefs.getBoolean(getString(R.string.settings_key_display_barcode_max_brightness), true)) {
                showParts.add(getString(R.string.settings_summary_max_brightness))
            }
            if (prefs.getBoolean(getString(R.string.settings_key_keep_screen_on), true)) {
                showParts.add(getString(R.string.settings_summary_screen_on))
            }
            findPreference<Preference>("settings_section_show")?.summary =
                if (showParts.isEmpty()) getString(R.string.settings_summary_default) else showParts.joinToString(", ")
            findPreference<Preference>("settings_section_data")?.summary = getString(R.string.settings_section_data_summary)
        }

        companion object {
            private const val ARG_XML = "xml"
            private const val ARG_TITLE = "title"

            fun newInstance(xmlRes: Int, titleRes: Int): SettingsFragment {
                val fragment = SettingsFragment()
                fragment.arguments = Bundle().apply {
                    putInt(ARG_XML, xmlRes)
                    putInt(ARG_TITLE, titleRes)
                }
                return fragment
            }
        }
    }

    companion object {
        private const val RELOAD_MAIN_STATE = "mReloadMain"
    }
}
