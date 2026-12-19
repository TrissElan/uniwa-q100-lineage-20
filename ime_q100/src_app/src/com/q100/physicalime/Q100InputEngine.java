package com.q100.physicalime;

/**
 * Pure-Java input state machine combining:
 * - Hangul 2-beolsik automata & English mode
 * - Shift (hold / sticky one-shot / Caps Lock)
 * - Alt (hold / sticky one-shot / Alt Lock) with Q100/Titan 2 engraved symbols
 * - Language switching (Shift+Space, optional Sym/FUNCTION single-key switch)
 * - Symbol picker bar toggle (Sym or Alt+Space)
 * - Optional double-space to ". " conversion
 */
public final class Q100InputEngine {

    public enum ModifierMode {
        OFF,
        ONE_SHOT,
        LOCKED
    }

    public static final class ModifierState {
        private ModifierMode mode = ModifierMode.OFF;
        private boolean held = false;
        private boolean usedWhileHeld = false;

        public void onDown() {
            if (!held) {
                held = true;
                usedWhileHeld = false;
            }
        }

        public void onUp() {
            if (!held) {
                return;
            }
            held = false;
            if (usedWhileHeld) {
                usedWhileHeld = false;
                return;
            }
            // Tap without chorded key: OFF -> ONE_SHOT -> LOCKED -> OFF
            if (mode == ModifierMode.OFF) {
                mode = ModifierMode.ONE_SHOT;
            } else if (mode == ModifierMode.ONE_SHOT) {
                mode = ModifierMode.LOCKED;
            } else {
                mode = ModifierMode.OFF;
            }
        }

        public boolean isActive(boolean hardwarePressed) {
            return held || hardwarePressed || mode != ModifierMode.OFF;
        }

        public boolean isPhysicallyHeld(boolean hardwarePressed) {
            return held || hardwarePressed;
        }

        public void markUsed() {
            if (held) {
                usedWhileHeld = true;
            }
            if (mode == ModifierMode.ONE_SHOT) {
                mode = ModifierMode.OFF;
            }
        }

        public ModifierMode getMode() {
            return mode;
        }

        public boolean isHeld() {
            return held;
        }

        public void reset() {
            mode = ModifierMode.OFF;
            held = false;
            usedWhileHeld = false;
        }
    }

    public static final class EngineOutput {
        public final boolean consumed;
        public final boolean passThrough;
        public final int deleteBeforeCursor;
        public final String commitText;
        public final String composingText;
        public final boolean clearComposing;
        public final boolean toggleSymbolBar;
        public final boolean closeSymbolBar;
        public final boolean stateChanged;

        public EngineOutput(
                boolean consumed,
                boolean passThrough,
                int deleteBeforeCursor,
                String commitText,
                String composingText,
                boolean clearComposing,
                boolean toggleSymbolBar,
                boolean closeSymbolBar,
                boolean stateChanged) {
            this.consumed = consumed;
            this.passThrough = passThrough;
            this.deleteBeforeCursor = deleteBeforeCursor;
            this.commitText = commitText;
            this.composingText = composingText;
            this.clearComposing = clearComposing;
            this.toggleSymbolBar = toggleSymbolBar;
            this.closeSymbolBar = closeSymbolBar;
            this.stateChanged = stateChanged;
        }

        public static EngineOutput passThrough(String flushCommit, boolean stateChanged) {
            return new EngineOutput(
                    false, true, 0, flushCommit, "", flushCommit.length() > 0,
                    false, false, stateChanged);
        }

        public static EngineOutput consumedOnly(boolean stateChanged) {
            return new EngineOutput(
                    true, false, 0, "", "", false, false, false, stateChanged);
        }
    }

    public static final long DOUBLE_SPACE_WINDOW_MS = 450L;

    private final HangulAutomata automata = new HangulAutomata();
    private final ModifierState shiftState = new ModifierState();
    private final ModifierState altState = new ModifierState();

