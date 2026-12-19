package com.q100.physicalime;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persistent preferences for Q100 Physical IME.
 */
public final class ImePrefs {

    public static final String PREFS_NAME = "q100_physical_ime_prefs";

    public static final String KEY_SHIFT_SPACE_SWITCH = "shift_space_switch";
    public static final String KEY_SYM_LANG_SWITCH = "sym_lang_switch_v2";
    public static final String KEY_DOUBLE_SPACE_PERIOD = "double_space_period";
    public static final String KEY_SHOW_STATUS_ICON = "show_status_icon";
    public static final String KEY_SHOW_MINI_BAR = "show_mini_bar";
    public static final String KEY_LAST_KOREAN_MODE = "last_korean_mode";

    private final SharedPreferences prefs;

    public ImePrefs(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public SharedPreferences raw() {
        return prefs;
    }

    public boolean isShiftSpaceSwitchEnabled() {
        return prefs.getBoolean(KEY_SHIFT_SPACE_SWITCH, true);
    }

    public void setShiftSpaceSwitchEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SHIFT_SPACE_SWITCH, enabled).apply();
    }

    public boolean isSymLangSwitchEnabled() {
        return prefs.getBoolean(KEY_SYM_LANG_SWITCH, true);
    }

    public void setSymLangSwitchEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SYM_LANG_SWITCH, enabled).apply();
    }

    public boolean isDoubleSpacePeriodEnabled() {
        return prefs.getBoolean(KEY_DOUBLE_SPACE_PERIOD, false);
    }

    public void setDoubleSpacePeriodEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DOUBLE_SPACE_PERIOD, enabled).apply();
    }

    public boolean isShowStatusIconEnabled() {
        return prefs.getBoolean(KEY_SHOW_STATUS_ICON, true);
    }

    public void setShowStatusIconEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SHOW_STATUS_ICON, enabled).apply();
    }

    public boolean isShowMiniBarEnabled() {
        return prefs.getBoolean(KEY_SHOW_MINI_BAR, false);
    }

    public void setShowMiniBarEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SHOW_MINI_BAR, enabled).apply();
    }

    public boolean isLastKoreanMode() {
        return prefs.getBoolean(KEY_LAST_KOREAN_MODE, true);
    }

    public void setLastKoreanMode(boolean korean) {
        prefs.edit().putBoolean(KEY_LAST_KOREAN_MODE, korean).apply();
    }
}
