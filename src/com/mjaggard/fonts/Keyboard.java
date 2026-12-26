package com.mjaggard.fonts;

import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.Locale;

public class Keyboard extends InputMethodService {
    private static final int BASE = 0xff201f32, KEY = 0xff3b394f, ALT = 0xff514d68,
            LILAC = 0xffc4b6ff, MINT = 0xff86e5ce;
    private LinearLayout panel, keys;
    private Style style = Style.NORMAL;
    private boolean plain, numeric, shift, lock;
    private int page, height;
    private long lastShift;
    private EditorInfo editor;

    @Override public boolean onEvaluateFullscreenMode() { return false; }

    @Override public View onCreateInputView() {
        panel = new LinearLayout(this) {
            private final int[] position = new int[2];
            private final ViewTreeObserver.OnGlobalLayoutListener fitBars =
                    () -> fitNavigationBars(this, position);

            @Override protected void onAttachedToWindow() {
                super.onAttachedToWindow();
                getViewTreeObserver().addOnGlobalLayoutListener(fitBars);
                requestApplyInsets();
            }

            @Override protected void onDetachedFromWindow() {
                getViewTreeObserver().removeOnGlobalLayoutListener(fitBars);
                super.onDetachedFromWindow();
            }
        };
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setOnApplyWindowInsetsListener((view, insets) -> {
            view.requestLayout();
            return insets;
        });
        panel.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        panel.setBackgroundColor(BASE);
        panel.setPadding(dp(3), dp(3), dp(3), dp(5));
        return panel;
    }

    @SuppressWarnings("deprecation")
    private void fitNavigationBars(View view, int[] position) {
        // The IME framework may consume insets before they reach the input view.
        WindowInsets insets = view.getRootWindowInsets();
        if (insets == null || view.getHeight() == 0) return;
        int left, right, bottom;
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets bars = insets.getInsetsIgnoringVisibility(
                    WindowInsets.Type.navigationBars() | WindowInsets.Type.displayCutout());
            left = bars.left;
            right = bars.right;
            bottom = bars.bottom;
        } else {
            left = insets.getSystemWindowInsetLeft();
            right = insets.getSystemWindowInsetRight();
            bottom = insets.getSystemWindowInsetBottom();
        }

