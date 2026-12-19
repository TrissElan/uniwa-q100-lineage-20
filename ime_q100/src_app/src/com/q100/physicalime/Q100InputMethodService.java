package com.q100.physicalime;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

/**
 * Headless (0px default) Korean/English physical keyboard IME for UNIWA Q100 / Titan 2.
 * Keeps on-screen keyboard completely hidden during normal typing and only pops up
 * a compact symbol picker bar when Sym (KEYCODE_FUNCTION/KEYCODE_SYM) or Alt+Space is pressed
 * (or shows an optional slim 1-line status bar when explicitly enabled in settings).
 */
public final class Q100InputMethodService extends InputMethodService
        implements SharedPreferences.OnSharedPreferenceChangeListener {

    private static final int SYMBOL_COLUMNS = 9;

    private final Q100InputEngine engine = new Q100InputEngine();
    private final Set<Integer> consumedDownKeyCodes = new HashSet<>();

    private ImePrefs prefs;
    private boolean showStatusIcon = true;
    private boolean showMiniBar = false;
    private boolean inputActive = false;
    private boolean suppressSelectionReset = false;

    private View rootView;
    private View miniBarContainer;
    private View symbolPanelContainer;
    private TextView miniLangChip;
    private TextView miniModChip;
    private TextView miniSymButton;

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = new ImePrefs(this);
        prefs.raw().registerOnSharedPreferenceChangeListener(this);
        engine.setKoreanMode(prefs.isLastKoreanMode());
        reloadPreferences();
        applySystemBarTheme(getWindow() != null ? getWindow().getWindow() : null);
    }

    private void applySystemBarTheme(Window win) {
        if (win == null) {
            return;
        }
        win.setNavigationBarColor(getColor(R.color.ime_panel_bg));
        if (Build.VERSION.SDK_INT >= 30 && win.getInsetsController() != null) {
            boolean isNight = (getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            win.getInsetsController().setSystemBarsAppearance(
                    isNight ? 0 : WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        }
    }

    @Override
    public void onConfigureWindow(Window win, boolean isFullscreen, boolean isCandidatesOnly) {
        super.onConfigureWindow(win, isFullscreen, isCandidatesOnly);
        applySystemBarTheme(win);
    }

    @Override
    public void onDestroy() {
        if (prefs != null) {
            prefs.raw().unregisterOnSharedPreferenceChangeListener(this);
        }
        super.onDestroy();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        reloadPreferences();
        updateInputViewShown();
        refreshUiIndicators();
        if (!shouldShowAnyInputView()) {
            hideWindow();
            requestHideSelf(0);
        }
    }

    private void reloadPreferences() {
        engine.setShiftSpaceSwitchEnabled(prefs.isShiftSpaceSwitchEnabled());
        engine.setSymKeyLangSwitchEnabled(prefs.isSymLangSwitchEnabled());
        engine.setDoubleSpacePeriodEnabled(prefs.isDoubleSpacePeriodEnabled());
        showStatusIcon = prefs.isShowStatusIconEnabled();
        showMiniBar = prefs.isShowMiniBarEnabled();
    }

    private boolean shouldShowAnyInputView() {
        return engine.isSymbolBarVisible() || showMiniBar;
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    @Override
    public boolean onEvaluateInputViewShown() {
        return shouldShowAnyInputView();
    }

    @Override
    public boolean onShowInputRequested(int flags, boolean configChange) {
        return shouldShowAnyInputView();
    }

    @Override
    public View onCreateInputView() {
        rootView = getLayoutInflater().inflate(R.layout.view_symbol_bar, null);
        miniBarContainer = rootView.findViewById(R.id.mini_bar_container);
        symbolPanelContainer = rootView.findViewById(R.id.symbol_panel_container);
        miniLangChip = rootView.findViewById(R.id.mini_lang_chip);
        miniModChip = rootView.findViewById(R.id.mini_mod_chip);
        miniSymButton = rootView.findViewById(R.id.mini_sym_button);

        miniLangChip.setOnClickListener(v -> {
            Q100InputEngine.EngineOutput out = engine.toggleLanguage();
            prefs.setLastKoreanMode(engine.isKoreanMode());
            applyOutput(getCurrentInputConnection(), out);
        });

        miniSymButton.setOnClickListener(v -> {
            if (engine.isSymbolBarVisible()) {
                closeSymbolBar();
            } else {
                openSymbolBar();
            }
        });

        LinearLayout gridContainer = rootView.findViewById(R.id.symbol_grid_container);
        buildSymbolGrid(gridContainer);
        applySystemBarTheme(getWindow() != null ? getWindow().getWindow() : null);
        refreshUiIndicators();
        return rootView;
    }

    private void buildSymbolGrid(LinearLayout gridContainer) {
        gridContainer.removeAllViews();
        String[] items = Q100KeyMap.SYMBOL_BAR_ITEMS;
        int marginPx = dp(2);
        int keyHeightPx = dp(34);

        LinearLayout currentRow = null;
        for (int i = 0; i < items.length; i++) {
            if (i % SYMBOL_COLUMNS == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                gridContainer.addView(currentRow, rowLp);
            }

            final String sym = items[i];
            TextView btn = new TextView(this);
            btn.setText(sym);
            btn.setGravity(Gravity.CENTER);
            btn.setTextColor(getColor(R.color.ime_key_text));
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            btn.setBackgroundResource(R.drawable.bg_symbol_key);
            btn.setClickable(true);
            btn.setFocusable(false);
            btn.setOnClickListener(v -> {
                Q100InputEngine.EngineOutput out = engine.onSymbolSelected(sym);
                applyOutput(getCurrentInputConnection(), out);
            });

            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    0, keyHeightPx, 1f);
            btnLp.setMargins(marginPx, marginPx, marginPx, marginPx);
            currentRow.addView(btn, btnLp);
        }

        // Pad last row so button widths remain uniform
        int rem = items.length % SYMBOL_COLUMNS;
        if (rem != 0 && currentRow != null) {
            for (int p = rem; p < SYMBOL_COLUMNS; p++) {
                View spacer = new View(this);
                LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                        0, keyHeightPx, 1f);
                spLp.setMargins(marginPx, marginPx, marginPx, marginPx);
                currentRow.addView(spacer, spLp);
            }
        }
    }

    @Override
    public void onStartInput(EditorInfo attribute, boolean restarting) {
        super.onStartInput(attribute, restarting);
        consumedDownKeyCodes.clear();
        engine.resetAllForNewInput();
        inputActive = (attribute != null && attribute.inputType != InputType.TYPE_NULL);

        if (inputActive && isPasswordOrUriField(attribute.inputType)) {
            engine.setKoreanMode(false);
        } else if (inputActive) {
            engine.setKoreanMode(prefs.isLastKoreanMode());
        }

        updateInputViewShown();
        refreshUiIndicators();
        if (!shouldShowAnyInputView()) {
            hideWindow();
            requestHideSelf(0);
        }
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        if (engine.hasComposing()) {
            InputConnection ic = getCurrentInputConnection();
            String flushed = engine.flushComposing();
            if (ic != null && !flushed.isEmpty()) {
                ic.finishComposingText();
            }
        }
        applySystemBarTheme(getWindow() != null ? getWindow().getWindow() : null);
        refreshUiIndicators();
    }

    @Override
    public void onFinishInput() {
        super.onFinishInput();
        if (engine.hasComposing()) {
            InputConnection ic = getCurrentInputConnection();
            engine.flushComposing();
            if (ic != null) {
                ic.finishComposingText();
            }
        }
        consumedDownKeyCodes.clear();
        engine.setSymbolBarVisible(false);
        inputActive = false;
        hideStatusIcon();
        updateInputViewShown();
    }

    @Override
    public void onUpdateSelection(
            int oldSelStart, int oldSelEnd,
            int newSelStart, int newSelEnd,
            int candidatesStart, int candidatesEnd) {
        super.onUpdateSelection(
                oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);

        if (suppressSelectionReset) {
            suppressSelectionReset = false;
            return;
        }

        if (engine.hasComposing()) {
            boolean cursorOutsideComposing =
                    candidatesStart < 0
                            || candidatesEnd < 0
                            || newSelStart != candidatesEnd
                            || newSelEnd != candidatesEnd;
            if (cursorOutsideComposing) {
                engine.resetComposing();
                InputConnection ic = getCurrentInputConnection();
                if (ic != null) {
                    ic.finishComposingText();
                }
            }
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        InputConnection ic = getCurrentInputConnection();
        if (!inputActive || ic == null) {
            // Even without active text input, allow Back/Escape/Sym to close symbol bar if open
            if (engine.isSymbolBarVisible()
                    && (keyCode == KeyEvent.KEYCODE_BACK
                    || keyCode == KeyEvent.KEYCODE_ESCAPE
                    || Q100KeyMap.isSymKey(keyCode))) {
                closeSymbolBar();
                consumedDownKeyCodes.add(keyCode);
                return true;
            }
            return super.onKeyDown(keyCode, event);
        }

        char charBefore = '\0';
        if (keyCode == KeyEvent.KEYCODE_SPACE && prefs.isDoubleSpacePeriodEnabled()) {
            CharSequence before = ic.getTextBeforeCursor(1, 0);
            if (before != null && before.length() > 0) {
                charBefore = before.charAt(before.length() - 1);
            }
        }

        boolean prevKorean = engine.isKoreanMode();
        Q100InputEngine.EngineOutput out = engine.onKeyDown(
                keyCode,
                event.getRepeatCount(),
                event.isShiftPressed(),
                event.isAltPressed(),
                event.isCtrlPressed(),
                event.isMetaPressed(),
                event.getEventTime(),
                charBefore);

        if (engine.isKoreanMode() != prevKorean) {
            EditorInfo info = getCurrentInputEditorInfo();
            if (info == null || !isPasswordOrUriField(info.inputType)) {
                prefs.setLastKoreanMode(engine.isKoreanMode());
            }
        }

        applyOutput(ic, out);

        if (out.consumed) {
            consumedDownKeyCodes.add(keyCode);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        Q100InputEngine.EngineOutput out = engine.onKeyUp(keyCode);
        if (out.stateChanged) {
            refreshUiIndicators();
        }
        if (consumedDownKeyCodes.remove(keyCode)) {
            return true;
        }
        if (out.consumed) {
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    private void applyOutput(InputConnection ic, Q100InputEngine.EngineOutput out) {
        if (ic != null) {
            boolean needsTextOp =
                    out.deleteBeforeCursor > 0
                            || !out.commitText.isEmpty()
                            || !out.composingText.isEmpty()
                            || out.clearComposing;
            if (needsTextOp) {
                suppressSelectionReset = true;
                ic.beginBatchEdit();
                if (out.deleteBeforeCursor > 0) {
                    ic.deleteSurroundingText(out.deleteBeforeCursor, 0);
                }
                if (!out.commitText.isEmpty()) {
                    ic.commitText(out.commitText, 1);
                }
                if (!out.composingText.isEmpty()) {
                    ic.setComposingText(out.composingText, 1);
                } else if (out.clearComposing && out.commitText.isEmpty()) {
                    ic.setComposingText("", 1);
                }
                ic.endBatchEdit();
            }
        }

        if (out.toggleSymbolBar) {
            openSymbolBar();
        } else if (out.closeSymbolBar) {
            closeSymbolBar();
        } else if (out.stateChanged) {
            refreshUiIndicators();
        }
    }

    private void openSymbolBar() {
        engine.setSymbolBarVisible(true);
        updateInputViewShown();
        refreshUiIndicators();
        requestShowSelf(0);
    }

    private void closeSymbolBar() {
        engine.setSymbolBarVisible(false);
        refreshUiIndicators();
        updateInputViewShown();
        if (!shouldShowAnyInputView()) {
            hideWindow();
            requestHideSelf(0);
        }
    }

    private void refreshUiIndicators() {
        updateStatusBarIcon();
        if (rootView == null) {
            return;
        }

        boolean symOpen = engine.isSymbolBarVisible();
        if (symbolPanelContainer != null) {
            symbolPanelContainer.setVisibility(symOpen ? View.VISIBLE : View.GONE);
        }
        if (miniBarContainer != null) {
            miniBarContainer.setVisibility((!symOpen && showMiniBar) ? View.VISIBLE : View.GONE);
        }

        String langText = engine.isKoreanMode()
                ? getString(R.string.status_korean)
                : getString(R.string.status_english);
        String modText = buildModifierBadgeText();

        if (miniLangChip != null) {
            miniLangChip.setText(langText);
        }
        if (miniModChip != null) {
            miniModChip.setText(modText);
            miniModChip.setVisibility(modText.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    private void updateStatusBarIcon() {
        if (!inputActive || !showStatusIcon) {
            hideStatusIcon();
            return;
        }
        if (engine.isAltHeld() || engine.getAltMode() != Q100InputEngine.ModifierMode.OFF) {
            showStatusIcon(R.drawable.ic_status_alt);
        } else if (engine.isShiftHeld()
                || engine.getShiftMode() != Q100InputEngine.ModifierMode.OFF) {
            showStatusIcon(R.drawable.ic_status_shift);
        } else if (engine.isKoreanMode()) {
            showStatusIcon(R.drawable.ic_status_ko);
        } else {
            showStatusIcon(R.drawable.ic_status_en);
        }
    }

    private String buildModifierBadgeText() {
        StringBuilder sb = new StringBuilder();
        if (engine.getAltMode() == Q100InputEngine.ModifierMode.LOCKED) {
            sb.append("ALT 잠금");
        } else if (engine.isAltHeld()
                || engine.getAltMode() == Q100InputEngine.ModifierMode.ONE_SHOT) {
            sb.append("ALT");
        }
        if (engine.getShiftMode() == Q100InputEngine.ModifierMode.LOCKED) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("CAPS 잠금");
        } else if (engine.isShiftHeld()
                || engine.getShiftMode() == Q100InputEngine.ModifierMode.ONE_SHOT) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("SHIFT");
        }
        return sb.toString();
    }

    private static boolean isPasswordOrUriField(int inputType) {
        int cls = inputType & InputType.TYPE_MASK_CLASS;
        if (cls != InputType.TYPE_CLASS_TEXT) {
            return false;
        }
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
