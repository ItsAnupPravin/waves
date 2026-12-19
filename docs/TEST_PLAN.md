# Test plan

No tests in this plan should be described as passed unless their result is
recorded with date, app version, watch firmware context, and evidence source.

## Build and package review

- Assemble a debug APK from a clean checkout.
- Confirm application ID, min/target SDK, Wear OS standalone metadata,
  `armeabi-v7a` support, permissions, signature, and SHA-256.
- Confirm no internet permission is present in the merged manifest.

## Watch functional checks

- Grant only the media access required by Android 9 and discover local audio.
- Play, pause, seek where supported, skip, shuffle, repeat, and control volume.
- Verify media session and notification controls from system UI.
- Verify playback continues with the app backgrounded and screen off.
- Disconnect the phone and disable Wi-Fi; verify local playback continues.
- Pair Bluetooth headphones and verify output and hardware/media controls.
- Record a native Suunto GPS workout during playback, save it, and confirm it
  appears in Suunto App.
- Repeat over a longer interval while recording battery level, temperature if
  available, interruptions, and crashes.

## Phone transfer checks (after companion implementation)

- Transfer selected audio and a multi-track selection from Pixel.
- Compare source and destination SHA-256 values.
- Interrupt and resume/retry transfer; check duplicate and partial-file handling.
- Verify the watch discovers transferred tracks and plays them offline.

Each watch modification requires specific user approval before execution.
