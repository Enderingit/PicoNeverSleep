# PicoNeverSleep Split

[中文说明](README_zh.md) · [Русский](README_ru.md) · [Build from source](SPLIT.md) · [Downloads](https://github.com/Enderingit/PicoNeverSleep/releases)

Keep a PICO 4 Pro awake with the display off when you take it off. This fork of [chaixshot/PicoNeverSleep](https://github.com/chaixshot/PicoNeverSleep/tree/471aa246101cbcdfed3cc974236cc750b5cd66d5) separates the quick settings tile and volume shortcut from the privileged display service. **Leave Magisk root access for `[SharedUID] Android System` denied.**

Tested on **PICO 4 Pro A8110, PICO OS 5.13.7.S, Android 10**. The Magisk installer checks the model and API level. Other firmware builds are unverified.

## Install both components

1. Turn off Never Sleep and disable the original module in Vector/LSPosed if installed. Keep its APK for rollback.
2. Install `PicoNeverSleep-Split.apk`. Enable **PicoNeverSleep Split** in Vector/LSPosed for **System Framework** and **PICO Settings** (`com.picovr.settings`).
3. In Magisk, install `PicoNeverSleep-Split-Magisk.zip` from local storage, then reboot. The GitHub source ZIP is not the module.

Tap **Never Sleep** or hold both volume buttons for two seconds. The shortcut plays two tones without forcing media volume to maximum. The setting persists across reboots. While enabled, the companion uses the headset's proximity sensor and screen-off delay to blank the panel and requests normal display power when worn again. It does not wake a sleeping headset.

The tile shows the requested state. The companion reads one fixed global setting about once a second and runs its own bundled code. It does not load the APK as root. If the sensor value is unknown or the delay is `65535`, it skips blanking.

## Rollback

Switch Never Sleep off and wait two seconds. Disable Split in Vector, remove its Magisk companion, then reboot. Uninstall the Split APK if desired. Leave both modules disabled for stock sleep behavior. To reset the switch from a connected PC:

```sh
adb -d shell settings put global pico_split_never_sleep_enabled 0
```

## Verification

On-device tests verified service startup, both hook registrations, tile observer notifications, and display state changes via the ADB setting. With the headset unworn the panel switched off after the configured 10 seconds, while Android remained awake beyond 15 seconds. Disabling restored the panel and cleared the sleep override. Physical button presses, tapping the tile, putting the headset back on, and VRChat streaming have not been verified on hardware.

[MIT license](LICENSE) · Original project by chaixshot.