    private boolean koreanMode = true;
    private boolean shiftSpaceSwitchEnabled = true;
    private boolean symKeyLangSwitchEnabled = true;
    private boolean doubleSpacePeriodEnabled = false;
    private boolean symbolBarVisible = false;

    private long lastSingleSpaceTimeMs = 0L;
    private boolean lastActionWasConvertibleSpace = false;

    public boolean isKoreanMode() {
        return koreanMode;
    }

    public void setKoreanMode(boolean koreanMode) {
        this.koreanMode = koreanMode;
    }

    public void setShiftSpaceSwitchEnabled(boolean enabled) {
        this.shiftSpaceSwitchEnabled = enabled;
    }

    public void setSymKeyLangSwitchEnabled(boolean enabled) {
        this.symKeyLangSwitchEnabled = enabled;
    }

    public void setDoubleSpacePeriodEnabled(boolean enabled) {
        this.doubleSpacePeriodEnabled = enabled;
    }

    public boolean isSymbolBarVisible() {
        return symbolBarVisible;
    }

    public void setSymbolBarVisible(boolean visible) {
        this.symbolBarVisible = visible;
    }

    public ModifierMode getShiftMode() {
        return shiftState.getMode();
    }

    public ModifierMode getAltMode() {
        return altState.getMode();
    }

    public boolean isShiftHeld() {
        return shiftState.isHeld();
    }

    public boolean isAltHeld() {
        return altState.isHeld();
    }

    public boolean hasComposing() {
        return automata.hasComposing();
    }

    public String getComposingText() {
        return automata.getComposingText();
    }

    public String flushComposing() {
        return automata.flush();
    }

    public void resetComposing() {
        automata.reset();
        lastActionWasConvertibleSpace = false;
    }

    public void resetAllForNewInput() {
        automata.reset();
        lastActionWasConvertibleSpace = false;
        symbolBarVisible = false;
        // Release stuck physical holds on focus change, preserve lock/mode
        if (shiftState.isHeld()) {
            shiftState.reset();
        }
        if (altState.isHeld()) {
            altState.reset();
        }
    }

    public EngineOutput toggleLanguage() {
        String committed = automata.flush();
        koreanMode = !koreanMode;
        lastActionWasConvertibleSpace = false;
        return new EngineOutput(
                true, false, 0, committed, "", committed.length() > 0,
                false, false, true);
    }

    public EngineOutput onSymbolSelected(String symbol) {
        String committed = automata.flush() + symbol;
        symbolBarVisible = false;
        lastActionWasConvertibleSpace = false;
        return new EngineOutput(
                true, false, 0, committed, "", true,
                false, true, true);
    }

