# Changelog

## Unreleased

- Started a separate Waves project from the Apache-2.0 Weavelet v1.3.5 source.
- Renamed the watch app label and selected a Waves-specific package ID.
- Adapted the supplied neon wave ring image into the Waves launcher icon.
- Added the initial Pixel companion app scope; no mobile app code exists yet.
- Built the renamed Waves debug APK; package metadata and signing were checked.
  Installed it on the Suunto 7 after approval, granted local media access, and
  verified local-track discovery plus active media-session playback in the
  background with the screen asleep. ADB confirmed an active Bluetooth A2DP
  output route. See `docs/DEVICE_VERIFICATION.md`.
