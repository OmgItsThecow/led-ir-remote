# LED IR Remote (Android)

A simple Android IR remote app for standard 24-key RGB LED strip lights, built with Kotlin, Jetpack Compose, and `ConsumerIrManager`.

## Features
- **38 kHz NEC IR Protocol** (`NecIrEncoder.kt`)
- **24-key RGB LED Strip Layout** (`MainActivity.kt`):
  - Brightness Up / Down, On / Off
  - Red, Green, Blue, White + 12 preset color shades
  - Flash, Strobe, Fade, Smooth modes
- Haptic feedback and live status indicator
- Graceful handling on devices without an IR blaster

## Requirements
- Android 7.0+ (API 24+)
- A phone with a built-in IR blaster (e.g., Xiaomi, Redmi, POCO, older Samsung/LG/HTC devices)

## Build
Open the project in Android Studio and run on your device, or build from the command line once the Android SDK is configured:
```bash
./gradlew assembleDebug
```