        View root = view.getRootView();
        view.getLocationInWindow(position);
        int rightGap = root.getWidth() - position[0] - view.getWidth();
        int bottomGap = root.getHeight() - position[1] - view.getHeight();
        view.setPadding(dp(3) + NavigationSpace.extra(left, position[0]), dp(3),
                dp(3) + NavigationSpace.extra(right, rightGap),
                dp(5) + NavigationSpace.extra(bottom, bottomGap));
    }

    @Override public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        editor = info;
        int type = info.inputType & InputType.TYPE_MASK_CLASS;
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        numeric = type == InputType.TYPE_CLASS_NUMBER || type == InputType.TYPE_CLASS_PHONE
                || type == InputType.TYPE_CLASS_DATETIME;
        plain = type != InputType.TYPE_CLASS_TEXT || variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
                || variation == InputType.TYPE_TEXT_VARIATION_URI
                || (info.imeOptions & EditorInfo.IME_FLAG_FORCE_ASCII) != 0;
        page = 0;
        lastShift = 0;
        lock = false;
        shift = autoShift();
        boolean landscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        height = dp(landscape ? 40 : 54);
        panel.removeAllViews();
        if (!plain) styles();
        keys = column();
        panel.addView(keys);
        render();
    }

    private boolean autoShift() {
        InputConnection ic = getCurrentInputConnection();
        return !plain && ic != null && (editor.inputType & (InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | InputType.TYPE_TEXT_FLAG_CAP_WORDS | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)) != 0
                && ic.getCursorCapsMode(editor.inputType) != 0;
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(this);
        keys.addView(row, -1, height);
        return row;
    }

    private void paint(Button b, int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(10));
        bg.setColor(color);
        b.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x44ffffff), bg, null));
        b.setTextColor(color == LILAC || color == MINT ? BASE : 0xfffaf8ff);
    }

    private Button button(LinearLayout parent, String label, float weight, int color, Runnable action) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextSize(label.length() > 2 ? 14 : 20);
        if (weight > 0) b.setAutoSizeTextTypeUniformWithConfiguration(10, label.length() > 2 ? 14 : 20, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(weight == 0 ? 12 : 1), 0, dp(weight == 0 ? 12 : 1), 0);
        b.setMaxLines(1);
        b.setGravity(Gravity.CENTER);
        paint(b, color);
        b.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            action.run();
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(weight == 0 ? -2 : 0, -1, weight);
        p.setMargins(dp(2), dp(3), dp(2), dp(3));
        parent.addView(b, p);
        return b;
    }

    private void styles() {
        LinearLayout bar = new LinearLayout(this);
        panel.addView(bar, -1, Math.min(dp(46), height));
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        LinearLayout choices = new LinearLayout(this);
        scroll.addView(choices, -2, -1);
        for (Style s : Style.values()) {
            String title = s == Style.NORMAL ? s.title : s.key('A') + s.key('a') + "  " + s.title;
            Button b = button(s == Style.NORMAL ? bar : choices, title, 0, s == style ? LILAC : BASE, () -> {
                style = s;
                paint((Button) bar.getChildAt(0), style == Style.NORMAL ? LILAC : BASE);
                for (int i = 0; i < choices.getChildCount(); i++)
                    paint((Button) choices.getChildAt(i), i + 1 == style.ordinal() ? LILAC : BASE);
                render();
            });
            b.setContentDescription(s.title);
        }
        bar.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1));
    }

    private void characters(LinearLayout line, String chars) {
        for (int i = 0; i < chars.length();) {
            int cp = chars.codePointAt(i);
            i += Character.charCount(cp);
            String value = (plain ? Style.NORMAL : style).key(cp);
            Button b = button(line, value, 1, KEY, () -> type(value));
            b.setContentDescription(new String(Character.toChars(cp)));
        }
    }

    private void render() {
        keys.removeAllViews();
        if (numeric) {
            characters(row(), "123+");
            characters(row(), "456-");
            characters(row(), "789/");
            LinearLayout r = row();
            characters(r, ".,0");
            delete(r);
        } else {
            LinearLayout first = row(), middle = row(), last = row();
            if (page == 0) {
                String abc = "qwertyuiopasdfghjklzxcvbnm";
                if (shift) abc = abc.toUpperCase(Locale.ROOT);
                characters(first, abc.substring(0,10));
                middle.addView(new Space(this), new LinearLayout.LayoutParams(0, 1, .5f));
                characters(middle, abc.substring(10,19));
                middle.addView(new Space(this), new LinearLayout.LayoutParams(0, 1, .5f));
                button(last, lock ? "⇪" : "⇧", 1.5f, shift ? LILAC : ALT, this::toggleShift)
                        .setContentDescription(lock ? "Caps lock" : "Shift");
                characters(last, abc.substring(19));
            } else if (page == 3) {
                characters(first, "~`|•√π÷×$€");
                characters(middle, "{}[]=<>^\\");
                button(last, "123", 1.5f, ALT, () -> show(1));
                characters(last, "¥¢©®°§…");
            } else {
                if (page == 1) button(last, "=<", 1.5f, ALT, () -> show(3));
                characters(first, page == 1 ? "1234567890" : "😀😂😍😎😊😅😢😮");
                characters(middle, page == 1 ? "@#£%&-+()/" : "👍🙏🔥🎉💜✨🚀✅");
                characters(last, page == 1 ? "*\"':;!?_" : "😄😉😁🥳🤔😆😋");
            }
            delete(last);
        }
        LinearLayout bottom = row();
        if (!numeric) {
            boolean symbols = page == 1 || page == 3;
            button(bottom, symbols ? "ABC" : "?123", 1.6f, ALT, () -> show(symbols ? 0 : 1));
            if (!plain) button(bottom, page == 2 ? "ABC" : "☺", 1.2f, ALT, () -> show(page == 2 ? 0 : 2));
        }
        Button space = button(bottom, plain ? "Space" : style.title, 4, KEY, () -> type(" "));
        space.setAutoSizeTextTypeUniformWithConfiguration(10, 14, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        space.setContentDescription("Space, hold to change keyboard");
        space.setOnLongClickListener(v -> {
            getSystemService(InputMethodManager.class).showInputMethodPicker();
            return true;
        });
        characters(bottom, numeric ? "*#:" : ",.");
        button(bottom, actionLabel(), 1.9f, MINT, this::enter);
    }

    private void show(int index) {
        page = index;
        render();
    }

    private void toggleShift() {
        long now = SystemClock.uptimeMillis();
        if (!lock && lastShift != 0 && now - lastShift < 400) {
            lock = shift = true;
            lastShift = 0;
        } else {
            shift = !shift;
            lock = false;
            lastShift = now;
        }
        render();
    }

    private void type(String value) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        if (editor.inputType == InputType.TYPE_NULL && value.length() == 1)
            sendKeyChar(value.charAt(0));
        else ic.commitText(value, 1);
        lastShift = 0;
        boolean next = lock || autoShift();
        if (next != shift) {
            shift = next;
            if (page == 0 && !numeric) render();
        }
    }

    private void delete(LinearLayout line) {
        // Let the editor handle selection, grapheme clusters and surrogate pairs.
        Button b = button(line, "⌫", numeric ? 1 : 1.5f, ALT,
                () -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL));
        b.setContentDescription("Backspace");
        b.setOnLongClickListener(v -> {
            Runnable repeat = new Runnable() {
                public void run() {
                    if (!v.isPressed() || !v.isAttachedToWindow() || !isInputViewShown()) return;
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
                    v.postDelayed(this, 65);
                }
            };
            repeat.run();
            return true;
        });
    }

    private String actionLabel() {
        if ((editor.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) return "↵";
        switch (editor.imeOptions & EditorInfo.IME_MASK_ACTION) {
            case EditorInfo.IME_ACTION_GO: return "Go";
            case EditorInfo.IME_ACTION_NEXT: return "Next";
            case EditorInfo.IME_ACTION_DONE: return "Done";
            case EditorInfo.IME_ACTION_SEARCH: return "Search";
            case EditorInfo.IME_ACTION_SEND: return "Send";
            case EditorInfo.IME_ACTION_PREVIOUS: return "Prev";
            default: return "↵";
        }
    }

    private void enter() {
        if (!sendDefaultEditorAction(true)) sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
    }
}
