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
| Bluetooth headphone output | Pending user confirmation | A2DP device type is present in audio policy; this alone does not prove audible route/output |
| Playback with phone disconnected / internet unavailable | Not separately tested | APK has no internet permission and declares Wear OS standalone |
| Playback during native Suunto GPS workout, then workout save | Not retested for the Waves package | Prior Weavelet package had user-confirmed results; not counted for Waves |
| Shuffle/repeat, notification touch, long battery/endurance | Pending | Not retested in this installation |

The APK is a 76 MiB debug build signed with the local Android debug key. Its
SHA-256 is recorded in [`BUILD.md`](BUILD.md). Do not label it stable or release
signed. Release readiness requires an owner-controlled release key and the
remaining functional checks.
