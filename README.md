# Fonts Keyboard

British English (en-GB) is the only keyboard language. The QWERTY layout supports Android 8.0 and later. Pick a style, then type directly into the active app. Normal stays pinned while the other styles scroll sideways.

| Style | Sample |
| --- | --- |
| Normal | Hello 123 |
| Typewriter | 𝙷𝚎𝚕𝚕𝚘 𝟷𝟸𝟹 |
| Outline | ℍ𝕖𝕝𝕝𝕠 𝟙𝟚𝟛 |
| Bold | 𝐇𝐞𝐥𝐥𝐨 𝟏𝟐𝟑 |
| Italic | 𝐻𝑒𝑙𝑙𝑜 123 |
| Script | 𝓗𝓮𝓵𝓵𝓸 123 |
| Gothic | 𝕳𝖊𝖑𝖑𝖔 123 |
| Sans | 𝖧𝖾𝗅𝗅𝗈 𝟣𝟤𝟥 |
| Circle | Ⓗⓔⓛⓛⓞ ①②③ |
| Wide | Ｈｅｌｌｏ １２３ |

Styles replace ASCII letters and, where available, digits with Unicode equivalents. Existing text stays unchanged. Some devices lack glyphs. Some services normalise these characters, and screen readers may announce their mathematical names. Use Normal for searchable or accessible text.

## Install and use

1. Install the APK and open Fonts Keyboard.
2. Tap Enable Fonts Keyboard, switch it on in Android settings, and return.
3. Tap Choose your keyboard, select Fonts Keyboard and try the practice field.

Tap Shift once for uppercase or twice quickly for Caps Lock. Hold Backspace to repeat. Hold Space for Android’s keyboard picker. Use ?123 for digits, £ and punctuation, then =< for more symbols. Tap ☺ for emoji. Capitalisation and Enter follow the editor’s settings. There is no predictive typing, swipe typing or autocorrect.

## Privacy

The app uses Android framework APIs only. It requests no permissions, includes no analytics or network client, and writes no typing history. Android requires the system binding permission to connect to the service. Like any input method it handles what you type. The receiving app still gets the text. Android’s password, email, URI, forced ASCII and numeric input flags disable styling. Apps can mislabel fields. Check the active style before entering sensitive text.

## Build and test

Use a Linux or macOS shell with JDK 17, zip, Android SDK Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to your SDK directory. Run the following from the repository root.

```sh
./build.sh
adb install -r build/fonts-keyboard.apk
```

The script runs the Unicode tests before packaging, creates a local debug key on first use and verifies the signed APK. Keep that key private and reuse it for updates. For an Eclipse compiler build set ECJ to the absolute path of the ECJ jar. No Gradle or external app libraries are required.

### Device smoke test

- Confirm Android lists only English (United Kingdom). Check £ on the first symbols page and $ on the second.
- With three-button and gesture navigation, check Space, punctuation and Enter in portrait and landscape. Switch between text and number fields and check that the bottom gap stays constant.

- In the practice field, mix Normal, Outline and Typewriter. Check the exceptional letters CHNPQRZ, italic h and circled zero.
- Select several letters and replace them. Backspace through styled letters and emoji and hold to repeat.
- Rotate the device, use Shift and Caps Lock, switch symbol pages and return to letters.
- Check password, email, URL and PIN fields with a style previously selected. Verify plain output and no style strip.
- Check Search, Next, Send and multiline Enter in apps that request them. Hold Space to return to another input method.
