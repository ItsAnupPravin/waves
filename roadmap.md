# Waves roadmap

## P0 — Establish the Suunto 7 watch build

- [ ] Build the renamed Waves APK from this repository.
- [ ] Review package name, SDK levels, permissions, signing certificate, and
  SHA-256 before any installation.
- [ ] With approval, install the new package without removing the known-good
  player; verify library scan, playback, screen-off/background controls, and
  Bluetooth headphones.
- [ ] Repeat native GPS workout coexistence and confirm the workout saves.
- [ ] Verify playback using the watch notification and tile; measure longer
  playback battery consumption and stability.
- [ ] Replace inherited generic artwork with Waves branding after UI review.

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
