package com.q100.physicalime;

/**
 * Korean 2-beolsik (Dubeolsik) Hangul composition automata.
 * Supports 19 choseong, 21 jungseong (including 7 compound vowels),
 * 27 jongseong (including 11 compound finals), liaison (linking),
 * and jamo-level backspace decomposition.
 */
public final class HangulAutomata {

    private static final int HANGUL_BASE = 0xAC00;

    // 19 Choseong (index 0..18)
    public static final char[] CHOSEONG = {
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ',
        'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    };

    // 21 Jungseong (index 0..20)
    public static final char[] JUNGSEONG = {
        'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ', 'ㅙ',
        'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ'
    };

    // 28 Jongseong (index 0 = none, 1..27 = finals)
    public static final char[] JONGSEONG = {
        '\0', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ', 'ㄺ',
        'ㄻ', 'ㄼ', 'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ', 'ㅅ',
        'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    };

    public static final class StepResult {
        public final String committed;
        public final String composing;
        public final boolean consumed;

        public StepResult(String committed, String composing, boolean consumed) {
            this.committed = committed;
            this.composing = composing;
            this.consumed = consumed;
        }
    }

    private int cho = -1;
    private int jung = -1;
    private int jong = 0;

    public boolean hasComposing() {
        return cho >= 0 || jung >= 0;
    }

    public String getComposingText() {
        if (cho >= 0 && jung >= 0) {
            char syllable = (char) (HANGUL_BASE + (cho * 21 + jung) * 28 + jong);
            return String.valueOf(syllable);
        }
        if (cho >= 0) {
            return String.valueOf(CHOSEONG[cho]);
        }
        if (jung >= 0) {
            return String.valueOf(JUNGSEONG[jung]);
        }
        return "";
    }

    public String flush() {
        String out = getComposingText();
        reset();
        return out;
    }

    public void reset() {
        cho = -1;
        jung = -1;
        jong = 0;
    }

    public StepResult inputJamo(char jamo) {
        int choIdx = indexOf(CHOSEONG, jamo);
        if (choIdx >= 0) {
            return inputConsonant(jamo, choIdx);
        }
        int jungIdx = indexOf(JUNGSEONG, jamo);
        if (jungIdx >= 0) {
            return inputVowel(jungIdx);
        }
        String committed = flush() + jamo;
        return new StepResult(committed, "", true);
    }

    private StepResult inputConsonant(char jamo, int choIdx) {
        // Case 1: Empty state -> start new choseong
        if (cho < 0 && jung < 0) {
            cho = choIdx;
            return new StepResult("", getComposingText(), true);
        }

        // Case 2: Standalone vowel -> commit vowel, start new choseong
        if (cho < 0 && jung >= 0) {
            String committed = flush();
            cho = choIdx;
            return new StepResult(committed, getComposingText(), true);
        }

        // Case 3: Choseong only -> commit current choseong, start new choseong
        if (jung < 0) {
            String committed = flush();
            cho = choIdx;
            return new StepResult(committed, getComposingText(), true);
        }

        // Case 4: Choseong + Jungseong, no Jongseong -> attach as Jongseong if valid
        if (jong == 0) {
            int jongIdx = indexOfJong(jamo);
            if (jongIdx > 0) {
                jong = jongIdx;
                return new StepResult("", getComposingText(), true);
            }
            // Double consonants that cannot be jongseong (ㄸ, ㅃ, ㅉ)
            String committed = flush();
            cho = choIdx;
            return new StepResult(committed, getComposingText(), true);
        }

        // Case 5: Already has Jongseong -> try compound final
        int secondJong = indexOfJong(jamo);
        int combinedJong = combineJongseong(jong, secondJong);
        if (combinedJong > 0) {
            jong = combinedJong;
            return new StepResult("", getComposingText(), true);
        }

        // Cannot form compound final -> commit current syllable, start new choseong
        String committed = flush();
        cho = choIdx;
        return new StepResult(committed, getComposingText(), true);
    }

    private StepResult inputVowel(int jungIdx) {
        // Case 1: Empty state -> standalone vowel
        if (cho < 0 && jung < 0) {
            jung = jungIdx;
            return new StepResult("", getComposingText(), true);
        }

        // Case 2: Standalone vowel -> try compound vowel, else commit & start new
        if (cho < 0 && jung >= 0) {
            int combined = combineJungseong(jung, jungIdx);
            if (combined >= 0) {
                jung = combined;
                return new StepResult("", getComposingText(), true);
            }
            String committed = flush();
            jung = jungIdx;
            return new StepResult(committed, getComposingText(), true);
        }

        // Case 3: Choseong only -> form Choseong + Jungseong
        if (jung < 0) {
            jung = jungIdx;
            return new StepResult("", getComposingText(), true);
        }

        // Case 4: Choseong + Jungseong, no Jongseong -> try compound vowel
        if (jong == 0) {
            int combined = combineJungseong(jung, jungIdx);
            if (combined >= 0) {
                jung = combined;
                return new StepResult("", getComposingText(), true);
            }
            String committed = flush();
            jung = jungIdx;
            return new StepResult(committed, getComposingText(), true);
        }

        // Case 5: Choseong + Jungseong + Jongseong -> liaison (연음 분리)
        int[] split = splitJongseong(jong);
        if (split != null) {
            // Compound final: keep first part as jongseong, move second part to next choseong
            jong = split[0];
            String committed = flush();
            cho = jongToCho(split[1]);
            jung = jungIdx;
            jong = 0;
            return new StepResult(committed, getComposingText(), true);
        } else {
            // Single final: drop jongseong from previous syllable, move it to next choseong
            int movedJong = jong;
            jong = 0;
            String committed = flush();
            cho = jongToCho(movedJong);
            jung = jungIdx;
            jong = 0;
            return new StepResult(committed, getComposingText(), true);
        }
    }

    /**
     * Backspace within active Hangul composition (jamo-by-jamo decomposition).
     * Returns consumed=false when no composing character exists.
     */
    public StepResult backspace() {
        if (!hasComposing()) {
            return new StepResult("", "", false);
        }

        if (jong > 0) {
            int[] split = splitJongseong(jong);
            if (split != null) {
                jong = split[0];
            } else {
                jong = 0;
            }
            return new StepResult("", getComposingText(), true);
        }

        if (jung >= 0) {
            int baseVowel = splitJungseongFirst(jung);
            if (baseVowel >= 0) {
                jung = baseVowel;
                return new StepResult("", getComposingText(), true);
            }
            jung = -1;
            return new StepResult("", getComposingText(), true);
        }

        // Only choseong remained
        cho = -1;
        return new StepResult("", "", true);
    }

    private static int indexOf(char[] arr, char target) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == target) {
                return i;
            }
        }
        return -1;
    }

    private static int indexOfJong(char jamo) {
        for (int i = 1; i < JONGSEONG.length; i++) {
            if (JONGSEONG[i] == jamo) {
                return i;
            }
        }
        return 0;
    }

    private static int jongToCho(int jongIdx) {
        char c = JONGSEONG[jongIdx];
        return indexOf(CHOSEONG, c);
    }

    private static int combineJungseong(int first, int second) {
        // ㅗ(8) + ㅏ(0)=ㅘ(9), ㅐ(1)=ㅙ(10), ㅣ(20)=ㅚ(11)
        if (first == 8) {
            if (second == 0) return 9;
            if (second == 1) return 10;
            if (second == 20) return 11;
        }
        // ㅜ(13) + ㅓ(4)=ㅝ(14), ㅔ(5)=ㅞ(15), ㅣ(20)=ㅟ(16)
        if (first == 13) {
            if (second == 4) return 14;
            if (second == 5) return 15;
            if (second == 20) return 16;
        }
        // ㅡ(18) + ㅣ(20)=ㅢ(19)
        if (first == 18 && second == 20) {
            return 19;
        }
        return -1;
    }

    private static int splitJungseongFirst(int jungIdx) {
        switch (jungIdx) {
            case 9:  // ㅘ -> ㅗ
            case 10: // ㅙ -> ㅗ
            case 11: // ㅚ -> ㅗ
                return 8;
            case 14: // ㅝ -> ㅜ
            case 15: // ㅞ -> ㅜ
            case 16: // ㅟ -> ㅜ
                return 13;
            case 19: // ㅢ -> ㅡ
                return 18;
            default:
                return -1;
        }
    }

    private static int combineJongseong(int first, int second) {
        if (second <= 0) {
            return 0;
        }
        // ㄱ(1) + ㅅ(19) -> ㄳ(3)
        if (first == 1 && second == 19) return 3;
        // ㄴ(4) + ㅈ(22) -> ㄵ(5), ㅎ(27) -> ㄶ(6)
        if (first == 4) {
            if (second == 22) return 5;
            if (second == 27) return 6;
        }
        // ㄹ(8) + ㄱ(1)->ㄺ(9), ㅁ(16)->ㄻ(10), ㅂ(17)->ㄼ(11), ㅅ(19)->ㄽ(12),
        //         ㅌ(25)->ㄾ(13), ㅍ(26)->ㄿ(14), ㅎ(27)->ㅀ(15)
        if (first == 8) {
            if (second == 1) return 9;
            if (second == 16) return 10;
            if (second == 17) return 11;
            if (second == 19) return 12;
            if (second == 25) return 13;
            if (second == 26) return 14;
            if (second == 27) return 15;
        }
        // ㅂ(17) + ㅅ(19) -> ㅄ(18)
        if (first == 17 && second == 19) return 18;
        return 0;
    }

    private static int[] splitJongseong(int jongIdx) {
        switch (jongIdx) {
            case 3:  return new int[]{1, 19};  // ㄳ -> ㄱ, ㅅ
            case 5:  return new int[]{4, 22};  // ㄵ -> ㄴ, ㅈ
            case 6:  return new int[]{4, 27};  // ㄶ -> ㄴ, ㅎ
            case 9:  return new int[]{8, 1};   // ㄺ -> ㄹ, ㄱ
            case 10: return new int[]{8, 16};  // ㄻ -> ㄹ, ㅁ
            case 11: return new int[]{8, 17};  // ㄼ -> ㄹ, ㅂ
            case 12: return new int[]{8, 19};  // ㄽ -> ㄹ, ㅅ
            case 13: return new int[]{8, 25};  // ㄾ -> ㄹ, ㅌ
            case 14: return new int[]{8, 26};  // ㄿ -> ㄹ, ㅍ
            case 15: return new int[]{8, 27};  // ㅀ -> ㄹ, ㅎ
            case 18: return new int[]{17, 19}; // ㅄ -> ㅂ, ㅅ
            default: return null;
        }
    }
}