    public EngineOutput onKeyDown(
            int keyCode,
            int repeatCount,
            boolean hwShift,
            boolean hwAlt,
            boolean hwCtrl,
            boolean hwMeta,
            long eventTimeMs,
            char charBeforeCursor) {

        // 1. Ctrl or Meta shortcuts (Ctrl+A/C/V/X/Z etc.) -> never intercept
        if (hwCtrl || hwMeta) {
            String flushed = automata.flush();
            lastActionWasConvertibleSpace = false;
            return EngineOutput.passThrough(flushed, flushed.length() > 0);
        }

        // 2. Symbol bar dismissal on Back or Escape
        if (symbolBarVisible
                && (keyCode == Q100KeyMap.KEYCODE_BACK || keyCode == Q100KeyMap.KEYCODE_ESCAPE)) {
            symbolBarVisible = false;
            return new EngineOutput(true, false, 0, "", "", false, false, true, true);
        }

        // 3. System / navigation keys -> pass through untouched
        if (isSystemOrNavKey(keyCode)) {
            if (isCursorMoveOrFocusKey(keyCode)) {
                String flushed = automata.flush();
                lastActionWasConvertibleSpace = false;
                return EngineOutput.passThrough(flushed, flushed.length() > 0);
            }
            return EngineOutput.passThrough("", false);
        }

        // 4. Language switch dedicated keycode
        if (keyCode == Q100KeyMap.KEYCODE_LANGUAGE_SWITCH) {
            if (repeatCount == 0) {
                return toggleLanguage();
            }
            return EngineOutput.consumedOnly(false);
        }

        // 5. Modifier keys: Shift & Alt
        if (Q100KeyMap.isShiftKey(keyCode)) {
            if (repeatCount == 0) {
                shiftState.onDown();
            }
            // Pass through so Shift+DPAD text selection still works natively
            return EngineOutput.passThrough("", true);
        }

        if (Q100KeyMap.isAltKey(keyCode)) {
            if (repeatCount == 0) {
                altState.onDown();
            }
            return EngineOutput.consumedOnly(true);
        }

        // 6. Sym key (Q100 physical sym = KEYCODE_FUNCTION 119, or KEYCODE_SYM 63)
        if (Q100KeyMap.isSymKey(keyCode)) {
            if (repeatCount > 0) {
                return EngineOutput.consumedOnly(false);
            }
            if (symbolBarVisible) {
                symbolBarVisible = false;
                return new EngineOutput(true, false, 0, "", "", false, false, true, true);
            }
            if (symKeyLangSwitchEnabled) {
                return toggleLanguage();
            }
            String flushed = automata.flush();
            symbolBarVisible = true;
            lastActionWasConvertibleSpace = false;
            return new EngineOutput(
                    true, false, 0, flushed, "", flushed.length() > 0,
                    true, false, true);
        }

        // 7. Space key: Alt+Space (symbol bar), Shift+Space (ko/en), double-space period, normal space
        if (keyCode == Q100KeyMap.KEYCODE_SPACE) {
            if (altState.isActive(hwAlt)) {
                altState.markUsed();
                if (repeatCount > 0) {
                    return EngineOutput.consumedOnly(false);
                }
                String flushed = automata.flush();
                symbolBarVisible = !symbolBarVisible;
                lastActionWasConvertibleSpace = false;
                return new EngineOutput(
                        true, false, 0, flushed, "", flushed.length() > 0,
                        symbolBarVisible, !symbolBarVisible, true);
            }

            if (shiftSpaceSwitchEnabled && shiftState.isPhysicallyHeld(hwShift)) {
                shiftState.markUsed();
                if (repeatCount == 0) {
                    return toggleLanguage();
                }
                return EngineOutput.consumedOnly(false);
            }

            if (automata.hasComposing()) {
                String flushed = automata.flush();
                String out = flushed + " ";
                lastSingleSpaceTimeMs = eventTimeMs;
                lastActionWasConvertibleSpace = isDoubleSpaceEligibleChar(
                        flushed.charAt(flushed.length() - 1));
                return new EngineOutput(true, false, 0, out, "", true, false, false, false);
            }

            if (doubleSpacePeriodEnabled
                    && repeatCount == 0
                    && lastActionWasConvertibleSpace
                    && (eventTimeMs - lastSingleSpaceTimeMs) <= DOUBLE_SPACE_WINDOW_MS
                    && charBeforeCursor == ' ') {
                lastActionWasConvertibleSpace = false;
                lastSingleSpaceTimeMs = 0L;
                return new EngineOutput(true, false, 1, ". ", "", false, false, false, false);
            }

            lastSingleSpaceTimeMs = eventTimeMs;
            lastActionWasConvertibleSpace = isDoubleSpaceEligibleChar(charBeforeCursor);
            return new EngineOutput(true, false, 0, " ", "", false, false, false, false);
        }

        // 8. Backspace (KEYCODE_DEL): decompose active Hangul jamo-by-jamo
        if (keyCode == Q100KeyMap.KEYCODE_DEL) {
            lastActionWasConvertibleSpace = false;
            if (automata.hasComposing()) {
                HangulAutomata.StepResult res = automata.backspace();
                return new EngineOutput(
                        true, false, 0, res.committed, res.composing,
                        res.composing.isEmpty(), false, false, false);
            }
            return EngineOutput.passThrough("", false);
        }

        // 9. Enter key: flush Hangul then let Android handle action/newline natively
        if (keyCode == Q100KeyMap.KEYCODE_ENTER) {
            lastActionWasConvertibleSpace = false;
            String flushed = automata.flush();
            return EngineOutput.passThrough(flushed, false);
        }

        // 10. Letter keys (A..Z)
        if (Q100KeyMap.isLetterKey(keyCode)) {
            lastActionWasConvertibleSpace = false;

            // Alt layer takes priority in BOTH Korean and English modes
            if (altState.isActive(hwAlt)) {
                altState.markUsed();
                char altChar = Q100KeyMap.getAltChar(keyCode);
                String flushed = automata.flush();
                String out = flushed + altChar;
                return new EngineOutput(
                        true, false, 0, out, "", flushed.length() > 0,
                        false, false, true);
            }

            boolean shifted = shiftState.isActive(hwShift);
            if (shifted) {
                shiftState.markUsed();
            }

            if (koreanMode) {
                char jamo = Q100KeyMap.getHangulJamo(keyCode, shifted);
                HangulAutomata.StepResult res = automata.inputJamo(jamo);
                return new EngineOutput(
                        true, false, 0, res.committed, res.composing,
                        res.composing.isEmpty(), false, false, shifted);
            } else {
                String flushed = automata.flush();
                char en = Q100KeyMap.getEnglishChar(keyCode, shifted);
                return new EngineOutput(
                        true, false, 0, flushed + en, "", flushed.length() > 0,
                        false, false, shifted);
            }
        }

        // Any other key: pass through
        return EngineOutput.passThrough("", false);
    }

