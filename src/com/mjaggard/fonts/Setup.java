package com.mjaggard.fonts;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public class Setup extends Activity {
    private LinearLayout content;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xff201f32);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int gap = Math.round(24 * getResources().getDisplayMetrics().density);
        content.setPadding(gap, gap, gap, gap);
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        scroll.addView(content);
        setContentView(scroll);
        text("Aa   𝙰𝚊   𝔸𝕒   𝓐𝓪", 30, 0xff86e5ce);
        text("Fonts Keyboard", 28, 0xffffffff);
        text("Choose a style above the keys. Swipe the style list for more, or tap Normal to switch back.", 16, 0xffdedaf7);
        action("1   Enable Fonts Keyboard", v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        action("2   Choose your keyboard", v -> getSystemService(InputMethodManager.class).showInputMethodPicker());
        EditText sample = new EditText(this);
        sample.setHint("Try typing here");
        sample.setHintTextColor(0xffc4b6ff);
        sample.setTextColor(0xffffffff);
        sample.setSaveEnabled(false);
        sample.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        sample.setMinLines(2);
        content.addView(sample);
        text("Double-tap Shift for Caps Lock. Hold Space to switch keyboards.", 15, 0xffdedaf7);
        text("Works offline. This keyboard doesn’t store your typing. Styled letters are Unicode characters and may affect search, accessibility and how other devices display your text.", 14, 0xffc4b6ff);
    }

    private void text(String label, int size, int color) {
        TextView view = new TextView(this);
        view.setText(label);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setPadding(0, 16, 0, 28);
        content.addView(view);
    }

    private void action(String label, View.OnClickListener click) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(label);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffc4b6ff));
        b.setTextColor(0xff201f32);
        b.setOnClickListener(click);
        content.addView(b);
    }
}
