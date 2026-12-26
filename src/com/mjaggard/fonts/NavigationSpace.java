package com.mjaggard.fonts;

final class NavigationSpace {
    // Some Android versions already fit the IME inside the navigation bars.
    // Subtract that gap so repeated layouts never accumulate padding.
    static int extra(int inset, int gap) {
        return Math.max(0, inset - Math.max(0, gap));
    }
}
