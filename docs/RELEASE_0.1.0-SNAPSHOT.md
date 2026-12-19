# Waves 0.1.0 snapshot — as-released record

- GitHub release: [v0.1.0-snapshot](https://github.com/ItsAnupPravin/waves/releases/tag/v0.1.0-snapshot)
- Published: 2026-12-19
- Source commit at release: `64a48c4` (`Record Bluetooth route verification`)
- APK asset: `Waves-0.1.0-snapshot-Suunto7-debug.apk`
- APK SHA-256: `946460ed2a6b4bfb2c5d2411a78134a10d61c9b1bcffee6681d8b3f4c611f87f`
- Companion checksum asset: `Waves-0.1.0-snapshot-Suunto7-debug.apk.sha256`

This is a debug-signed snapshot pre-release for direct testing. It is not
release-key-signed, Play Store ready, or a claim that every feature is verified.

## App identity and compatibility

- Display name: Waves
- Package: `com.itsanuppravin.waves`
- Version name/code: `0.1.0-snapshot` / `1`
- Minimum SDK: 28 (Android 9); target SDK: 35; compile SDK: 36
- Native ABI: `armeabi-v7a` (ARM32)
- Wear OS watch feature: required; standalone metadata: enabled
- Internet permission: absent from the packaged APK
- Size: 79,032,702 bytes (about 75.4 MiB)
- Signing: Android debug certificate; SHA-256 fingerprint is recorded in
  [`BUILD.md`](BUILD.md)

## What is in this snapshot

- Wear OS round-screen home, local music library, and player UI.
- Local media discovery on the watch after Android media permission is granted.
- Media3 playback service and Android MediaSession controls.
- Previous, play/pause, next, shuffle, and repeat controls in the player UI.
- Track progress shown with a circular indicator; rotary input is used for
  volume where the watch supplies rotary events.
- Wear OS tile and complication entry points.
- Waves neon ring launcher icon.
- No Waves phone companion app yet; tracks must already be on the watch.

The visual snapshots are in [`screenshots/`](screenshots/). The app screenshots
were captured from the installed package on the Suunto 7 and are linked from the
project [README](../README.md).

## Device verification

Tested on the Suunto 7 (`salmon`, Android 9 / API 28, ARM32):

- Installed and launched; user granted `READ_EXTERNAL_STORAGE`.
- Waves detected local tracks and displayed the test track in its library.
- MediaSession reported active playback (`state=3`, `speed=1.0`).
- Playback continued after the app was backgrounded and the display was put to
  sleep.
- AudioFlinger reported `AUDIO_DEVICE_OUT_BLUETOOTH_A2DP` during Waves playback.

Not verified for this package: standalone behavior with the phone disconnected
and watch network disabled; playback during a new native Suunto GPS workout and
the workout save; direct notification touch controls; shuffle/repeat behavior;
long playback, battery endurance, or crash rate. Details are in
[`DEVICE_VERIFICATION.md`](DEVICE_VERIFICATION.md).

## Install and rollback

Check the APK SHA-256 against the release checksum asset before installing. The
package has a distinct ID and installs beside the earlier player. Remove only
Waves with:

```bash
adb uninstall com.itsanuppravin.waves
```

Do not uninstall the earlier music app as part of this rollback. The original
Suunto firmware and services were not changed during this installation.

## Build provenance

The source derives from Weavelet v1.3.5 (Apache-2.0), pinned in
[`UPSTREAM.md`](../UPSTREAM.md). The release build command and artifact
properties are recorded in [`BUILD.md`](BUILD.md). APKs and test music remain
outside the Git source history; the APK is attached to the GitHub release.
