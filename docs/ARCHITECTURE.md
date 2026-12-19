# Architecture

## Watch player

The Wear OS app is a standalone Android application (`com.itsanuppravin.waves`)
using the inherited Weavelet module structure. The UI uses Wear Compose; the
library reads on-device media through MediaStore; playback is handled by
Media3 ExoPlayer and a media session service. A Wear OS tile and complication
provide launch/status entry points. The manifest declares the watch standalone
and removes internet permissions merged from dependencies.

Target device: Suunto 7, Wear OS 2, Android 9/API 28, ARMv7, 933 MiB RAM. API 28
MediaStore compatibility has been adapted in the source. The renamed Waves
package has not yet been built or validated on-device.

## Planned phone companion

The phone app is not implemented. The proposed design uses Android's scoped
document picker for user-selected local files and, after compatibility checks,
the Wear OS Data Layer to transfer files to the paired watch. Playback remains
local to the watch; the companion is not needed once transfer completes.

## Upstream

This project derives from Weavelet v1.3.5, Apache-2.0. See [`../UPSTREAM.md`](../UPSTREAM.md)
for the upstream commit and local adaptation notes. Preserve license and
copyright notices in derived source.
