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

## v0.2.0 — preview, 2026-12-20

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

### Launcher scrolling
- Use curved WearableRecyclerView lists with native recycled home and track rows.
  Fedora debug build succeeded with no app unit tests discovered. Windows pending.
- Installed after approval on Suunto 7 (45 Hz). Compared SurfaceFlinger
  presentation timestamps before and after a 225 px upward swipe over 240 ms
  with 3 seconds to settle. Stock drawer presented 32 frames (354 ms longest
  gap), Waves song rows 6 and 4 (463 and 220 ms longest gaps). Short samples
  include pauses. Two gestures over search did not advance the library.
  Cold launch was slow. Visual and motion parity remain pending.
- Built a separate R8-optimized benchmark APK with the local debug key.
  Adjusted row spacing and curvature, disabled circular edge scrolling,
  recycled artist rows and deferred new artwork requests until idle.
  Fedora debug and benchmark builds passed. Watch comparison pending.
- Installed the approved benchmark and verified five alternating song list
  swipes. Median interval matched the drawer at 22 ms, but travel was shorter.
  See docs/DEVICE_VERIFICATION.md for evidence and rollback.
- Tuned native fling release speed above the system threshold, with a
  320 dp/s maximum boost and the platform velocity cap. Retained native
  deceleration. Adjusted home and library insets and the shared curve.
  Watch travel and edge clipping checks pending.
- Installed and tested the glide build with approval. Five swipes moved the
  list but travel varied and the clock can overlap an edge row. See device
  verification for corrected travel estimates and rollback.

### Playback power trial

- Limit position polling to the resumed player and catch up on resume.
  Observe track identity for navigation instead of every progress tick.
- Trigger automatic file scans on library entry or resume. Skip redundant
  cover decoding in the scan service's separate repository.
- Retain the existing audio path. The bundled Media3 offload provider
  reports unsupported below API 29. Suunto 7 runs API 28.
- Device power savings and Windows checks pending.
- Verified Bluetooth playback in charging doze
  in the development trial. See [device verification](docs/DEVICE_VERIFICATION.md).
