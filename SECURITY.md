# Security

- Waves is public. Keep personal watch records and private project files out of this repository.
- Never commit audio files, personal data, raw device diagnostics, APKs,
  credentials, signing keys, ADB keys, or local SDK configuration.
- Acquire dependencies through the configured Gradle repositories and review
  dependency changes.
- Keep the watch player offline; do not add `INTERNET` permission without a
  documented feature need and review.
- Do not root, unlock, flash, factory-reset, or disable essential Suunto/LifeQ
  services on the target watch.
- Review APK package, permissions, signing identity, and SHA-256 before
  installation. Watch changes require the owner's approval.
- Report suspected vulnerabilities privately to the repository owner.
