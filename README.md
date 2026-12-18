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

## Architecture direction

Fishbowl is now the selected upstream Android execution and service-hosting foundation. See [the architecture decision](docs/ARCHITECTURE_FISHBOWL.md) for the reviewed source snapshot, selected service scope, GPLv3 obligations, and integration plan. The current AndroidArr scaffold is not yet the integrated Fishbowl-based build.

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

Open this directory in Android Studio and build the `app` module. The Gradle wrapper is not included in this scaffold; Android Studio can generate it, or run `gradle wrapper` with Gradle installed.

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
- [ ] Add signed, checksum-verified runtime bootstrap
- [ ] Radarr ARM64/Bionic proof of concept
- [ ] Transmission install and RPC integration
- [ ] Sonarr and Prowlarr
- [ ] Jellyfin host integration
- [ ] Seerr Node.js runtime and integration
- [ ] Unified setup, health, storage, backup, and update UI
- [ ] Realme Pad validation (Android 13, MT6768)
