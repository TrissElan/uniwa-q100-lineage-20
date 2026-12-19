package com.q100.physicalime;

/**
 * Standalone JDK 17 unit test suite for HangulAutomata, Q100KeyMap, and Q100InputEngine.
 */
public final class HangulAutomataTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final class MockEditor {
        final Q100InputEngine engine = new Q100InputEngine();
        final StringBuilder committed = new StringBuilder();
        String composing = "";
        long nowMs = 1000L;

        Q100InputEngine.EngineOutput keyDown(
                int keyCode, boolean hwShift, boolean hwAlt, boolean hwCtrl, boolean hwMeta) {
            char before = committed.length() > 0 ? committed.charAt(committed.length() - 1) : '\0';
            Q100InputEngine.EngineOutput out = engine.onKeyDown(
                    keyCode, 0, hwShift, hwAlt, hwCtrl, hwMeta, nowMs, before);
            apply(out);
            return out;
        }

        Q100InputEngine.EngineOutput keyUp(int keyCode) {
            return engine.onKeyUp(keyCode);
        }

        void tapKey(int keyCode) {
            keyDown(keyCode, false, false, false, false);
            keyUp(keyCode);
            nowMs += 50;
        }

        void tapLetter(char ch) {
            boolean shifted = Character.isUpperCase(ch);
            int kc = Q100KeyMap.keyCodeForLetter(ch);
            if (shifted) {
                keyDown(Q100KeyMap.KEYCODE_SHIFT_LEFT, true, false, false, false);
            }
            keyDown(kc, shifted, false, false, false);
            keyUp(kc);
            if (shifted) {
                keyUp(Q100KeyMap.KEYCODE_SHIFT_LEFT);
            }
            nowMs += 50;
        }

        void typeString(String keys) {
            for (int i = 0; i < keys.length(); i++) {
                char c = keys.charAt(i);
                if (c == ' ') {
                    tapKey(Q100KeyMap.KEYCODE_SPACE);
                } else {
                    tapLetter(c);
                }
            }
        }

        void apply(Q100InputEngine.EngineOutput out) {
            if (out.deleteBeforeCursor > 0) {
                int del = Math.min(out.deleteBeforeCursor, committed.length());
                committed.delete(committed.length() - del, committed.length());
            }
            if (!out.commitText.isEmpty()) {
                composing = "";
                committed.append(out.commitText);
            }
            if (!out.composingText.isEmpty()) {
                composing = out.composingText;
            } else if (out.clearComposing && out.commitText.isEmpty()) {
                composing = "";
            }
        }

