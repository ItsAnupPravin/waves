# Waves

Play music from your Suunto 7 over Bluetooth headphones. Waves reads local
audio on Wear OS 2 and runs without an account, phone app or internet permission.

**[Download the v0.2.0 preview APK](https://github.com/ItsAnupPravin/waves/releases/download/v0.2.0/Waves-0.2.0-Suunto7-preview.apk)** · [Release notes and checksum](https://github.com/ItsAnupPravin/waves/releases/tag/v0.2.0) · [Install or roll back](docs/INSTALL.md)

Built for Android 9 (API 28) and 32-bit ARM. This is a debug-signed preview.
Keep a backup of your music and previous APK before testing.

| Neon Wave | Curved library | Player styles |
| --- | --- | --- |
| ![Animated wave and player controls](docs/screenshots/waveform.gif) | ![Illustration of the curved library using sample songs](docs/screenshots/scroll-demo.gif) | ![Neon Ring selected on a Suunto 7](docs/screenshots/style-selector.png) |

The waveform cycles through Suunto 7 development screenshots. The library
illustration uses the app's curve with fictional tracks and simulated timing.
[See the screenshot gallery and earlier home, library and player captures.](docs/screenshots/README.md)

## Listening on the watch

1. Copy your audio files to the watch's Music folder and pair Bluetooth headphones.
2. Open Waves, grant music access and select **Music Library**. Browse tracks,
   search by title or choose an artist.
3. Choose **Settings → Player appearance** to switch between Classic, Neon Wave,
   Compact and Neon Ring. The watch remembers your choice.

Waves plays files already on the watch. A [phone transfer app](MOBILE_APP_PLAN.md)
is planned. The standalone player also includes media controls, a tile and a complication.

## What changed in 0.2.0

- Reusable Android rows follow the round display. New artwork requests wait
  until scrolling settles.
- The player stops polling position when paused by Android and catches up
  when reopened. Automatic file scanning starts from the library.
- The optimized preview uses R8. [Build details](docs/BUILD.md) · [Changelog](CHANGELOG.md)

## Suunto 7 measurements

Five alternating swipes per list on a 45 Hz Suunto 7 gave these development results.
The median interval reflects the timing of presented frames. It does not show
how far a swipe travelled or guarantee sustained 45 FPS.

| List | Median interval per trial | Frames per swipe | Approximate travel |
| --- | ---: | ---: | ---: |
| Stock drawer | 22 ms | 25–30 | 1.8 rows |
| Waves, tuned | 22 ms | 8–13 | 1.1–1.8 rows |

An edge row can overlap the clock. The final version-numbered APK still needs
an on-watch retest. Unplugged battery savings and GPS workout coexistence remain
unverified. [Watch evidence](docs/DEVICE_VERIFICATION.md) · [Test plan](docs/TEST_PLAN.md)

## Build

Use JDK 21, Android SDK 36 and the checked-in Gradle wrapper.

```bash
./gradlew :app:assembleDebug :app:assemblePreview
```

Find the APKs under `app/build/outputs/apk/`. A local debug key generally differs
from the published preview key, so locally built APKs may require a separate installation.

## Credits

Waves adapts [Weavelet v1.3.5](UPSTREAM.md) by Taha (celestialtaha).
See the [Apache 2.0 license](LICENSE), [roadmap](roadmap.md) and
[security guidance](SECURITY.md).
