# Suunto 7 device verification

## Waves 0.1.0-snapshot — 2026-12-19

Device identified over ADB as `salmon` / Suunto 7. Installed package:
`com.itsanuppravin.waves`, version code 1, min SDK 28, target SDK 35, ARMv7.
The user approved installation and granted Android's local media permission.

| Check | Result | Evidence |
| --- | --- | --- |
| Waves installed and launches | Pass | Package manager and launcher activity responded |
| Local music discovered | Pass | Waves library showed “Border Blaster” by Josh Woodward and a six-track queue |
| Playback session | Pass | Android MediaSession reported Waves active, `state=3`, `speed=1.0`, and track metadata |
| Background playback | Pass | Playback position advanced after returning to the watch face |
| Screen-asleep playback | Pass | Playback state remained `state=3` after display sleep; playback position advanced |
| Bluetooth audio route | Pass | While Waves was playing, `dumpsys media.audio_flinger` reported active output device `AUDIO_DEVICE_OUT_BLUETOOTH_A2DP`; physical listening was not independently observed |
| Playback with phone disconnected / internet unavailable | Not separately tested | APK has no internet permission and declares Wear OS standalone |
| Playback during native Suunto GPS workout, then workout save | Not retested for the Waves package | Prior Weavelet package had user-confirmed results; not counted for Waves |
| Shuffle/repeat, notification touch, long battery/endurance | Pending | Not retested in this installation |

The APK is a 76 MiB debug build signed with the local Android debug key. Its
SHA-256 is recorded in [`BUILD.md`](BUILD.md). Do not label it stable or release
signed. Release readiness requires an owner-controlled release key and the
remaining functional checks.

## 2026-12-20 — Optimized scrolling trial

Verified the saved previous APK against its build checksum, then installed the
approved R8 benchmark in place. Activity launch took 2163 ms. Five alternating
vertical swipes per screen (225 px, 240 ms, starting upward, 3 s settling)
visibly moved each list. New SurfaceFlinger presentation timestamps per swipe
gave the following results on the 45 Hz Suunto 7.

| Screen | Frames per trial | Median interval each trial | Intervals within 26 ms | Largest gap |
| --- | --- | --- | --- | --- |
| Stock drawer | 29, 30, 28, 25, 27 | 22 ms | 122/134 | 393 ms |
| Waves tracks | 13, 11, 9, 11, 10 | 22 ms | 43/49 | 154 ms |

Counts include settling updates. Gaps can include idle time. These samples
do not establish sustained FPS or matched fling duration.

## Glide trial

For the same alternating five swipes, the tuned build presented 13, 10,
12, 11 and 8 frames. Median frame interval was 22 ms each time, 41/49
intervals were within 26 ms and the longest gap was 132 ms. Artwork
appeared after settling. An outer row can overlap the clock.

Tracking the same icon between settled screenshots and dividing displacement
by row pitch gave approximately 1.7 rows for the earlier optimized build,
1.8 for stock and 1.1–1.8 for the tuned build. Travel varied by gesture.

## Playback power trial

The development build opened the library and found a track via search.
Playing from search created a single-item queue. Bluetooth A2DP remained
active and playback position advanced during doze. The display still
reported ON while charging. Full screen-off playback on this revision and
unplugged endurance remain unverified.

These trials used development APKs before the version bump to 0.2.0.
The versioned preview has separate package checks in [BUILD.md](BUILD.md).
