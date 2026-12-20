# Installing the Suunto 7 preview

Download the APK and its matching .sha256 file from the
[0.2.0 release](https://github.com/ItsAnupPravin/waves/releases/tag/v0.2.0).
Use a trusted computer with Android Platform Tools. Keep debugging on a
private network only. Disable it after testing. No root or firmware changes
are required.

## Verify the download

From the download directory on Linux run

```bash
sha256sum -c Waves-0.2.0-Suunto7-preview.apk.sha256
```

On Windows use PowerShell and compare the hash with the release notes.

```powershell
Get-FileHash .\Waves-0.2.0-Suunto7-preview.apk -Algorithm SHA256
```

Stop if the digest differs. Android Build Tools users can also run
`apksigner verify --print-certs Waves-0.2.0-Suunto7-preview.apk`
and check the certificate against [the build record](BUILD.md).

## Install or update

Pause playback and finish any workout first. Enable debugging temporarily
on your own watch. For wireless debugging use the address shown on the watch
with `adb connect WATCH_ADDRESS`. Replace WATCH_SERIAL below with the
authorized Suunto 7 identifier from the device list. Stop if uncertain.

```bash
adb devices -l
adb -s WATCH_SERIAL shell getprop ro.product.model
adb -s WATCH_SERIAL install -r Waves-0.2.0-Suunto7-preview.apk
```

Open Waves, grant audio access and open Music Library. An update can interrupt
playback and reset the queue. If Android rejects a signature mismatch, stop
and verify the existing installer. Avoid clearing data to force an update.

## Roll back

The previous [0.1.0 snapshot](https://github.com/ItsAnupPravin/waves/releases/tag/v0.1.0-snapshot)
has a lower version code. Android may block an in-place downgrade. Back up
shared music and record settings first. Removing Waves deletes its private
data, settings and queue. If you accept that loss, uninstall only Waves
through the watch's app settings and install the verified older APK.
Recheck playback and media access. Do not uninstall any Suunto services.

Disconnect wireless ADB with `adb disconnect WATCH_ADDRESS` and turn off
wireless and ADB debugging on the watch.
