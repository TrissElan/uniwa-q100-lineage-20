package com.q100.screenmode;

import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class ScreenModeTileService extends TileService {

    @Override
    public void onTileAdded() {
        super.onTileAdded();
        updateTileState();
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTileState();
    }

    @Override
    public void onClick() {
        super.onClick();
        boolean active = DisplayModeHelper.isPortraitScaled();
        DisplayModeHelper.setPortraitScaled(!active);
        updateTileState();
        DisplayModeHelper.collapsePanels(this);
    }

    private void updateTileState() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean active = DisplayModeHelper.isPortraitScaled();
        tile.setState(active ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(active ? R.string.tile_label_active : R.string.tile_label));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(getString(active ? R.string.tile_subtitle_on : R.string.tile_subtitle_off));
        }
        tile.updateTile();
    }
}
