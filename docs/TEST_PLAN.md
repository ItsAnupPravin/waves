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

## Suunto 7 scrolling comparison

Build with `./gradlew :app:assembleBenchmark`. This local benchmark uses R8,
release dependencies and the debug signing key for in-place testing. Never
publish the benchmark as a release. Verify package, signer, checksum and
permissions. Save the installed APK privately before any approved update.

With owner approval, compare the stock drawer and a populated track list.
Let each screen settle, then collect SurfaceFlinger presentation timestamps
before and after the same 225 px upward drag over 240 ms. Keep only new,
valid timestamps. Confirm motion visually and discard gestures that did not
move the list. Repeat five times per screen, returning to the same start.
Report frame intervals and long gaps separately from total frames and
distance travelled. A 45 Hz refresh cycle lasts about 22.2 ms.

Check dragging over search, typing, changing tabs, opening an artist,
reaching another page, recycled cover accuracy and playback selection.
Check that cover requests resume after settling. Test with art disabled
only if the owner approves changing that preference and restore it afterward.
Keep raw output local. To revert with approval, reinstall the saved matching
APK with `adb install -r` on the selected watch without clearing data.

### Glide tuning

Use the previous five alternating swipe trials as the baseline. Compare
travel in rows as well as frame intervals. Check slow drag precision, fast
flicks, touch to stop, and first and last item accessibility. On the 454 px
display, compare icon centres against approximately 58, 83 and 151 px from
the left for vertical offsets of 0, 106 and 190 px from centre. Expected
diameters are 88, 74 and 56 px. Check search and the clock for overlap.

### Playback power trial

With approval, compare the saved tuned build and the power build unplugged
at similar charge and temperature. Use the same local queue, headset,
volume, display settings and radios. Disconnect ADB for the timed run.
Record start and end charge over an hour of screen-off playback per build.
Repeat with playback paused to separate idle drain. Do not extrapolate
from a charging CPU sample.

Check that Home and Player resume without starting LibraryScanService.
Open Library and verify local songs and cover art. Start playback, let the
screen sleep and verify continuity and position on wake. Repeat with a
headset pause while asleep. Verify next track, seeking and returning from
system media controls. Record only sanitized results.

See [installation and rollback](INSTALL.md) for the public preview.
