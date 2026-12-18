# AndroidArr architecture

## Runtime strategy

AndroidArr is a normal Android application. Its private app data directory hosts the runtime and service files. The Android app starts each service as a child process using `ProcessBuilder`; it does not start a container or a second Linux distribution.

### Runtime families

| Component | Runtime | Integration note |
|---|---|---|
| Radarr | .NET ARM64/Bionic | First compatibility proof |
| Sonarr | .NET ARM64/Bionic | Must validate current major version |
| Prowlarr | .NET ARM64/Bionic | Must validate current major version |
| Jellyfin | Native Android-compatible host | Verify upstream Android/Bionic build path |
| Seerr | Node.js ARM64/Bionic | Includes its production server dependencies |
| Transmission | Native ARM64/Bionic | Prefer daemon + RPC, no desktop UI |

Fishbowl is a reference implementation, not a dependency. Its Linux ARM64 Servarr package adaptation must be independently tested and must not be treated as an official Android build.

## Network model

- Services should bind to `127.0.0.1` by default.
- A separate LAN-access toggle can enable selected interfaces.
- Do not expose unauthenticated management APIs to the LAN.
- Seerr should be the user-facing request portal; Radarr/Sonarr/Prowlarr/Transmission remain backend services.

## Download and extraction security

- Fetch release metadata over HTTPS.
- Pin expected asset architecture and version.
- Verify published SHA-256 before extraction.
- Reject path traversal and unsafe symlink/hardlink entries.
- Extract to a staging directory, then atomically promote.
- Keep the previous working version for rollback.
- Record provenance and licence data for every bundled/downloaded component.

## Android lifecycle

A user-started foreground service owns process supervision. Android may still restrict background work, so boot-start and battery-optimization behavior must be explicitly tested on the Realme Pad. No guarantee of uninterrupted uptime should be made until device testing confirms it.
