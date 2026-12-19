package com.q100.physicalime;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.Switch;

/**
 * Korean settings UI for Q100 Physical IME.
 */
public final class ImeSettingsActivity extends Activity {

    private ImePrefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.settings_title);
        setContentView(R.layout.activity_settings);

        prefs = new ImePrefs(this);

        Button btnEnableIme = findViewById(R.id.btn_enable_ime);
        Button btnSelectIme = findViewById(R.id.btn_select_ime);
        Switch swShiftSpace = findViewById(R.id.switch_shift_space);
        Switch swSymSwitch = findViewById(R.id.switch_sym_lang);
        Switch swDoubleSpace = findViewById(R.id.switch_double_space);
        Switch swStatusIcon = findViewById(R.id.switch_status_icon);
        Switch swMiniBar = findViewById(R.id.switch_mini_bar);

        swShiftSpace.setChecked(prefs.isShiftSpaceSwitchEnabled());
        swSymSwitch.setChecked(prefs.isSymLangSwitchEnabled());
        swDoubleSpace.setChecked(prefs.isDoubleSpacePeriodEnabled());
        swStatusIcon.setChecked(prefs.isShowStatusIconEnabled());
        swMiniBar.setChecked(prefs.isShowMiniBarEnabled());

        swShiftSpace.setOnCheckedChangeListener(
                (v, checked) -> prefs.setShiftSpaceSwitchEnabled(checked));
        swSymSwitch.setOnCheckedChangeListener(
                (v, checked) -> prefs.setSymLangSwitchEnabled(checked));
        swDoubleSpace.setOnCheckedChangeListener(
                (v, checked) -> prefs.setDoubleSpacePeriodEnabled(checked));
        swStatusIcon.setOnCheckedChangeListener(
                (v, checked) -> prefs.setShowStatusIconEnabled(checked));
        swMiniBar.setOnCheckedChangeListener(
                (v, checked) -> prefs.setShowMiniBarEnabled(checked));

        btnEnableIme.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS);
            startActivity(intent);
        });

        btnSelectIme.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showInputMethodPicker();
            }
        });
    }
}
