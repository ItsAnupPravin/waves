# Waves Mobile companion plan

**Status: not implemented.** The current repository contains the Wear OS app
only. This document records the intended companion scope before implementation.

## Goal

Build an Android phone app for the Pixel that lets the user browse or select
locally owned audio, choose tracks and playlists, and transfer selected files
to Waves Watch. Once transferred, the watch must play from local storage with
the phone disconnected and without internet access.

## Proposed first version

- Android phone app with a library picker based on Android's Storage Access
  Framework; request access only to files the user selects.
- Queue individual tracks and playlists for transfer, show progress, failures,
  watch free space, and retry/cancel controls.
- Transfer audio as file assets over the Wear OS Data Layer when the Pixel and
  watch are paired. Keep a documented USB/ADB folder-copy fallback for Fedora
  and Windows.
- Save received files in a predictable Waves-owned music folder and refresh the
  watch library after a completed transfer.
- Begin with common local formats the player decodes. Do not promise every
  format until codec behavior is tested on the Suunto 7.
- No streaming, account, analytics, cloud storage, or subscription requirement.

## Compatibility and design checks before implementation

1. Confirm the supported Wearable Data Layer library version and phone/watch
   pairing behavior for Wear OS 2 and Android 9.
2. Verify background transfer constraints, interruption recovery, and file-size
   limits on the Suunto 7.
3. Design a resumable protocol with transfer IDs, checksums, temporary files,
   atomic completion, and duplicate handling.
4. Ensure the phone companion is optional at playback time and cannot start,
   pause, or interrupt native Suunto workouts unexpectedly.
5. Keep the phone app independent from Google Fit, Health Connect, and music
   provider accounts; they are outside the music-transfer scope.

## Acceptance criteria

- Select and transfer one audio file and a multi-track playlist from Pixel to
  watch with visible progress and clear errors.
- Validate file integrity after transfer and discover tracks in Waves Watch.
- Complete playback with phone disconnected, watch offline, screen off, and
  Bluetooth headphones connected.
- Resume or safely restart a transfer interrupted by disconnection or low
  storage without corrupting the library.
- Avoid broad media permissions when the document picker can provide scoped
  access.

The mobile app implementation has not started. No transfer method or format
compatibility should be described as device-verified until these checks pass.
