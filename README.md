# APP CONTROL
Android app blocker prototype using the Android Accessibility service.

## Features
- User-managed persistent block list.
- Detects selected launcher apps when they come to the foreground and displays a blocking screen.
- No Root, Shizuku, ADB, server, or paid service.

## Limitations
This is not OS-level suspension or tamper-proof parental control. Android or the device vendor may stop the service; the user can disable Accessibility or uninstall the app. Enforcement can vary by Android version and OEM. It does not collect usage data or inspect screen text.

## Build
Push to branch app-control and download the APP-CONTROL-debug artifact from GitHub Actions.

## Setup
Install the APK, enable the APP CONTROL Accessibility service in Android Settings, then select apps in the list. Remove a block by turning its switch off in APP CONTROL.
