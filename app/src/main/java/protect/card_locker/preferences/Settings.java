package protect.card_locker.preferences;

import static android.content.res.Configuration.ORIENTATION_PORTRAIT;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.IntegerRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

import java.util.Locale;

import protect.card_locker.R;
import protect.card_locker.Utils;

public class Settings {
    private static final String TAG = "Catima";
    private final Context mContext;
    private final SharedPreferences mSettings;

    public Settings(Context context) {
        mContext = context.getApplicationContext();
        mSettings = PreferenceManager.getDefaultSharedPreferences(context);
    }

    private String getResString(@StringRes int resId) {
        return mContext.getString(resId);
    }

    private int getResInt(@IntegerRes int resId) {
        return mContext.getResources().getInteger(resId);
    }

    private String getString(@StringRes int keyId, String defaultValue) {
        return mSettings.getString(getResString(keyId), defaultValue);
    }

    private int getInt(@StringRes int keyId, @IntegerRes int defaultId) {
        return mSettings.getInt(getResString(keyId), getResInt(defaultId));
    }

    private boolean getBoolean(@StringRes int keyId, boolean defaultValue) {
        return mSettings.getBoolean(getResString(keyId), defaultValue);
    }

    @Nullable
    public Locale getLocale() {
        String value = getString(R.string.settings_key_locale, "");

        if (value.isEmpty()) {
            return null;
        }

        return Utils.stringToLocale(value);
    }

    public int getTheme() {
        String value = getString(R.string.settings_key_theme, getResString(R.string.settings_key_system_theme));

        if (value.equals(getResString(R.string.settings_key_light_theme))) {
            return AppCompatDelegate.MODE_NIGHT_NO;
        } else if (value.equals(getResString(R.string.settings_key_dark_theme))) {
            return AppCompatDelegate.MODE_NIGHT_YES;
        }

        return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
    }

    public boolean useMaxBrightnessDisplayingBarcode() {
        return getBoolean(R.string.settings_key_display_barcode_max_brightness, true);
    }

    public boolean getKeepScreenOn() {
        return getBoolean(R.string.settings_key_keep_screen_on, true);
    }

    public boolean getDisableLockscreenWhileViewingCard() {
        return getBoolean(R.string.settings_key_disable_lockscreen_while_viewing_card, true);
    }

    public boolean getDisableNfcWhileViewingCard() {
        return getBoolean(R.string.settings_key_disable_nfc_while_viewing_card, true);
    }

    public boolean getAllowContentProviderRead() {
        return getBoolean(R.string.settings_key_allow_content_provider_read, true);
    }

    public boolean getOledDark() {
        return getBoolean(R.string.settings_key_oled_dark, false);
    }

    public boolean getCardListStack() {
        return getString(R.string.settings_key_card_list_style, getResString(R.string.settings_key_card_list_style_stack))
                .equals(getResString(R.string.settings_key_card_list_style_stack));
    }

    public String getAppBackground() {
        return getString(R.string.settings_key_app_background, getResString(R.string.settings_key_bg_steel));
    }

    public int getAppBackgroundCustomColor() {
        return mSettings.getInt(getResString(R.string.settings_key_bg_custom_color), 0xFF8FA3BF);
    }

    public int getAppBackgroundPhotoDim() {
        return mSettings.getInt(getResString(R.string.settings_key_bg_photo_dim), 40);
    }

    public String getCardStyle() {
        return getString(R.string.settings_key_card_style, getResString(R.string.settings_key_card_style_flat));
    }

    public String getCardPattern() {
        return getString(R.string.settings_key_card_pattern, getResString(R.string.settings_key_card_pattern_none));
    }

    public float getStackPeekDp() {
        String value = getString(R.string.settings_key_stack_density, getResString(R.string.settings_key_density_normal));
        if (value.equals(getResString(R.string.settings_key_density_compact))) {
            return 44f;
        } else if (value.equals(getResString(R.string.settings_key_density_loose))) {
            return 96f;
        }
        return 68f;
    }

    public boolean getDynamicColors() {
        return getBoolean(R.string.settings_key_dynamic_colors, false);
    }

    public int getPreferredColumnCount() {
        var defaultSymbol = mContext.getResources().getString(R.string.settings_key_automatic_column_count);
        var defaultColumnCount = mContext.getResources().getInteger(R.integer.main_view_card_columns);
        var orientation = mContext.getResources().getConfiguration().orientation;
        var columnCountPrefKey = orientation == ORIENTATION_PORTRAIT ? R.string.setting_key_column_count_portrait : R.string.setting_key_column_count_landscape;
        var columnCountSetting = getString(columnCountPrefKey, defaultSymbol);
        try {
            // the pref may be unset or explicitly set to default
            return columnCountSetting.equals(defaultSymbol) ? defaultColumnCount : Integer.parseInt(columnCountSetting);
        } catch (NumberFormatException nfe) {
            Log.e(TAG, "Failed to parseInt the column count pref", nfe);
            return defaultColumnCount;
        }
    }

    public boolean useVolumeKeysForNavigation() {
        return getBoolean(R.string.settings_key_use_volume_keys_navigation, false);
    }

    public boolean getWearSyncEnabled() {
        return getBoolean(R.string.settings_key_wear_sync, false);
    }

    public String getAccent() {
        return getString(R.string.settings_key_accent, "default");
    }

    public String getFontFamily() {
        return getString(R.string.settings_key_font_family, "onest");
    }

    public float getFontScale() {
        String value = getString(R.string.settings_key_font_size, "normal");
        if (value.equals("small")) {
            return 0.9f;
        } else if (value.equals("large")) {
            return 1.15f;
        }
        return 1f;
    }

    public int getCardRadiusDp() {
        return Math.max(4, Math.min(32, mSettings.getInt(getResString(R.string.settings_key_card_radius), 20)));
    }

    public boolean getCardShadows() {
        return getBoolean(R.string.settings_key_card_shadows, true);
    }

    public boolean getAnimations() {
        return getBoolean(R.string.settings_key_animations, true);
    }

    public boolean getShowBalance() {
        return getBoolean(R.string.settings_key_show_balance, true);
    }

    public boolean getShowNumber() {
        return getBoolean(R.string.settings_key_show_number, true);
    }

    public boolean getShowSearch() {
        return getBoolean(R.string.settings_key_show_search, true);
    }

    public boolean getShowTabs() {
        return getBoolean(R.string.settings_key_show_tabs, true);
    }

    public boolean getLargeBarcode() {
        return getBoolean(R.string.settings_key_large_barcode, false);
    }

    public boolean getShowNote() {
        return getBoolean(R.string.settings_key_show_note, true);
    }
}
