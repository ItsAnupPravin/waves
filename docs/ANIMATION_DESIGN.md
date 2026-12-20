# Animated player revision

Branch: `feature/animated-waveform`

Base release: [`v0.1.0-snapshot`](RELEASE_0.1.0-SNAPSHOT.md)

## Player appearance selector

The Settings screen offers four player styles: Classic (the released layout),
Neon Wave (animated waveform), Compact (short static waveform), and Neon Ring
(the new logo/GIF inspired ring, ribbon waveform, and seek bar). The selected
style is stored in the existing local `music_player_settings` preferences.
Neon Wave remains the default for fresh installs on this development branch.
The released app is unchanged.

## On-watch check — 2026-12-19

- Installed this branch build over the existing Waves package; the Weavelet
  app and stored Waves data were left in place.
- The animated player rendered on the Suunto 7 circular display. Consecutive
  foreground captures showed the wave shape changing while a local track was
  playing. A sample capture is in
  [`screenshots/waves-animated-player.png`](screenshots/waves-animated-player.png).
- The media session reported playing (`state=3`, `speed=1.0`) in the player,
  then continued advancing after Waves was backgrounded and the display slept.
- A system media-pause event moved the session to paused (`state=2`) and the
  player showed its Play control. A stable paired capture proving the wave
  freezes while paused was not obtained because the watch entered ambient mode
  between frames.
- At the end of the run the active audio output was the watch speaker. Bluetooth
  headphone routing, native GPS workout coexistence, and animation battery
  impact remain unverified for this branch.

The installed branch APK was debug-signed, package `com.itsanuppravin.waves`,
version code 1. Its local SHA-256 was
`8b380f9f5de2e0ee78de7b94ebcf6f66a2b1c3a558524967873f510da98f7691`.

## Selector build on-watch check — 2026-12-19

- Installed the selector build as an in-place update with `adb install -r`;
  the app's local data and the separate Weavelet app were preserved.
- The Settings page rendered on the Suunto 7 and showed the Classic, Neon Wave,
  and Compact radio choices. Tapping the visible Neon Wave choice changed the
  selected indicator from Classic to Neon Wave.
- Read the app's own `music_player_settings` preference file after selection;
  it contained `player_style=NEON_WAVE`, confirming the choice was persisted.
- On 2026-12-20, the user confirmed that the selected Neon Wave style renders
  on the playing screen. The watch preference file contained
  `player_style=NEON_WAVE` after selection.
- Compact selection and persistence across a restart remain pending. The new
  Neon Ring style was verified separately below.
- No settings outside Waves were changed. No music, workout, or health data was
  changed.

## Mockup direction

The supplied logo and GIF show a blue-to-cyan outer ring, dotted progress
accents, and interwoven ribbon waves above the track title. Neon Ring follows
that composition with a segmented circular progress border, a layered ribbon
waveform, and a tappable elapsed/total progress bar. It keeps the existing
transport, shuffle, and repeat controls.

## Implementation

- Draw the waveforms and segmented ring with Jetpack Compose Canvas; do not
  decode or ship the GIF as a runtime animation.
- Advance the visual phase at about 12.5 updates per second while playback is
  active and the player activity is resumed.
- Freeze the animation when paused or when the activity leaves the foreground.
- The motion follows play/pause state only. It is decorative, not a live audio
  spectrum, and does not request microphone access or analyze audio samples.
- Reuse existing Compose and graphics dependencies; no new library is required.

## Neon Ring on-watch check — 2026-12-20

- Installed the updated debug APK in place over Waves on the Suunto 7
  (salmon, Android 9 / API 28); app data and music remained in place.
- Selected Neon Ring in Settings. The app saved `player_style=NEON_RING`.
- On the circular display, the updated style rendered the brighter segmented
  blue/cyan border, layered ribbon wave, track title and artist, elapsed/total
  seek line, and existing transport and shuffle/repeat controls.
- The selected MP3 played briefly and was paused after the visual check. The
  media session reported paused. Tapping the seek line, workout coexistence,
  Bluetooth routing, and battery impact were not tested in this pass.
- The test capture contains the user's personal music metadata, so it remains
  local and is not included in the public repository.

## Validation status

- Passed: debug build, installation, visible layout, and observed waveform motion
  during foreground playback.
- Passed: Neon Ring build, on-watch selection, persisted style preference, and
  visible ring/wave/progress/transport layout.
- Passed: media session continued while the app was backgrounded and the screen
  slept.
- Pending: confirm visually that the wave freezes when paused and confirm
  animation stops in ambient mode.
- Pending: Bluetooth headphone route, native Suunto GPS workout coexistence,
  and a representative animation battery measurement.

No animation result is included in the released `0.1.0-snapshot` APK.
