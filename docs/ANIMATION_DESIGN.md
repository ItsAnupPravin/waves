# Animated player revision

Branch: `feature/animated-waveform`

Base release: [`v0.1.0-snapshot`](RELEASE_0.1.0-SNAPSHOT.md)

## Player appearance selector

The Settings screen now offers three player styles: Classic (the released
layout), Neon Wave (animated waveform), and Compact (a shorter static waveform
with the same transport and mode controls). The selected style is stored in
the existing local `music_player_settings` preferences. Neon Wave is the default
for a fresh install on this development branch. The released app is unchanged.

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
- The watch returned to ambient mode quickly during the player transition, and
  no track was selected in the player capture. Therefore the change from
  Classic to Neon Wave was verified in Settings and saved, but the selected
  visualization was not verified on the playing screen. Compact selection,
  restart persistence, and rendered comparisons of all styles remain pending.
- No settings outside Waves were changed. No music, workout, or health data was
  changed.

## Mockup direction

The supplied GIF shows a cyan/blue flowing waveform above the track title and
a circular player layout with playback controls. The current player already
has a circular track-progress ring and transport/shuffle/repeat controls. This
revision adds a layered waveform between elapsed time and track information.

## Implementation

- Draw three neon wave paths with Jetpack Compose Canvas; do not decode or ship
  the 414×414 GIF as a runtime animation.
- Advance the visual phase at about 12.5 updates per second while playback is
  active and the player activity is resumed.
- Freeze the animation when paused or when the activity leaves the foreground.
- The motion follows play/pause state only. It is decorative, not a live audio
  spectrum, and does not request microphone access or analyze audio samples.
- Reuse existing Compose and graphics dependencies; no new library is required.

## Validation status

- Passed: debug build, installation, visible layout, and observed waveform motion
  during foreground playback.
- Passed: media session continued while the app was backgrounded and the screen
  slept.
- Pending: confirm visually that the wave freezes when paused and confirm
  animation stops in ambient mode.
- Pending: Bluetooth headphone route, native Suunto GPS workout coexistence,
  and a representative animation battery measurement.

No animation result is included in the released `0.1.0-snapshot` APK.
