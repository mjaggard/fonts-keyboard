package com.mjaggard.fonts;

import java.text.Normalizer;
import java.util.HashSet;

public class StyleTest {
    public static void main(String[] args) {
        for (Style style : Style.values()) {
            HashSet<String> seen = new HashSet<>();
            for (int c = 32; c <= 126; c++) {
                String output = style.key(c);
                String original = Character.toString((char)c);
                if (!seen.add(output) || output.codePointCount(0, output.length()) != 1
                        || !Normalizer.normalize(output, Normalizer.Form.NFKC).equals(original)
                        || (output.equals(original) && style != Style.NORMAL && Character.isLetter(c))
                        || ((style == Style.NORMAL || !Character.isLetterOrDigit(c)) && !output.equals(original)))
                    throw new AssertionError(style + " " + original + " -> " + output);
            }
            if (!style.key(0x1f600).equals("😀") || !style.key('é').equals("é"))
                throw new AssertionError(style);
        }
        System.out.println("All 10 styles passed ASCII and Unicode checks");
    }
}
