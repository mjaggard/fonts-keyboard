package com.mjaggard.fonts;

public class NavigationSpaceTest {
    public static void main(String[] args) {
        check(120, 0, 120);   // three buttons over the bottom row
        check(120, 120, 0);   // already inset by Android
        check(120, 40, 80);   // partially inset
        check(48, 0, 48);     // gesture bar
        check(0, 120, 0);     // bar moved to another edge
        check(0, 0, 0);
        System.out.println("Navigation spacing checks passed");
    }

    private static void check(int inset, int gap, int expected) {
        if (NavigationSpace.extra(inset, gap) != expected)
            throw new AssertionError("Unexpected padding for " + inset + " and " + gap);
    }
}
