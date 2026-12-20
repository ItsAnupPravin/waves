# Changelog

## v0.1.0-snapshot — 2026-12-19

- Started a separate Waves project from the Apache-2.0 Weavelet v1.3.5 source.
- Renamed the watch app label and selected a Waves-specific package ID.
- Adapted the supplied neon wave ring image into the Waves launcher icon.
- Added the initial Pixel companion app scope; no mobile app code exists yet.
- Built the renamed Waves debug APK; package metadata and signing were checked.
  Installed it on the Suunto 7 after approval, granted local media access, and
  verified local-track discovery plus active media-session playback in the
  background with the screen asleep. ADB confirmed an active Bluetooth A2DP
  output route. See `docs/DEVICE_VERIFICATION.md`.
- Published the debug-signed APK and SHA-256 checksum as a GitHub pre-release.
- Added Suunto 7 screenshots for the home, local library, and player screens.

## Unreleased

- Started the animated player revision on `feature/animated-waveform`.
- Added a lightweight Compose Canvas waveform that animates during foreground
  playback and pauses while playback is paused or the activity is not resumed.
  The debug build compiles and the waveform was observed on the Suunto 7;
  pause/ambient freeze, headphone route, workout, and battery checks remain.
- Added a local Player appearance selector with Classic, Neon Wave, and Compact
  styles; the selected style is persisted in watch settings. The updated debug
  build was installed, and Neon Wave selection was confirmed on the watch.
- Added the Neon Ring appearance with the supplied blue/cyan ring and layered
  wave direction, plus a tappable track progress line. The brightened ring and
  player layout were installed and visually verified on the Suunto 7; seek
  interaction and battery impact remain unverified.
