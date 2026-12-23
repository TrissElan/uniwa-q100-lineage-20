package com.q100.screenmode;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.provider.Settings;

public class KeypadTouchPickerActivity extends Activity {

    private static final String SETTING_Q100_PAD_MODE = "q100_pad_mode";
    private AlertDialog mDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final ComponentName tileComponent =
                getIntent().getParcelableExtra(Intent.EXTRA_COMPONENT_NAME);
        if (tileComponent != null
                && ScreenModeTileService.class.getName().equals(tileComponent.getClassName())) {
            showScreenModeDialog();
        } else {
            showKeypadTouchDialog();
        }
    }

    @Override
    protected void onDestroy() {
        if (mDialog != null && mDialog.isShowing()) {
            mDialog.dismiss();
        }
        super.onDestroy();
    }

    private int getDialogTheme() {
        final int nightMode = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    private void showKeypadTouchDialog() {
        final CharSequence[] labels = new CharSequence[] {
                getString(R.string.keypad_tile_mode_scroll),
                getString(R.string.keypad_tile_mode_dpad),
                getString(R.string.keypad_tile_mode_touchpad),
                getString(R.string.keypad_tile_mode_off)
        };
        int current = Settings.Secure.getInt(getContentResolver(), SETTING_Q100_PAD_MODE, 0);
        if (current < 0 || current >= labels.length) {
            current = 0;
        }

        mDialog = new AlertDialog.Builder(this, getDialogTheme())
                .setTitle(R.string.keypad_tile_label)
                .setSingleChoiceItems(labels, current, (dialog, which) -> {
                    Settings.Secure.putInt(getContentResolver(), SETTING_Q100_PAD_MODE, which);
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setOnDismissListener(dialog -> finish())
                .create();
        mDialog.show();
    }

    private void showScreenModeDialog() {
        final CharSequence[] labels = new CharSequence[] {
                getString(R.string.tile_subtitle_off),
                getString(R.string.tile_subtitle_on)
        };
        final int current = DisplayModeHelper.isPortraitScaled() ? 1 : 0;

        mDialog = new AlertDialog.Builder(this, getDialogTheme())
                .setTitle(R.string.tile_label)
                .setSingleChoiceItems(labels, current, (dialog, which) -> {
                    DisplayModeHelper.setPortraitScaled(which == 1);
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setOnDismissListener(dialog -> finish())
                .create();
        mDialog.show();
    }
}