        String text() {
            return committed.toString() + composing;
        }
    }

    private static void check(String name, String expected, String actual) {
        if (expected.equals(actual)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + " | expected=<" + expected + "> actual=<" + actual + ">");
        }
    }

    private static void checkBool(String name, boolean expected, boolean actual) {
        if (expected == actual) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + " | expected=" + expected + " actual=" + actual);
        }
    }

    public static void main(String[] args) {
        // 1. Basic Hangul sentence
        {
            MockEditor ed = new MockEditor();
            ed.typeString("dkssudgktpdy");
            check("01_basic_annyeonghaseyo", "안녕하세요", ed.text());
        }

        // 2. Basic Hangul word with space
        {
            MockEditor ed = new MockEditor();
            ed.typeString("gksrmf zlqhem");
            check("02_basic_hangul_keyboard", "한글 키보드", ed.text());
        }

        // 3. All 7 compound vowels: ㅘ ㅙ ㅚ ㅝ ㅞ ㅟ ㅢ
        {
            MockEditor ed = new MockEditor();
            ed.typeString("rhk eho ehl rnj rnp rnl dml");
            check("03_all_7_compound_vowels", "과 돼 되 궈 궤 귀 의", ed.text());
        }

        // 4. Compound finals part 1: ㄳ ㄵ ㄶ ㄺ ㄻ ㄼ
        {
            MockEditor ed = new MockEditor();
            ed.typeString("sjrt dksw aksg ekfr tkfa sjfq");
            check("04_compound_finals_part1", "넋 앉 많 닭 삶 넓", ed.text());
        }

        // 5. Compound finals part 2: ㄽ ㄾ ㄿ ㅀ ㅄ
        {
            MockEditor ed = new MockEditor();
            ed.typeString("rhft gkfx dmfv dkfg rkqt");
            check("05_compound_finals_part2", "곬 핥 읊 앓 값", ed.text());
        }

        // 6. All 7 shifted jamo: ㅃ ㅉ ㄸ ㄲ ㅆ ㅒ ㅖ
        {
            MockEditor ed = new MockEditor();
            ed.typeString("Qkf Wkr Ekd Rkf Tkf rO rP");
            check("06_shift_double_consonants_and_vowels", "빨 짝 땅 깔 쌀 걔 계", ed.text());
        }

        // 7. Non-final double consonants (ㄸ, ㅃ, ㅉ) commit previous syllable
        {
            MockEditor ed = new MockEditor();
            ed.typeString("rkQ rkE rkW");
            check("07_non_jongseong_double_consonants", "가ㅃ 가ㄸ 가ㅉ", ed.text());
        }

        // 8. Single final liaison: 각 + ㅏ -> 가가
        {
            MockEditor ed = new MockEditor();
            ed.typeString("rkrk");
            check("08_liaison_single_final", "가가", ed.text());
        }

        // 9. Compound final liaison: 닭 + ㅏ -> 달가
        {
            MockEditor ed = new MockEditor();
            ed.typeString("ekfrk");
            check("09_liaison_compound_final_dak", "달가", ed.text());
        }

        // 10. Compound final liaison: 값 + ㅣ -> 갑시
        {
            MockEditor ed = new MockEditor();
            ed.typeString("rkqtl");
            check("10_liaison_compound_final_gapsi", "갑시", ed.text());
        }

        // 11. Compound final liaison: 앉 + ㅏ -> 안자, 앓 + ㅏ -> 알하
        {
            MockEditor ed = new MockEditor();
            ed.typeString("dkswk dkfgk");
            check("11_liaison_compound_final_anja_alha", "안자 알하", ed.text());
        }

        // 12. Jamo-by-jamo backspace: 닭 -> 달 -> 다 -> ㄷ -> ""
        {
            MockEditor ed = new MockEditor();
            ed.typeString("ekfr");
            check("12a_bs_start_dak", "닭", ed.text());
            ed.tapKey(Q100KeyMap.KEYCODE_DEL);
            check("12b_bs_dak_to_dal", "달", ed.text());
            ed.tapKey(Q100KeyMap.KEYCODE_DEL);
            check("12c_bs_dal_to_da", "다", ed.text());
            ed.tapKey(Q100KeyMap.KEYCODE_DEL);
            check("12d_bs_da_to_d", "ㄷ", ed.text());
            ed.tapKey(Q100KeyMap.KEYCODE_DEL);
            check("12e_bs_d_to_empty", "", ed.text());
            Q100InputEngine.EngineOutput extraBs = ed.keyDown(
                    Q100KeyMap.KEYCODE_DEL, false, false, false, false);
            checkBool("12f_bs_empty_passthrough", true, extraBs.passThrough);
        }

        // 13. Compound vowel backspace: 과 -> 고 -> ㄱ -> ""
        {
            MockEditor ed = new MockEditor();
            ed.typeString("rhk");
            check("13a_bs_start_gwa", "과", ed.text());
            ed.tapKey(Q100KeyMap.KEYCODE_DEL);
            check("13b_bs_gwa_to_go", "고", ed.text());
            ed.tapKey(Q100KeyMap.KEYCODE_DEL);
            check("13c_bs_go_to_g", "ㄱ", ed.text());
            ed.tapKey(Q100KeyMap.KEYCODE_DEL);
            check("13d_bs_g_to_empty", "", ed.text());
        }

        // 14. Standalone vowel & compound vowel backspace: ㅗ + ㅏ -> ㅘ -> ㅗ -> ""
        {
            MockEditor ed = new MockEditor();
            ed.typeString("hk");
            check("14a_standalone_compound_vowel", "ㅘ", ed.text());
            ed.tapKey(Q100KeyMap.KEYCODE_DEL);
            check("14b_standalone_vowel_bs_to_o", "ㅗ", ed.text());
            ed.tapKey(Q100KeyMap.KEYCODE_DEL);
            check("14c_standalone_vowel_bs_to_empty", "", ed.text());
        }

        // 15. Repeated consonants (ㅋㅋㅋ)
        {
            MockEditor ed = new MockEditor();
            ed.typeString("zzz");
            check("15_repeated_consonants", "ㅋㅋㅋ", ed.text());
        }

        // 16. Exhaustive 26-key Q100/Titan 2 Alt layer check (Korean mode)
        {
            String letters = "QWERTYUIOPASDFGHJKLZXCVBNM";
            String expected = "0123()-_/:@456*#+\"'!789.,?";
            MockEditor ed = new MockEditor();
            ed.keyDown(Q100KeyMap.KEYCODE_ALT_LEFT, false, true, false, false);
            for (int i = 0; i < letters.length(); i++) {
                int kc = Q100KeyMap.keyCodeForLetter(letters.charAt(i));
                ed.keyDown(kc, false, true, false, false);
                ed.keyUp(kc);
            }
            ed.keyUp(Q100KeyMap.KEYCODE_ALT_LEFT);
            check("16_alt_all_26_keys_korean_mode", expected, ed.text());
            checkBool("16b_alt_hold_release_off", true,
                    ed.engine.getAltMode() == Q100InputEngine.ModifierMode.OFF);
        }

        // 17. Alt layer while composing Hangul commits syllable first
        {
            MockEditor ed = new MockEditor();
            ed.typeString("gk"); // composing "하"
            check("17a_composing_ha", "하", ed.composing);
            ed.keyDown(Q100KeyMap.KEYCODE_ALT_LEFT, false, true, false, false);
            ed.keyDown(Q100KeyMap.keyCodeForLetter('W'), false, true, false, false);
            ed.keyUp(Q100KeyMap.keyCodeForLetter('W'));
            ed.keyUp(Q100KeyMap.KEYCODE_ALT_LEFT);
            check("17b_composing_ha_plus_alt_1", "하1", ed.text());
            check("17c_composing_cleared", "", ed.composing);
        }

        // 18. Sticky Alt (one-shot): single tap Alt -> next key is number -> returns to Hangul
        {
            MockEditor ed = new MockEditor();
            ed.tapKey(Q100KeyMap.KEYCODE_ALT_LEFT);
            checkBool("18a_alt_one_shot_active", true,
                    ed.engine.getAltMode() == Q100InputEngine.ModifierMode.ONE_SHOT);
            ed.tapLetter('w'); // '1'
            checkBool("18b_alt_one_shot_cleared", true,
                    ed.engine.getAltMode() == Q100InputEngine.ModifierMode.OFF);
            ed.tapLetter('r'); // 'ㄱ'
            ed.tapLetter('k'); // 'ㅏ'
            check("18c_sticky_alt_then_hangul", "1가", ed.text());
        }

        // 19. Alt Lock (double tap): consecutive numbers then unlock
        {
            MockEditor ed = new MockEditor();
            ed.tapKey(Q100KeyMap.KEYCODE_ALT_LEFT);
            ed.tapKey(Q100KeyMap.KEYCODE_ALT_LEFT);
            checkBool("19a_alt_locked", true,
                    ed.engine.getAltMode() == Q100InputEngine.ModifierMode.LOCKED);
            ed.typeString("qwer"); // 0123
            ed.tapKey(Q100KeyMap.KEYCODE_ALT_LEFT); // unlock -> OFF
            checkBool("19b_alt_unlocked", true,
                    ed.engine.getAltMode() == Q100InputEngine.ModifierMode.OFF);
            ed.typeString("rk"); // 가
            check("19c_alt_lock_digits_then_hangul", "0123가", ed.text());
        }

        // 20. Shift + Space language switch (flushes Hangul, does not stick Shift)
        {
            MockEditor ed = new MockEditor();
            ed.typeString("gks"); // composing "한"
            ed.keyDown(Q100KeyMap.KEYCODE_SHIFT_LEFT, true, false, false, false);
            ed.keyDown(Q100KeyMap.KEYCODE_SPACE, true, false, false, false);
            ed.keyUp(Q100KeyMap.KEYCODE_SPACE);
            ed.keyUp(Q100KeyMap.KEYCODE_SHIFT_LEFT);
            checkBool("20a_switched_to_english", false, ed.engine.isKoreanMode());
            checkBool("20b_shift_not_stuck_after_chord", true,
                    ed.engine.getShiftMode() == Q100InputEngine.ModifierMode.OFF);
            ed.typeString("abc");
            check("20c_korean_then_english", "한abc", ed.text());
        }

        // 21. Shift + Space disabled in settings acts as normal space
        {
            MockEditor ed = new MockEditor();
            ed.engine.setShiftSpaceSwitchEnabled(false);
            ed.typeString("rk");
            ed.keyDown(Q100KeyMap.KEYCODE_SHIFT_LEFT, true, false, false, false);
            ed.keyDown(Q100KeyMap.KEYCODE_SPACE, true, false, false, false);
            ed.keyUp(Q100KeyMap.KEYCODE_SPACE);
            ed.keyUp(Q100KeyMap.KEYCODE_SHIFT_LEFT);
            checkBool("21a_stays_korean_when_disabled", true, ed.engine.isKoreanMode());
            check("21b_inserts_space", "가 ", ed.text());
        }

        // 22. Sticky Shift (one-shot) in English and Korean
        {
            MockEditor ed = new MockEditor();
            ed.engine.setKoreanMode(false);
            ed.tapKey(Q100KeyMap.KEYCODE_SHIFT_LEFT);
            checkBool("22a_shift_one_shot", true,
                    ed.engine.getShiftMode() == Q100InputEngine.ModifierMode.ONE_SHOT);
            ed.tapLetter('h');
            ed.tapLetter('i');
            check("22b_english_sticky_shift", "Hi", ed.text());

            ed.engine.setKoreanMode(true);
            ed.tapKey(Q100KeyMap.KEYCODE_SHIFT_LEFT);
            ed.tapLetter('r'); // ㄲ
            ed.tapLetter('k'); // ㅏ
            ed.tapLetter('r'); // ㄱ (not ㄲ)
            check("22c_korean_sticky_shift", "Hi깍", ed.text());
        }

        // 23. Caps Lock (Shift double tap) in English
        {
            MockEditor ed = new MockEditor();
            ed.engine.setKoreanMode(false);
            ed.tapKey(Q100KeyMap.KEYCODE_SHIFT_LEFT);
            ed.tapKey(Q100KeyMap.KEYCODE_SHIFT_LEFT);
            checkBool("23a_caps_lock_on", true,
                    ed.engine.getShiftMode() == Q100InputEngine.ModifierMode.LOCKED);
            ed.typeString("q100".replace("100", "abc"));
            ed.tapKey(Q100KeyMap.KEYCODE_SHIFT_LEFT);
            checkBool("23b_caps_lock_off", true,
                    ed.engine.getShiftMode() == Q100InputEngine.ModifierMode.OFF);
            ed.typeString("ok");
            check("23c_caps_lock_output", "QABCok", ed.text());
        }

        // 24. Physical sym key (KEYCODE_FUNCTION=119 / KEYCODE_SYM=63) toggles symbol bar when symLangSwitch is OFF
        {
            MockEditor ed = new MockEditor();
            ed.engine.setSymKeyLangSwitchEnabled(false);
            ed.typeString("rk"); // composing "가"
            Q100InputEngine.EngineOutput openOut = ed.keyDown(
                    Q100KeyMap.KEYCODE_FUNCTION, false, false, false, false);
            ed.keyUp(Q100KeyMap.KEYCODE_FUNCTION);
            checkBool("24a_sym_opens_bar", true, openOut.toggleSymbolBar && ed.engine.isSymbolBarVisible());
            check("24b_sym_flushes_composing", "가", ed.committed.toString());

            Q100InputEngine.EngineOutput closeOut = ed.keyDown(
                    Q100KeyMap.KEYCODE_FUNCTION, false, false, false, false);
            ed.keyUp(Q100KeyMap.KEYCODE_FUNCTION);
            checkBool("24c_sym_repress_closes_bar", true, closeOut.closeSymbolBar && !ed.engine.isSymbolBarVisible());
        }

        // 25. Symbol bar closes on Back/Escape and on symbol click
        {
            MockEditor ed = new MockEditor();
            ed.engine.setSymKeyLangSwitchEnabled(false);
            ed.tapKey(Q100KeyMap.KEYCODE_FUNCTION);
            checkBool("25a_bar_open", true, ed.engine.isSymbolBarVisible());
            Q100InputEngine.EngineOutput backOut = ed.keyDown(
                    Q100KeyMap.KEYCODE_BACK, false, false, false, false);
            checkBool("25b_back_closes_bar_consumed", true,
                    backOut.consumed && backOut.closeSymbolBar && !ed.engine.isSymbolBarVisible());

            // When closed, Back passes through
            Q100InputEngine.EngineOutput backPass = ed.keyDown(
                    Q100KeyMap.KEYCODE_BACK, false, false, false, false);
            checkBool("25c_back_passthrough_when_closed", true, backPass.passThrough);

            // Selecting a symbol commits it and closes bar
            ed.tapKey(Q100KeyMap.KEYCODE_FUNCTION);
            Q100InputEngine.EngineOutput pickOut = ed.engine.onSymbolSelected("₩");
            ed.apply(pickOut);
            checkBool("25d_symbol_pick_closes_bar", true,
                    pickOut.closeSymbolBar && !ed.engine.isSymbolBarVisible());
            check("25e_symbol_committed", "₩", ed.text());
        }

        // 26. Physical sym key (KEYCODE_SYM=63 & KEYCODE_FUNCTION=119) single-key language switch default ON
        {
            MockEditor ed = new MockEditor();
            ed.typeString("gks");
            ed.tapKey(Q100KeyMap.KEYCODE_SYM);
            checkBool("26a_sym_switches_to_en", false, ed.engine.isKoreanMode());
            checkBool("26b_sym_does_not_open_bar", false, ed.engine.isSymbolBarVisible());
            ed.typeString("ok");
            ed.tapKey(Q100KeyMap.KEYCODE_FUNCTION);
            checkBool("26c_sym_switches_back_to_ko", true, ed.engine.isKoreanMode());
            ed.typeString("rk");
            check("26d_sym_switch_roundtrip", "한ok가", ed.text());
        }

        // 27. Alt + Space opens symbol bar even when sym single-key language switch is ON
        {
            MockEditor ed = new MockEditor();
            ed.engine.setSymKeyLangSwitchEnabled(true);
            ed.keyDown(Q100KeyMap.KEYCODE_ALT_LEFT, false, true, false, false);
            Q100InputEngine.EngineOutput out = ed.keyDown(
                    Q100KeyMap.KEYCODE_SPACE, false, true, false, false);
            ed.keyUp(Q100KeyMap.KEYCODE_SPACE);
            ed.keyUp(Q100KeyMap.KEYCODE_ALT_LEFT);
            checkBool("27a_alt_space_opens_symbol_bar", true,
                    out.toggleSymbolBar && ed.engine.isSymbolBarVisible());
            checkBool("27b_alt_not_stuck", true,
                    ed.engine.getAltMode() == Q100InputEngine.ModifierMode.OFF);
        }

        // 28. Double-space period conversion (enabled, within window, after word)
        {
            MockEditor ed = new MockEditor();
            ed.engine.setDoubleSpacePeriodEnabled(true);
            ed.typeString("gksrmf");
            ed.tapKey(Q100KeyMap.KEYCODE_SPACE); // "한글 "
            ed.nowMs += 150;
            ed.tapKey(Q100KeyMap.KEYCODE_SPACE); // "한글. "
            check("28a_double_space_period_ko", "한글. ", ed.text());

            // Too slow (>450ms) does not convert
            ed.engine.setKoreanMode(false);
            ed.typeString("hi");
            ed.tapKey(Q100KeyMap.KEYCODE_SPACE);
            ed.nowMs += 600;
            ed.tapKey(Q100KeyMap.KEYCODE_SPACE);
            check("28b_double_space_too_slow", "한글. hi  ", ed.text());
        }

        // 29. System, navigation, and Ctrl shortcuts pass through cleanly
        {
            MockEditor ed = new MockEditor();
            ed.typeString("rk"); // composing "가"
            Q100InputEngine.EngineOutput ctrlA = ed.keyDown(
                    Q100KeyMap.KEYCODE_A, false, false, true, false);
            checkBool("29a_ctrl_a_passthrough", true, ctrlA.passThrough);
            check("29b_ctrl_a_flushes_hangul", "가", ed.committed.toString());

            int[] sysKeys = {
                Q100KeyMap.KEYCODE_HOME,
                Q100KeyMap.KEYCODE_APP_SWITCH,
                Q100KeyMap.KEYCODE_VOLUME_UP,
                Q100KeyMap.KEYCODE_VOLUME_DOWN,
                Q100KeyMap.KEYCODE_DPAD_LEFT,
                Q100KeyMap.KEYCODE_DPAD_RIGHT
            };
            boolean allPass = true;
            for (int sk : sysKeys) {
                Q100InputEngine.EngineOutput r = ed.keyDown(sk, false, false, false, false);
                if (!r.passThrough) {
                    allPass = false;
                }
            }
            checkBool("29c_system_nav_keys_passthrough", true, allPass);
        }

        // 30. Enter flushes composing Hangul and passes through
        {
            MockEditor ed = new MockEditor();
            ed.typeString("ekf"); // composing "달"
            Q100InputEngine.EngineOutput enterOut = ed.keyDown(
                    Q100KeyMap.KEYCODE_ENTER, false, false, false, false);
            checkBool("30a_enter_passthrough", true, enterOut.passThrough);
            check("30b_enter_flushes_dal", "달", ed.committed.toString());
            check("30c_enter_clears_composing", "", ed.composing);
        }

        // 31. Verify symbol bar has all 34 required symbols
        {
            checkBool("31_symbol_bar_count_34", true, Q100KeyMap.SYMBOL_BAR_ITEMS.length == 34);
        }

        System.out.println("========================================");
        System.out.println("TOTAL PASSED: " + passed + ", FAILED: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
