package com.q100.screenmode;

import android.database.ContentObserver;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class KeypadTouchTileService extends TileService {

    private static final String SETTING_Q100_PAD_MODE = "q100_pad_mode";
    private static final int MODE_SCROLL = 0;
    private static final int MODE_DPAD = 1;
    private static final int MODE_OFF = 3;

    private final ContentObserver mObserver = new ContentObserver(
            new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            updateTileState();
        }
    };
    private boolean mObserving = false;

    @Override
    public void onTileAdded() {
        super.onTileAdded();
        updateTileState();
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        if (!mObserving) {
            getContentResolver().registerContentObserver(
                    Settings.Secure.getUriFor(SETTING_Q100_PAD_MODE),
                    false, mObserver);
            mObserving = true;
        }
        updateTileState();
    }

    @Override
    public void onStopListening() {
        if (mObserving) {
            getContentResolver().unregisterContentObserver(mObserver);
            mObserving = false;
        }
        super.onStopListening();
    }

    @Override
    public void onClick() {
        super.onClick();
        final int nextMode = getNextMode(getCurrentMode());
        Settings.Secure.putInt(getContentResolver(), SETTING_Q100_PAD_MODE, nextMode);
        updateTileState(nextMode);
    }

    private int getCurrentMode() {
        final int mode = Settings.Secure.getInt(getContentResolver(),
                SETTING_Q100_PAD_MODE, MODE_SCROLL);
        if (mode == MODE_DPAD || mode == MODE_OFF) {
            return mode;
        }
        return MODE_SCROLL;
    }

    private static int getNextMode(int current) {
        switch (current) {
            case MODE_SCROLL:
                return MODE_DPAD;
            case MODE_DPAD:
                return MODE_OFF;
            case MODE_OFF:
            default:
                return MODE_SCROLL;
        }
    }

    private void updateTileState() {
        updateTileState(getCurrentMode());
    }

    private void updateTileState(int mode) {
        final Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        tile.setState(mode == MODE_OFF ? Tile.STATE_INACTIVE : Tile.STATE_ACTIVE);
        tile.setLabel(getString(R.string.keypad_tile_label));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(getString(getModeSubtitleRes(mode)));
        }
        tile.updateTile();
    }

    private static int getModeSubtitleRes(int mode) {
        switch (mode) {
            case MODE_DPAD:
                return R.string.keypad_tile_mode_dpad;
            case MODE_OFF:
                return R.string.keypad_tile_mode_off;
            case MODE_SCROLL:
            default:
                return R.string.keypad_tile_mode_scroll;
        }
    }
}
