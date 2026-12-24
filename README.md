# IA Digital Keyboard

A professional, free and ad-free Android keyboard by IA Digital.

## Project goals
- Persian (فارسی) and English layouts with quick switching
- Offline-first typing and privacy by design
- Customizable AMOLED themes, key sizing, haptics and number row
- No collection, logging, or network transmission of typed text

## Build
Open this project in Android Studio (JDK 17, Android SDK 35), or run:

```bash
gradle assembleDebug
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Install and enable
1. Install the APK.
2. Open IA Digital Keyboard and tap **Enable keyboard**.
3. Enable IA Digital Keyboard in Android system settings.
4. Return to the app and tap **Select keyboard**.
5. Choose IA Digital Keyboard.

Android requires users to explicitly enable and select third-party input methods.

## Privacy
The keyboard currently has no INTERNET permission and does not send typed content anywhere. This is a core project requirement.

## Current development status
The first implementation milestone provides a working Persian/English system IME, basic keyboard controls, settings entry point, and CI build. Smart suggestions, advanced personalization, clipboard tools, swipe typing and further accessibility polish are planned next.
