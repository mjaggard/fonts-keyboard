package com.mjaggard.fonts;

enum Style {
    NORMAL("Normal", 'A', 'a', '0'),
    TYPE("Typewriter", 0x1D670, 0x1D68A, 0x1D7F6),
    OUTLINE("Outline", 0x1D538, 0x1D552, 0x1D7D8),
    BOLD("Bold", 0x1D400, 0x1D41A, 0x1D7CE),
    ITALIC("Italic", 0x1D434, 0x1D44E, '0'),
    SCRIPT("Script", 0x1D4D0, 0x1D4EA, '0'),
    GOTHIC("Gothic", 0x1D56C, 0x1D586, '0'),
    SANS("Sans", 0x1D5A0, 0x1D5BA, 0x1D7E2),
    CIRCLE("Circle", 0x24B6, 0x24D0, 0x245F),
    WIDE("Wide", 0xFF21, 0xFF41, 0xFF10);

    final String title;
    private final int upper, lower, zero;

    Style(String title, int upper, int lower, int zero) {
        this.title = title;
        this.upper = upper;
        this.lower = lower;
        this.zero = zero;
    }

    String key(int c) {
        // These letters predate the Mathematical Alphanumeric Symbols block.
        if (this == OUTLINE) {
            int i = "CHNPQRZ".indexOf(c);
            if (i >= 0) return "ℂℍℕℙℚℝℤ".substring(i, i + 1);
        }
        if (this == ITALIC && c == 'h') return "ℎ";
        if (this == CIRCLE && c == '0') return "⓪";
        if (c >= 'A' && c <= 'Z') c += upper - 'A';
        else if (c >= 'a' && c <= 'z') c += lower - 'a';
        else if (c >= '0' && c <= '9') c += zero - '0';
        return new String(Character.toChars(c));
    }
}
