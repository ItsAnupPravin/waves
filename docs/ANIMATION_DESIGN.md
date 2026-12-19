# Animated player revision

Branch: `feature/animated-waveform`

Base release: [`v0.1.0-snapshot`](RELEASE_0.1.0-SNAPSHOT.md)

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

## Validation still required

- The branch compiles with `:app:assembleDebug`; the new APK has not been
  installed or visually checked on the watch.
- Inspect layout fit on the Suunto 7's circular screen.
- Install only after separate approval and check animation, player controls,
  screen-off behavior, and coexistence with a native Suunto workout.
- Measure battery impact over a representative playback session before release.

No animation result is included in the released `0.1.0-snapshot` APK.
