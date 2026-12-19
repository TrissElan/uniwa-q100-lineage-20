package com.q100.physicalime;

/**
 * Physical key mapping for UNIWA Q100 / Unihertz Titan 2 (4-row 35-key layout).
 * Pure Java constants mirroring Android KeyEvent keycodes so unit tests run
 * directly on standard JDK without Android runtime stubs.
 */
public final class Q100KeyMap {

    // Android KeyEvent keycodes (verified against SDK 33 & aw9523b-key.kl)
    public static final int KEYCODE_HOME = 3;
    public static final int KEYCODE_BACK = 4;
    public static final int KEYCODE_DPAD_UP = 19;
    public static final int KEYCODE_DPAD_DOWN = 20;
    public static final int KEYCODE_DPAD_LEFT = 21;
    public static final int KEYCODE_DPAD_RIGHT = 22;
    public static final int KEYCODE_DPAD_CENTER = 23;
    public static final int KEYCODE_VOLUME_UP = 24;
    public static final int KEYCODE_VOLUME_DOWN = 25;
    public static final int KEYCODE_A = 29;
    public static final int KEYCODE_Z = 54;
    public static final int KEYCODE_ALT_LEFT = 57;
    public static final int KEYCODE_ALT_RIGHT = 58;
    public static final int KEYCODE_SHIFT_LEFT = 59;
    public static final int KEYCODE_SHIFT_RIGHT = 60;
    public static final int KEYCODE_TAB = 61;
    public static final int KEYCODE_SPACE = 62;
    public static final int KEYCODE_SYM = 63;
    public static final int KEYCODE_ENTER = 66;
    public static final int KEYCODE_DEL = 67;
    public static final int KEYCODE_ESCAPE = 111;
    public static final int KEYCODE_FUNCTION = 119; // aw9523b.ko row0 col1 (KEY_F14=184 -> FUNCTION)
    public static final int KEYCODE_APP_SWITCH = 187;
    public static final int KEYCODE_LANGUAGE_SWITCH = 204;

    // 34 symbols shown in the compact symbol picker bar
    public static final String[] SYMBOL_BAR_ITEMS = {
        "!", "@", "#", "$", "%", "^", "&", "*", "(",
        ")", "-", "_", "=", "+", "[", "]", "{", "}",
        "\\", "|", ";", ":", "'", "\"", ",", ".", "<",
        ">", "/", "?", "~", "`", "₩", "€"
    };

    // Index 0..25 corresponds to KEYCODE_A..KEYCODE_Z ('a'..'z')
    // Verified against titan2_front_1.jpg and aw9523b-key.kcm
    private static final char[] ALT_CHARS = {
        '@',  // A -> @
        '.',  // B -> .
        '8',  // C -> 8
        '5',  // D -> 5
        '2',  // E -> 2
        '6',  // F -> 6
        '*',  // G -> *
        '#',  // H -> #
        '_',  // I -> _
        '+',  // J -> +
        '"',  // K -> "
        '\'', // L -> '
        '?',  // M -> ?
        ',',  // N -> ,
        '/',  // O -> /
        ':',  // P -> :
        '0',  // Q -> 0
        '3',  // R -> 3
        '4',  // S -> 4
        '(',  // T -> (
        '-',  // U -> -
        '9',  // V -> 9
        '1',  // W -> 1
        '7',  // X -> 7
        ')',  // Y -> )
        '!'   // Z -> !
    };

    // Standard 2-beolsik normal layer for A..Z
    private static final char[] HANGUL_BASE = {
        'ㅁ', // A
        'ㅠ', // B
        'ㅊ', // C
        'ㅇ', // D
        'ㄷ', // E
        'ㄹ', // F
        'ㅎ', // G
        'ㅗ', // H
        'ㅑ', // I
        'ㅓ', // J
        'ㅏ', // K
        'ㅣ', // L
        'ㅡ', // M
        'ㅜ', // N
        'ㅐ', // O
        'ㅔ', // P
        'ㅂ', // Q
        'ㄱ', // R
        'ㄴ', // S
        'ㅅ', // T
        'ㅕ', // U
        'ㅍ', // V
        'ㅈ', // W
        'ㅌ', // X
        'ㅛ', // Y
        'ㅋ'  // Z
    };

    // Standard 2-beolsik shifted layer for A..Z
    private static final char[] HANGUL_SHIFT = {
        'ㅁ', // A
        'ㅠ', // B
        'ㅊ', // C
        'ㅇ', // D
        'ㄸ', // E
        'ㄹ', // F
        'ㅎ', // G
        'ㅗ', // H
        'ㅑ', // I
        'ㅓ', // J
        'ㅏ', // K
        'ㅣ', // L
        'ㅡ', // M
        'ㅜ', // N
        'ㅒ', // O
        'ㅖ', // P
        'ㅃ', // Q
        'ㄲ', // R
        'ㄴ', // S
        'ㅆ', // T
        'ㅕ', // U
        'ㅍ', // V
        'ㅉ', // W
        'ㅌ', // X
        'ㅛ', // Y
        'ㅋ'  // Z
    };

    private Q100KeyMap() {}

    public static boolean isLetterKey(int keyCode) {
        return keyCode >= KEYCODE_A && keyCode <= KEYCODE_Z;
    }

    public static boolean isShiftKey(int keyCode) {
        return keyCode == KEYCODE_SHIFT_LEFT || keyCode == KEYCODE_SHIFT_RIGHT;
    }

    public static boolean isAltKey(int keyCode) {
        return keyCode == KEYCODE_ALT_LEFT || keyCode == KEYCODE_ALT_RIGHT;
    }

    public static boolean isSymKey(int keyCode) {
        return keyCode == KEYCODE_FUNCTION || keyCode == KEYCODE_SYM;
    }

    public static char getAltChar(int keyCode) {
        if (!isLetterKey(keyCode)) {
            return '\0';
        }
        return ALT_CHARS[keyCode - KEYCODE_A];
    }

    public static char getEnglishChar(int keyCode, boolean shifted) {
        if (!isLetterKey(keyCode)) {
            return '\0';
        }
        return (char) ((shifted ? 'A' : 'a') + (keyCode - KEYCODE_A));
    }

    public static char getHangulJamo(int keyCode, boolean shifted) {
        if (!isLetterKey(keyCode)) {
            return '\0';
        }
        int idx = keyCode - KEYCODE_A;
        return shifted ? HANGUL_SHIFT[idx] : HANGUL_BASE[idx];
    }

    public static int keyCodeForLetter(char letter) {
        char upper = Character.toUpperCase(letter);
        if (upper >= 'A' && upper <= 'Z') {
            return KEYCODE_A + (upper - 'A');
        }
        return -1;
    }
}
