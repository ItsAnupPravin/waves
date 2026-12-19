# Upstream and local adaptation

This directory adapts **Weavelet** by Taha (celestialtaha), licensed under
Apache License 2.0. Upstream source: <https://github.com/celestialtaha/Weavelet>.

- Upstream version: `v1.3.5`
- Upstream commit: `6f7dbc70c342c1bac3f89496acabb1da59567a16`
- Waves application id: `com.itsanuppravin.waves`
- Local version name: `0.1.0-snapshot` (version code 1)
- Adaptations: minSdk lowered from 29 to 28 and MediaStore audio collection
  lookup falls back to the API 28 external audio collection.
- The earlier Suunto 7 Revival build was installed and exercised on a Suunto 7.
  User-confirmed checks included headphone playback during a native GPS workout
  and seeing that workout saved in Suunto App. That earlier package is not this
  Waves package; Waves must be built and retested before claiming device support.

The upstream license is retained in `LICENSE`. Changes to upstream source are
marked near the corresponding code/configuration edits.

The upstream tag-triggered APK release workflow is intentionally omitted from
this adaptation. The project will not publish release APKs without a separate
review and approval.