    public EngineOutput onKeyUp(int keyCode) {
        if (Q100KeyMap.isShiftKey(keyCode)) {
            shiftState.onUp();
            return EngineOutput.passThrough("", true);
        }
        if (Q100KeyMap.isAltKey(keyCode)) {
            altState.onUp();
            return EngineOutput.consumedOnly(true);
        }
        return EngineOutput.passThrough("", false);
    }

    private static boolean isSystemOrNavKey(int keyCode) {
        switch (keyCode) {
            case Q100KeyMap.KEYCODE_BACK:
            case Q100KeyMap.KEYCODE_HOME:
            case Q100KeyMap.KEYCODE_APP_SWITCH:
            case Q100KeyMap.KEYCODE_DPAD_UP:
            case Q100KeyMap.KEYCODE_DPAD_DOWN:
            case Q100KeyMap.KEYCODE_DPAD_LEFT:
            case Q100KeyMap.KEYCODE_DPAD_RIGHT:
            case Q100KeyMap.KEYCODE_DPAD_CENTER:
            case Q100KeyMap.KEYCODE_VOLUME_UP:
            case Q100KeyMap.KEYCODE_VOLUME_DOWN:
            case Q100KeyMap.KEYCODE_TAB:
            case Q100KeyMap.KEYCODE_ESCAPE:
                return true;
            default:
                return false;
        }
    }

    private static boolean isCursorMoveOrFocusKey(int keyCode) {
        switch (keyCode) {
            case Q100KeyMap.KEYCODE_DPAD_UP:
            case Q100KeyMap.KEYCODE_DPAD_DOWN:
            case Q100KeyMap.KEYCODE_DPAD_LEFT:
            case Q100KeyMap.KEYCODE_DPAD_RIGHT:
            case Q100KeyMap.KEYCODE_TAB:
                return true;
            default:
                return false;
        }
    }

    private static boolean isDoubleSpaceEligibleChar(char c) {
        if (c == '\0' || Character.isWhitespace(c)) {
            return false;
        }
        return c != '.' && c != '!' && c != '?' && c != ',' && c != ';' && c != ':';
    }
}
