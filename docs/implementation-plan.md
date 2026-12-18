# Implementation plan

## Phase 0 — foundation
- Android application shell and foreground host service.
- Service catalogue with explicit installed/running/healthy states.
- Process supervision interface.

## Phase 1 — runtime bootstrap
- ARM64 and Bionic detection.
- Download and verify .NET runtime package.
- Atomic install, version manifest, rollback, and logs.
- Confirm app-private executable permissions on Android 13.

## Phase 2 — Radarr proof
- Resolve current Radarr ARM64 release metadata.
- Verify checksum and inspect ELF/native dependencies.
- Prepare Bionic-compatible runtime configuration.
- Start Radarr on loopback.
- Verify process and API health; test from a second LAN device only after explicit LAN enablement.

## Phase 3 — Transmission
- Install native daemon and dependencies.
- Configure RPC authentication and download directories.
- Connect Radarr/Sonarr download-client APIs.

## Phase 4 — Sonarr and Prowlarr
- Add independent service packages, config, health checks, and update/rollback.
- Validate .NET runtime compatibility for each version.

## Phase 5 — Jellyfin and Seerr
- Integrate Jellyfin server lifecycle and storage.
- Bundle Node.js runtime and Seerr production dependencies.
- Wire Seerr to Jellyfin, Radarr, and Sonarr.

## Phase 6 — productization
- Setup wizard, LAN access, storage permissions, backup/restore, updates.
- Device-specific soak testing, thermal and memory profiling, boot behavior.
