# Waves roadmap

## P0 — Establish the Suunto 7 watch build

- [x] Build the renamed Waves APK from this repository.
- [x] Review package name, SDK levels, permissions, signing certificate, and
  SHA-256 before installation.
- [x] With approval, install Waves beside the prior player, grant media
  permission, detect local tracks, and observe active playback in the
  background with the screen asleep.
- [x] Confirm the active Waves audio output is routed through Bluetooth A2DP.
- [ ] Repeat native GPS workout coexistence and confirm the workout saves.
- [ ] Verify playback using the watch notification and tile; measure longer
  playback battery consumption and stability.
- [x] Replace inherited generic launcher artwork with Waves branding.
- [ ] Review and test the animated waveform revision on the Suunto 7 before
  publishing a stable release. Initial on-watch rendering and motion were
  observed; pause/ambient freeze, headphone route, GPS workout, and battery
  validation remain (see `docs/ANIMATION_DESIGN.md`).

## P1 — Pixel companion app

- [ ] Validate Wear OS 2 Data Layer feasibility and transfer constraints.
- [ ] Implement scoped local audio picking, transfer queue, progress, retry,
  integrity checks, and safe storage handling.
- [ ] Test Pixel-to-Suunto transfers, disconnection recovery, and low-storage
  behavior.
- [ ] Keep USB/ADB transfer documented as a fallback.

## P2 — Release readiness

- [ ] Add automated tests for playback state, playlist handling, transfer
  protocol, and file integrity.
- [ ] Verify supported codecs on Android 9 and document observed behavior.
- [ ] Review battery, memory, permission, and offline behavior.
- [ ] Define reproducible release signing and artifact provenance without
  committing private keys or APKs.
