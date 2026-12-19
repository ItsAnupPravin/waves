# Waves

Waves is an offline music player for Wear OS 2, starting with the Suunto 7
(Android 9 / API 28 / ARM32). It is based on Weavelet v1.3.5; see
[`UPSTREAM.md`](UPSTREAM.md) and [`LICENSE`](LICENSE) for attribution and license.

## Project status

- The renamed watch source is in this repository. Its application label is
  **Waves**, its app icon uses the supplied neon wave ring design, and its
  package is `com.itsanuppravin.waves`.
- The renamed debug APK builds and is installed on the Suunto 7. Waves found
  local tracks and its media session played in the background with the screen
  asleep. The active audio output was routed to Bluetooth A2DP. See
  [`docs/DEVICE_VERIFICATION.md`](docs/DEVICE_VERIFICATION.md).
- Playback during a new Waves native GPS workout and longer endurance remain
  to be confirmed for this installed package. The earlier Weavelet package had
  user-confirmed workout results, but those are not counted as Waves verification.
- There is no Waves phone app yet. The companion app and its file-transfer flow
  are planned in [`MOBILE_APP_PLAN.md`](MOBILE_APP_PLAN.md).
- Waves Watch is designed to work independently after tracks are stored on the
  watch. The current source has no internet permission and does not require an
  account or streaming subscription.

## Build the watch app

Requirements: Android Studio or a compatible JDK/Android SDK setup. The project
uses the Gradle wrapper; keep local SDK paths and signing keys out of Git.
See [`docs/BUILD.md`](docs/BUILD.md) for the recorded build metadata.

```bash
./gradlew :app:assembleDebug
```

The resulting debug APK is under `app/build/outputs/apk/debug/`. Do not install
it on a watch until the artifact's package, SDK levels, permissions, signature,
and checksum have been reviewed and the specific installation is approved.

## Current watch scope

Waves Watch provides a round-screen library and player, local audio discovery,
playback service/media session, and Wear OS tile and complication entry points.
See [`roadmap.md`](roadmap.md) and [`wear-quality-checklist.md`](wear-quality-checklist.md)
for pending work and validation.

The icon artwork master is [`assets/brand/waves-logo.png`](assets/brand/waves-logo.png);
Android launcher density variants are generated from it in the app resources.

## License

The inherited Weavelet code is Apache-2.0. Preserve upstream notices when
changing or redistributing it. New Waves contributions should identify their
license and authorship in the relevant files.
