# AndroidArr

A single Android APK that installs, supervises, and exposes a media-server stack as independent native Android processes.

## Project scope

Included services:
- Radarr
- Sonarr
- Prowlarr
- Jellyfin
- Seerr
- Transmission

qBittorrent is intentionally out of scope for this first implementation.

## Current status

This is the **foundation scaffold**, not a working server APK yet. It contains:
- Android application shell
- Foreground host-service lifecycle
- Service catalogue and explicit not-installed states
- Process-supervisor interface and safe argument-vector launcher
- Initial architecture and implementation notes

The service binaries/runtimes are not bundled yet. The first runnable proof of concept will be Radarr on ARM64 Android/Bionic, followed by Transmission, Sonarr, Prowlarr, Jellyfin, and Seerr.

## Requirements

- Android Studio with Android SDK 35
- JDK 17
- Android device/emulator with ARM64 for native service tests

## Build

The GitHub Actions workflow at `.github/workflows/android-ci.yml` builds the debug APK on pushes, pull requests, and manual dispatch. It uses JDK 17, Android SDK 35, and Gradle 8.11.1. Because the Gradle wrapper JAR was not present in the original scaffold, CI currently provisions Gradle and generates the wrapper before building.

To build locally with Gradle 8.11.1 installed:

```bash
gradle wrapper --gradle-version 8.11.1 --distribution-type bin
./gradlew --no-daemon :app:assembleDebug
```

The CI artifact is named `androidarr-debug-apk` and is retained for 14 days. This is a debug APK for testing, not a signed release.

## Design rules

1. One APK, separate child processes.
2. No Docker, PRoot, or separate Linux distribution.
3. Root is not required for normal operation.
4. Bind service APIs to loopback by default; expose LAN access only through an explicit setting.
5. Verify SHA-256 for every downloaded runtime/service archive before extraction.
6. Pin versions and record upstream source URLs, checksums, and licences.
7. Never report a service as installed/healthy until its executable and API health check both pass.
8. Keep qBittorrent out until explicitly reconsidered.

## Planned layout

```text
app-private/
  runtime/
    dotnet/
    node/
    transmission/
  services/
    radarr/
    sonarr/
    prowlarr/
    jellyfin/
    seerr/
  config/
  logs/
  cache/
```

## Milestones

- [x] Establish Android app and host-service skeleton
- [x] Define service catalogue and process boundary
- [x] Add GitHub Actions debug APK build pipeline
- [ ] Add signed, checksum-verified runtime bootstrap
- [ ] Radarr ARM64/Bionic proof of concept
- [ ] Transmission install and RPC integration
- [ ] Sonarr and Prowlarr
- [ ] Jellyfin host integration
- [ ] Seerr Node.js runtime and integration
- [ ] Unified setup, health, storage, backup, and update UI
- [ ] Realme Pad validation (Android 13, MT6768)
